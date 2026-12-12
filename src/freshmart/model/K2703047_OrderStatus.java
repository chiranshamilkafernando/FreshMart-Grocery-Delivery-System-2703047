package freshmart.model;

/**
 * Enumeration representing the lifecycle states of a customer delivery order.
 * Enforces cancellation constraints: Customers can cancel orders only before
 * the order status changes to 'Out for Delivery'.
 *
 * @author Student ID: 2703047
 */
public enum K2703047_OrderStatus {
    PLACED("Placed"),
    PROCESSING("Processing"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    K2703047_OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Checks if the order is currently in a state that permits customer cancellation.
     * Rule: Customers can cancel orders only BEFORE the order status changes to 'Out for Delivery'.
     *
     * @return true if cancellable, false otherwise
     */
    public boolean canBeCancelled() {
        return this == PLACED || this == PROCESSING;
    }

    public boolean isFinal() {
        return this == DELIVERED || this == CANCELLED;
    }

    public static K2703047_OrderStatus fromString(String text) {
        if (text == null) return null;
        String clean = text.trim().replace(" ", "_").toUpperCase();
        for (K2703047_OrderStatus status : values()) {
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
