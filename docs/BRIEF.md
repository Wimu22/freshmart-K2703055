# Coursework brief: CI6115 Programming III - Patterns and Algorithms (CW2)

Individual coursework, 50% of the module. Deadline: 10 December 2026, 3:55pm.

The aim of this coursework is to develop and document a software
application that applies relevant design patterns, using any
Object-Oriented Programming (OOP) language and compatible tools of any
version. The application can be either console-based or GUI-based and
should address the case study below. This is an individual coursework.

**Case study: FreshMart Grocery Delivery System**

FreshMart is a medium-sized online grocery delivery company that allows
customers to order groceries and household items through a digital
ordering system. Customers should be able to register, browse available
products, place delivery orders, and receive invoices.

Each product record contains the following attributes:

-   Product ID (unique identifier)

-   Product Name

-   Category (Vegetables, Fruits, Dairy, Household Essentials)

-   Unit Price (category-specific)

-   Stock Status (In Stock, Low Stock, Out of Stock)

**Table 1: Available product categories**

  --------------------------------------------------------------------------
  **Category**   **Delivery Fee **Minimum      **Discount     **Tax Rate**
                 (LKR)**        Order Value    Rate**         
                                (LKR)**                       
  -------------- -------------- -------------- -------------- --------------
  Vegetables     300            2,000          5%             5%

  Fruits         350            2,500          5%             5%

  Dairy          400            3,000          8%             8%

  Household      500            4,000          10%            10%
  Essentials                                                  
  --------------------------------------------------------------------------

**Business rules**

**Customer registration** -- customers must provide:

-   NIC

-   Full name

-   Contact number

-   Delivery address

-   Email address

**Order rules**

-   A delivery order can only be placed if all selected products are In
    Stock.

-   Orders must contain at least one product.

-   Customers must select the delivery date and delivery time slot.

-   Orders for same-day delivery are not allowed.

-   Customers can cancel orders only before the order status changes to
    Out for Delivery.

**Discounts**

-   Customers whose order value exceeds LKR 10,000 receive the
    category-specific discount on the total product value before tax.

**Final bill calculation**

1\. Calculate the product total = Sum of (Unit Price × Quantity).

2\. Apply the category-specific discount if eligible.

3\. Add the delivery fee.

4\. Add tax according to the product categories.

5\. Calculate the final payable amount.

**System functionalities**

The system should allow administrators to:

-   add, update and remove product records;

-   update stock quantities and stock status; and

-   view inventory by category.

The system should allow customers to:

-   register and maintain customer accounts;

-   browse products by category;

-   search products by name or product ID;

-   place delivery orders;

-   view order history; and

-   cancel eligible orders.

The system should generate detailed invoices showing:

-   customer details;

-   product details (Product ID, Name, Category, Unit Price, Quantity);

-   product total;

-   discounts applied;

-   delivery fee;

-   tax added; and

-   the final payable amount.

Only necessary assumptions may be made, based on the scenario.

**Design patterns to apply**

The solution must apply the following design patterns to the FreshMart
scenario above. The scenario itself must not be changed; where a pattern
needs a detail the scenario does not give (for example, the names of the
intermediate order statuses), only the necessary assumption may be made
and it must be stated in the report.

-   **Builder pattern:** use the Builder pattern to construct complex
    delivery orders (customer, selected products and quantities,
    delivery date, delivery time slot and initial status) step by step,
    validating the order rules before the order is created.

-   **Observer pattern:** use the Observer pattern to notify customers
    automatically whenever the status of their order changes (for
    example, when it is placed, goes Out for Delivery, is delivered or
    is cancelled).

-   **Strategy pattern:** use the Strategy pattern to implement the
    category-specific delivery fee, discount and tax rules from Table 1
    as interchangeable pricing strategies, so that a new category or
    rate can be added without changing the billing code.

-   **State pattern:** use the State pattern to represent the order
    lifecycle (for example, Placed, Out for Delivery, Delivered and
    Cancelled) and to control the allowed transitions, including the
    rule that an order can be cancelled only before it is Out for
    Delivery.

-   **Decorator pattern:** use the Decorator pattern to build the final
    bill in layers, starting from the product total and wrapping it with
    the discount, delivery fee and tax steps in the order given in the
    final bill calculation.

**Expected deliverables**

The submission must include the following six parts in a single
document, along with all project files uploaded as a separate compressed
folder.

**1. Class diagram**

-   A class diagram for the proposed system, with every class name
    prefixed with your Kingston University student ID.

**2. Implementation overview**

-   Code with evidence (output or screenshots) of the proposed system,
    demonstrating the administrator, customer and invoice
    functionalities.

**3. Implementation of design patterns**

-   The relevant algorithms and the design patterns listed above, with
    evidence of how each one is implemented.

**4. Test cases**

-   A full set of test cases used to validate the system.

**5. Justification of the application**

-   A flow chart explaining how the application works, with a short
    explanation of the main algorithm.

**6. Source code**

-   The complete source code of the proposed system.

**Important rules and restrictions**

-   The document should follow the structure outlined below to ensure
    full marks in each section:

> **1. Class diagram**
>
> **2. Implementation**
>
> 2.1 Product and inventory management (administrator)
>
> 2.2 Customer registration and account maintenance
>
> 2.3 Browsing and searching products
>
> 2.4 Placing delivery orders
>
> 2.5 Order history and order cancellation
>
> 2.6 Bill calculation and invoice generation
>
> **3. Design patterns**
>
> 3.1 Builder pattern
>
> 3.2 Observer pattern
>
> 3.3 Strategy pattern
>
> 3.4 State pattern
>
> 3.5 Decorator pattern
>
> **4. Test cases**
>
> **5. Justification of the application (use a flow chart and explain
> the application flow)**
>
> **6. Source code (upload this to any cloud service and put the link
> under this section)**

-   Each subsection under section 2 -- Implementation and section 3 --
    Design patterns should include a brief description, with evidence,
    of how the solution was implemented to meet the specific
    requirement.

-   Test cases do not need to be numbered but must comprehensively cover
    all flows of the system. You are free to use any testing
    methodology, but auto-generated test cases are not accepted.

**Further information and reminders**

-   **Class diagram:** use any standard UML tool to draw the class
    diagram and ensure that the images are clear. Watermarks are
    acceptable if they are not obtrusive. Each class name in the diagram
    must be prefixed with your Kingston University student ID, otherwise
    marks will be deducted.

-   **Design patterns:** each pattern must be identifiable in your class
    diagram and source code, and must be supported by evidence in
    section 3.

-   **Programming language:** you may select any object-oriented
    programming language, but Java is preferable.

-   **Frameworks:** use frameworks with careful evaluation. If a
    framework generates all the classes for you, marks will be deducted.

-   **User interfaces:** user interfaces can be either Command Line
    Interfaces (CLI) or Graphical User Interfaces (GUI). Evaluate the
    user experience in terms of UI/UX for the chosen interface type. The
    choice of interface type will not impact grading; the focus should
    be on the quality of implementation.

-   **Screenshots:** include clear screenshots of the code and user
    interfaces, following the detailed instructions provided.

-   **Test cases:** use a standard test case template. General testing
    procedures are sufficient; there is no need to follow higher
    standards or use automation mechanisms.

-   **Source code:** upload the complete source code to a cloud service
    and place the link under section 6 of the report.

