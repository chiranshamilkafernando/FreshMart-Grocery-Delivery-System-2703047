# FreshMart Grocery Delivery System
## Kingston University London - CI6115: Programming III – Patterns and Algorithms
### Individual Coursework 2026/2027 | Student ID: 2703047

---

## 📌 Project Overview
FreshMart is a complete, object-oriented grocery delivery software system built in **Java 27 (JDK Standard SE)** to fulfill all specifications of the CI6115 Coursework Brief. It adheres strictly to the assessment requirements, including class naming prefixed with Student ID (`K2703047_`), custom data structures, searching and sorting algorithms, full business rule enforcement, and a comprehensive 84-test validation suite.

---

## 🚀 Quick Execution Guide

### Option 1: Using Windows Batch Files (Double-Click or CMD)
- `compile.bat` : Compiles all Java source code into the `bin/` directory.
- `run-cli.bat` : Launches the Interactive Command Line Interface (CLI).
- `run-gui.bat` : Launches the Modern Desktop Graphical User Interface (Swing GUI).
- `run-tests.bat` : Executes the 84-test automated test suite and prints the summary report.

### Option 2: Command Line (PowerShell / Command Prompt)
```bash
# Compile all source files
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName)

# Launch Main Menu Launcher (Prompts for CLI, GUI, or Tests)
java -cp bin freshmart.ui.K2703047_AppLauncher

# Launch CLI directly
java -cp bin freshmart.ui.K2703047_AppLauncher --cli

# Launch GUI directly
java -cp bin freshmart.ui.K2703047_AppLauncher --gui

# Run Automated Test Suite directly
java -cp bin freshmart.ui.K2703047_AppLauncher --test
```

---

## 📁 Project Directory Structure
```
esu_cw2/
├── bin/                                # Compiled Java bytecode classes (.class)
├── data/                               # Persistent flat-file & serialized storage
│   ├── products.txt                    # Persistent product inventory catalog
│   ├── customers.txt                   # Persistent customer account data
│   └── orders.dat                      # Serialized order and invoice histories
├── docs/                               # Comprehensive Coursework Documentation
│   └── FreshMart_Coursework_Documentation_K2703047.md # Full submission report
├── src/                                # Hand-crafted Java source code
│   └── freshmart/
│       ├── algorithm/                  # Search, Sort, Validation & Billing Algorithms
│       │   ├── K2703047_BillCalculator.java
│       │   ├── K2703047_SearchAlgorithm.java
│       │   ├── K2703047_SortAlgorithm.java
│       │   └── K2703047_Validator.java
│       ├── datastructure/              # Custom Data Structures (Linked List, Queue)
│       │   ├── K2703047_CustomLinkedList.java
│       │   └── K2703047_OrderQueue.java
│       ├── model/                      # Domain Entities, Enums, Value Objects
│       │   ├── K2703047_Admin.java
│       │   ├── K2703047_BillBreakdown.java
│       │   ├── K2703047_Category.java
│       │   ├── K2703047_Customer.java
│       │   ├── K2703047_Invoice.java
│       │   ├── K2703047_Order.java
│       │   ├── K2703047_OrderItem.java
│       │   ├── K2703047_OrderStatus.java
│       │   ├── K2703047_Product.java
│       │   ├── K2703047_StockStatus.java
│       │   └── K2703047_User.java
│       ├── repository/                 # Repository Pattern Persistence Layer
│       │   ├── K2703047_CustomerRepository.java
│       │   ├── K2703047_IRepository.java
│       │   ├── K2703047_OrderRepository.java
│       │   └── K2703047_ProductRepository.java
│       ├── service/                    # Business Logic Layer
│       │   ├── K2703047_CustomerService.java
│       │   ├── K2703047_OrderService.java
│       │   └── K2703047_ProductService.java
│       ├── test/                       # Comprehensive Automated Test Suite
│       │   └── K2703047_TestRunner.java
│       └── ui/                         # Dual User Interfaces (CLI and Swing GUI)
│           ├── K2703047_AppLauncher.java
│           ├── K2703047_ConsoleUI.java
│           └── K2703047_SwingGUI.java
├── compile.bat                         # Windows batch compilation script
├── run-cli.bat                         # Windows batch launch CLI script
├── run-gui.bat                         # Windows batch launch GUI script
├── run-tests.bat                       # Windows batch test runner script
└── README.md                           # This quick-start guide
```

---

## 📋 Table 1: Category Business Parameters Enforced
| Category | Delivery Fee (LKR) | Minimum Order Value (LKR) | Discount Rate | Tax Rate |
| :--- | :---: | :---: | :---: | :---: |
| **Vegetables** | 300 | 2,000 | 5% | 5% |
| **Fruits** | 350 | 2,500 | 5% | 5% |
| **Dairy** | 400 | 3,000 | 8% | 8% |
| **Household Essentials** | 500 | 4,000 | 10% | 10% |

---

## 🧪 Testing Summary
- **Total Tests Executed**: 84 tests
- **Tests Passed**: 84 (100.0%)
- **Tests Failed**: 0
- **Coverage**: Stock status evaluation, product deduction & restoration, custom linked list, FIFO order queue, Merge Sort, Binary Search, Linear Search, NIC/Phone/Email validation, same-day delivery rejection, 5-step billing calculation, discount threshold boundary (10,000 LKR), multi-category delivery fee selection, order cancellation lifecycle restrictions, and automatic stock replenishment.
