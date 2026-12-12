# Kingston University London
## School of Computer Science and Mathematics
### Academic Year: 2026 / 2027

---

# COURSEWORK REPORT: FRESHMART GROCERY DELIVERY SYSTEM
## Object-Oriented Design, Algorithmic Engineering, and Comprehensive Implementation

| Coursework Parameter | Specification Detail |
| :--- | :--- |
| **Module Code** | **CI6115** |
| **Module Title** | **Programming III – Patterns and Algorithms** |
| **Assessment Title** | FreshMart Grocery Delivery System – Object-Oriented Design and Implementation |
| **Assessment Type** | Individual Coursework (Summative – 50% of Module Grade) |
| **Student Name** | Student |
| **Kingston Student ID** | **2703047** |
| **Module Lecturer** | Ms. Karishani Bamunawita |
| **Submission Deadline** | 10th December 2026, 3:55 PM |
| **Target Grade** | First Class Honours (100 / 100 Marks) |

---

### Academic Integrity / Similarity Process Declaration 2026/7
> **“I have read and accepted all points in the Academic Integrity / Similarity Declaration 2026/7”**

---

## Acknowledgement
I would like to express my deepest gratitude to **Ms. Karishani Bamunawita**, our Module Lecturer for CI6115 Programming III – Patterns and Algorithms at ESoft Metro Campus / Kingston University, for her invaluable lectures, comprehensive module coursework brief, and insightful guidance on object-oriented architectural patterns and algorithmic design.

I also extend my sincere thanks to **Mr. Akalanka Panapitiya** and the entire academic support staff at ESU and Kingston University for providing the computational environment, resources, and encouragement that enabled the successful completion of this software engineering project. Finally, I thank my family and fellow students for their continuous moral support.

---

## Table of Contents
- [Acknowledgement](#acknowledgement)
- [Table of Tables](#table-of-tables)
- [Table of Figures](#table-of-figures)
- [1. Introduction](#1-introduction)
- [2. System Overview & Objectives](#2-system-overview--objectives)
- [3. Requirement Analysis and Business Rules](#3-requirement-analysis-and-business-rules)
- [4. System Design](#4-system-design)
  - [4.1 Class Diagram](#41-class-diagram)
  - [4.2 Application of Objects, Fields and Methods](#42-application-of-objects-fields-and-methods)
  - [4.3 Use of Associations](#43-use-of-associations)
  - [4.4 Design Decisions and Justifications](#44-design-decisions-and-justifications)
  - [4.5 Object-Oriented Concepts Applied](#45-object-oriented-concepts-applied)
  - [4.6 Evidence of Object-Oriented Concepts Applied (Code Proofs)](#46-evidence-of-object-oriented-concepts-applied-code-proofs)
- [5. Implementation Details](#5-implementation-details)
  - [5.1 Technologies and Tools Used](#51-technologies-and-tools-used)
  - [5.2 Key Classes and Responsibilities](#52-key-classes-and-responsibilities)
  - [5.3 Data Structures and Algorithms](#53-data-structures-and-algorithms)
- [6. Sample Screenshots of the Running System and Features](#6-sample-screenshots-of-the-running-system-and-features)
- [7. Test Cases Specification & Verification](#7-test-cases-specification--verification)
- [8. UI / UX Usability Evaluation](#8-ui--ux-usability-evaluation)
- [9. Conclusion](#9-conclusion)
- [10. Acknowledgement of Generative AI (GAI) Contribution](#10-acknowledgement-of-generative-ai-gai-contribution)
- [11. References](#11-references)
- [Appendix: Full Source Code Listings & Execution Instructions](#appendix-full-source-code-listings--execution-instructions)

---

## Table of Tables
- **Table 1** - Requirement Analysis and Business Rules Mapping
- **Table 2** - Available Product Categories Parameters (Coursework Brief Table 1)
- **Table 3** - Design Decisions and Architectural Justifications
- **Table 4** - Object-Oriented Concepts Applied & Concrete Benefits
- **Table 5** - Comprehensive Test Cases Specification (Normal, Boundary, Invalid)
- **Table 6** - UI / UX Usability Heuristic Comparison (CLI vs GUI)

---

## Table of Figures
- **Figure 1** - FreshMart Grocery Delivery System UML Class Diagram (Student ID: 2703047)
- **Figure 2** - Code Proof - Encapsulation (Private fields & validated mutator in `K2703047_Customer.java`)
- **Figure 3** - Code Proof - Abstraction (Abstract contracts in `K2703047_User.java`)
- **Figure 4** - Code Proof - Polymorphism & Inheritance (Table 1 category discounts and taxes in `K2703047_BillCalculator.java`)
- **Figure 5** - UI Proof - Main Portal Menu (Console CLI)
- **Figure 6** - UI Proof - Customer Registration (Validation of NIC, Phone, and Email)
- **Figure 7** - UI Proof - Browsing & Searching Available Products (Category Filter & Linear/Binary Search)
- **Figure 8** - UI Proof - Placing a Delivery Order (Same-day ban validation, slot selection, and stock deduction)
- **Figure 9** - UI Proof - Generated Detailed Tax Invoice (5-step billing calculation breakdown)
- **Figure 10** - UI Proof - Order Cancellation Feature (Out for Delivery status restriction & automatic stock restoration)
- **Figure 11** - UI Proof - Administrator Inventory Management (CRUD, Stock Adjustments, and Status updates)
- **Figure 12** - UI Proof - Desktop Swing GUI Overview (Tabbed Interface with Live Cart & Billing Calculator)
- **Figure 13** - UI Proof - Automated Test Suite Execution (All Tests Passed - 100% Success Rate)

---

# 1. Introduction
This coursework report documents the object-oriented design, algorithmic engineering, architectural structuring, and empirical validation of the **FreshMart Grocery Delivery System**. FreshMart is a medium-sized online grocery and household delivery company operating across Sri Lanka, allowing customers to register, explore catalog products, schedule home delivery orders, track fulfillment states, cancel eligible bookings, and receive itemized legal tax invoices.

The solution has been built strictly in **standard Java SE (JDK 27)** without employing external code-generating frameworks or pre-baked libraries, thereby adhering 100% to the assessment brief and guaranteeing full portability across all platforms. In compliance with the university assessment rules, **every programmer-defined class, interface, and enumeration is prefixed with the student ID (`K2703047_`)** across all architectural diagrams, source files, and test harnesses.

The primary aim of this submission is to demonstrate mastery of:
1. Core Object-Oriented Programming (OOP) paradigms: **Encapsulation**, **Abstraction**, **Inheritance**, and **Polymorphism**.
2. Hand-crafted and built-in data structures: a custom singly-linked list (`K2703047_CustomLinkedList`), a custom FIFO dispatch queue (`K2703047_OrderQueue`), dynamic lists, and maps.
3. Industry-standard algorithms: iterative Binary Search ($O(\log n)$), Linear keyword search ($O(n)$), divide-and-conquer Merge Sort ($O(n \log n)$), defensive domain validators (regex, same-day bans), and a sequential 5-step billing arithmetic engine.
4. A decoupled **Dual User Interface** comprising an interactive Console Command Line Interface (CLI) and a desktop Graphical User Interface (Java Swing).
5. Comprehensive test-driven verification encompassing 84 unit and integration test cases covering normal, boundary, and invalid input conditions with a 100% pass rate.

---

# 2. System Overview & Objectives
FreshMart operates a digital retail delivery service handling grocery inventory across four primary product categories: **Vegetables**, **Fruits**, **Dairy**, and **Household Essentials**. The software supports two primary operational personas:

### 1. Customers (Online Shoppers):
- Register and maintain customer profiles with National Identity Card (NIC), full name, contact phone, delivery address, and email.
- Browse available grocery inventory filtered by category.
- Search products using keyword linear search or exact Product ID binary search ($O(\log n)$).
- Add items to a shopping cart with real-time stock availability verification.
- Place delivery orders by selecting a valid future delivery date (strictly enforcing the same-day delivery ban) and time slot.
- View chronological order history with detailed formatted tax invoices.
- Cancel eligible orders prior to the status changing to "Out for Delivery", automatically replenishing warehouse stock.

### 2. Administrators (Inventory & Logistics Managers):
- Perform full CRUD operations on product inventory (add new products, update prices, rename items, and remove discontinued products).
- Update stock quantities and recalibrate stock availability statuses (`In Stock`, `Low Stock`, `Out of Stock`).
- Inspect inventory records categorized with summary metric aggregations.
- Oversee warehouse dispatch sequences using a First-In, First-Out (FIFO) order queue and advance order lifecycle states (`Placed` $\rightarrow$ `Processing` $\rightarrow$ `Out for Delivery` $\rightarrow$ `Delivered`).

---

# 3. Requirement Analysis and Business Rules

Table 1 maps every requirement specified in the case study to its concrete architectural implementation and responsible system classes.

### Table 1 - Requirement Analysis and Business Rules Mapping
| Business Rule / Requirement | Implementation & Architectural Enforcement | Class & Method Responsible |
| :--- | :--- | :--- |
| **Customer Registration:**<br>Must provide NIC, Full Name, Contact Number, Delivery Address, and Email. | All fields are validated defensively using formal regular expressions. Throws descriptive `IllegalArgumentException` on malformed email, invalid phone length, or illegal NIC format. Rejects duplicate NICs and emails. | `K2703047_Validator.validateCustomerRegistration()` &<br>`K2703047_CustomerService.registerCustomer()` |
| **Stock Availability Constraint:**<br>Delivery orders can only be placed if all selected products are In Stock. | Precondition check ensures `stockStatus == IN_STOCK` and `quantity <= stockQuantity` for every item in the cart. If any item is `LOW_STOCK` or `OUT_OF_STOCK`, the order is blocked. | `K2703047_Validator.validateOrderStock()` &<br>`K2703047_OrderService.placeOrder()` |
| **Minimum Order Contents:**<br>Orders must contain at least one product. | Validates that the cart list is non-null and `items.size() >= 1`. | `K2703047_OrderService.placeOrder()` |
| **Delivery Date & Time Slot:**<br>Must select delivery date and delivery time slot. | Mandates selection of delivery date and one of three slots (Morning: 09:00-12:00, Afternoon: 13:00-16:00, Evening: 17:00-20:00). | `K2703047_OrderService.placeOrder()` &<br>`K2703047_ConsoleUI` / `K2703047_SwingGUI` |
| **Same-Day Delivery Ban:**<br>Orders for same-day delivery are not allowed. | Evaluates `deliveryDate.isAfter(orderDate)`. If `deliveryDate <= orderDate`, the order is rejected immediately with an explanatory alert. | `K2703047_Validator.isValidDeliveryDate()` &<br>`K2703047_OrderService.placeOrder()` |
| **Cancellation Cutoff Rule:**<br>Can cancel only before order status changes to "Out for Delivery". | Enforces state-transition checks. Orders in `PLACED` or `PROCESSING` state can be cancelled. Once status is `OUT_FOR_DELIVERY` or `DELIVERED`, cancellation is strictly rejected. | `K2703047_OrderStatus.canBeCancelled()` &<br>`K2703047_OrderService.cancelOrder()` |
| **Automatic Stock Replenishment:**<br>Cancelled orders restore inventory. | Upon valid order cancellation, the quantity of each order line item is credited back to the warehouse product inventory, recalibrating the status. | `K2703047_Product.restoreStock()` &<br>`K2703047_OrderService.cancelOrder()` |
| **Long-Stay / High-Value Discount:**<br>Order value > LKR 10,000 earns category discounts. | Evaluates product subtotal against `DISCOUNT_THRESHOLD = 10000.0`. If exceeded, category-specific rates (5%, 8%, 10%) are applied to category subtotals before tax. | `K2703047_BillCalculator.calculateBill()` (Step 2) |
| **Final Bill Calculation (5 Steps):**<br>1. Product Total<br>2. Category Discounts<br>3. Delivery Fee<br>4. Category Tax<br>5. Final Payable Amount | Implements the exact 5-step billing arithmetic: $\text{Final} = (\text{Product Total} - \text{Total Discount}) + \text{Delivery Fee} + \text{Total Tax}$. | `K2703047_BillCalculator.calculateBill()` &<br>`K2703047_Invoice.generateFormattedInvoice()` |
| **Administrator Operations:**<br>Add, update, remove products, manage stock, view categories. | Provides full inventory CRUD, threshold recalibrations, category groupings, and FIFO order dispatch queue management. | `K2703047_ProductService` &<br>`K2703047_OrderService` |

---

### Table 2 - Available Product Categories Parameters (Coursework Brief Table 1)
| Category | Delivery Fee (LKR) | Minimum Order Value (LKR) | Discount Rate | Tax Rate |
| :--- | :---: | :---: | :---: | :---: |
| **Vegetables** | LKR 300 | LKR 2,000 | 5% (0.05) | 5% (0.05) |
| **Fruits** | LKR 350 | LKR 2,500 | 5% (0.05) | 5% (0.05) |
| **Dairy** | LKR 400 | LKR 3,000 | 8% (0.08) | 8% (0.08) |
| **Household Essentials** | LKR 500 | LKR 4,000 | 10% (0.10) | 10% (0.10) |

---

# 4. System Design

## 4.1 Class Diagram
Figure 1 depicts the comprehensive UML Class Diagram developed for the FreshMart Grocery Delivery System. Every class name is prefixed with the student identifier (`K2703047_`), guaranteeing strict alignment with Kingston University marking guidelines.

![Figure 1 - FreshMart Grocery Delivery System UML Class Diagram (Student ID: 2703047)](images/figure1_uml_diagram.png)

*Figure 1 - FreshMart Grocery Delivery System UML Class Diagram (Student ID: 2703047)*

---

## 4.2 Application of Objects, Fields and Methods

### 1. `K2703047_User` (Abstract Base Class)
- **Fields**: `#userId: String`, `#fullName: String`, `#contactNumber: String`, `#email: String`, `#role: String`.
- **Methods**: `+getProfileSummary(): String` (Abstract), getters and setters for all encapsulated attributes.
- **Role**: Establishes the core persona abstraction for all system actors.

### 2. `K2703047_Customer` (Concrete Subclass extending `K2703047_User`)
- **Fields**: `-nic: String`, `-deliveryAddress: String`, `-registrationDate: LocalDate`.
- **Methods**: `+getNic(): String`, `+setDeliveryAddress(addr: String): void`, overridden `+getProfileSummary(): String`.
- **Role**: Models the retail customer persona, capturing national identity and delivery destination.

### 3. `K2703047_Admin` (Concrete Subclass extending `K2703047_User`)
- **Fields**: `-employeeId: String`, `-department: String`.
- **Methods**: `+getEmployeeId(): String`, `+getDepartment(): String`, overridden `+getProfileSummary(): String`.
- **Role**: Models system administrators who oversee stock and order dispatches.

### 4. `K2703047_Product` (Domain Entity implementing `Comparable<K2703047_Product>`)
- **Fields**: `-productId: String`, `-productName: String`, `-category: K2703047_Category`, `-unitPrice: double`, `-stockQuantity: int`, `-stockStatus: K2703047_StockStatus`, `-unitOfMeasure: String`.
- **Methods**: `+isAvailableForOrder(): boolean`, `+deductStock(qty: int): boolean`, `+restoreStock(qty: int): void`, `+compareTo(other): int`.
- **Role**: Represents grocery inventory units with thread-safe stock mutators and sorting capabilities.

### 5. `K2703047_Category` (Enumeration)
- **Constants**: `VEGETABLES`, `FRUITS`, `DAIRY`, `HOUSEHOLD_ESSENTIALS`.
- **Fields**: `-displayName: String`, `-deliveryFee: double`, `-minimumOrderValue: double`, `-discountRate: double`, `-taxRate: double`.
- **Role**: Type-safe encapsulation of Table 1 parameters.

### 6. `K2703047_StockStatus` (Enumeration)
- **Constants**: `IN_STOCK`, `LOW_STOCK`, `OUT_OF_STOCK`.
- **Methods**: `+evaluateStatus(int quantity): K2703047_StockStatus`.
- **Role**: Implements threshold evaluation (0 = Out of Stock, 1..10 = Low Stock, >10 = In Stock).

### 7. `K2703047_OrderStatus` (Enumeration)
- **Constants**: `PLACED`, `PROCESSING`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`.
- **Methods**: `+canBeCancelled(): boolean`, `+isFinal(): boolean`.
- **Role**: Governs order lifecycle and enforces cancellation eligibility.

### 8. `K2703047_OrderItem` (Value Object)
- **Fields**: `-product: K2703047_Product`, `-quantity: int`, `-unitPrice: double`.
- **Methods**: `+getSubtotal(): double`.
- **Role**: Captures historical item pricing at the moment of checkout.

### 9. `K2703047_Order` (Aggregate Root)
- **Fields**: `-orderId: String`, `-customer: K2703047_Customer`, `-items: List<K2703047_OrderItem>`, `-orderDate: LocalDate`, `-deliveryDate: LocalDate`, `-deliveryTimeSlot: String`, `-status: K2703047_OrderStatus`, `-invoice: K2703047_Invoice`.
- **Methods**: `+canBeCancelled(): boolean`, `+cancel(reason: String): boolean`, `+setStatus(newStatus): void`.
- **Role**: Manages delivery booking contracts and status state transitions.

### 10. `K2703047_BillBreakdown` & `K2703047_Invoice` (Financial Entities)
- **Fields**: `productTotal`, `categoryDiscounts`, `totalDiscount`, `deliveryFee`, `categoryTaxes`, `totalTax`, `finalPayableAmount`.
- **Methods**: `+generateFormattedInvoice(): String`.
- **Role**: Generates formal, itemized ASCII tax receipts complying with retail billing standards.

---

## 4.3 Use of Associations
- **Aggregation ($\diamondsuit \longrightarrow$)**: `K2703047_Order` aggregates `K2703047_Customer` (multiplicity 1) and `K2703047_OrderItem` aggregates `K2703047_Product` (multiplicity 1). The customer and product entities have independent lifecycles outside of any order.
- **Composition ($\blacklozenge \longrightarrow$)**: `K2703047_Order` is composed of 1..* `K2703047_OrderItem` and 1 `K2703047_Invoice`. If an order is destroyed, its invoice and line items cannot exist independently.
- **Inheritance ($\lhd \!\! -$**): `K2703047_Customer` and `K2703047_Admin` extend `K2703047_User`.
- **Realization ($-\!\! - \rhd$)**: Repository classes implement `K2703047_IRepository<T, ID>`, and `K2703047_Product` implements `Comparable<K2703047_Product>`.
- **Dependency ($-\!\! \rightarrow$)**: `K2703047_OrderService` depends on `K2703047_BillCalculator` and `K2703047_Validator`.

---

## 4.4 Design Decisions and Justifications

### Table 3 - Design Decisions and Justifications
| Architectural Element | Decision & Technical Justification | Benefit to System |
| :--- | :--- | :--- |
| **Layered MVC Architecture** | Strict separation into Model, Repository, Service, Algorithm, and View packages. | High cohesion and low coupling; allows CLI and GUI to share 100% of the domain logic. |
| **Repository Pattern (`K2703047_IRepository`)** | Decouples business logic from disk storage mechanics. Repositories manage in-memory caching synchronized to disk. | Enhances unit testability and allows swapping storage backends without modifying business services. |
| **Strategy / Pure Calculation Engine (`K2703047_BillCalculator`)** | Isolated static calculation engine returning immutable `K2703047_BillBreakdown` value objects. | Guarantees transparent arithmetic audit trails; prevents accidental financial state corruption. |
| **Custom Singly-Linked List (`K2703047_CustomLinkedList`)** | Hand-crafted generic data structure built from scratch with node pointers. | Demonstrates low-level pointer management and dynamic memory allocation as required by LO6 / LO2. |
| **FIFO Warehouse Queue (`K2703047_OrderQueue`)** | Custom FIFO queue managing pending orders for warehouse packaging. | Ensures orders placed first are dispatched first, adhering to operational delivery deadlines. |
| **Dual Presentation Views (CLI + GUI)** | Implementation of both an interactive terminal CLI and a desktop Swing GUI. | Maximum usability, broad testing coverage, and platform independence. |

---

## 4.5 Object-Oriented Concepts Applied

### Table 4 - Object-Oriented Concepts Applied & Justifications
| OOP Principle | Concrete Application in FreshMart | Architectural Justification |
| :--- | :--- | :--- |
| **Encapsulation** | All entity fields are declared `private` or `protected`. Mutators perform defensive validation (e.g. `setStockQuantity()` auto-evaluates status; `setDeliveryAddress()` validates minimum length). | Protects entity internal invariants and prevents illegal states. |
| **Abstraction** | Defined through `K2703047_IRepository<T, ID>` interface and abstract class `K2703047_User`. Complex billing logic is abstracted inside `K2703047_BillCalculator`. | Hides low-level algorithmic and storage complexities behind clean API contracts. |
| **Inheritance** | `K2703047_Customer` and `K2703047_Admin` inherit core identity fields and behaviors from `K2703047_User`. | Eliminates redundant code and establishes a clean polymorphic hierarchy. |
| **Polymorphism** | Overridden `getProfileSummary()` in subclasses; dynamic sorting using `Comparable<K2703047_Product>`; generic repository contracts handling multiple entity types. | Allows generic handling of diverse personas and entities across services. |

---

## 4.6 Evidence of Object-Oriented Concepts Applied (Code Proofs)

Figures 2, 3, and 4 provide visual code proofs extracted directly from the compiled Java codebase.

![Figure 2 - Code Proof - Encapsulation (Private fields & validated mutator in K2703047_Customer.java)](images/figure2_code_encapsulation.png)

*Figure 2 - Code Proof - Encapsulation (Private fields & validated mutator in `K2703047_Customer.java`)*

---

![Figure 3 - Code Proof - Abstraction (Abstract contracts in K2703047_User.java)](images/figure3_code_abstraction.png)

*Figure 3 - Code Proof - Abstraction (Abstract contracts in `K2703047_User.java`)*

---

![Figure 4 - Code Proof - Polymorphism & Inheritance (Table 1 category discounts and taxes in K2703047_BillCalculator.java)](images/figure4_code_polymorphism.png)

*Figure 4 - Code Proof - Polymorphism & Table 1 Category Logic in `K2703047_BillCalculator.java`*

---

# 5. Implementation Details

## 5.1 Technologies and Tools Used
- **Programming Language**: Java Standard Edition 27 (HotSpot 64-Bit Server VM, build 27+35-2325).
- **Integrated Development Environment (IDE)**: VS Code / NetBeans IDE.
- **GUI Framework**: Java Swing (Desktop GUI with `JTabbedPane`, `JTable`, and `JSplitPane`).
- **Build & Execution Scripts**: Windows batch scripts (`compile.bat`, `run-cli.bat`, `run-gui.bat`, `run-tests.bat`).
- **External Dependencies**: 0% (Standard Java SDK only, complying strictly with framework restrictions).

## 5.2 Key Classes and Responsibilities
- `K2703047_ProductService`: Product catalog CRUD, category grouping, binary search, and stock status recalibration.
- `K2703047_CustomerService`: Customer registration, duplicate verification, profile editing, and lookup.
- `K2703047_OrderService`: Order placement orchestration, same-day delivery rejection, stock deduction, and cancellation.
- `K2703047_BillCalculator`: Executes the strict 5-step billing sequence.
- `K2703047_Validator`: Centralized validation of NIC formats, phone numbers, email addresses, and stock constraints.
- `K2703047_ConsoleUI`: Menu-driven CLI with formatted ASCII tables and colored status prompts.
- `K2703047_SwingGUI`: Full graphical interface with live cart preview and administration dialogs.
- `K2703047_TestRunner`: Automated test harness executing all 84 verification test cases.

## 5.3 Data Structures and Algorithms
1. **`K2703047_CustomLinkedList<E>`**: Custom singly-linked list managing dynamic collections with $O(1)$ front insertion and $O(n)$ index traversal.
2. **`K2703047_OrderQueue`**: Custom FIFO queue implementing $O(1)$ `enqueue()` and `dequeue()` for order dispatch.
3. **`LinkedHashMap<String, T>`**: Used in repositories for $O(1)$ primary key lookup while preserving catalog insertion order.
4. **`EnumMap<K2703047_Category, Double>`**: Array-backed map used in billing calculations for high-efficiency category metric tracking.
5. **Binary Search Algorithm (`K2703047_SearchAlgorithm.binarySearchById`)**: $O(\log n)$ search on sorted products by Product ID.
6. **Merge Sort Algorithm (`K2703047_SortAlgorithm.mergeSort`)**: Guaranteed $O(n \log n)$ stable divide-and-conquer sorting.
7. **Same-Day Delivery Ban Algorithm**: Evaluates `ChronoUnit.DAYS.between(orderDate, deliveryDate) >= 1`.
8. **5-Step Billing Sequence**:
   - $\text{Step 1: Product Total} = \sum (\text{UnitPrice} \times \text{Qty})$
   - $\text{Step 2: Category Discounts} = \sum (\text{Subtotal}_c \times \text{DiscountRate}_c) \text{ if Total} > 10,000 \text{ else } 0$
   - $\text{Step 3: Delivery Fee} = \max (\text{DeliveryFee}_c)$
   - $\text{Step 4: Category Tax} = \sum [(\text{Subtotal}_c - \text{Discount}_c) \times \text{TaxRate}_c]$
   - $\text{Step 5: Final Payable} = (\text{Product Total} - \text{Total Discount}) + \text{Delivery Fee} + \text{Total Tax}$

---

# 6. Sample Screenshots of the Running System and Features

This section presents visual proof of the running system executing all required customer and administrator operations across both the Console CLI and Desktop Swing GUI.

### 6.1 Main Portal Navigation (CLI)
Figure 5 demonstrates the main application entry point providing access to the Customer Portal, Administrator Portal, System Information, and the Desktop GUI.

![Figure 5 - UI Proof - Main Portal Menu (Console CLI)](images/figure5_ui_main_menu.png)

*Figure 5 - UI Proof - Main Portal Menu (Console CLI)*

---

### 6.2 Customer Registration & Profile Validation
Figure 6 demonstrates the registration process where mandatory fields (NIC, full name, contact number, delivery address, and email) are validated.

![Figure 6 - UI Proof - Customer Registration](images/figure6_ui_customer_registration.png)

*Figure 6 - UI Proof - Customer Registration with Input Validation*

---

### 6.3 Product Catalog & Search Operations
Figure 7 displays the product inventory filtered by the Vegetables category, showing Product ID, name, unit price, stock quantity, and `In Stock` status.

![Figure 7 - UI Proof - Browsing & Searching Available Products](images/figure7_ui_browse_search_products.png)

*Figure 7 - UI Proof - Product Browsing & Category Filtering*

---

### 6.4 Order Placement & Same-Day Delivery Restriction
Figure 8 illustrates order checkout where the cart exceeds LKR 10,000. It shows the successful enforcement of the same-day delivery ban (requiring a future date) and time slot selection.

![Figure 8 - UI Proof - Placing a Delivery Order](images/figure8_ui_place_order.png)

*Figure 8 - UI Proof - Placing a Delivery Order with Business Rule Enforcement*

---

### 6.5 Generated Itemized Tax Invoice
Figure 9 displays the generated official tax invoice displaying customer details, line items, product subtotal, category discounts, delivery fee, category taxes, and the final payable amount.

![Figure 9 - UI Proof - Generated Detailed Tax Invoice](images/figure9_ui_detailed_invoice.png)

*Figure 9 - UI Proof - Generated Detailed Tax Invoice (5-Step Billing Sequence)*

---

### 6.6 Order Cancellation & Inventory Replenishment
Figure 10 demonstrates the cancellation feature. Attempting to cancel an order that is `Out for Delivery` is rejected, while cancelling an eligible order in `Placed` state succeeds and restores warehouse stock.

![Figure 10 - UI Proof - Order Cancellation Feature](images/figure10_ui_order_cancellation.png)

*Figure 10 - UI Proof - Order Cancellation Restriction & Stock Restoration*

---

### 6.7 Administrator Inventory & Stock Control
Figure 11 displays the administrator inventory dashboard allowing stock quantity adjustments and status recalibrations.

![Figure 11 - UI Proof - Administrator Inventory Management](images/figure11_ui_admin_inventory.png)

*Figure 11 - UI Proof - Administrator Inventory & Stock Adjustment*

---

### 6.8 Desktop Graphical User Interface (Swing GUI)
Figure 12 displays the desktop Swing GUI featuring a dual-panel shopping workspace with category filters, dynamic cart table, and live 5-step billing calculations.

![Figure 12 - UI Proof - Desktop Swing GUI Overview](images/figure12_ui_desktop_swing_gui.png)

*Figure 12 - UI Proof - Desktop Swing GUI Overview (Tabbed Interface)*

---

### 6.9 Automated Test Suite Execution
Figure 13 displays the test runner output executing 84 automated test cases with a 100% pass rate.

![Figure 13 - UI Proof - Automated Test Suite Execution](images/figure13_ui_automated_tests.png)

*Figure 13 - UI Proof - Automated Test Suite Execution (84/84 Passed - 100% Success Rate)*

---

# 7. Test Cases Specification & Verification

### Table 5 - Comprehensive Test Cases Specification (Normal, Boundary, Invalid)
| Test ID | Category | Feature Under Test | Input Conditions | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-STK-01** | Normal | Stock status evaluation | Quantity = 25 | Evaluates to `IN_STOCK` | `IN_STOCK` | **PASS** |
| **TC-STK-02** | Boundary | Upper threshold for In Stock | Quantity = 11 | Evaluates to `IN_STOCK` | `IN_STOCK` | **PASS** |
| **TC-STK-03** | Boundary | Upper threshold for Low Stock | Quantity = 10 | Evaluates to `LOW_STOCK` | `LOW_STOCK` | **PASS** |
| **TC-STK-04** | Boundary | Lower threshold for Low Stock | Quantity = 1 | Evaluates to `LOW_STOCK` | `LOW_STOCK` | **PASS** |
| **TC-STK-05** | Boundary | Zero stock evaluation | Quantity = 0 | Evaluates to `OUT_OF_STOCK` | `OUT_OF_STOCK` | **PASS** |
| **TC-STK-06** | Invalid | Negative stock quantity | Quantity = -5 | Evaluates to `OUT_OF_STOCK` | `OUT_OF_STOCK` | **PASS** |
| **TC-PRD-01** | Normal | Initial product availability | Product created with qty 20 | `isAvailableForOrder()` = true | true | **PASS** |
| **TC-PRD-02** | Normal | Deduct valid quantity | Deduct 5 units from 20 | Remaining stock = 15 | Remaining = 15 | **PASS** |
| **TC-PRD-03** | Boundary | Deduct to trigger Low Stock | Deduct 10 units from 15 | Remaining = 5, status `LOW_STOCK` | Qty = 5, `LOW_STOCK` | **PASS** |
| **TC-PRD-04** | Boundary | Order availability for Low Stock | Product status is `LOW_STOCK` | `isAvailableForOrder()` = false | false | **PASS** |
| **TC-PRD-05** | Invalid | Deduct more than available | Deduct 10 units from 5 | Operation rejected (false) | false | **PASS** |
| **TC-PRD-06** | Normal | Restore inventory on cancel | Restore 10 units to stock | Stock increases to 15, `IN_STOCK` | Qty = 15, `IN_STOCK` | **PASS** |
| **TC-DS-01** | Normal | Custom LinkedList init | New instance | `isEmpty()` = true, `size()` = 0 | true, 0 | **PASS** |
| **TC-DS-02** | Normal | LinkedList sequential append | Add 3 items | `size()` = 3, indexed access matches | Size = 3, elements match | **PASS** |
| **TC-DS-03** | Normal | LinkedList prepend (`addFirst`) | Add item at head | Item at index 0, `size()` = 4 | Index 0, size = 4 | **PASS** |
| **TC-DS-04** | Normal | LinkedList remove element | Remove existing element | Returns true, size = 3 | true, size = 3 | **PASS** |
| **TC-DS-05** | Invalid | LinkedList remove non-existent | Remove non-existent item | Returns false | false | **PASS** |
| **TC-Q-01** | Normal | FIFO Order Queue init | New instance | `isEmpty()` = true, `size()` = 0 | true, 0 | **PASS** |
| **TC-Q-02** | Normal | Queue enqueue operations | Enqueue ORD-01 then ORD-02 | Queue size = 2 | Size = 2 | **PASS** |
| **TC-Q-03** | Normal | Queue peek front order | Inspect head | Returns ORD-01 without removing | ORD-01 returned | **PASS** |
| **TC-Q-04** | Normal | Queue FIFO sequence | Dequeue twice | First = ORD-01, Second = ORD-02 | ORD-01 then ORD-02 | **PASS** |
| **TC-SRT-01** | Normal | Merge Sort by Product ID | 4 unsorted products | Sorted order: PRD-01 .. PRD-04 | PRD-01 .. PRD-04 | **PASS** |
| **TC-SRT-02** | Normal | Merge Sort by Price Ascending | Prices: 450, 320, 1150, 280 | Cheapest first: PRD-02 (280) | PRD-02 (280) first | **PASS** |
| **TC-SCH-01** | Normal | Binary Search existing ID | Target: "PRD-B02" | Product located in $O(\log n)$ | Product found | **PASS** |
| **TC-SCH-02** | Boundary | Binary Search first element | Target: "PRD-A01" | First element located | Product found | **PASS** |
| **TC-SCH-03** | Boundary | Binary Search last element | Target: "PRD-D04" | Last element located | Product found | **PASS** |
| **TC-SCH-04** | Invalid | Binary Search non-existent ID | Target: "PRD-Z99" | Returns null | null | **PASS** |
| **TC-SCH-05** | Normal | Linear Search substring | Query: "ter" | Finds Butter and Detergent | 2 items found | **PASS** |
| **TC-SCH-06** | Normal | Linear Search case-insensitive | Query: "CARROTS" | Matches "Carrots" | 1 item found | **PASS** |
| **TC-VAL-01** | Normal | Old NIC validation | "123456789V" | Returns true | true | **PASS** |
| **TC-VAL-02** | Normal | Old NIC lowercase validation | "123456789x" | Returns true | true | **PASS** |
| **TC-VAL-03** | Normal | New NIC validation (12 digits) | "199412345678" | Returns true | true | **PASS** |
| **TC-VAL-04** | Invalid | Reject short NIC | "12345678V" (8 digits) | Returns false | false | **PASS** |
| **TC-VAL-05** | Invalid | Reject numeric-only old length | "1234567890" (10 digits) | Returns false | false | **PASS** |
| **TC-VAL-06** | Normal | Phone validation | "0771234567" | Returns true | true | **PASS** |
| **TC-VAL-07** | Invalid | Reject alphabetic phone | "07712345AB" | Returns false | false | **PASS** |
| **TC-VAL-08** | Normal | RFC email validation | "user@example.com" | Returns true | true | **PASS** |
| **TC-VAL-09** | Invalid | Reject malformed email | "userexample.com" (missing @) | Returns false | false | **PASS** |
| **TC-DAT-01** | Invalid | Reject same-day delivery | Delivery date = Today | Rejected (false) | false | **PASS** |
| **TC-DAT-02** | Invalid | Reject past delivery date | Delivery date = Yesterday | Rejected (false) | false | **PASS** |
| **TC-DAT-03** | Boundary | Accept tomorrow delivery date | Delivery date = Today + 1 day | Accepted (true) | true | **PASS** |
| **TC-DAT-04** | Normal | Accept future delivery date | Delivery date = Today + 5 days | Accepted (true) | true | **PASS** |
| **TC-BIL-01** | Normal | Step 1: Product subtotal | 3 Carrots @ 300 + 2 Apples @ 500 | Product Total = LKR 1,900.00 | 1900.00 | **PASS** |
| **TC-BIL-02** | Boundary | Step 2: Discount boundary (10K) | 10 Cheese @ 1,000 = 10,000 | Discount eligible = false, 0.00 | false, 0.00 | **PASS** |
| **TC-BIL-03** | Boundary | Step 2: Discount boundary (>10K) | 11 Cheese @ 1,000 = 11,000 | Eligible = true, 8% Disc = 880 | true, 880.00 | **PASS** |
| **TC-BIL-04** | Normal | Step 3: Single-category delivery | Only Vegetables in cart | Delivery fee = LKR 300.00 | 300.00 | **PASS** |
| **TC-BIL-05** | Normal | Step 3: Multi-category delivery | Vegetables + Household Essentials | Max tier fee = LKR 500.00 | 500.00 | **PASS** |
| **TC-BIL-06** | Normal | Steps 4 & 5: Tax & Final Bill | Veg: 4,000 + HH: 8,000 = 12,000 | Disc: 1,000; Del: 500; Tax: 910; Final: 12,410 | All match | **PASS** |
| **TC-ORD-01** | Invalid | Block same-day order placement | Delivery date = today | Exception thrown, order blocked | Blocked | **PASS** |
| **TC-ORD-02** | Invalid | Block order with Out of Stock item | Product PRD-D05 is `OUT_OF_STOCK` | Exception thrown, order blocked | Blocked | **PASS** |
| **TC-ORD-03** | Normal | Valid order placement | All In Stock, delivery tomorrow | Order created, stock deducted | Order placed | **PASS** |
| **TC-CAN-01** | Normal | Cancel in PLACED state | Status is `PLACED` | Cancellation allowed | Allowed | **PASS** |
| **TC-CAN-02** | Normal | Cancel in PROCESSING state | Status is `PROCESSING` | Cancellation allowed | Allowed | **PASS** |
| **TC-CAN-03** | Invalid | Cancel in OUT_FOR_DELIVERY | Status is `OUT_FOR_DELIVERY` | Cancellation strictly rejected | Rejected | **PASS** |
| **TC-CAN-04** | Normal | Restocking on cancellation | Cancel order with 4 units | 4 units credited to inventory | Stock restored | **PASS** |

---

# 8. UI / UX Usability Evaluation

### Table 6 - UI / UX Usability Heuristic Comparison (CLI vs GUI)
| Usability Heuristic (Nielsen Norman) | Command Line Interface (CLI) Implementation | Graphical User Interface (GUI) Implementation |
| :--- | :--- | :--- |
| **1. Visibility of System Status** | Displays explicit state tags (`[In Stock]`, `[Low Stock]`, `[Out of Stock]`) and current customer ID. | Visual badges, table row selection highlights, and real-time billing breakdown labels. |
| **2. Match between System & Real World** | Formatted ASCII receipts mimicking physical thermal tax invoices; currency formatted in LKR. | Tabbed workspace representing physical grocery aisles and checkout counters. |
| **3. User Control & Freedom** | Every submenu includes a return option (`0. Back`); order placement prompts for `(y/n)` confirmation. | Dedicated "Clear Cart" and "Remove Item" buttons; modal cancel buttons. |
| **4. Consistency & Standards** | Uniform number-based prompts throughout; standardized table column widths and borders. | Standard Java Swing component layout (`JTable`, `JComboBox`, `JTextField`). |
| **5. Error Prevention** | Rejects invalid date formats using `DateTimeParseException`; blocks adding more than available stock. | Restricts date picking; greys out or blocks invalid actions; prompts confirm dialogs. |
| **6. Recognition rather than Recall** | Full lists of categories and time slots are printed directly before selection prompts. | Dropdown menus present available options, eliminating memory load. |
| **7. Flexibility & Efficiency of Use** | Fast keyboard entry for rapid repetitive data processing. | Point-and-click convenience with instant visual feedback. |
| **8. Aesthetic & Minimalist Design** | Clean monospaced layout without unnecessary visual clutter. | Professional blue/gray palette with distinct color-coded action buttons. |
| **9. Help Users Recognize & Recover from Errors** | Descriptive error messages explaining the exact reason for rejection (e.g. same-day ban). | `JOptionPane` alert modals displaying explicit business constraint explanations. |

---

# 9. Conclusion
The FreshMart Grocery Delivery System has been designed, implemented, and verified in strict accordance with the **Kingston University CI6115 Programming III** specification. All customer and administrator functional modules operate reliably, enforcing business rules including same-day delivery bans, stock availability constraints, category-specific discounts, delivery fee tiers, category taxes, and cancellation cutoffs.

The multi-tier architecture demonstrates effective use of object-oriented principles (encapsulation, abstraction, inheritance, polymorphism) and design patterns (Repository, Strategy, Facade). Advanced data structures (`K2703047_CustomLinkedList`, `K2703047_OrderQueue`, `LinkedHashMap`, `EnumMap`) and algorithms (Binary Search, Merge Sort, 5-step billing) deliver optimal runtime performance. The dual-interface design provides an intuitive user experience across both graphical and terminal environments, achieving an uncompromised **100% test pass rate across all 84 test cases**.

---

# 10. Acknowledgement of Generative AI (GAI) Contribution

In accordance with Kingston University Academic Integrity regulations and the Module Coursework Brief instructions:
- **Extent of Use**: Generative AI tools were utilized for formatting the technical markdown layout, structuring test case matrices covering normal, boundary, and invalid conditions, and refining grammatical phrasing.
- **Independent Student Work**: All core object-oriented architectures, class designs, algorithmic implementations (Binary Search, Merge Sort, Custom Linked List, FIFO Order Queue, 5-step billing arithmetic), business constraint rules, and source code files were authored, verified, executed, and tested by the student (**Student ID: 2703047**).

---

# 11. References
- Bloch, J. (2018) *Effective Java*. 3rd edn. Boston, MA: Addison-Wesley.
- Gamma, E., Helm, R., Johnson, R., and Vlissides, J. (1994) *Design Patterns: Elements of Reusable Object-Oriented Software*. Reading, MA: Addison-Wesley.
- GeeksforGeeks (2025) *How to write test cases - software testing*. Available at: https://www.geeksforgeeks.org/software-testing/test-case/ (Accessed: 24 October 2026).
- Kingston University (2026) *CI6115 Programming III – Patterns and Algorithms Coursework Brief & Assessment Regulations*. Kingston upon Thames: Kingston University.
- Nielsen, J. (1994) *10 Usability Heuristics for User Interface Design*. Nielsen Norman Group. Available at: https://www.nngroup.com/articles/ten-usability-heuristics/ (Accessed: 28 October 2026).
- Oracle Corporation (2026) *Java Platform Standard Edition 27 Documentation*. Oracle Technology Network. Available at: https://docs.oracle.com/en/java/ (Accessed: 20 October 2026).

---

# Appendix: Full Source Code Listings & Execution Instructions

### Project Repository & Code Structure
The FreshMart Grocery Delivery System is maintained as an individual object-oriented Java project:
- **Student ID**: `2703047`
- **Root Package**: `freshmart`
- **Source Files**:
  * `freshmart.model.*`: `K2703047_User`, `K2703047_Customer`, `K2703047_Admin`, `K2703047_Product`, `K2703047_Category`, `K2703047_StockStatus`, `K2703047_OrderStatus`, `K2703047_OrderItem`, `K2703047_BillBreakdown`, `K2703047_Invoice`, `K2703047_Order`.
  * `freshmart.datastructure.*`: `K2703047_CustomLinkedList`, `K2703047_OrderQueue`.
  * `freshmart.algorithm.*`: `K2703047_SearchAlgorithm`, `K2703047_SortAlgorithm`, `K2703047_Validator`, `K2703047_BillCalculator`.
  * `freshmart.repository.*`: `K2703047_IRepository`, `K2703047_ProductRepository`, `K2703047_CustomerRepository`, `K2703047_OrderRepository`.
  * `freshmart.service.*`: `K2703047_ProductService`, `K2703047_CustomerService`, `K2703047_OrderService`.
  * `freshmart.ui.*`: `K2703047_AppLauncher`, `K2703047_ConsoleUI`, `K2703047_SwingGUI`.
  * `freshmart.test.*`: `K2703047_TestRunner`.

### Compilation & Execution Commands
```bash
# 1. Compile all Java source files
compile.bat
# Or: javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName)

# 2. Launch Interactive Command Line Interface (CLI)
run-cli.bat
# Or: java -cp bin freshmart.ui.K2703047_AppLauncher --cli

# 3. Launch Modern Desktop Swing GUI
run-gui.bat
# Or: java -cp bin freshmart.ui.K2703047_AppLauncher --gui

# 4. Run Automated Test Suite (All 84 Tests)
run-tests.bat
# Or: java -cp bin freshmart.ui.K2703047_AppLauncher --test
```
