package freshmart.service;

import freshmart.algorithm.K2703047_BillCalculator;
import freshmart.algorithm.K2703047_Validator;
import freshmart.datastructure.K2703047_OrderQueue;
import freshmart.model.*;
import freshmart.repository.K2703047_OrderRepository;
import java.time.LocalDate;
import java.util.*;

/**
 * Service managing order placements, business rule validations, invoice generation,
 * order lifecycle state transitions, customer cancellations, and FIFO dispatch queue.
 *
 * @author Student ID: 2703047
 */
public class K2703047_OrderService {

    private final K2703047_OrderRepository orderRepository;
    private final K2703047_ProductService productService;
    private final K2703047_OrderQueue dispatchQueue;

    public K2703047_OrderService(K2703047_OrderRepository orderRepository,
                                 K2703047_ProductService productService) {
        this.orderRepository = orderRepository != null ? orderRepository : new K2703047_OrderRepository();
        this.productService = productService;
        this.dispatchQueue = new K2703047_OrderQueue();
        initializeQueueFromPendingOrders();
    }

    private void initializeQueueFromPendingOrders() {
        for (K2703047_Order o : orderRepository.findAll()) {
            if (o.getStatus() == K2703047_OrderStatus.PLACED || o.getStatus() == K2703047_OrderStatus.PROCESSING) {
                dispatchQueue.enqueue(o);
            }
        }
    }

    /**
     * Places a delivery order after enforcing all business rules:
     * 1. Orders must contain at least one product.
     * 2. Customers must select delivery date and delivery time slot.
     * 3. Orders for same-day delivery are not allowed (deliveryDate must be after orderDate).
     * 4. A delivery order can only be placed if ALL selected products are In Stock and quantity is sufficient.
     * 5. Inventory quantities are deducted and status recalibrated.
     * 6. 5-step bill calculation is executed.
     * 7. Detailed invoice is generated and linked.
     * 8. Order is enqueued into FIFO dispatch queue and persisted.
     *
     * @return K2703047_Order on success, or throws IllegalArgumentException / IllegalStateException
     */
    public synchronized K2703047_Order placeOrder(K2703047_Customer customer,
                                                  List<K2703047_OrderItem> items,
                                                  LocalDate deliveryDate,
                                                  String deliveryTimeSlot) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Orders must contain at least one product.");
        }
        if (deliveryTimeSlot == null || deliveryTimeSlot.trim().isEmpty()) {
            throw new IllegalArgumentException("Customers must select a delivery time slot.");
        }

        LocalDate orderDate = LocalDate.now();
        if (deliveryDate == null) {
            throw new IllegalArgumentException("Customers must select a delivery date.");
        }

        // Rule: Orders for same-day delivery are not allowed.
        if (!K2703047_Validator.isValidDeliveryDate(orderDate, deliveryDate)) {
            throw new IllegalArgumentException("Orders for same-day delivery are not allowed. " +
                    "Selected delivery date (" + deliveryDate + ") must be tomorrow or later.");
        }

        // Rule: A delivery order can only be placed if ALL selected products are In Stock.
        String stockError = K2703047_Validator.validateOrderStock(items);
        if (stockError != null) {
            throw new IllegalStateException("Order rejected: " + stockError);
        }

        // Check fresh stock from repository to prevent race conditions
        for (K2703047_OrderItem item : items) {
            K2703047_Product currentProduct = productService.getProductById(item.getProduct().getProductId());
            if (currentProduct == null || !currentProduct.isAvailableForOrder()) {
                throw new IllegalStateException("Product '" + item.getProduct().getProductName() +
                        "' is no longer In Stock. Order cannot be placed.");
            }
            if (currentProduct.getStockQuantity() < item.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for '" + item.getProduct().getProductName() +
                        "'. Requested: " + item.getQuantity() + ", Available: " + currentProduct.getStockQuantity());
            }
        }

        // Deduct inventory quantities
        for (K2703047_OrderItem item : items) {
            K2703047_Product currentProduct = productService.getProductById(item.getProduct().getProductId());
            currentProduct.deductStock(item.getQuantity());
            productService.updateStockQuantityAndStatus(currentProduct.getProductId(),
                    currentProduct.getStockQuantity(), currentProduct.getStockStatus());
        }

        // Generate Order ID & calculate 5-step billing breakdown
        String orderId = generateOrderId();
        K2703047_BillBreakdown billBreakdown = K2703047_BillCalculator.calculateBill(items);

        // Generate Invoice
        String invoiceId = "INV-" + orderId.substring(4);
        K2703047_Invoice invoice = new K2703047_Invoice(invoiceId, orderId, customer, items,
                orderDate, deliveryDate, deliveryTimeSlot.trim(), K2703047_OrderStatus.PLACED, billBreakdown);

        // Assemble Order
        K2703047_Order order = new K2703047_Order(orderId, customer, items, orderDate, deliveryDate, deliveryTimeSlot.trim());
        order.setInvoice(invoice);

        // Persist and enqueue
        orderRepository.save(order);
        dispatchQueue.enqueue(order);

        return order;
    }

    /**
     * Customer Functionality: Cancels an eligible order.
     * Rule: Customers can cancel orders only before the order status changes to 'Out for Delivery'.
     * When cancelled, the ordered quantities are automatically restored to inventory!
     *
     * @return null on success, or an error description
     */
    public synchronized String cancelOrder(String orderId, String reason) {
        if (orderId == null) return "Order ID cannot be null.";
        K2703047_Order order = orderRepository.findById(orderId);
        if (order == null) {
            return "Order '" + orderId + "' not found.";
        }

        if (!order.canBeCancelled()) {
            return String.format("Cannot cancel order [%s]. Current status is '%s'. " +
                    "Orders can only be cancelled before changing to 'Out for Delivery'.",
                    orderId, order.getStatus().getDisplayName());
        }

        // Restore inventory stock quantities
        for (K2703047_OrderItem item : order.getItems()) {
            K2703047_Product product = productService.getProductById(item.getProduct().getProductId());
            if (product != null) {
                product.restoreStock(item.getQuantity());
                productService.updateStockQuantityAndStatus(product.getProductId(),
                        product.getStockQuantity(), product.getStockStatus());
            }
        }

        // Transition order status to CANCELLED
        order.cancel(reason != null ? reason : "Customer initiated cancellation");
        orderRepository.save(order);
        return null; // Success
    }

    /**
     * Administrator: Updates the status of an order along its lifecycle.
     */
    public synchronized String updateOrderStatus(String orderId, K2703047_OrderStatus newStatus) {
        if (orderId == null || newStatus == null) {
            return "Order ID and new status must be provided.";
        }
        K2703047_Order order = orderRepository.findById(orderId);
        if (order == null) {
            return "Order '" + orderId + "' not found.";
        }
        if (order.getStatus() == K2703047_OrderStatus.CANCELLED) {
            return "Cannot change status of a cancelled order.";
        }

        order.setStatus(newStatus);
        orderRepository.save(order);
        return null; // Success
    }

    /**
     * Customer: Retrieves order history.
     */
    public List<K2703047_Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    /**
     * Administrator: Retrieves all system orders.
     */
    public List<K2703047_Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public K2703047_Order getOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }

    public K2703047_OrderQueue getDispatchQueue() {
        return dispatchQueue;
    }

    private String generateOrderId() {
        int count = orderRepository.count() + 1;
        String id;
        do {
            id = String.format("ORD-%04d", count++);
        } while (orderRepository.existsById(id));
        return id;
    }
}
