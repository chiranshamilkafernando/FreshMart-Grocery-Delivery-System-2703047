package freshmart.model;

/**
 * Enumeration representing available product categories in FreshMart.
 * Encapsulates category-specific delivery fees, minimum order thresholds,
 * discount rates, and tax rates as specified in the coursework specification.
 *
 * @author Student ID: 2703047
 */
public enum K2703047_Category {
    VEGETABLES("Vegetables", 300.0, 2000.0, 0.05, 0.05),
    FRUITS("Fruits", 350.0, 2500.0, 0.05, 0.05),
    DAIRY("Dairy", 400.0, 3000.0, 0.08, 0.08),
    HOUSEHOLD_ESSENTIALS("Household Essentials", 500.0, 4000.0, 0.10, 0.10);

    private final String displayName;
    private final double deliveryFee;
    private final double minimumOrderValue;
    private final double discountRate;
    private final double taxRate;

    K2703047_Category(String displayName, double deliveryFee, double minimumOrderValue,
                       double discountRate, double taxRate) {
        this.displayName = displayName;
        this.deliveryFee = deliveryFee;
        this.minimumOrderValue = minimumOrderValue;
        this.discountRate = discountRate;
        this.taxRate = taxRate;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public static K2703047_Category fromString(String text) {
        if (text == null) return null;
        String clean = text.trim().replace(" ", "_").toUpperCase();
        for (K2703047_Category cat : values()) {
            if (cat.name().equalsIgnoreCase(clean) || cat.displayName.equalsIgnoreCase(text.trim())) {
                return cat;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
