# FreshMart Grocery Delivery System

University coursework (CI6115 Programming III – Patterns and Algorithms, CW2). Individual, 50% of the module, deadline 10 Dec 2026 3:55pm.
The full brief is in `docs/BRIEF.md`. Read it when you need exact wording of a requirement.

## How to work with me
- I must be able to explain every class in my report, so after each task give a short explanation of what you built and why (design decisions, which pattern, which business rule).
- Keep code readable: clear names, small methods, short Javadoc on every class and public method. No clever tricks.
- Never change the business rules or assumptions below without asking me first.
- Work in small steps. Show me a plan before large changes.

## Tech stack
- Windows, VS Code, JDK 25 installed; compile with `maven.compiler.release=17`.
- Maven is NOT installed globally: use the Maven Wrapper (`mvnw.cmd`) for every build, run and test.
- JavaFX desktop GUI (OpenJFX dependencies + javafx-maven-plugin; run with `mvnw.cmd javafx:run`).
- JUnit 5 for tests. In-memory storage only (no database). `BigDecimal` for all money (2 dp, `RoundingMode.HALF_UP`).

## Naming rule (marks are deducted if missed)
- My Kingston student ID is 2703055. Java names cannot start with a digit, so the prefix is `K2703055`.
- EVERY class, interface, enum and record is prefixed with my Kingston student ID: `K2703055` (e.g. `K2703055Product`, `K2703055OrderBuilder`).
- Packages: `model`, `repository`, `service`, `builder`, `observer`, `strategy`, `state`, `decorator`, `ui` (under a base package such as `lk.freshmart`).

## Business rules (from the brief – do not change)
**Products:** Product ID (unique), name, category, unit price, stock status (In Stock, Low Stock, Out of Stock), plus stock quantity (assumption).

**Categories (Table 1):**
| Category | Delivery fee (LKR) | Minimum order value (LKR) | Discount | Tax |
|---|---|---|---|---|
| Vegetables | 300 | 2,000 | 5% | 5% |
| Fruits | 350 | 2,500 | 5% | 5% |
| Dairy | 400 | 3,000 | 8% | 8% |
| Household Essentials | 500 | 4,000 | 10% | 10% |

**Customer registration:** NIC, full name, contact number, delivery address, email – all required and validated (Sri Lankan NIC: old 9 digits + V/X, or new 12 digits; 10-digit phone; valid email; no duplicate NIC).

**Order rules:**
- Can only be placed if ALL selected products are In Stock.
- Must contain at least one product.
- Customer must select a delivery date and a delivery time slot.
- Same-day delivery is not allowed.
- Can be cancelled only before the status becomes Out for Delivery.

**Discount:** if the order's product value exceeds LKR 10,000, apply the category-specific discount to the product value before tax.

**Final bill (this exact order):**
1. Product total = sum of (unit price × quantity)
2. Apply category discount if eligible
3. Add delivery fee
4. Add tax according to product categories
5. Final payable amount

**Administrators:** add, update, remove products; update stock quantity and status; view inventory by category; advance order status.
**Customers:** register and maintain account; browse by category; search by name or product ID; place orders; view order history; cancel eligible orders.
**Invoice shows:** customer details; product ID, name, category, unit price, quantity; product total; discounts; delivery fee; tax; final payable amount.

## My assumptions (must also appear in my report)
1. Minimum order value: the order's product total must be at least the HIGHEST minimum among the categories in the order.
2. Delivery fee for mixed-category orders: charge the HIGHEST delivery fee among the categories in the order (one delivery).
3. Tax base: tax is calculated per category on the discounted product value; no tax on the delivery fee.
4. Low Stock items cannot be ordered (the brief says all products must be In Stock).
5. Discount applies only when the product total is strictly more than LKR 10,000; each item gets its own category's discount rate.
6. Order statuses: Placed -> Confirmed -> Out for Delivery -> Delivered, plus Cancelled (allowed only from Placed or Confirmed).
7. Delivery time slots: Morning 8am–12pm, Afternoon 12pm–4pm, Evening 4pm–8pm.
8. Delivery date must be from tomorrow up to 14 days ahead; today and past dates are rejected.
9. Stock status is derived from quantity: 0 = Out of Stock, below a low-stock threshold (5) = Low Stock, otherwise In Stock. Admin can also set it manually.
10. Ordered quantity cannot exceed available stock. Placing an order reduces stock; cancelling restores it.
11. Administrator login: the brief does not describe admin accounts, so there is one fixed demo login (username `admin`, password `admin123`). It only separates admin and customer screens for the demo; it is not meant to be secure.
12. Customer login: customers log in with their registered NIC only (the brief's registration fields do not include a password).

## Required design patterns (each must be clearly identifiable in code and class diagram)
- **Builder** – `K2703055OrderBuilder` builds an order step by step (customer, products and quantities, delivery date, time slot, initial status). `build()` validates ALL order rules and reports every violation.
- **Observer** – the order is the subject; customers are notified automatically on every status change (placed, confirmed, out for delivery, delivered, cancelled). In the UI: toast + bell badge.
- **Strategy** – one pricing strategy per category (delivery fee, minimum order, discount rate, tax rate) behind an interface, held in a registry. Adding a new category or changing a rate must NOT change billing code.
- **State** – one class per order status controlling allowed transitions; invalid transitions (e.g. cancel when Out for Delivery) are rejected with a clear message.
- **Decorator** – the bill is built in layers: product total -> discount -> delivery fee -> tax, in that exact order.

## Data structures (explain choices in comments – they are marked)
- Products: `LinkedHashMap<String, Product>` keyed by product ID (fast lookup, keeps insertion order for display).
- Customers: `HashMap<String, Customer>` keyed by NIC.
- Orders: `Map<String, List<Order>>` keyed by customer NIC for order history.
- Pricing strategies: `EnumMap<Category, PricingStrategy>`.

## UI design (JavaFX)
- Palette: deep green `#1B4332` (sidebar, headings, primary buttons, prices); fresh green `#52B788` (active nav, accents, tags); white `#FFFFFF` cards on `#F6FBF8` page background; black `#111111` for ALL hover states (buttons, nav items, chips, card borders). Soft amber only for the "Low stock" tag.
- Minimalist with good detail: 8px rounded controls, 12px rounded cards, 1px `#CFE6D8` borders, Segoe UI, generous spacing, no heavy shadows.
- All styling in ONE stylesheet: `src/main/resources/css/freshmart.css`. No inline styles in Java.
- Images in `src/main/resources/images/`: `login.jpg`, `vegetables.jpg`, `fruits.jpg`, `dairy.jpg`, `household.jpg`, and product images named by product ID (e.g. `VEG-001.jpg`). If a product image is missing, fall back to its category image.
- Screens: Login (photo left; Customer / Admin choice, register link) · Customer: Shop (search bar, category chips, product cards grid), Cart and checkout (date picker, time-slot buttons, live bill preview), My orders (status timeline, Cancel only when allowed), Account · Admin: Products (table with add/edit/delete), Inventory by category, Orders (advance status) · Invoice window (receipt style, all required fields).
- Invalid input never crashes the app: show a clear inline message next to the field.

## Git
- Small, focused commits with clear messages: `feat:`, `fix:`, `test:`, `refactor:`, `docs:`, `style:`.
- Push to GitHub (private repo `freshmart-K2703055`) at the end of every working session.

## 6-day build plan
- Day 1 (Thu 3 Dec): project setup, Maven Wrapper, JavaFX hello window, model + repositories + seed data, GitHub repo.
- Day 2 (Fri 4 Dec): admin product/inventory, customer registration/account, browse and search (report 2.1–2.3).
- Day 3 (Sat 5 Dec): Strategy + Decorator, billing service, invoice (2.6, 3.3, 3.5) + billing tests.
- Day 4 (Sun 6 Dec): Builder + State + Observer, place order, history, cancel (2.4, 2.5, 3.1, 3.2, 3.4) + tests.
- Day 5 (Mon 7 Dec): quality pass, PlantUML class diagram, demo data, screenshots.
- Day 6 (Tue 8 Dec): final review, README, tag v1.0. Wed 9 Dec is a spare day; submit by Thu 10 Dec 3:55pm.
