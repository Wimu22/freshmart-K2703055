# Main algorithm: from "Place order" to the invoice

This file traces what the code does when a logged-in customer clicks **Place order** on the
Checkout screen. Steps are listed in the exact order the code runs them. Each step names the
class and method that runs it. **Decisions** are marked **D1, D2, …** and list what happens on
the **Yes** branch and on the **No** branch.

Before this point the customer has:

- added products to the cart (`K2703055Cart.add`);
- opened Checkout from the Cart;
- picked a date and a time slot (both are optional at this moment, because the rules are checked
  below).

The date picker already greys out dates outside "tomorrow to +14 days"
(`K2703055CheckoutView`, using `K2703055OrderBuilder.earliestDeliveryDate` and
`latestDeliveryDate`). The builder still checks the date again in step 12.

---

## A. Read the form (UI)

1. **Start.** The customer clicks **Place order**. This calls `K2703055CheckoutView.placeOrder()`.
2. Clear old messages: `dateField.clearError()`, hide the time-slot error label, hide the red error
   banner.
3. Get the order service: `context.getOrderService()`.
4. Read the selected time-slot button.
   - **D1 – Is a time-slot button selected?**
     - **Yes** → `slot` = that button's `K2703055TimeSlot` (Morning, Afternoon or Evening).
     - **No** → `slot` = `null`. The builder reports it in step 13.
5. Read the date: `datePicker.getValue()` (may be `null`).
6. Call `K2703055OrderService.placeOrder(customer, cart, date, slot)` inside a `try` block.

## B. Assemble the order step by step (Builder pattern)

The following steps run in `K2703055OrderService.placeOrder`.

7. Create `new K2703055OrderBuilder(idGenerator, billing, clock)` and call its steps:
   `forCustomer(customer)` → `deliveryDate(date)` → `timeSlot(slot)` →
   `initialStatus(PLACED)` → `withObserver(notifications)` → `withObserver(auditLog)`.
   These steps only store values. Nothing is checked yet.
8. **Loop over the cart:** for each `K2703055CartItem` in `cart.getItems()`, call
   `builder.addItem(product, quantity)`. This stores it in a `LinkedHashMap<Product, Integer>`.
   If the same product is added twice, `merge` adds the quantities together.
9. Call `builder.build()`. This starts an empty error map (`LinkedHashMap<String, String>`).

## C. Validate every order rule (`K2703055OrderBuilder.build()`)

Every check below runs, even after one has failed, so that all errors are reported together.

10. **D2 – Is a customer set?**
    - **Yes** → continue.
    - **No** → add the error `customer`: "The order must belong to a customer."
11. `checkItems(errors)`:
    - **D3 – Does the order contain at least one product?**
      - **No** → add the error `items`: "Your order must contain at least one product." and return
        an empty item list (go to step 12).
      - **Yes** → **loop over each product** and its quantity:
        - **D4 – Is the product In Stock?** (`product.isInStock()`; Low Stock is not enough, by
          assumption 4)
          - **No** → add the error `stock.<ID>`: "<name> is low stock / out of stock. Only In Stock
            products can be ordered." Skip D5 and D6 for this product.
          - **Yes** → go to D5.
        - **D5 – Is the quantity at least 1?**
          - **No** → add the error `quantity.<ID>`: "The quantity of <name> must be at least 1."
          - **Yes** → go to D6.
        - **D6 – Is the quantity at most the units in stock?** (assumption 10)
          - **No** → add the error `quantity.<ID>`: "You asked for N of X, but only M are in stock."
          - **Yes** → no error.
        - **D7 – Is the quantity at least 1?** (this is checked again, separately from D4–D6)
          - **Yes** → create `new K2703055OrderItem(product, quantity)`. It takes a snapshot of the
            ID, name, category and unit price. It is added to the item list that is used for the
            minimum-order check.
          - **No** → the product is left out of the item list.
12. `checkDeliveryDate(errors)`. Today = `LocalDate.now(clock)`.
    - **D8 – Is a date chosen?**
      - **No** → error `deliveryDate`: "Please choose a delivery date."
      - **Yes** → **D9 – Is the date before today?**
        - **Yes** → error `deliveryDate`: "The delivery date cannot be in the past."
        - **No** → **D10 – Is the date today?** (no same-day delivery)
          - **Yes** → error `deliveryDate`: "Same-day delivery is not available. Please choose a
            date from tomorrow."
          - **No** → **D11 – Is the date more than 14 days ahead?** (assumption 8)
            - **Yes** → error `deliveryDate`: "Delivery can be booked at most 14 days ahead
              (latest …)."
            - **No** → the date is valid.
13. **D12 – Is a time slot chosen?**
    - **Yes** → continue.
    - **No** → error `timeSlot`: "Please choose a delivery time slot."
14. `checkMinimumOrderValue(errors, items)` (assumption 1):
    - **D13 – Is the item list empty?**
      - **Yes** → skip the check, because D3 already reported the empty order.
      - **No** → product total = sum of `item.getLineTotal()` (unit price × quantity, rounded
        HALF_UP to 2 dp). Minimum = `K2703055BillingService.getMinimumOrderValue(items)`, which is
        the **highest** `getMinimumOrderValue()` among the categories' **pricing strategies**
        (Strategy pattern).
        - **D14 – Is the product total below that minimum?**
          - **Yes** → error `minimumOrder`: "The minimum order value for these categories is LKR X,
            but the product total is LKR Y. Please add LKR Z more."
          - **No** → no error.
15. **D15 – Is the initial status Placed?**
    - **Yes** → continue.
    - **No** → error `initialStatus`: "A new order must start in the Placed status."
16. `K2703055Validation.throwIfAny(errors)`.
    - **D16 – Is the error map empty?**
      - **No** → throw **one** `K2703055ValidationException` holding every error. **Go to step 33**
        (the rejection path). Nothing has changed: no order ID was used, stock is untouched and the
        cart is unchanged.
      - **Yes** → continue to step 17.

## D. Create the order

17. `K2703055OrderIdGenerator.nextId()` returns the next ID ("ORD-1001", "ORD-1002", …).
18. `new K2703055Order(id, customer, items, date, slot, new K2703055PlacedState(), clock)`. The
    **State pattern** starts in Placed, and `statusTimes[PLACED]` is set to now.
19. **Loop over the observers** stored in the builder: `order.attach(observer)` for the customer
    notification observer and the audit log observer. **Observer pattern**: the order is the
    subject.
20. `build()` returns the order to `K2703055OrderService.placeOrder`.

## E. Place the order (stock, then Observer notifications)

21. `K2703055Order.place()`:
    - **D17 – Has the order already been placed?** (`stockReserved`)
      - **Yes** → throw `IllegalStateException`. This cannot happen here, because every order is
        new.
      - **No** → continue.
22. **Loop over the items:** `item.getProduct().reduceStock(quantity)` (assumption 10). This calls
    `setStockQuantity(new quantity)`, which also **re-derives the stock status** from the new
    quantity (assumption 9). For example, 5 → 4 units changes the status to Low Stock.
23. Set `stockReserved = true`, so that cancelling can later restore the stock exactly once.
24. `notifyObservers(null, PLACED)`. **Loop over the attached observers** and call
    `onStatusChanged(order, null, PLACED)` on each:
    1. `K2703055CustomerNotificationObserver.onStatusChanged`:
       - It creates a `K2703055Notification`: "Your order ORD-… has been placed for delivery on
         <date>, <slot>."
       - It stores it first in the customer's list (`HashMap<NIC, List>`).
       - It then **loops over its UI listeners**. In the running app that is
         `K2703055CustomerArea.onNotification`.
         - **D18 – Does the notification belong to the logged-in customer?**
           - **Yes** → `K2703055NotificationBell.refresh()` (the badge number goes up), then
             `K2703055Toast.show(...)` (the toast appears bottom-right for 5 seconds).
           - **No** → ignore it.
    2. `K2703055OrderAuditLogObserver.onStatusChanged` adds the line
       "yyyy-MM-dd HH:mm:ss  ORD-…  placed by <name> (<NIC>)".

## F. Save, bill and invoice

25. `K2703055OrderRepository.save(order)`:
    - **D19 – Does an order with this ID already exist?**
      - **Yes** → throw `IllegalArgumentException`. This cannot happen, because IDs are unique.
      - **No** → store the order in `ordersById` (`LinkedHashMap`) and add it to the customer's
        history list in `ordersByCustomer` (`HashMap<NIC, List<Order>>`).
26. `K2703055InvoiceGenerator.generate(order)` calls `K2703055BillingService.calculate(items)`,
    which builds the bill in layers (**Decorator pattern**, using the **Strategy** registry for the
    rates):
    1. **Step 1, product total.** `new K2703055ProductTotalBill(items)` loops over the items. It
       totals each category's value (`EnumMap`) and the overall product total.
    2. **Step 2, discount.** `new K2703055DiscountDecorator(bill, pricing)`:
       - **D20 – Is the product total strictly above LKR 10,000?** (assumption 5)
         - **Yes** → **loop over the categories**: discount = category value ×
           `strategy.getDiscountRate()`, rounded. The amount is reduced by the total discount.
         - **No** → no discount. The breakdown shows a 0.00 "not above 10,000" line.
    3. **Step 3, delivery fee.** `new K2703055DeliveryFeeDecorator(bill, pricing)` **loops over the
       categories** in the order and charges the **highest** `getDeliveryFee()` once
       (assumption 2).
    4. **Step 4, tax.** `new K2703055TaxDecorator(bill, pricing)` **loops over the categories**:
       tax = **discounted** category value × `getTaxRate()`, rounded. There is no tax on the
       delivery fee (assumption 3).
    5. **Step 5, final payable.** `bill.getAmount()` runs through the layers: product total −
       discount + delivery fee + tax.
    6. A `K2703055BillSummary` is returned with every amount and the line-by-line breakdown.
27. `new K2703055Invoice(orderId, placedAt, customer, items, bill, deliveryDate, timeSlot)`. Store
    it in `invoicesByOrderId` (`HashMap<orderId, Invoice>`).
28. `cart.clear()` empties the cart.
29. Return the order to `K2703055CheckoutView.placeOrder()`.

## G. Show the result (UI)

30. `onCartChanged.run()`: `K2703055CustomerArea.updateCartBadge()` sets the Cart badge to 0.
31. `showConfirmation(order)` replaces the checkout form with the "✓ Order ORD-… placed" card. The
    card shows the delivery date, the slot and the amount payable from
    `K2703055OrderService.getFinalPayable`. It also has the buttons **Go to my orders**,
    **View invoice** and **Continue shopping**.
32. `openInvoice(order)` calls `K2703055OrderService.getInvoice(orderId)` and then
    `new K2703055InvoiceView(invoice, generator, window).show()`. The invoice window opens with:
    - customer details;
    - the delivery date and slot;
    - each product's ID, name, category, unit price, quantity and line total;
    - the product total, discounts, delivery fee, tax and final payable.

    **End (success).**

## H. Rejection path (from D16)

33. `K2703055CheckoutView.placeOrder()` catches the `K2703055ValidationException` and calls
    `showErrors(e.getFieldErrors())`. It **loops over every error**:
    - **D21 – Is the error key `deliveryDate`?**
      - **Yes** → show the message in red under the date picker (`dateField.showError`).
      - **No** → **D22 – Is the error key `timeSlot`?**
        - **Yes** → show the message in red under the time-slot buttons.
        - **No** → add "•  <message>" to the list of other errors (stock, quantity, minimum order,
          empty order).
34. **D23 – Are there any other errors?**
    - **Yes** → show the red banner "Your order cannot be placed yet:" followed by the bullet list.
    - **No** → no banner.
35. The customer stays on Checkout with the cart unchanged. They can fix the problems and click
    **Place order** again, which goes back to step 1. **End (rejected).**

> **Safety net:** `placeOrder()` also catches `K2703055OrderTransitionException`, which shows its
> message in the banner. Any other unexpected error reaches the handler set in
> `K2703055FreshMartApp.installErrorSafetyNet`. That handler shows a "Something went wrong"
> dialog, so the app never crashes.

---

## Summary of the decisions

| # | Decision | Class.method |
|---|---|---|
| D1 | Time slot selected? | `K2703055CheckoutView.placeOrder` |
| D2 | Customer set? | `K2703055OrderBuilder.build` |
| D3 | At least one product? | `K2703055OrderBuilder.checkItems` |
| D4 | Product In Stock? | `K2703055OrderBuilder.checkItems` |
| D5 | Quantity ≥ 1? | `K2703055OrderBuilder.checkItems` |
| D6 | Quantity ≤ stock? | `K2703055OrderBuilder.checkItems` |
| D7 | Quantity ≥ 1, so include in item list? | `K2703055OrderBuilder.checkItems` |
| D8 | Date chosen? | `K2703055OrderBuilder.checkDeliveryDate` |
| D9 | Date in the past? | `K2703055OrderBuilder.checkDeliveryDate` |
| D10 | Date is today? | `K2703055OrderBuilder.checkDeliveryDate` |
| D11 | More than 14 days ahead? | `K2703055OrderBuilder.checkDeliveryDate` |
| D12 | Time slot chosen? | `K2703055OrderBuilder.build` |
| D13 | Item list empty? | `K2703055OrderBuilder.checkMinimumOrderValue` |
| D14 | Product total below the highest category minimum? | `K2703055OrderBuilder.checkMinimumOrderValue` |
| D15 | Initial status is Placed? | `K2703055OrderBuilder.build` |
| D16 | Any errors? | `K2703055Validation.throwIfAny` |
| D17 | Already placed? | `K2703055Order.place` |
| D18 | Notification for the logged-in customer? | `K2703055CustomerArea.onNotification` |
| D19 | Order ID already saved? | `K2703055OrderRepository.save` |
| D20 | Product total > LKR 10,000? | `K2703055DiscountDecorator` constructor |
| D21 | Error key is `deliveryDate`? | `K2703055CheckoutView.showErrors` |
| D22 | Error key is `timeSlot`? | `K2703055CheckoutView.showErrors` |
| D23 | Any other errors? | `K2703055CheckoutView.showErrors` |

The loops are: cart items (step 8), products in the builder (step 11), observers (steps 19 and
24), UI listeners (step 24), items for stock (step 22), categories in each bill layer (step 26)
and errors (step 33).
