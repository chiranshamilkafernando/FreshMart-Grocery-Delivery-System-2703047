package freshmart.ui;

import freshmart.algorithm.K2703047_BillCalculator;
import freshmart.algorithm.K2703047_SortAlgorithm;
import freshmart.algorithm.K2703047_Validator;
import freshmart.model.*;
import freshmart.service.K2703047_CustomerService;
import freshmart.service.K2703047_OrderService;
import freshmart.service.K2703047_ProductService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * High-usability Command Line Interface (CLI) for FreshMart Grocery Delivery System.
 * Provides clear interactive menus, formatted tables, input validation, shopping cart,
 * checkout flow, and administrative inventory and order management.
 *
 * @author Student ID: 2703047
 */
public class K2703047_ConsoleUI {

    private final K2703047_ProductService productService;
    private final K2703047_CustomerService customerService;
    private final K2703047_OrderService orderService;
    private final Scanner scanner;

    private K2703047_Customer currentCustomer = null;
    private final List<K2703047_OrderItem> cart = new ArrayList<>();

    public K2703047_ConsoleUI(K2703047_ProductService productService,
                             K2703047_CustomerService customerService,
                             K2703047_OrderService orderService) {
        this.productService = productService;
        this.customerService = customerService;
        this.orderService = orderService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printHeader("FRESHMART GROCERY DELIVERY SYSTEM");
            System.out.println(" 1. Customer Portal (Browse, Cart, Order, Cancel)");
            System.out.println(" 2. Administrator Portal (Inventory CRUD, Stock, Orders)");
            System.out.println(" 3. View System Information & Business Rules");
            System.out.println(" 4. Exit Application");
            System.out.print("\n Enter choice (1-4): ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    handleCustomerPortal();
                    break;
                case "2":
                    handleAdminPortal();
                    break;
                case "3":
                    displayBusinessRules();
                    break;
                case "4":
                    System.out.println("\nThank you for using FreshMart. Have a great day!");
                    running = false;
                    break;
                default:
                    printError("Invalid option! Please enter a number between 1 and 4.");
            }
        }
    }

    // ==========================================
    // CUSTOMER PORTAL
    // ==========================================

    private void handleCustomerPortal() {
        if (currentCustomer == null) {
            handleCustomerAuth();
            if (currentCustomer == null) return;
        }

        boolean inCustomerMenu = true;
        while (inCustomerMenu) {
            printHeader("CUSTOMER PORTAL - Logged in as: " + currentCustomer.getFullName() + " (" + currentCustomer.getUserId() + ")");
            System.out.println(" 1. Browse Products by Category");
            System.out.println(" 2. Search Products by Name / Keyword (Linear Search)");
            System.out.println(" 3. Search Product by Exact ID (Binary Search)");
            System.out.println(" 4. View / Manage Shopping Cart (" + cart.size() + " items)");
            System.out.println(" 5. Place Delivery Order (Checkout)");
            System.out.println(" 6. View My Order History");
            System.out.println(" 7. Cancel an Order");
            System.out.println(" 8. Maintain Customer Account / Profile");
            System.out.println(" 9. Switch / Logout Customer");
            System.out.println(" 0. Return to Main Menu");
            System.out.print("\n Enter choice (0-9): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    browseProductsByCategory();
                    break;
                case "2":
                    searchProductsByName();
                    break;
                case "3":
                    searchProductByIdBinary();
                    break;
                case "4":
                    manageShoppingCart();
                    break;
                case "5":
                    checkoutCart();
                    break;
                case "6":
                    viewCustomerOrderHistory();
                    break;
                case "7":
                    cancelCustomerOrder();
                    break;
                case "8":
                    maintainCustomerAccount();
                    break;
                case "9":
                    currentCustomer = null;
                    cart.clear();
                    printSuccess("Logged out successfully.");
                    return;
                case "0":
                    inCustomerMenu = false;
                    break;
                default:
                    printError("Invalid selection. Please choose an option from 0 to 9.");
            }
        }
    }

    private void handleCustomerAuth() {
        printHeader("CUSTOMER ACCESS");
        System.out.println(" 1. Log In Existing Customer (via Customer ID, NIC, or Email)");
        System.out.println(" 2. Register New Customer");
        System.out.println(" 0. Return to Main Menu");
        System.out.print("\n Enter choice (0-2): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                System.out.print("Enter Customer ID (e.g. CUST-1001), NIC, or Email: ");
                String query = scanner.nextLine().trim();
                K2703047_Customer c = customerService.getCustomerById(query);
                if (c == null) c = customerService.getCustomerByNic(query);
                if (c == null) c = customerService.getCustomerByEmail(query);

                if (c != null) {
                    currentCustomer = c;
                    printSuccess("Welcome back, " + c.getFullName() + "!");
                } else {
                    printError("No customer found matching '" + query + "'. Please check details or register.");
                }
                break;
            case "2":
                registerCustomerScreen();
                break;
            case "0":
                break;
            default:
                printError("Invalid choice.");
        }
    }

    private void registerCustomerScreen() {
        printHeader("CUSTOMER REGISTRATION");
        System.out.println("Please provide your registration details as required by business rules:");

        System.out.print(" Full Name: ");
        String name = scanner.nextLine().trim();

        System.out.print(" National Identity Card (NIC - 9 digits+V/X or 12 digits): ");
        String nic = scanner.nextLine().trim();

        System.out.print(" Contact Phone Number (10 digits, e.g. 0712345678): ");
        String phone = scanner.nextLine().trim();

        System.out.print(" Delivery Address: ");
        String address = scanner.nextLine().trim();

        System.out.print(" Email Address: ");
        String email = scanner.nextLine().trim();

        try {
            K2703047_Customer newCust = customerService.registerCustomer(nic, name, phone, address, email);
            currentCustomer = newCust;
            printSuccess("Registration Successful! Your Customer ID is: " + newCust.getUserId());
        } catch (IllegalArgumentException e) {
            printError("Registration Failed: " + e.getMessage());
        }
    }

    private void browseProductsByCategory() {
        printHeader("BROWSE PRODUCTS BY CATEGORY");
        System.out.println(" 1. Vegetables (Delivery: LKR 300 | Min Order: LKR 2,000 | Disc: 5% | Tax: 5%)");
        System.out.println(" 2. Fruits     (Delivery: LKR 350 | Min Order: LKR 2,500 | Disc: 5% | Tax: 5%)");
        System.out.println(" 3. Dairy      (Delivery: LKR 400 | Min Order: LKR 3,000 | Disc: 8% | Tax: 8%)");
        System.out.println(" 4. Household Essentials (Delivery: LKR 500 | Min Order: LKR 4,000 | Disc: 10% | Tax: 10%)");
        System.out.println(" 5. All Categories");
        System.out.println(" 0. Back");
        System.out.print("\n Select Category (0-5): ");

        String catChoice = scanner.nextLine().trim();
        List<K2703047_Product> products;
        switch (catChoice) {
            case "1":
                products = productService.getProductsByCategory(K2703047_Category.VEGETABLES);
                break;
            case "2":
                products = productService.getProductsByCategory(K2703047_Category.FRUITS);
                break;
            case "3":
                products = productService.getProductsByCategory(K2703047_Category.DAIRY);
                break;
            case "4":
                products = productService.getProductsByCategory(K2703047_Category.HOUSEHOLD_ESSENTIALS);
                break;
            case "5":
                products = productService.getAllProducts();
                break;
            case "0":
                return;
            default:
                printError("Invalid category.");
                return;
        }

        displayProductTable(products);
        promptAddToCart(products);
    }

    private void searchProductsByName() {
        printHeader("SEARCH PRODUCTS (LINEAR SEARCH)");
        System.out.print("Enter product name or keyword: ");
        String term = scanner.nextLine().trim();
        List<K2703047_Product> results = productService.searchProducts(term);

        if (results.isEmpty()) {
            printError("No products found matching: '" + term + "'.");
        } else {
            System.out.println("\nFound " + results.size() + " matching product(s):");
            displayProductTable(results);
            promptAddToCart(results);
        }
    }

    private void searchProductByIdBinary() {
        printHeader("SEARCH PRODUCT BY ID (BINARY SEARCH - O(log n))");
        System.out.print("Enter exact Product ID (e.g. PRD-V01, PRD-D03): ");
        String id = scanner.nextLine().trim();

        long startTime = System.nanoTime();
        K2703047_Product product = productService.searchProductByIdBinary(id);
        long duration = System.nanoTime() - startTime;

        if (product != null) {
            printSuccess(String.format("Product found in %d ns using Binary Search!", duration));
            displayProductTable(Collections.singletonList(product));
            promptAddToCart(Collections.singletonList(product));
        } else {
            printError("No product found with ID: " + id);
        }
    }

    private void promptAddToCart(List<K2703047_Product> availableList) {
        if (availableList == null || availableList.isEmpty()) return;

        System.out.print("\nWould you like to add an item to your cart? (y/n): ");
        String ans = scanner.nextLine().trim().toLowerCase();
        if (!ans.equals("y") && !ans.equals("yes")) return;

        System.out.print("Enter Product ID: ");
        String prodId = scanner.nextLine().trim();
        K2703047_Product product = productService.getProductById(prodId);

        if (product == null) {
            printError("Product not found.");
            return;
        }

        if (!product.isAvailableForOrder()) {
            printError("Business Rule Violation: This product is '" + product.getStockStatus().getDisplayName() +
                    "'. Orders can ONLY be placed for products that are 'In Stock'.");
            return;
        }

        System.out.print("Enter Quantity to order (Available: " + product.getStockQuantity() + " " + product.getUnitOfMeasure() + "): ");
        try {
            int qty = Integer.parseInt(scanner.nextLine().trim());
            if (qty <= 0) {
                printError("Quantity must be greater than 0.");
                return;
            }
            if (qty > product.getStockQuantity()) {
                printError("Requested quantity exceeds available stock (" + product.getStockQuantity() + ").");
                return;
            }

            // Check if already in cart
            boolean updated = false;
            for (K2703047_OrderItem item : cart) {
                if (item.getProduct().getProductId().equalsIgnoreCase(product.getProductId())) {
                    if (item.getQuantity() + qty > product.getStockQuantity()) {
                        printError("Cannot add. Cart already has " + item.getQuantity() +
                                ". Total exceeds available stock (" + product.getStockQuantity() + ").");
                        return;
                    }
                    item.setQuantity(item.getQuantity() + qty);
                    updated = true;
                    break;
                }
            }

            if (!updated) {
                cart.add(new K2703047_OrderItem(product, qty));
            }

            printSuccess(String.format("Added %d x %s to cart successfully!", qty, product.getProductName()));
        } catch (NumberFormatException e) {
            printError("Invalid quantity number.");
        }
    }

    private void manageShoppingCart() {
        printHeader("SHOPPING CART");
        if (cart.isEmpty()) {
            System.out.println(" Your cart is currently empty.");
            return;
        }

        displayCartTable();

        System.out.println(" 1. Proceed to Checkout");
        System.out.println(" 2. Modify Item Quantity");
        System.out.println(" 3. Remove Item from Cart");
        System.out.println(" 4. Clear Entire Cart");
        System.out.println(" 0. Back to Customer Menu");
        System.out.print("\n Enter choice (0-4): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                checkoutCart();
                break;
            case "2":
                System.out.print("Enter Product ID to modify: ");
                String modId = scanner.nextLine().trim();
                K2703047_OrderItem toMod = null;
                for (K2703047_OrderItem item : cart) {
                    if (item.getProduct().getProductId().equalsIgnoreCase(modId)) {
                        toMod = item;
                        break;
                    }
                }
                if (toMod == null) {
                    printError("Item not in cart.");
                    return;
                }
                System.out.print("Enter new quantity (Available: " + toMod.getProduct().getStockQuantity() + "): ");
                try {
                    int newQty = Integer.parseInt(scanner.nextLine().trim());
                    if (newQty <= 0) {
                        cart.remove(toMod);
                        printSuccess("Item removed from cart.");
                    } else if (newQty > toMod.getProduct().getStockQuantity()) {
                        printError("Quantity exceeds available stock.");
                    } else {
                        toMod.setQuantity(newQty);
                        printSuccess("Quantity updated.");
                    }
                } catch (NumberFormatException e) {
                    printError("Invalid number.");
                }
                break;
            case "3":
                System.out.print("Enter Product ID to remove: ");
                String remId = scanner.nextLine().trim();
                boolean removed = cart.removeIf(item -> item.getProduct().getProductId().equalsIgnoreCase(remId));
                if (removed) {
                    printSuccess("Item removed.");
                } else {
                    printError("Item not found in cart.");
                }
                break;
            case "4":
                cart.clear();
                printSuccess("Shopping cart cleared.");
                break;
            case "0":
                break;
            default:
                printError("Invalid option.");
        }
    }

    private void checkoutCart() {
        printHeader("CHECKOUT & ORDER PLACEMENT");
        if (cart.isEmpty()) {
            printError("Your cart is empty! Add products before checking out.");
            return;
        }

        // Live preview of bill
        K2703047_BillBreakdown preview = K2703047_BillCalculator.calculateBill(cart);
        displayCartTable();
        System.out.printf(" Product Subtotal: LKR %,.2f\n", preview.getProductTotal());
        if (preview.isDiscountEligible()) {
            System.out.printf(" Category Discount (Order > LKR 10,000): - LKR %,.2f\n", preview.getTotalDiscount());
        }
        System.out.printf(" Estimated Delivery Fee: + LKR %,.2f\n", preview.getDeliveryFee());
        System.out.printf(" Estimated Category Tax: + LKR %,.2f\n", preview.getTotalTax());
        System.out.printf(" Estimated Final Payable: LKR %,.2f\n", preview.getFinalPayableAmount());
        System.out.println("------------------------------------------------------------------------");

        // Verify Category Minimum Order Value guidance
        String catMinWarning = K2703047_Validator.validateCategoryMinimumOrderValues(cart);
        if (catMinWarning != null) {
            System.out.println("\n [Notice on Minimum Order Values]: " + catMinWarning);
            System.out.print(" Do you wish to proceed anyway? (y/n): ");
            String proceed = scanner.nextLine().trim().toLowerCase();
            if (!proceed.equals("y") && !proceed.equals("yes")) {
                return;
            }
        }

        // Delivery Date selection & rule enforcement
        LocalDate orderDate = LocalDate.now();
        System.out.println("\n Today is: " + orderDate);
        System.out.println(" BUSINESS RULE: Orders for same-day delivery are NOT allowed.");
        System.out.print(" Enter Delivery Date (YYYY-MM-DD, e.g. " + orderDate.plusDays(1) + "): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate deliveryDate;
        try {
            deliveryDate = LocalDate.parse(dateStr);
            if (!K2703047_Validator.isValidDeliveryDate(orderDate, deliveryDate)) {
                printError("Order Rejected: Same-day delivery (" + deliveryDate + ") or past date is not allowed! " +
                        "Delivery date must be at least tomorrow (" + orderDate.plusDays(1) + ").");
                return;
            }
        } catch (DateTimeParseException e) {
            printError("Invalid date format! Please use YYYY-MM-DD format (e.g. 2026-12-15).");
            return;
        }

        // Delivery Time Slot selection
        System.out.println("\n Select Delivery Time Slot:");
        System.out.println("  1. Morning   : 09:00 AM - 12:00 PM");
        System.out.println("  2. Afternoon : 01:00 PM - 04:00 PM");
        System.out.println("  3. Evening   : 05:00 PM - 08:00 PM");
        System.out.print(" Select slot (1-3): ");
        String slotChoice = scanner.nextLine().trim();
        String timeSlot;
        switch (slotChoice) {
            case "1":
                timeSlot = "09:00 AM - 12:00 PM (Morning)";
                break;
            case "2":
                timeSlot = "01:00 PM - 04:00 PM (Afternoon)";
                break;
            case "3":
                timeSlot = "05:00 PM - 08:00 PM (Evening)";
                break;
            default:
                printError("Invalid time slot.");
                return;
        }

        System.out.print("\n Confirm and place this order? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (!confirm.equals("y") && !confirm.equals("yes")) {
            System.out.println("Order cancelled by user.");
            return;
        }

        try {
            K2703047_Order placedOrder = orderService.placeOrder(currentCustomer, cart, deliveryDate, timeSlot);
            cart.clear(); // Empty cart upon successful order
            printSuccess("ORDER PLACED SUCCESSFULLY! Order ID: " + placedOrder.getOrderId());
            System.out.println("\nGenerated Detailed Invoice:");
            System.out.println(placedOrder.getInvoice().generateFormattedInvoice());
        } catch (Exception e) {
            printError("Failed to place order: " + e.getMessage());
        }
    }

    private void viewCustomerOrderHistory() {
        printHeader("MY ORDER HISTORY");
        List<K2703047_Order> orders = orderService.getOrdersByCustomer(currentCustomer.getUserId());
        if (orders.isEmpty()) {
            System.out.println(" You have not placed any orders yet.");
            return;
        }

        System.out.printf(" %-10s | %-11s | %-12s | %-16s | %-5s | %-14s\n",
                "Order ID", "Order Date", "Delivery Date", "Status", "Items", "Final Amount");
        System.out.println("--------------------------------------------------------------------------------");
        for (K2703047_Order o : orders) {
            System.out.printf(" %-10s | %-11s | %-12s | %-16s | %5d | LKR %10.2f\n",
                    o.getOrderId(),
                    o.getOrderDate(),
                    o.getDeliveryDate(),
                    o.getStatus().getDisplayName(),
                    o.getTotalQuantity(),
                    o.getInvoice() != null ? o.getInvoice().getFinalPayableAmount() : o.getProductTotal());
        }
        System.out.println("--------------------------------------------------------------------------------");

        System.out.print("\nEnter Order ID to view complete detailed invoice (or Enter to go back): ");
        String viewId = scanner.nextLine().trim();
        if (!viewId.isEmpty()) {
            K2703047_Order selected = orderService.getOrderById(viewId);
            if (selected != null && selected.getCustomer().getUserId().equalsIgnoreCase(currentCustomer.getUserId())) {
                System.out.println(selected.getInvoice().generateFormattedInvoice());
            } else {
                printError("Order not found or not belonging to your account.");
            }
        }
    }

    private void cancelCustomerOrder() {
        printHeader("CANCEL ORDER");
        System.out.println("BUSINESS RULE: Customers can cancel orders ONLY before the status changes to 'Out for Delivery'.");
        System.out.print("Enter Order ID to cancel (e.g. ORD-1001): ");
        String ordId = scanner.nextLine().trim();

        K2703047_Order order = orderService.getOrderById(ordId);
        if (order == null || !order.getCustomer().getUserId().equalsIgnoreCase(currentCustomer.getUserId())) {
            printError("Order not found or access denied.");
            return;
        }

        if (!order.canBeCancelled()) {
            printError(String.format("Cancellation Denied: Order [%s] is currently '%s'. " +
                    "Orders can only be cancelled while in 'Placed' or 'Processing' state.",
                    order.getOrderId(), order.getStatus().getDisplayName()));
            return;
        }

        System.out.printf("Order found! Status: %s | Total: LKR %,.2f\n",
                order.getStatus().getDisplayName(), order.getInvoice().getFinalPayableAmount());
        System.out.print("Enter cancellation reason: ");
        String reason = scanner.nextLine().trim();

        System.out.print("Are you sure you want to cancel order " + ordId + "? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y") || confirm.equals("yes")) {
            String error = orderService.cancelOrder(ordId, reason);
            if (error == null) {
                printSuccess("Order " + ordId + " has been successfully CANCELLED. Product inventory restored.");
            } else {
                printError("Failed to cancel: " + error);
            }
        }
    }

    private void maintainCustomerAccount() {
        printHeader("MAINTAIN CUSTOMER ACCOUNT");
        System.out.println("Current Profile:");
        System.out.println(" " + currentCustomer.getProfileSummary());
        System.out.println("------------------------------------------------------------------------");
        System.out.println("Leave blank to keep existing value.\n");

        System.out.print("Update Full Name [" + currentCustomer.getFullName() + "]: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = currentCustomer.getFullName();

        System.out.print("Update Contact Phone [" + currentCustomer.getContactNumber() + "]: ");
        String phone = scanner.nextLine().trim();
        if (phone.isEmpty()) phone = currentCustomer.getContactNumber();

        System.out.print("Update Delivery Address [" + currentCustomer.getDeliveryAddress() + "]: ");
        String addr = scanner.nextLine().trim();
        if (addr.isEmpty()) addr = currentCustomer.getDeliveryAddress();

        System.out.print("Update Email Address [" + currentCustomer.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) email = currentCustomer.getEmail();

        String err = customerService.updateCustomerProfile(currentCustomer.getUserId(), name, phone, addr, email);
        if (err == null) {
            printSuccess("Profile updated successfully!");
        } else {
            printError("Profile update failed: " + err);
        }
    }

    // ==========================================
    // ADMINISTRATOR PORTAL
    // ==========================================

    private void handleAdminPortal() {
        boolean inAdmin = true;
        while (inAdmin) {
            printHeader("ADMINISTRATOR PORTAL");
            System.out.println(" 1. View Inventory by Category");
            System.out.println(" 2. Add New Product Record");
            System.out.println(" 3. Update Existing Product Record");
            System.out.println(" 4. Remove Product Record");
            System.out.println(" 5. Update Stock Quantities and Stock Status");
            System.out.println(" 6. View All Orders & Update Order Status");
            System.out.println(" 7. View Registered Customers");
            System.out.println(" 0. Return to Main Menu");
            System.out.print("\n Enter choice (0-7): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    viewInventoryByCategoryAdmin();
                    break;
                case "2":
                    addProductAdmin();
                    break;
                case "3":
                    updateProductAdmin();
                    break;
                case "4":
                    removeProductAdmin();
                    break;
                case "5":
                    updateStockAdmin();
                    break;
                case "6":
                    manageOrdersAdmin();
                    break;
                case "7":
                    viewRegisteredCustomersAdmin();
                    break;
                case "0":
                    inAdmin = false;
                    break;
                default:
                    printError("Invalid option.");
            }
        }
    }

    private void viewInventoryByCategoryAdmin() {
        printHeader("INVENTORY BY CATEGORY");
        Map<K2703047_Category, List<K2703047_Product>> map = productService.getInventoryGroupedByCategory();

        for (Map.Entry<K2703047_Category, List<K2703047_Product>> entry : map.entrySet()) {
            K2703047_Category cat = entry.getKey();
            List<K2703047_Product> list = entry.getValue();
            System.out.println("\n>>> CATEGORY: " + cat.getDisplayName().toUpperCase() +
                    " (Delivery Fee: LKR " + cat.getDeliveryFee() +
                    " | Min Order: LKR " + cat.getMinimumOrderValue() +
                    " | Discount: " + (cat.getDiscountRate() * 100) + "%" +
                    " | Tax: " + (cat.getTaxRate() * 100) + "%)");
            displayProductTable(list);
        }
    }

    private void addProductAdmin() {
        printHeader("ADD NEW PRODUCT RECORD");
        System.out.print("Product ID (e.g. PRD-V06): ");
        String id = scanner.nextLine().trim();

        System.out.print("Product Name: ");
        String name = scanner.nextLine().trim();

        System.out.println("Select Category:");
        System.out.println(" 1. Vegetables");
        System.out.println(" 2. Fruits");
        System.out.println(" 3. Dairy");
        System.out.println(" 4. Household Essentials");
        System.out.print("Choice (1-4): ");
        String catOpt = scanner.nextLine().trim();
        K2703047_Category cat;
        switch (catOpt) {
            case "1": cat = K2703047_Category.VEGETABLES; break;
            case "2": cat = K2703047_Category.FRUITS; break;
            case "3": cat = K2703047_Category.DAIRY; break;
            case "4": cat = K2703047_Category.HOUSEHOLD_ESSENTIALS; break;
            default:
                printError("Invalid category selected.");
                return;
        }

        System.out.print("Unit Price (LKR): ");
        double price;
        try {
            price = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            printError("Invalid price.");
            return;
        }

        System.out.print("Initial Stock Quantity: ");
        int qty;
        try {
            qty = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            printError("Invalid quantity.");
            return;
        }

        System.out.print("Unit of Measure (e.g. kg, pack, bottle): ");
        String unit = scanner.nextLine().trim();

        String err = productService.addProduct(id, name, cat, price, qty, unit);
        if (err == null) {
            printSuccess("Product '" + name + "' added successfully!");
        } else {
            printError("Failed to add product: " + err);
        }
    }

    private void updateProductAdmin() {
        printHeader("UPDATE PRODUCT RECORD");
        System.out.print("Enter Product ID to update: ");
        String id = scanner.nextLine().trim();
        K2703047_Product p = productService.getProductById(id);
        if (p == null) {
            printError("Product not found.");
            return;
        }

        System.out.println("Current details: " + p);
        System.out.println("Leave blank to keep existing values.\n");

        System.out.print("New Name [" + p.getProductName() + "]: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = p.getProductName();

        System.out.print("New Unit Price [" + p.getUnitPrice() + "]: ");
        String priceStr = scanner.nextLine().trim();
        double price = priceStr.isEmpty() ? p.getUnitPrice() : Double.parseDouble(priceStr);

        System.out.print("New Stock Quantity [" + p.getStockQuantity() + "]: ");
        String qtyStr = scanner.nextLine().trim();
        int qty = qtyStr.isEmpty() ? p.getStockQuantity() : Integer.parseInt(qtyStr);

        System.out.print("New Unit of Measure [" + p.getUnitOfMeasure() + "]: ");
        String unit = scanner.nextLine().trim();
        if (unit.isEmpty()) unit = p.getUnitOfMeasure();

        String err = productService.updateProduct(id, name, p.getCategory(), price, qty, null, unit);
        if (err == null) {
            printSuccess("Product updated successfully!");
        } else {
            printError("Update failed: " + err);
        }
    }

    private void removeProductAdmin() {
        printHeader("REMOVE PRODUCT RECORD");
        System.out.print("Enter Product ID to remove: ");
        String id = scanner.nextLine().trim();
        K2703047_Product p = productService.getProductById(id);
        if (p == null) {
            printError("Product not found.");
            return;
        }

        System.out.println("Are you sure you want to remove '" + p.getProductName() + "' (" + id + ")? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean removed = productService.removeProduct(id);
            if (removed) {
                printSuccess("Product removed successfully.");
            } else {
                printError("Could not remove product.");
            }
        }
    }

    private void updateStockAdmin() {
        printHeader("UPDATE STOCK QUANTITIES AND STATUS");
        System.out.print("Enter Product ID: ");
        String id = scanner.nextLine().trim();
        K2703047_Product p = productService.getProductById(id);
        if (p == null) {
            printError("Product not found.");
            return;
        }

        System.out.printf("Product: %s | Current Qty: %d | Status: %s\n",
                p.getProductName(), p.getStockQuantity(), p.getStockStatus().getDisplayName());

        System.out.print("Enter new Stock Quantity: ");
        try {
            int newQty = Integer.parseInt(scanner.nextLine().trim());
            System.out.println("Select Stock Status Option:");
            System.out.println(" 1. Auto-evaluate based on quantity (0=Out of Stock, 1-10=Low Stock, >10=In Stock)");
            System.out.println(" 2. Explicitly set to In Stock");
            System.out.println(" 3. Explicitly set to Low Stock");
            System.out.println(" 4. Explicitly set to Out of Stock");
            System.out.print("Choice (1-4): ");
            String opt = scanner.nextLine().trim();

            K2703047_StockStatus status = null;
            switch (opt) {
                case "2": status = K2703047_StockStatus.IN_STOCK; break;
                case "3": status = K2703047_StockStatus.LOW_STOCK; break;
                case "4": status = K2703047_StockStatus.OUT_OF_STOCK; break;
                default: status = K2703047_StockStatus.evaluateStatus(newQty); break;
            }

            boolean ok = productService.updateStockQuantityAndStatus(id, newQty, status);
            if (ok) {
                printSuccess(String.format("Stock updated! Qty: %d, Status: %s", newQty, status.getDisplayName()));
            } else {
                printError("Stock update failed.");
            }
        } catch (NumberFormatException e) {
            printError("Invalid quantity input.");
        }
    }

    private void manageOrdersAdmin() {
        printHeader("ORDER LIFECYCLE MANAGEMENT");
        List<K2703047_Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println(" No orders exist in the system yet.");
            return;
        }

        System.out.printf(" %-10s | %-16s | %-11s | %-12s | %-16s | %-14s\n",
                "Order ID", "Customer", "Order Date", "Delivery Date", "Status", "Payable Total");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (K2703047_Order o : orders) {
            System.out.printf(" %-10s | %-16s | %-11s | %-12s | %-16s | LKR %10.2f\n",
                    o.getOrderId(),
                    truncate(o.getCustomer().getFullName(), 16),
                    o.getOrderDate(),
                    o.getDeliveryDate(),
                    o.getStatus().getDisplayName(),
                    o.getInvoice() != null ? o.getInvoice().getFinalPayableAmount() : o.getProductTotal());
        }
        System.out.println("-----------------------------------------------------------------------------------------");

        System.out.print("\nEnter Order ID to change status (or Enter to go back): ");
        String ordId = scanner.nextLine().trim();
        if (ordId.isEmpty()) return;

        K2703047_Order order = orderService.getOrderById(ordId);
        if (order == null) {
            printError("Order not found.");
            return;
        }

        System.out.println("Current Status: " + order.getStatus().getDisplayName());
        System.out.println("Select New Status:");
        System.out.println(" 1. Processing");
        System.out.println(" 2. Out for Delivery");
        System.out.println(" 3. Delivered");
        System.out.println(" 4. Cancel Order");
        System.out.print("Choice (1-4): ");
        String stChoice = scanner.nextLine().trim();

        K2703047_OrderStatus newStatus = null;
        switch (stChoice) {
            case "1": newStatus = K2703047_OrderStatus.PROCESSING; break;
            case "2": newStatus = K2703047_OrderStatus.OUT_FOR_DELIVERY; break;
            case "3": newStatus = K2703047_OrderStatus.DELIVERED; break;
            case "4":
                System.out.print("Enter cancellation reason: ");
                String r = scanner.nextLine().trim();
                String err = orderService.cancelOrder(ordId, r);
                if (err == null) {
                    printSuccess("Order cancelled and inventory replenished.");
                } else {
                    printError(err);
                }
                return;
            default:
                printError("Invalid selection.");
                return;
        }

        String err = orderService.updateOrderStatus(ordId, newStatus);
        if (err == null) {
            printSuccess("Order status updated to: " + newStatus.getDisplayName());
        } else {
            printError("Failed: " + err);
        }
    }

    private void viewRegisteredCustomersAdmin() {
        printHeader("REGISTERED CUSTOMERS");
        List<K2703047_Customer> customers = customerService.getAllCustomers();
        System.out.printf(" %-10s | %-14s | %-20s | %-12s | %-22s\n",
                "Cust ID", "NIC", "Full Name", "Phone", "Email");
        System.out.println("-------------------------------------------------------------------------------------");
        for (K2703047_Customer c : customers) {
            System.out.printf(" %-10s | %-14s | %-20s | %-12s | %-22s\n",
                    c.getUserId(), c.getNic(), truncate(c.getFullName(), 20), c.getContactNumber(), truncate(c.getEmail(), 22));
        }
    }

    private void displayBusinessRules() {
        printHeader("FRESHMART CASE STUDY & BUSINESS RULES SUMMARY");
        System.out.println("CATEGORY PARAMETERS (Table 1):");
        System.out.println(" + Vegetables          : Delivery Fee = LKR 300 | Min Order = LKR 2,000 | Discount = 5%  | Tax = 5%");
        System.out.println(" + Fruits              : Delivery Fee = LKR 350 | Min Order = LKR 2,500 | Discount = 5%  | Tax = 5%");
        System.out.println(" + Dairy               : Delivery Fee = LKR 400 | Min Order = LKR 3,000 | Discount = 8%  | Tax = 8%");
        System.out.println(" + Household Essentials: Delivery Fee = LKR 500 | Min Order = LKR 4,000 | Discount = 10% | Tax = 10%");
        System.out.println("\nCORE BUSINESS CONSTRAINTS:");
        System.out.println(" 1. Order Eligibility    : Can ONLY be placed if ALL selected products are In Stock.");
        System.out.println(" 2. Order Contents       : Orders must contain at least one product.");
        System.out.println(" 3. Delivery Scheduling  : Customers must select delivery date and time slot.");
        System.out.println(" 4. Same-Day Delivery    : Strictly NOT allowed (delivery date must be > today).");
        System.out.println(" 5. Order Cancellation   : Can cancel ONLY before status changes to 'Out for Delivery'.");
        System.out.println(" 6. Discount Threshold   : Order product value > LKR 10,000 earns category discount.");
        System.out.println(" 7. 5-Step Bill Engine   : Total -> Category Discount -> Delivery Fee -> Tax -> Final.");
        System.out.println("------------------------------------------------------------------------");
    }

    // Helper table displayers
    private void displayProductTable(List<K2703047_Product> list) {
        if (list == null || list.isEmpty()) {
            System.out.println(" No products to display.");
            return;
        }

        System.out.printf(" %-8s | %-30s | %-16s | %10s | %6s | %-13s\n",
                "ID", "Product Name", "Category", "Price(LKR)", "Stock", "Status");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (K2703047_Product p : list) {
            System.out.printf(" %-8s | %-30s | %-16s | %10.2f | %6d | %-13s\n",
                    p.getProductId(),
                    truncate(p.getProductName(), 30),
                    truncate(p.getCategory().getDisplayName(), 16),
                    p.getUnitPrice(),
                    p.getStockQuantity(),
                    p.getStockStatus().getDisplayName());
        }
        System.out.println("---------------------------------------------------------------------------------------------");
    }

    private void displayCartTable() {
        System.out.printf(" %-8s | %-28s | %-16s | %10s | %4s | %12s\n",
                "Prod ID", "Product Name", "Category", "Unit Price", "Qty", "Subtotal");
        System.out.println("-----------------------------------------------------------------------------------------");
        double sum = 0.0;
        for (K2703047_OrderItem item : cart) {
            K2703047_Product p = item.getProduct();
            System.out.printf(" %-8s | %-28s | %-16s | %10.2f | %4d | %12.2f\n",
                    p.getProductId(),
                    truncate(p.getProductName(), 28),
                    truncate(p.getCategory().getDisplayName(), 16),
                    item.getUnitPrice(),
                    item.getQuantity(),
                    item.getSubtotal());
            sum += item.getSubtotal();
        }
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf(" Subtotal (%d items): LKR %,.2f\n", cart.size(), sum);
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    private void printHeader(String title) {
        System.out.println("\n========================================================================");
        System.out.println(" " + title);
        System.out.println("========================================================================");
    }

    private void printSuccess(String msg) {
        System.out.println("\n [SUCCESS] " + msg);
    }

    private void printError(String msg) {
        System.out.println("\n [ERROR] " + msg);
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
