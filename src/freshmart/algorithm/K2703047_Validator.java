package freshmart.algorithm;

import freshmart.model.K2703047_Category;
import freshmart.model.K2703047_OrderItem;
import freshmart.model.K2703047_Product;
import freshmart.model.K2703047_StockStatus;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validates domain constraints and business rules for FreshMart operations.
 * Covers customer profile inputs, delivery dates, stock availability,
 * and minimum order values.
 *
 * @author Student ID: 2703047
 */
public class K2703047_Validator {

    // Sri Lankan Old NIC: 9 digits + V/v/X/x; New NIC: 12 digits
    private static final Pattern OLD_NIC_PATTERN = Pattern.compile("^[0-9]{9}[VvXx]$");
    private static final Pattern NEW_NIC_PATTERN = Pattern.compile("^[0-9]{12}$");

    // Standard Sri Lankan phone pattern (e.g., 0712345678 or +94712345678)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:\\+94|0)?[0-9]{9,10}$");

    // RFC 5322 compliant simplified email regex
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Validates Sri Lankan National Identity Card (NIC).
     */
    public static boolean isValidNIC(String nic) {
        if (nic == null) return false;
        String clean = nic.trim();
        return OLD_NIC_PATTERN.matcher(clean).matches() || NEW_NIC_PATTERN.matcher(clean).matches();
    }

    /**
     * Validates phone number format.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String clean = phone.trim().replaceAll("\\s+", "");
        return PHONE_PATTERN.matcher(clean).matches();
    }

    /**
     * Validates email address format.
     */
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates customer registration details.
     *
     * @return null if valid, or a descriptive error message if invalid
     */
    public static String validateCustomerRegistration(String nic, String fullName, String phone,
                                                      String address, String email) {
        if (fullName == null || fullName.trim().length() < 2) {
            return "Full name must be at least 2 characters long.";
        }
        if (!isValidNIC(nic)) {
            return "Invalid NIC format. Must be 9 digits followed by V/X or 12 digits.";
        }
        if (!isValidPhone(phone)) {
            return "Invalid contact number format. Must be a valid 10-digit number.";
        }
        if (address == null || address.trim().length() < 5) {
            return "Delivery address must be at least 5 characters long.";
        }
        if (!isValidEmail(email)) {
            return "Invalid email address format.";
        }
        return null; // Valid
    }

    /**
     * FreshMart Rule: Orders for same-day delivery are not allowed.
     * Delivery date must be strictly after the order date (tomorrow or later).
     *
     * @param orderDate date the order is placed
     * @param deliveryDate requested delivery date
     * @return true if valid, false if same-day or past date
     */
    public static boolean isValidDeliveryDate(LocalDate orderDate, LocalDate deliveryDate) {
        if (orderDate == null || deliveryDate == null) {
            return false;
        }
        return deliveryDate.isAfter(orderDate);
    }

    /**
     * FreshMart Rule: A delivery order can only be placed if ALL selected products are In Stock.
     * Also checks that ordered quantity does not exceed available inventory quantity.
     *
     * @param items list of ordered items
     * @return null if all items are valid and in stock, or error explanation
     */
    public static String validateOrderStock(List<K2703047_OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return "Order must contain at least one product.";
        }

        for (K2703047_OrderItem item : items) {
            K2703047_Product product = item.getProduct();
            if (product.getStockStatus() != K2703047_StockStatus.IN_STOCK) {
                return String.format("Product '%s' (%s) is %s. Orders can only be placed for items In Stock.",
                        product.getProductName(), product.getProductId(), product.getStockStatus().getDisplayName());
            }
            if (item.getQuantity() > product.getStockQuantity()) {
                return String.format("Requested quantity (%d) for '%s' exceeds available stock (%d).",
                        item.getQuantity(), product.getProductName(), product.getStockQuantity());
            }
        }
        return null;
    }

    /**
     * Checks category minimum order value constraints.
     *
     * @param items list of order items
     * @return null if valid, or a descriptive warning/error if below category minimum
     */
    public static String validateCategoryMinimumOrderValues(List<K2703047_OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return "Order cannot be empty.";
        }

        Map<K2703047_Category, Double> categoryTotals = new EnumMap<>(K2703047_Category.class);
        for (K2703047_OrderItem item : items) {
            K2703047_Category cat = item.getProduct().getCategory();
            categoryTotals.put(cat, categoryTotals.getOrDefault(cat, 0.0) + item.getSubtotal());
        }

        for (Map.Entry<K2703047_Category, Double> entry : categoryTotals.entrySet()) {
            K2703047_Category cat = entry.getKey();
            double subtotal = entry.getValue();
            if (subtotal < cat.getMinimumOrderValue()) {
                return String.format("Category '%s' minimum order value is LKR %,.2f, but current subtotal is LKR %,.2f.",
                        cat.getDisplayName(), cat.getMinimumOrderValue(), subtotal);
            }
        }
        return null;
    }
}
