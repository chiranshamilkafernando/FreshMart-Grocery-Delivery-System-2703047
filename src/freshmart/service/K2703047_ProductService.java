package freshmart.service;

import freshmart.algorithm.K2703047_SearchAlgorithm;
import freshmart.algorithm.K2703047_SortAlgorithm;
import freshmart.model.K2703047_Category;
import freshmart.model.K2703047_Product;
import freshmart.model.K2703047_StockStatus;
import freshmart.repository.K2703047_ProductRepository;
import java.util.*;

/**
 * Service orchestrating all product catalog and inventory management workflows.
 * Implements administrator functionalities for adding, updating, removing products,
 * adjusting inventory quantities and status, and customer browsing/searching.
 *
 * @author Student ID: 2703047
 */
public class K2703047_ProductService {

    private final K2703047_ProductRepository productRepository;

    public K2703047_ProductService(K2703047_ProductRepository productRepository) {
        this.productRepository = productRepository != null ? productRepository : new K2703047_ProductRepository();
    }

    /**
     * Administrator: Adds a new product record to the catalog.
     *
     * @return null if successful, or error message
     */
    public synchronized String addProduct(String productId, String productName, K2703047_Category category,
                                          double unitPrice, int stockQuantity, String unitOfMeasure) {
        if (productId == null || productId.trim().isEmpty()) {
            return "Product ID cannot be empty.";
        }
        String cleanId = productId.trim().toUpperCase();
        if (productRepository.existsById(cleanId)) {
            return "Product with ID '" + cleanId + "' already exists.";
        }
        if (productName == null || productName.trim().length() < 2) {
            return "Product name must be at least 2 characters long.";
        }
        if (category == null) {
            return "Category is required.";
        }
        if (unitPrice <= 0) {
            return "Unit price must be greater than zero.";
        }
        if (stockQuantity < 0) {
            return "Stock quantity cannot be negative.";
        }

        K2703047_Product product = new K2703047_Product(cleanId, productName.trim(), category,
                unitPrice, stockQuantity, unitOfMeasure != null ? unitOfMeasure.trim() : "unit");
        productRepository.save(product);
        return null;
    }

    /**
     * Administrator: Updates an existing product's attributes.
     */
    public synchronized String updateProduct(String productId, String productName, K2703047_Category category,
                                             double unitPrice, int stockQuantity, K2703047_StockStatus stockStatus,
                                             String unitOfMeasure) {
        if (productId == null) return "Product ID cannot be null.";
        K2703047_Product existing = productRepository.findById(productId);
        if (existing == null) {
            return "Product with ID '" + productId + "' not found.";
        }
        if (productName != null && productName.trim().length() >= 2) {
            existing.setProductName(productName.trim());
        }
        if (category != null) {
            existing.setCategory(category);
        }
        if (unitPrice > 0) {
            existing.setUnitPrice(unitPrice);
        }
        if (stockQuantity >= 0) {
            existing.setStockQuantity(stockQuantity);
        }
        if (stockStatus != null) {
            existing.setStockStatus(stockStatus);
        }
        if (unitOfMeasure != null && !unitOfMeasure.trim().isEmpty()) {
            existing.setUnitOfMeasure(unitOfMeasure.trim());
        }

        productRepository.save(existing);
        return null;
    }

    /**
     * Administrator: Removes a product from the inventory catalog.
     */
    public synchronized boolean removeProduct(String productId) {
        return productRepository.deleteById(productId);
    }

    /**
     * Administrator: Directly updates stock quantity and recalibrates status.
     */
    public synchronized boolean updateStockQuantityAndStatus(String productId, int newQuantity,
                                                             K2703047_StockStatus explicitStatus) {
        K2703047_Product product = productRepository.findById(productId);
        if (product == null || newQuantity < 0) {
            return false;
        }
        product.setStockQuantity(newQuantity);
        if (explicitStatus != null) {
            product.setStockStatus(explicitStatus);
        }
        productRepository.save(product);
        return true;
    }

    /**
     * Retrieves product by ID using fast O(1) repository lookup.
     */
    public K2703047_Product getProductById(String productId) {
        return productRepository.findById(productId);
    }

    /**
     * Demonstrates O(log n) Binary Search algorithm by sorting products by ID first.
     */
    public K2703047_Product searchProductByIdBinary(String productId) {
        List<K2703047_Product> sorted = K2703047_SortAlgorithm.mergeSort(
                productRepository.findAll(), K2703047_SortAlgorithm.BY_ID);
        return K2703047_SearchAlgorithm.binarySearchById(sorted, productId);
    }

    /**
     * Demonstrates O(n) Linear Search algorithm for partial name or keyword query.
     */
    public List<K2703047_Product> searchProducts(String query) {
        return K2703047_SearchAlgorithm.searchByNameOrId(productRepository.findAll(), query);
    }

    /**
     * Views inventory filtered by product category.
     */
    public List<K2703047_Product> getProductsByCategory(K2703047_Category category) {
        return productRepository.findByCategory(category);
    }

    /**
     * Returns all products sorted by specified comparator.
     */
    public List<K2703047_Product> getAllProductsSorted(Comparator<K2703047_Product> comparator) {
        List<K2703047_Product> all = productRepository.findAll();
        if (comparator != null) {
            return K2703047_SortAlgorithm.mergeSort(all, comparator);
        }
        return all;
    }

    public List<K2703047_Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Categorizes inventory and computes summary metrics per category for Administrator report.
     */
    public Map<K2703047_Category, List<K2703047_Product>> getInventoryGroupedByCategory() {
        Map<K2703047_Category, List<K2703047_Product>> map = new EnumMap<>(K2703047_Category.class);
        for (K2703047_Category cat : K2703047_Category.values()) {
            map.put(cat, new ArrayList<>());
        }
        for (K2703047_Product p : productRepository.findAll()) {
            map.get(p.getCategory()).add(p);
        }
        return map;
    }
}
