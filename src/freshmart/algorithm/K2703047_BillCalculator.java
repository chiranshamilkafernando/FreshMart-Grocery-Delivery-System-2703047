package freshmart.algorithm;

import freshmart.model.K2703047_BillBreakdown;
import freshmart.model.K2703047_Category;
import freshmart.model.K2703047_OrderItem;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Encapsulates the algorithmic engine for computing customer invoices.
 * Implements the mandatory 5-step bill calculation sequence:
 *
 * Step 1: Calculate the product total = Sum of (Unit Price x Quantity).
 * Step 2: Apply the category-specific discount if eligible (total product value > LKR 10,000).
 * Step 3: Add the delivery fee (highest category delivery fee among ordered items).
 * Step 4: Add tax according to the product categories (on discounted category values).
 * Step 5: Calculate the final payable amount = (Product Total - Total Discounts) + Delivery Fee + Total Tax.
 *
 * @author Student ID: 2703047
 */
public class K2703047_BillCalculator {

    public static final double DISCOUNT_THRESHOLD = 10000.0;

    /**
     * Calculates the complete bill breakdown from a list of ordered items.
     *
     * @param items list of order items
     * @return fully computed K2703047_BillBreakdown
     */
    public static K2703047_BillBreakdown calculateBill(List<K2703047_OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return new K2703047_BillBreakdown(0.0, new EnumMap<>(K2703047_Category.class),
                    false, new EnumMap<>(K2703047_Category.class), 0.0, 0.0,
                    new EnumMap<>(K2703047_Category.class), 0.0, 0.0);
        }

        // --- Step 1: Calculate Product Total & Category Subtotals ---
        double productTotal = 0.0;
        Map<K2703047_Category, Double> categorySubtotals = new EnumMap<>(K2703047_Category.class);

        // Initialize all categories with 0.0
        for (K2703047_Category cat : K2703047_Category.values()) {
            categorySubtotals.put(cat, 0.0);
        }

        for (K2703047_OrderItem item : items) {
            double lineSubtotal = item.getSubtotal();
            productTotal += lineSubtotal;
            K2703047_Category cat = item.getProduct().getCategory();
            categorySubtotals.put(cat, categorySubtotals.get(cat) + lineSubtotal);
        }

        // --- Step 2: Category-Specific Discounts ---
        // Rule: Customers whose order value exceeds LKR 10,000 receive the category-specific
        // discount on the total product value before tax.
        boolean discountEligible = productTotal > DISCOUNT_THRESHOLD;
        Map<K2703047_Category, Double> categoryDiscounts = new EnumMap<>(K2703047_Category.class);
        double totalDiscount = 0.0;

        for (K2703047_Category cat : K2703047_Category.values()) {
            double catSubtotal = categorySubtotals.get(cat);
            if (discountEligible && catSubtotal > 0) {
                double discount = catSubtotal * cat.getDiscountRate();
                categoryDiscounts.put(cat, discount);
                totalDiscount += discount;
            } else {
                categoryDiscounts.put(cat, 0.0);
            }
        }

        // --- Step 3: Add Delivery Fee ---
        // For orders containing items from one or more categories, apply the highest
        // category delivery fee as standard fair delivery pricing.
        double deliveryFee = 0.0;
        for (K2703047_Category cat : K2703047_Category.values()) {
            if (categorySubtotals.get(cat) > 0) {
                if (cat.getDeliveryFee() > deliveryFee) {
                    deliveryFee = cat.getDeliveryFee();
                }
            }
        }

        // --- Step 4: Add Tax According to Product Categories ---
        // Tax is computed on the net category product value (after discount)
        Map<K2703047_Category, Double> categoryTaxes = new EnumMap<>(K2703047_Category.class);
        double totalTax = 0.0;

        for (K2703047_Category cat : K2703047_Category.values()) {
            double catSubtotal = categorySubtotals.get(cat);
            if (catSubtotal > 0) {
                double discountedCategoryBase = catSubtotal - categoryDiscounts.get(cat);
                double tax = discountedCategoryBase * cat.getTaxRate();
                categoryTaxes.put(cat, tax);
                totalTax += tax;
            } else {
                categoryTaxes.put(cat, 0.0);
            }
        }

        // --- Step 5: Final Payable Amount ---
        // (Product Total - Total Discounts) + Delivery Fee + Total Tax
        double finalPayableAmount = (productTotal - totalDiscount) + deliveryFee + totalTax;

        return new K2703047_BillBreakdown(
                productTotal,
                categorySubtotals,
                discountEligible,
                categoryDiscounts,
                totalDiscount,
                deliveryFee,
                categoryTaxes,
                totalTax,
                finalPayableAmount
        );
    }
}
