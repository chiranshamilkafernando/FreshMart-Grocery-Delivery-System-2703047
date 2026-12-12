package freshmart.algorithm;

import freshmart.model.K2703047_Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Provides searching algorithms for product lookup within the FreshMart inventory:
 * 1. Binary Search: O(log n) search on a sorted collection by Product ID.
 * 2. Linear Search: O(n) search supporting case-insensitive substring matching on Product Names and IDs.
 *
 * @author Student ID: 2703047
 */
public class K2703047_SearchAlgorithm {

    /**
     * Performs an iterative Binary Search on a sorted list of products by Product ID.
     * Time Complexity: O(log n)
     * Space Complexity: O(1)
     *
     * @param sortedProducts list of products sorted by productId
     * @param targetId product ID to search for
     * @return the matching K2703047_Product if found, or null otherwise
     */
    public static K2703047_Product binarySearchById(List<K2703047_Product> sortedProducts, String targetId) {
        if (sortedProducts == null || sortedProducts.isEmpty() || targetId == null) {
            return null;
        }

        int low = 0;
        int high = sortedProducts.size() - 1;
        String cleanTarget = targetId.trim();

        while (low <= high) {
            int mid = low + (high - low) / 2;
            K2703047_Product midProduct = sortedProducts.get(mid);
            int comparison = midProduct.getProductId().compareToIgnoreCase(cleanTarget);

            if (comparison == 0) {
                return midProduct;
            } else if (comparison < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    /**
     * Performs a Linear Search matching query keywords against Product Name and Product ID.
     * Supports case-insensitive substring matches.
     * Time Complexity: O(n)
     * Space Complexity: O(k) where k is the number of matching products
     *
     * @param products full collection of products
     * @param query search query
     * @return list of matching products
     */
    public static List<K2703047_Product> searchByNameOrId(List<K2703047_Product> products, String query) {
        List<K2703047_Product> results = new ArrayList<>();
        if (products == null || query == null || query.trim().isEmpty()) {
            return results;
        }

        String term = query.trim().toLowerCase();
        for (K2703047_Product p : products) {
            if (p.getProductId().toLowerCase().contains(term) ||
                p.getProductName().toLowerCase().contains(term) ||
                p.getCategory().getDisplayName().toLowerCase().contains(term)) {
                results.add(p);
            }
        }
        return results;
    }
}
