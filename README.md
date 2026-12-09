# FreshMart Grocery Delivery System

A JavaFX desktop application for **FreshMart**, an online grocery delivery company. Customers
register, browse and search products, place delivery orders, track and cancel orders, and
receive invoices. Administrators manage products, stock and the order lifecycle.

It was built for CI6115 Programming III – Patterns and Algorithms (CW2). The code applies five
design patterns: **Builder, Observer, Strategy, State and Decorator**. Every class, interface and
enum is prefixed with the Kingston student ID **K2703055**.

---

## Requirements

- Windows with **JDK 17 or newer**. It is developed on JDK 25 and compiled with `release 17`.
- Nothing else. Maven does **not** need to be installed, because the Maven Wrapper (`mvnw.cmd`)
  downloads it. JavaFX 21 and JUnit 5 are downloaded as Maven dependencies.

## Build, run and test

Run these commands from the project folder:

| Task | Command |
|---|---|
| Compile | `mvnw.cmd compile` |
| Run the app | `mvnw.cmd javafx:run` |
| Run all tests (JUnit 5) | `mvnw.cmd test` |
| Clean build and test | `mvnw.cmd clean test` |

The main class is `lk.freshmart.K2703055Launcher`. It starts `lk.freshmart.ui.K2703055FreshMartApp`.

## Demo logins

| Role | How to log in |
|---|---|
| Customer (with demo orders) | NIC `200012345678` (Nimal Perera) |
| Administrator | username `admin`, password `admin123` |

You can also register a new customer from the login screen.

**The demo data loads at every start-up:**

- **12 products:** 3 per category, with all three stock statuses represented.
- **The demo customer and their 4 orders,** one per main state:

  | Order | Status | Notes |
  |---|---|---|
  | ORD-1001 | Delivered | Mixed categories, over LKR 10,000, so the discount is shown |
  | ORD-1002 | Cancelled | Cancelled while still Placed, so its stock was restored |
  | ORD-1003 | Out for Delivery | Cancelling is no longer allowed |
  | ORD-1004 | Placed | Can still be cancelled |

The demo customer logs in to **4 unread notifications**. The orders are created through the real
order service, so the Builder validation, State transitions, Observer notifications, stock changes
and invoices all happen as they would for a real customer. Everything is stored in memory and
resets when the app restarts.

---

## Features

### Customer

- **Register and maintain an account:** NIC, full name, contact number, delivery address and
  email. Every field is validated:
  - NIC: old format (9 digits + V/X) or new format (12 digits);
  - contact number: 10 digits;
  - email: a valid address;
  - no duplicate NIC.
- **Browse and search:** category chips, search by name (any part, any case) or by exact
  product ID, and product cards with stock tags.
- **Cart** with a live bill preview showing the product total, discount, delivery fee, tax and
  final payable.
- **Checkout:**
  - a date picker that allows only tomorrow to +14 days;
  - Morning, Afternoon and Evening time-slot buttons;
  - every broken order rule is reported at once.
- **My orders:**
  - each order has a status timeline;
  - **Cancel** is enabled only while the order is Placed or Confirmed;
  - each order's invoice can be opened.
- **Notifications:** a toast and a bell badge with a list, for placed, confirmed, out for
  delivery, delivered and cancelled.
- **Invoice window** in receipt style, showing:
  - customer details;
  - the delivery date and slot;
  - product ID, name, category, unit price and quantity;
  - product total, discounts, delivery fee, tax and the final payable amount.

### Administrator

- **Products:** add, edit and remove products. Every field is validated, and duplicate IDs are
  rejected.
- **Stock:** update the quantity. The status is derived from it automatically, or can be set by
  hand.
- **Inventory by category:** summary cards per category and a filtered table.
- **Orders:**
  - all orders in one table;
  - **Confirm**, **Dispatch** and **Mark delivered** are enabled only when the current state
    allows them;
  - the **audit log** of every status change is shown below the table.

Invalid input never crashes the app. Problems appear as clear inline messages next to the field.

---

## Design patterns → classes

| Pattern | Role | Class(es) |
|---|---|---|
| **Builder** | Builder | `K2703055OrderBuilder`: `forCustomer`, `addItem`, `deliveryDate`, `timeSlot`, `initialStatus`, `withObserver`, `build()` |
| | Product | `K2703055Order` |
| | Director | `K2703055OrderService.placeOrder()` |
| | Helper | `K2703055OrderIdGenerator` (ORD-1001, ORD-1002, …) |
| **Observer** | Subject | `K2703055Order` (`attach`, `detach`, `notifyObservers`) |
| | Observer | `K2703055OrderObserver` |
| | Concrete observers | `K2703055CustomerNotificationObserver` (customer notifications, which feed the toast and bell), `K2703055OrderAuditLogObserver` (admin audit log) |
| **Strategy** | Strategy | `K2703055PricingStrategy` |
| | Concrete strategies | `K2703055VegetablesPricingStrategy`, `K2703055FruitsPricingStrategy`, `K2703055DairyPricingStrategy`, `K2703055HouseholdPricingStrategy` |
| | Context / registry | `K2703055PricingStrategyRegistry` (`EnumMap<Category, PricingStrategy>`) |
| **State** | Context | `K2703055Order` |
| | State | `K2703055OrderState` |
| | Concrete states | `K2703055PlacedState`, `K2703055ConfirmedState`, `K2703055OutForDeliveryState`, `K2703055DeliveredState`, `K2703055CancelledState` |
| | Rejection | `K2703055OrderTransitionException` |
| **Decorator** | Component | `K2703055Bill` |
| | Concrete component | `K2703055ProductTotalBill` (step 1) |
| | Decorator | `K2703055BillDecorator` |
| | Concrete decorators | `K2703055DiscountDecorator` (step 2) → `K2703055DeliveryFeeDecorator` (step 3) → `K2703055TaxDecorator` (step 4) |
| | Client | `K2703055BillingService.calculate()` (step 5: final payable) |

### Diagrams and docs

- [docs/class-diagram.puml](docs/class-diagram.puml): the full class diagram, with every class,
  its key attributes and methods, visibility, inheritance, interface realisation, associations
  with multiplicities, composition, and a note on each pattern's roles.
- [docs/pattern-builder.puml](docs/pattern-builder.puml),
  [pattern-observer](docs/pattern-observer.puml), [pattern-strategy](docs/pattern-strategy.puml),
  [pattern-state](docs/pattern-state.puml) and [pattern-decorator](docs/pattern-decorator.puml):
  one smaller diagram per pattern.
- [docs/main-algorithm.md](docs/main-algorithm.md): a step-by-step trace from **Place order** to
  the invoice, with every decision.

The diagrams use `!pragma layout smetana`, so Graphviz is not needed. You can open them with the
VS Code PlantUML extension or <https://www.plantuml.com/plantuml>, or render them with
`java -jar plantuml.jar docs/*.puml`.

### Package structure (`lk.freshmart`)

| Package | Contents |
|---|---|
| `model` | Product, Customer, Category, StockStatus, TimeSlot, Cart, CartItem, Order, OrderItem, Money, Validation |
| `repository` | In-memory repositories for products, customers and orders, plus the seed data |
| `service` | Inventory, customer, search, admin login, billing, invoice and order services, plus the demo data |
| `builder` | Order builder and order ID generator |
| `observer` | Order observer interface, notification and audit-log observers |
| `strategy` | Pricing strategies and their registry |
| `state` | Order states, status enum and transition exception |
| `decorator` | Bill component and its decorators |
| `ui` | JavaFX screens, dialogs and widgets (all styling in `src/main/resources/css/freshmart.css`) |

---

## Business rules (from the brief)

**Order rules**

- An order can be placed only if all selected products are **In Stock**.
- An order needs at least one product, a delivery date and a time slot.
- Same-day delivery is not allowed.
- An order can be cancelled only before it is Out for Delivery.

**Discount**

- If the product total exceeds LKR 10,000, each category's discount applies before tax.

**Final bill, in this order**

1. Product total
2. Discount
3. Delivery fee
4. Tax
5. Final payable

**Category rates (Table 1)**

| Category | Delivery fee (LKR) | Minimum order (LKR) | Discount | Tax |
|---|---|---|---|---|
| Vegetables | 300 | 2,000 | 5% | 5% |
| Fruits | 350 | 2,500 | 5% | 5% |
| Dairy | 400 | 3,000 | 8% | 8% |
| Household Essentials | 500 | 4,000 | 10% | 10% |

## Assumptions

1. **Minimum order value:** the product total must be at least the **highest** minimum among the
   categories in the order.
2. **Delivery fee for mixed orders:** the **highest** delivery fee among the order's categories is
   charged once, because it is one delivery.
3. **Tax base:** tax is calculated per category on the **discounted** product value. There is no
   tax on the delivery fee.
4. **Low Stock** items cannot be ordered, because the brief says all products must be In Stock.
5. **Discount threshold:** the discount applies only when the product total is **strictly more
   than** LKR 10,000. Each item gets its own category's discount rate.
6. **Order statuses:** Placed → Confirmed → Out for Delivery → Delivered, plus Cancelled, which is
   allowed only from Placed or Confirmed.
7. **Time slots:** Morning 8am–12pm, Afternoon 12pm–4pm, Evening 4pm–8pm.
8. **Delivery date window:** from **tomorrow** up to **14 days ahead**. Today and past dates are
   rejected.
9. **Stock status from quantity:**
   - 0 = Out of Stock, below 5 = Low Stock, otherwise In Stock.
   - The administrator can also set the status by hand. A product with 0 units must stay Out of
     Stock.
10. **Stock and orders:** the ordered quantity cannot exceed the available stock. Placing an order
    reduces the stock, and cancelling restores it.
11. **Administrator login:** there is one fixed demo login (`admin` / `admin123`). It only
    separates the admin and customer screens and is not meant to be secure.
12. **Customer login:** customers log in with their registered NIC, because the brief's
    registration fields include no password.

## Data structures and why

| Data | Structure | Why |
|---|---|---|
| Products | `LinkedHashMap<String, Product>` keyed by product ID | Lookup by ID is O(1), and insertion order is kept so products always display in the same order |
| Customers | `HashMap<String, Customer>` keyed by NIC | NIC is unique, so registration (duplicate check) and login are O(1) |
| Order history | `HashMap<String, List<Order>>` keyed by customer NIC | A customer's history is found directly, without scanning every order |
| Orders by ID | `LinkedHashMap<String, Order>` | Admin actions and invoices find an order in O(1), and the list stays in placement order |
| Pricing strategies | `EnumMap<Category, PricingStrategy>` | Compact and fast because the keys are enum constants, and there is exactly one strategy per category |
| Status timestamps | `EnumMap<OrderStatus, LocalDateTime>` | One time per status, used by the My orders timeline |
| Notifications | `HashMap<String, List<Notification>>` keyed by NIC | Each customer sees only their own notifications, newest first |
| Cart | `LinkedHashMap<String, CartItem>` keyed by product ID | Adding the same product merges quantities, and items stay in the order they were added |
| Builder items | `LinkedHashMap<Product, Integer>` | Repeated `addItem` calls merge quantities, and the order lines keep their order |
| Validation errors | `LinkedHashMap<String, String>` (field → message) | Every broken rule is collected and shown next to its field, in form order |
| Invoices | `HashMap<String, Invoice>` keyed by order ID | Each order's invoice opens instantly from My orders or the admin Orders screen |

All money uses `BigDecimal` with 2 decimal places and `RoundingMode.HALF_UP` (`K2703055Money`).

## Tests

`mvnw.cmd test` runs **82 JUnit 5 tests** in 12 test classes:

| Area | Test classes |
|---|---|
| Product and inventory (admin) | `K2703055InventoryServiceTest` |
| Customers | `K2703055CustomerServiceTest` |
| Search | `K2703055ProductSearchServiceTest` |
| Cart | `K2703055CartTest` |
| Billing (Strategy and Decorator) | `K2703055PricingStrategyRegistryTest`, `K2703055BillingServiceTest` |
| Invoices | `K2703055InvoiceGeneratorTest` |
| Builder | `K2703055OrderBuilderTest` |
| State | `K2703055OrderStateTest` |
| Observer | `K2703055OrderObserverTest` |
| Place, history and cancel flow | `K2703055OrderServiceTest` |
| Demo data | `K2703055DemoOrdersTest` |

Tests that depend on "today" use a fixed `java.time.Clock`, so they give the same result on any
day.

## Image credits

The app looks for photos in `src/main/resources/images/`:

- `login.jpg`;
- the category images `vegetables.jpg`, `fruits.jpg`, `dairy.jpg` and `household.jpg`;
- product images named by product ID (for example `VEG-001.jpg`).

If a product photo is missing, the app uses its category image. If that is also missing, it shows
a styled placeholder.

**This repository currently ships no photos.** If you add free photos from Unsplash or Pexels,
credit each one here:

| File | Photographer | Source (Unsplash / Pexels link) |
|---|---|---|
| | | |

Photos from [Unsplash](https://unsplash.com/license) and [Pexels](https://www.pexels.com/license/)
are free to use under their licences. Attribution is not required, but it is good practice.
