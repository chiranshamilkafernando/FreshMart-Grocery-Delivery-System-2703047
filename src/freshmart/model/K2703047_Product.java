package freshmart.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity representing a grocery or household item in FreshMart inventory.
 * Implements Comparable for algorithm-driven sorting and binary search operations.
 *
 * @author Student ID: 2703047
 */
public class K2703047_Product implements Comparable<K2703047_Product>, Serializable {
    private static final long serialVersionUID = 1L;

    private String productId;
    private String productName;
    private K2703047_Category category;
    private double unitPrice;
    private int stockQuantity;
    private K2703047_StockStatus stockStatus;
    private String unitOfMeasure; // e.g., "kg", "bundle", "liter", "pack"

    public K2703047_Product(String productId, String productName, K2703047_Category category,
                             double unitPrice, int stockQuantity, String unitOfMeasure) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stockQuantity = Math.max(0, stockQuantity);
        this.unitOfMeasure = unitOfMeasure != null ? unitOfMeasure : "unit";
        this.stockStatus = K2703047_StockStatus.evaluateStatus(this.stockQuantity);
    }

    public K2703047_Product(String productId, String productName, K2703047_Category category,
                             double unitPrice, int stockQuantity, K2703047_StockStatus stockStatus,
                             String unitOfMeasure) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stockQuantity = Math.max(0, stockQuantity);
        this.stockStatus = stockStatus != null ? stockStatus : K2703047_StockStatus.evaluateStatus(this.stockQuantity);
        this.unitOfMeasure = unitOfMeasure != null ? unitOfMeasure : "unit";
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public K2703047_Category getCategory() {
        return category;
    }

    public void setCategory(K2703047_Category category) {
        this.category = category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Updates stock quantity and recalibrates the stock status based on business thresholds.
     */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = Math.max(0, stockQuantity);
        this.stockStatus = K2703047_StockStatus.evaluateStatus(this.stockQuantity);
    }

    public K2703047_StockStatus getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(K2703047_StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    /**
     * FreshMart Business Rule:
     * A delivery order can ONLY be placed if all selected products are In Stock.
     *
     * @return true if product is In Stock and has quantity > 0
     */
    public boolean isAvailableForOrder() {
        return this.stockStatus == K2703047_StockStatus.IN_STOCK && this.stockQuantity > 0;
    }

    /**
     * Deducts stock when an order is finalized.
     */
    public synchronized boolean deductStock(int quantity) {
        if (quantity <= 0 || quantity > this.stockQuantity) {
            return false;
        }
        setStockQuantity(this.stockQuantity - quantity);
        return true;
    }

    /**
     * Restores stock when an order is cancelled.
     */
    public synchronized void restoreStock(int quantity) {
        if (quantity > 0) {
            setStockQuantity(this.stockQuantity + quantity);
        }
    }

    @Override
    public int compareTo(K2703047_Product other) {
        if (other == null) return 1;
        return this.productId.compareToIgnoreCase(other.productId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof K2703047_Product)) return false;
        K2703047_Product that = (K2703047_Product) o;
        return Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return String.format("%s - %s [%s] | LKR %,.2f per %s | Qty: %d (%s)",
                productId, productName, category.getDisplayName(), unitPrice, unitOfMeasure, stockQuantity, stockStatus);
    }
}
