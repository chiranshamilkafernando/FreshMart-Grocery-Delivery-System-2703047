package freshmart.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a customer delivery order in the FreshMart system.
 * Manages order lifecycle status transitions, items, delivery slots,
 * and cancellation business logic.
 *
 * @author Student ID: 2703047
 */
public class K2703047_Order implements Serializable {
    private static final long serialVersionUID = 1L;

    private String orderId;
    private K2703047_Customer customer;
    private List<K2703047_OrderItem> items;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private K2703047_OrderStatus status;
    private K2703047_Invoice invoice;
    private String cancellationReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public K2703047_Order(String orderId, K2703047_Customer customer, List<K2703047_OrderItem> items,
                          LocalDate orderDate, LocalDate deliveryDate, String deliveryTimeSlot) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.status = K2703047_OrderStatus.PLACED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public K2703047_Customer getCustomer() {
        return customer;
    }

    public List<K2703047_OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public K2703047_OrderStatus getStatus() {
        return status;
    }

    public void setStatus(K2703047_OrderStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
        if (invoice != null) {
            invoice.setOrderStatus(status);
        }
    }

    public K2703047_Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(K2703047_Invoice invoice) {
        this.invoice = invoice;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * FreshMart Rule: Customers can cancel orders only before the order status
     * changes to 'Out for Delivery'.
     *
     * @return true if cancel is allowed
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }

    /**
     * Cancels the order if eligible.
     *
     * @param reason cancellation reason
     * @return true if successfully cancelled, false if rejected due to status
     */
    public boolean cancel(String reason) {
        if (!canBeCancelled()) {
            return false;
        }
        this.status = K2703047_OrderStatus.CANCELLED;
        this.cancellationReason = reason != null ? reason : "Cancelled by customer";
        this.updatedAt = LocalDateTime.now();
        if (invoice != null) {
            invoice.setOrderStatus(K2703047_OrderStatus.CANCELLED);
        }
        return true;
    }

    public double getProductTotal() {
        double total = 0.0;
        for (K2703047_OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getTotalQuantity() {
        int count = 0;
        for (K2703047_OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    @Override
    public String toString() {
        return String.format("Order [%s] | Date: %s | Delivery: %s (%s) | Status: %s | Items: %d | Total: LKR %,.2f",
                orderId, orderDate, deliveryDate, deliveryTimeSlot, status, items.size(),
                invoice != null ? invoice.getFinalPayableAmount() : getProductTotal());
    }
}
