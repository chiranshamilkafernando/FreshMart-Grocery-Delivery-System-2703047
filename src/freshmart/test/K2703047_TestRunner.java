package freshmart.test;

import freshmart.algorithm.K2703047_BillCalculator;
import freshmart.algorithm.K2703047_SearchAlgorithm;
import freshmart.algorithm.K2703047_SortAlgorithm;
import freshmart.algorithm.K2703047_Validator;
import freshmart.datastructure.K2703047_CustomLinkedList;
import freshmart.datastructure.K2703047_OrderQueue;
import freshmart.model.*;
import freshmart.repository.K2703047_CustomerRepository;
import freshmart.repository.K2703047_OrderRepository;
import freshmart.repository.K2703047_ProductRepository;
import freshmart.service.K2703047_CustomerService;
import freshmart.service.K2703047_OrderService;
import freshmart.service.K2703047_ProductService;

import java.io.File;
import java.time.LocalDate;
import java.util.*;

/**
 * Automated Test Runner and Test Suite for the FreshMart Grocery Delivery System.
 * Executes a comprehensive battery of unit, boundary, and invalid integration tests
 * without requiring external testing framework jars.
 *
 * @author Student ID: 2703047
 */
public class K2703047_TestRunner {

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;
    private static final List<String> failureDetails = new ArrayList<>();

    public static void main(String[] args) {
        runAllTests();
    }

    public static void runAllTests() {
        totalTests = 0;
        passedTests = 0;
        failedTests = 0;
        failureDetails.clear();

        System.out.println("========================================================================");
        System.out.println("            FRESHMART AUTOMATED TEST SUITE - CI6115                     ");
        System.out.println("                   Student ID: 2703047                                  ");
        System.out.println("========================================================================");

        testStockStatusEvaluation();
        testProductEntityAndStockDeduction();
        testCustomLinkedList();
        testOrderQueueFIFO();
        testSortAlgorithmMergeSort();
        testSearchAlgorithmBinaryAndLinear();
        testCustomerValidation();
        testDeliveryDateValidation();
        testBillingStep1ProductTotal();
        testBillingStep2DiscountEligibilityBoundary();
        testBillingStep3DeliveryFeeSelection();
        testBillingStep4And5FinalPayableAmount();
        testOrderPlacementRules();
        testOrderCancellationRulesAndStockRestoration();

        System.out.println("\n========================================================================");
        System.out.println("                           TEST SUMMARY REPORT                          ");
        System.out.println("========================================================================");
        System.out.printf(" Total Test Cases Executed : %d\n", totalTests);
        System.out.printf(" Tests Passed              : %d (%.1f%%)\n", passedTests, (totalTests > 0 ? (passedTests * 100.0 / totalTests) : 0));
        System.out.printf(" Tests Failed              : %d\n", failedTests);
        System.out.println("========================================================================");

        if (failedTests > 0) {
            System.out.println("\nFAILED TEST DETAILS:");
            for (String detail : failureDetails) {
                System.out.println(" - " + detail);
            }
        } else {
            System.out.println(" ALL TEST CASES PASSED SUCCESSFULLY (100% SUCCESS RATE)!");
        }
    }

    // ==========================================
    // 1. PRODUCT & STOCK STATUS TESTS
    // ==========================================

    private static void testStockStatusEvaluation() {
        printCategoryHeader("1. Stock Status Boundary Tests");

        // Normal: > 10 items -> IN_STOCK
        assertEqual("TC-STK-01", "StockStatus for qty 25",
                K2703047_StockStatus.IN_STOCK, K2703047_StockStatus.evaluateStatus(25));

        // Boundary: 11 items -> IN_STOCK
        assertEqual("TC-STK-02", "StockStatus boundary qty 11",
                K2703047_StockStatus.IN_STOCK, K2703047_StockStatus.evaluateStatus(11));

        // Boundary: 10 items -> LOW_STOCK
        assertEqual("TC-STK-03", "StockStatus boundary qty 10",
                K2703047_StockStatus.LOW_STOCK, K2703047_StockStatus.evaluateStatus(10));

        // Boundary: 1 item -> LOW_STOCK
        assertEqual("TC-STK-04", "StockStatus boundary qty 1",
                K2703047_StockStatus.LOW_STOCK, K2703047_StockStatus.evaluateStatus(1));

        // Boundary: 0 items -> OUT_OF_STOCK
        assertEqual("TC-STK-05", "StockStatus boundary qty 0",
                K2703047_StockStatus.OUT_OF_STOCK, K2703047_StockStatus.evaluateStatus(0));

        // Invalid: negative quantity -> OUT_OF_STOCK
        assertEqual("TC-STK-06", "StockStatus negative qty -5",
                K2703047_StockStatus.OUT_OF_STOCK, K2703047_StockStatus.evaluateStatus(-5));
    }

    private static void testProductEntityAndStockDeduction() {
        printCategoryHeader("2. Product Entity & Stock Management Tests");

        K2703047_Product p = new K2703047_Product("TEST-01", "Test Apples", K2703047_Category.FRUITS, 500.0, 20, "kg");
        assertTrue("TC-PRD-01", "Product initial status is IN_STOCK", p.isAvailableForOrder());

        // Deduct 5 units
        boolean ok = p.deductStock(5);
        assertTrue("TC-PRD-02", "Deduct stock 5 units success", ok);
        assertEqual("TC-PRD-03", "Remaining stock is 15", 15, p.getStockQuantity());

        // Deduct 10 units -> drops to 5 (LOW_STOCK)
        p.deductStock(10);
        assertEqual("TC-PRD-04", "Remaining stock is 5", 5, p.getStockQuantity());
        assertEqual("TC-PRD-05", "Status transitions to LOW_STOCK", K2703047_StockStatus.LOW_STOCK, p.getStockStatus());
        assertFalse("TC-PRD-06", "Low stock is not available for placing order", p.isAvailableForOrder());

        // Invalid deduction: deduct more than available
        boolean failDeduct = p.deductStock(10);
        assertFalse("TC-PRD-07", "Deducting more than available stock is rejected", failDeduct);

        // Restore stock by 10 units -> back to 15 (IN_STOCK)
        p.restoreStock(10);
        assertEqual("TC-PRD-08", "Restored stock is 15", 15, p.getStockQuantity());
        assertEqual("TC-PRD-09", "Status transitions back to IN_STOCK", K2703047_StockStatus.IN_STOCK, p.getStockStatus());
    }

    // ==========================================
    // 2. DATA STRUCTURE TESTS
    // ==========================================

    private static void testCustomLinkedList() {
        printCategoryHeader("3. Custom Data Structure: Custom LinkedList Tests");

        K2703047_CustomLinkedList<String> list = new K2703047_CustomLinkedList<>();
        assertTrue("TC-DS-01", "Initial list is empty", list.isEmpty());
        assertEqual("TC-DS-02", "Initial size is 0", 0, list.size());

        list.add("Carrots");
        list.add("Bananas");
        list.add("Milk");
        assertEqual("TC-DS-03", "Size after 3 adds is 3", 3, list.size());
        assertEqual("TC-DS-04", "Element at index 0 is Carrots", "Carrots", list.get(0));
        assertEqual("TC-DS-05", "Element at index 2 is Milk", "Milk", list.get(2));

        list.addFirst("Apples");
        assertEqual("TC-DS-06", "addFirst puts Apples at index 0", "Apples", list.get(0));
        assertEqual("TC-DS-07", "Size is now 4", 4, list.size());

        boolean removed = list.remove("Bananas");
        assertTrue("TC-DS-08", "remove existing element returns true", removed);
        assertEqual("TC-DS-09", "Size after removal is 3", 3, list.size());

        boolean removeNonExisting = list.remove("NonExistentItem");
        assertFalse("TC-DS-10", "remove non-existing element returns false", removeNonExisting);
    }

    private static void testOrderQueueFIFO() {
        printCategoryHeader("4. Custom Data Structure: FIFO Order Queue Tests");

        K2703047_OrderQueue queue = new K2703047_OrderQueue();
        assertTrue("TC-Q-01", "Queue initially empty", queue.isEmpty());

        K2703047_Customer dummy = new K2703047_Customer("C1", "123456789V", "Test Cust", "0711111111", "Colombo", "a@b.com");
        K2703047_Order o1 = new K2703047_Order("ORD-01", dummy, new ArrayList<>(), LocalDate.now(), LocalDate.now().plusDays(1), "Morning");
        K2703047_Order o2 = new K2703047_Order("ORD-02", dummy, new ArrayList<>(), LocalDate.now(), LocalDate.now().plusDays(1), "Afternoon");

        queue.enqueue(o1);
        queue.enqueue(o2);
        assertEqual("TC-Q-02", "Queue size is 2", 2, queue.size());
        assertEqual("TC-Q-03", "Peek returns ORD-01 without removing", "ORD-01", queue.peek().getOrderId());

        K2703047_Order dequeued1 = queue.dequeue();
        assertEqual("TC-Q-04", "First dequeued is ORD-01 (FIFO order)", "ORD-01", dequeued1.getOrderId());
        assertEqual("TC-Q-05", "Queue size is 1 after dequeue", 1, queue.size());

        K2703047_Order dequeued2 = queue.dequeue();
        assertEqual("TC-Q-06", "Second dequeued is ORD-02", "ORD-02", dequeued2.getOrderId());
        assertTrue("TC-Q-07", "Queue is empty after dequeuing all", queue.isEmpty());
    }

    // ==========================================
    // 3. ALGORITHM TESTS (SORTING & SEARCHING)
    // ==========================================

    private static void testSortAlgorithmMergeSort() {
        printCategoryHeader("5. Algorithm: Merge Sort Tests");

        List<K2703047_Product> list = new ArrayList<>();
        list.add(new K2703047_Product("PRD-03", "Pineapple", K2703047_Category.FRUITS, 450.0, 20, "unit"));
        list.add(new K2703047_Product("PRD-01", "Carrots", K2703047_Category.VEGETABLES, 320.0, 50, "kg"));
        list.add(new K2703047_Product("PRD-04", "Cheese", K2703047_Category.DAIRY, 1150.0, 15, "box"));
        list.add(new K2703047_Product("PRD-02", "Bananas", K2703047_Category.FRUITS, 280.0, 60, "kg"));

        // Sort by ID
        List<K2703047_Product> sortedById = K2703047_SortAlgorithm.mergeSort(list, K2703047_SortAlgorithm.BY_ID);
        assertEqual("TC-SRT-01", "First item sorted by ID is PRD-01", "PRD-01", sortedById.get(0).getProductId());
        assertEqual("TC-SRT-02", "Last item sorted by ID is PRD-04", "PRD-04", sortedById.get(3).getProductId());

        // Sort by Price Ascending
        List<K2703047_Product> sortedByPrice = K2703047_SortAlgorithm.mergeSort(list, K2703047_SortAlgorithm.BY_PRICE_ASC);
        assertEqual("TC-SRT-03", "Cheapest product is Bananas (LKR 280)", "PRD-02", sortedByPrice.get(0).getProductId());
        assertEqual("TC-SRT-04", "Most expensive product is Cheese (LKR 1150)", "PRD-04", sortedByPrice.get(3).getProductId());
    }

    private static void testSearchAlgorithmBinaryAndLinear() {
        printCategoryHeader("6. Algorithm: Binary Search & Linear Search Tests");

        List<K2703047_Product> list = new ArrayList<>();
        list.add(new K2703047_Product("PRD-A01", "Carrots", K2703047_Category.VEGETABLES, 320.0, 50, "kg"));
        list.add(new K2703047_Product("PRD-B02", "Apples", K2703047_Category.FRUITS, 950.0, 30, "pack"));
        list.add(new K2703047_Product("PRD-C03", "Butter", K2703047_Category.DAIRY, 920.0, 20, "pack"));
        list.add(new K2703047_Product("PRD-D04", "Detergent", K2703047_Category.HOUSEHOLD_ESSENTIALS, 980.0, 40, "pack"));

        // Binary Search Normal: find existing middle element
        K2703047_Product found = K2703047_SearchAlgorithm.binarySearchById(list, "PRD-B02");
        assertNotNull("TC-SCH-01", "Binary search finds PRD-B02", found);
        assertEqual("TC-SCH-02", "Found item name is Apples", "Apples", found.getProductName());

        // Binary Search Boundary: first element
        K2703047_Product first = K2703047_SearchAlgorithm.binarySearchById(list, "PRD-A01");
        assertNotNull("TC-SCH-03", "Binary search finds first element PRD-A01", first);

        // Binary Search Boundary: last element
        K2703047_Product last = K2703047_SearchAlgorithm.binarySearchById(list, "PRD-D04");
        assertNotNull("TC-SCH-04", "Binary search finds last element PRD-D04", last);

        // Binary Search Invalid: non-existing element
        K2703047_Product notFound = K2703047_SearchAlgorithm.binarySearchById(list, "PRD-Z99");
        assertNull("TC-SCH-05", "Binary search returns null for non-existent ID", notFound);

        // Linear Search: Substring match
        List<K2703047_Product> linMatch = K2703047_SearchAlgorithm.searchByNameOrId(list, "ter");
        assertEqual("TC-SCH-06", "Linear search finds 2 items containing 'ter' (Butter, Detergent)", 2, linMatch.size());

        // Linear Search: Case-insensitive
        List<K2703047_Product> caseMatch = K2703047_SearchAlgorithm.searchByNameOrId(list, "CARROTS");
        assertEqual("TC-SCH-07", "Linear search is case-insensitive", 1, caseMatch.size());
    }

    // ==========================================
    // 4. VALIDATION TESTS
    // ==========================================

    private static void testCustomerValidation() {
        printCategoryHeader("7. Customer Input Validation Tests");

        // Old NIC format (9 digits + V/X)
        assertTrue("TC-VAL-01", "Old NIC valid format (123456789V)", K2703047_Validator.isValidNIC("123456789V"));
        assertTrue("TC-VAL-02", "Old NIC valid format lowercase (123456789x)", K2703047_Validator.isValidNIC("123456789x"));

        // New NIC format (12 digits)
        assertTrue("TC-VAL-03", "New NIC valid format (199512345678)", K2703047_Validator.isValidNIC("199512345678"));

        // Invalid NIC formats
        assertFalse("TC-VAL-04", "NIC invalid: 8 digits only", K2703047_Validator.isValidNIC("12345678V"));
        assertFalse("TC-VAL-05", "NIC invalid: 10 digits without letter", K2703047_Validator.isValidNIC("1234567890"));
        assertFalse("TC-VAL-06", "NIC invalid: random text", K2703047_Validator.isValidNIC("ABCDEFGHIJK"));

        // Phone validation
        assertTrue("TC-VAL-07", "Phone valid: 0771234567", K2703047_Validator.isValidPhone("0771234567"));
        assertTrue("TC-VAL-08", "Phone valid international: +94771234567", K2703047_Validator.isValidPhone("+94771234567"));
        assertFalse("TC-VAL-09", "Phone invalid: too short (12345)", K2703047_Validator.isValidPhone("12345"));
        assertFalse("TC-VAL-10", "Phone invalid: alphabetic characters", K2703047_Validator.isValidPhone("07712345AB"));

        // Email validation
        assertTrue("TC-VAL-11", "Email valid: user@example.com", K2703047_Validator.isValidEmail("user@example.com"));
        assertFalse("TC-VAL-12", "Email invalid: missing @", K2703047_Validator.isValidEmail("userexample.com"));
        assertFalse("TC-VAL-13", "Email invalid: missing domain extension", K2703047_Validator.isValidEmail("user@example"));
    }

    private static void testDeliveryDateValidation() {
        printCategoryHeader("8. Delivery Date Business Rule Tests");

        LocalDate today = LocalDate.now();

        // Business Rule: Same-day delivery is NOT allowed
        assertFalse("TC-DAT-01", "Same-day delivery rejected", K2703047_Validator.isValidDeliveryDate(today, today));

        // Business Rule: Past delivery date is NOT allowed
        assertFalse("TC-DAT-02", "Past delivery date rejected", K2703047_Validator.isValidDeliveryDate(today, today.minusDays(1)));

        // Business Rule: Tomorrow is accepted
        assertTrue("TC-DAT-03", "Tomorrow delivery date accepted", K2703047_Validator.isValidDeliveryDate(today, today.plusDays(1)));

        // Future date is accepted
        assertTrue("TC-DAT-04", "Future date (today+5) accepted", K2703047_Validator.isValidDeliveryDate(today, today.plusDays(5)));
    }

    // ==========================================
    // 5. BILLING ENGINE 5-STEP TESTS
    // ==========================================

    private static void testBillingStep1ProductTotal() {
        printCategoryHeader("9. Bill Calculation: Step 1 Product Total");

        K2703047_Product carrots = new K2703047_Product("P1", "Carrots", K2703047_Category.VEGETABLES, 300.0, 50, "kg");
        K2703047_Product apples = new K2703047_Product("P2", "Apples", K2703047_Category.FRUITS, 500.0, 50, "kg");

        List<K2703047_OrderItem> items = new ArrayList<>();
        items.add(new K2703047_OrderItem(carrots, 3)); // 3 x 300 = 900
        items.add(new K2703047_OrderItem(apples, 2));  // 2 x 500 = 1000

        K2703047_BillBreakdown bill = K2703047_BillCalculator.calculateBill(items);
        assertEqual("TC-BIL-01", "Product Total = 1900.00 (900+1000)", 1900.0, bill.getProductTotal());
    }

    private static void testBillingStep2DiscountEligibilityBoundary() {
        printCategoryHeader("10. Bill Calculation: Step 2 Discount Threshold Boundary Tests");

        K2703047_Product cheese = new K2703047_Product("P1", "Cheese", K2703047_Category.DAIRY, 1000.0, 50, "pack");

        // Boundary: Order value exactly LKR 10,000 -> Rule says: EXCEEDS 10,000.
        // Therefore, exactly 10,000 does NOT receive discount.
        List<K2703047_OrderItem> exact10k = new ArrayList<>();
        exact10k.add(new K2703047_OrderItem(cheese, 10)); // 10 x 1000 = 10,000
        K2703047_BillBreakdown bill10k = K2703047_BillCalculator.calculateBill(exact10k);
        assertFalse("TC-BIL-02", "Order exactly 10,000 is NOT eligible for discount", bill10k.isDiscountEligible());
        assertEqual("TC-BIL-03", "Total discount for 10,000 is 0.00", 0.0, bill10k.getTotalDiscount());

        // Boundary: Order value LKR 10,001 (exceeds 10,000) -> Eligible!
        // Dairy discount rate = 8%
        List<K2703047_OrderItem> above10k = new ArrayList<>();
        above10k.add(new K2703047_OrderItem(cheese, 11)); // 11 x 1000 = 11,000
        K2703047_BillBreakdown bill11k = K2703047_BillCalculator.calculateBill(above10k);
        assertTrue("TC-BIL-04", "Order 11,000 is eligible for discount", bill11k.isDiscountEligible());
        assertEqual("TC-BIL-05", "Dairy discount is 8% of 11,000 = 880.00", 880.0, bill11k.getTotalDiscount());
    }

    private static void testBillingStep3DeliveryFeeSelection() {
        printCategoryHeader("11. Bill Calculation: Step 3 Delivery Fee Selection");

        // Category fees: Vegetables = 300, Fruits = 350, Dairy = 400, Household = 500
        K2703047_Product veg = new K2703047_Product("P1", "Carrots", K2703047_Category.VEGETABLES, 100.0, 50, "kg");
        K2703047_Product hh = new K2703047_Product("P2", "Floor Cleaner", K2703047_Category.HOUSEHOLD_ESSENTIALS, 1000.0, 50, "bottle");

        // Order with only vegetables
        List<K2703047_OrderItem> vegOnly = Collections.singletonList(new K2703047_OrderItem(veg, 2));
        K2703047_BillBreakdown vegBill = K2703047_BillCalculator.calculateBill(vegOnly);
        assertEqual("TC-BIL-06", "Vegetables only delivery fee is LKR 300", 300.0, vegBill.getDeliveryFee());

        // Order with vegetables and household essentials -> max fee is Household = 500
        List<K2703047_OrderItem> multi = new ArrayList<>();
        multi.add(new K2703047_OrderItem(veg, 2));
        multi.add(new K2703047_OrderItem(hh, 1));
        K2703047_BillBreakdown multiBill = K2703047_BillCalculator.calculateBill(multi);
        assertEqual("TC-BIL-07", "Multi-category delivery fee is max fee (LKR 500)", 500.0, multiBill.getDeliveryFee());
    }

    private static void testBillingStep4And5FinalPayableAmount() {
        printCategoryHeader("12. Bill Calculation: Step 4 Tax & Step 5 Final Payable Amount");

        // Order: Vegetables subtotal = 4000 (Rate 5% tax, 5% disc)
        // Order: Household subtotal  = 8000 (Rate 10% tax, 10% disc)
        // Total Product = 12,000 (> 10,000 -> eligible for discount!)
        // Veg discount = 4,000 * 0.05 = 200.0
        // HH discount  = 8,000 * 0.10 = 800.0
        // Total discount = 1,000.0
        // Delivery fee = max(300, 500) = 500.0
        // Veg net taxable = 4,000 - 200 = 3,800 -> Tax 5% = 190.0
        // HH net taxable  = 8,000 - 800 = 7,200 -> Tax 10% = 720.0
        // Total Tax = 190 + 720 = 910.0
        // Final Payable = (12,000 - 1,000) + 500 + 910 = 11,000 + 500 + 910 = 12,410.00
        K2703047_Product veg = new K2703047_Product("P1", "Carrots", K2703047_Category.VEGETABLES, 1000.0, 50, "kg");
        K2703047_Product hh = new K2703047_Product("P2", "Detergent", K2703047_Category.HOUSEHOLD_ESSENTIALS, 2000.0, 50, "pack");

        List<K2703047_OrderItem> items = new ArrayList<>();
        items.add(new K2703047_OrderItem(veg, 4));
        items.add(new K2703047_OrderItem(hh, 4));

        K2703047_BillBreakdown bill = K2703047_BillCalculator.calculateBill(items);
        assertEqual("TC-BIL-08", "Product Total is 12,000.00", 12000.0, bill.getProductTotal());
        assertEqual("TC-BIL-09", "Total Category Discount is 1,000.00", 1000.0, bill.getTotalDiscount());
        assertEqual("TC-BIL-10", "Delivery Fee is 500.00", 500.0, bill.getDeliveryFee());
        assertEqual("TC-BIL-11", "Total Category Tax is 910.00", 910.0, bill.getTotalTax());
        assertEqual("TC-BIL-12", "Final Payable Amount is exactly 12,410.00", 12410.0, bill.getFinalPayableAmount());
    }

    // ==========================================
    // 6. ORDER INTEGRATION & CANCELLATION TESTS
    // ==========================================

    private static void testOrderPlacementRules() {
        printCategoryHeader("13. Order Placement Business Rules Tests");

        File testProdFile = new File("data/test_products.txt");
        File testCustFile = new File("data/test_customers.txt");
        File testOrdFile = new File("data/test_orders.dat");
        testProdFile.delete(); testCustFile.delete(); testOrdFile.delete();

        K2703047_ProductRepository prodRepo = new K2703047_ProductRepository(testProdFile);
        K2703047_CustomerRepository custRepo = new K2703047_CustomerRepository(testCustFile);
        K2703047_OrderRepository ordRepo = new K2703047_OrderRepository(testOrdFile);

        K2703047_ProductService ps = new K2703047_ProductService(prodRepo);
        K2703047_CustomerService cs = new K2703047_CustomerService(custRepo);
        K2703047_OrderService os = new K2703047_OrderService(ordRepo, ps);

        K2703047_Customer customer = cs.getAllCustomers().get(0);
        K2703047_Product inStockProd = ps.getProductById("PRD-V01"); // Carrots, 50 in stock

        // Rule: Orders for same-day delivery are not allowed
        try {
            List<K2703047_OrderItem> items = Collections.singletonList(new K2703047_OrderItem(inStockProd, 2));
            os.placeOrder(customer, items, LocalDate.now(), "Morning");
            fail("TC-ORD-01", "Same-day delivery was not rejected");
        } catch (IllegalArgumentException e) {
            pass("TC-ORD-01", "Same-day delivery rejected as required: " + e.getMessage());
        }

        // Rule: A delivery order can only be placed if all selected products are In Stock
        // PRD-D05 is Out of Stock in default seed
        K2703047_Product outOfStockProd = ps.getProductById("PRD-D05");
        try {
            List<K2703047_OrderItem> itemsWithOos = Collections.singletonList(new K2703047_OrderItem(outOfStockProd, 1));
            os.placeOrder(customer, itemsWithOos, LocalDate.now().plusDays(2), "Morning");
            fail("TC-ORD-02", "Order with Out of Stock product was not rejected");
        } catch (IllegalStateException e) {
            pass("TC-ORD-02", "Order with Out of Stock product rejected: " + e.getMessage());
        }

        // Valid Order placement
        int initialStock = inStockProd.getStockQuantity();
        List<K2703047_OrderItem> validItems = Collections.singletonList(new K2703047_OrderItem(inStockProd, 5));
        K2703047_Order placed = os.placeOrder(customer, validItems, LocalDate.now().plusDays(1), "Morning");
        assertNotNull("TC-ORD-03", "Order successfully placed", placed);
        assertEqual("TC-ORD-04", "Inventory stock deducted by 5", initialStock - 5, ps.getProductById("PRD-V01").getStockQuantity());
        assertNotNull("TC-ORD-05", "Invoice generated and attached", placed.getInvoice());

        // Cleanup
        testProdFile.delete(); testCustFile.delete(); testOrdFile.delete();
    }

    private static void testOrderCancellationRulesAndStockRestoration() {
        printCategoryHeader("14. Order Cancellation Lifecycle & Stock Restoration Tests");

        File testProdFile = new File("data/test_products2.txt");
        File testCustFile = new File("data/test_customers2.txt");
        File testOrdFile = new File("data/test_orders2.dat");
        testProdFile.delete(); testCustFile.delete(); testOrdFile.delete();

        K2703047_ProductRepository prodRepo = new K2703047_ProductRepository(testProdFile);
        K2703047_CustomerRepository custRepo = new K2703047_CustomerRepository(testCustFile);
        K2703047_OrderRepository ordRepo = new K2703047_OrderRepository(testOrdFile);

        K2703047_ProductService ps = new K2703047_ProductService(prodRepo);
        K2703047_CustomerService cs = new K2703047_CustomerService(custRepo);
        K2703047_OrderService os = new K2703047_OrderService(ordRepo, ps);

        K2703047_Customer customer = cs.getAllCustomers().get(0);
        K2703047_Product inStockProd = ps.getProductById("PRD-V01");
        int stockBeforeOrder = inStockProd.getStockQuantity();

        // Place order
        List<K2703047_OrderItem> items = Collections.singletonList(new K2703047_OrderItem(inStockProd, 4));
        K2703047_Order order = os.placeOrder(customer, items, LocalDate.now().plusDays(2), "Morning");

        // Rule: Status is PLACED -> can cancel!
        assertTrue("TC-CAN-01", "Order in PLACED state can be cancelled", order.canBeCancelled());

        // Advance to PROCESSING -> can still cancel!
        os.updateOrderStatus(order.getOrderId(), K2703047_OrderStatus.PROCESSING);
        assertTrue("TC-CAN-02", "Order in PROCESSING state can be cancelled", order.canBeCancelled());

        // Advance to OUT_FOR_DELIVERY -> Rule: CANNOT cancel!
        os.updateOrderStatus(order.getOrderId(), K2703047_OrderStatus.OUT_FOR_DELIVERY);
        assertFalse("TC-CAN-03", "Order in OUT_FOR_DELIVERY state cannot be cancelled", order.canBeCancelled());

        // Attempting to cancel OUT_FOR_DELIVERY order fails
        String err = os.cancelOrder(order.getOrderId(), "Change of mind");
        assertNotNull("TC-CAN-04", "Cancellation rejected when OUT_FOR_DELIVERY", err);

        // Place a second order and test valid cancellation + stock restoration
        K2703047_Order order2 = os.placeOrder(customer, items, LocalDate.now().plusDays(2), "Morning");
        int stockAfterOrder2 = ps.getProductById("PRD-V01").getStockQuantity();

        String cancelSuccess = os.cancelOrder(order2.getOrderId(), "Requested by customer");
        assertNull("TC-CAN-05", "Valid cancellation succeeds without error", cancelSuccess);
        assertEqual("TC-CAN-06", "Order status changed to CANCELLED", K2703047_OrderStatus.CANCELLED, order2.getStatus());

        // Verify that product inventory was restored
        int stockAfterCancel = ps.getProductById("PRD-V01").getStockQuantity();
        assertEqual("TC-CAN-07", "Product inventory restored by 4 units", stockAfterOrder2 + 4, stockAfterCancel);

        // Cleanup
        testProdFile.delete(); testCustFile.delete(); testOrdFile.delete();
    }

    // ==========================================
    // TEST FRAMEWORK ASSERTION HELPERS
    // ==========================================

    private static void printCategoryHeader(String category) {
        System.out.println("\n------------------------------------------------------------------------");
        System.out.println(" RUNNING: " + category);
        System.out.println("------------------------------------------------------------------------");
    }

    private static void pass(String testId, String description) {
        totalTests++;
        passedTests++;
        System.out.printf("  [PASS] %-10s : %s\n", testId, description);
    }

    private static void fail(String testId, String description) {
        totalTests++;
        failedTests++;
        String msg = String.format("[FAIL] %-10s : %s", testId, description);
        System.out.println("  " + msg);
        failureDetails.add(msg);
    }

    private static void assertTrue(String testId, String description, boolean condition) {
        if (condition) {
            pass(testId, description);
        } else {
            fail(testId, description + " (Expected: true, Got: false)");
        }
    }

    private static void assertFalse(String testId, String description, boolean condition) {
        if (!condition) {
            pass(testId, description);
        } else {
            fail(testId, description + " (Expected: false, Got: true)");
        }
    }

    private static void assertEqual(String testId, String description, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) {
            pass(testId, description);
        } else {
            fail(testId, String.format("%s (Expected: %s, Got: %s)", description, expected, actual));
        }
    }

    private static void assertEqual(String testId, String description, double expected, double actual) {
        if (Math.abs(expected - actual) < 0.001) {
            pass(testId, description);
        } else {
            fail(testId, String.format("%s (Expected: %.2f, Got: %.2f)", description, expected, actual));
        }
    }

    private static void assertNull(String testId, String description, Object obj) {
        if (obj == null) {
            pass(testId, description);
        } else {
            fail(testId, description + " (Expected: null, Got: " + obj + ")");
        }
    }

    private static void assertNotNull(String testId, String description, Object obj) {
        if (obj != null) {
            pass(testId, description);
        } else {
            fail(testId, description + " (Expected: not null, Got: null)");
        }
    }
}
