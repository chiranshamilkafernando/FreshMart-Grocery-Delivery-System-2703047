package freshmart.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Encapsulates the transparent mathematical breakdown of the 5-step bill calculation
 * as mandated by the FreshMart business rules.
 *
 * @author Student ID: 2703047
 */
public class K2703047_BillBreakdown implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double productTotal;
    private final Map<K2703047_Category, Double> categorySubtotals;
    private final boolean discountEligible;
    private final Map<K2703047_Category, Double> categoryDiscounts;
    private final double totalDiscount;
    private final double deliveryFee;
    private final Map<K2703047_Category, Double> categoryTaxes;
    private final double totalTax;
    private final double finalPayableAmount;

    public K2703047_BillBreakdown(double productTotal,
                                  Map<K2703047_Category, Double> categorySubtotals,
                                  boolean discountEligible,
                                  Map<K2703047_Category, Double> categoryDiscounts,
                                  double totalDiscount,
                                  double deliveryFee,
                                  Map<K2703047_Category, Double> categoryTaxes,
                                  double totalTax,
                                  double finalPayableAmount) {
        this.productTotal = productTotal;
        this.categorySubtotals = new EnumMap<>(categorySubtotals);
        this.discountEligible = discountEligible;
        this.categoryDiscounts = new EnumMap<>(categoryDiscounts);
        this.totalDiscount = totalDiscount;
        this.deliveryFee = deliveryFee;
        this.categoryTaxes = new EnumMap<>(categoryTaxes);
        this.totalTax = totalTax;
        this.finalPayableAmount = finalPayableAmount;
    }

    public double getProductTotal() {
        return productTotal;
    }

    public Map<K2703047_Category, Double> getCategorySubtotals() {
        return Collections.unmodifiableMap(categorySubtotals);
    }

    public boolean isDiscountEligible() {
        return discountEligible;
    }

    public Map<K2703047_Category, Double> getCategoryDiscounts() {
        return Collections.unmodifiableMap(categoryDiscounts);
    }

    public double getTotalDiscount() {
        return totalDiscount;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public Map<K2703047_Category, Double> getCategoryTaxes() {
        return Collections.unmodifiableMap(categoryTaxes);
    }

    public double getTotalTax() {
        return totalTax;
    }

    public double getFinalPayableAmount() {
        return finalPayableAmount;
    }
}
