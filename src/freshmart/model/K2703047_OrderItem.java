package freshmart.model;

import java.io.Serializable;

/**
 * Represents a line item inside a FreshMart delivery order or shopping cart.
 *
 * @author Student ID: 2703047
 */
public class K2703047_OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private K2703047_Product product;
    private int quantity;
    private double unitPrice;

    public K2703047_OrderItem(K2703047_Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getUnitPrice();
    }

    public K2703047_OrderItem(K2703047_Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public K2703047_Product getProduct() {
        return product;
    }

    public void setProduct(K2703047_Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    /**
     * Calculates line item subtotal = Unit Price * Quantity.
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) x %d @ LKR %,.2f = LKR %,.2f",
                product.getProductName(), product.getProductId(), quantity, unitPrice, getSubtotal());
    }
}
