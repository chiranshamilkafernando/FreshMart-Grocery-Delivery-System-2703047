package freshmart.model;

/**
 * Enumeration representing the stock availability status of a product.
 * According to business rules, a delivery order can ONLY be placed if
 * all selected products have IN_STOCK status.
 *
 * @author Student ID: 2703047
 */
public enum K2703047_StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    private final String displayName;

    K2703047_StockStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Determines the automatic stock status based on inventory quantity.
     * Threshold: 0 = Out of Stock, 1 to 10 = Low Stock, > 10 = In Stock.
     */
    public static K2703047_StockStatus evaluateStatus(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        } else if (quantity <= 10) {
            return LOW_STOCK;
        } else {
            return IN_STOCK;
        }
    }

    public static K2703047_StockStatus fromString(String text) {
        if (text == null) return null;
        String clean = text.trim().replace(" ", "_").toUpperCase();
        for (K2703047_StockStatus status : values()) {
            if (status.name().equalsIgnoreCase(clean) || status.displayName.equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
