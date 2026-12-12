package freshmart.algorithm;

import freshmart.model.K2703047_Product;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementation of the classic Merge Sort algorithm for sorting FreshMart products.
 * Demonstrates divide-and-conquer strategy with guaranteed O(n log n) time complexity
 * and stable ordering.
 *
 * @author Student ID: 2703047
 */
public class K2703047_SortAlgorithm {

    /**
     * Sorts a list of products using Merge Sort according to the specified comparator.
     * Returns a new sorted list without mutating the original.
     *
     * @param input list of products to sort
     * @param comparator comparator defining order
     * @return new sorted list
     */
    public static List<K2703047_Product> mergeSort(List<K2703047_Product> input,
                                                   Comparator<K2703047_Product> comparator) {
        if (input == null) return new ArrayList<>();
        List<K2703047_Product> copy = new ArrayList<>(input);
        if (copy.size() <= 1) return copy;
        return mergeSortRecursive(copy, comparator);
    }

    private static List<K2703047_Product> mergeSortRecursive(List<K2703047_Product> list,
                                                             Comparator<K2703047_Product> comp) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<K2703047_Product> left = new ArrayList<>(list.subList(0, mid));
        List<K2703047_Product> right = new ArrayList<>(list.subList(mid, list.size()));

        left = mergeSortRecursive(left, comp);
        right = mergeSortRecursive(right, comp);

        return merge(left, right, comp);
    }

    private static List<K2703047_Product> merge(List<K2703047_Product> left,
                                               List<K2703047_Product> right,
                                               Comparator<K2703047_Product> comp) {
        List<K2703047_Product> merged = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            if (comp.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }

        while (i < left.size()) {
            merged.add(left.get(i++));
        }

        while (j < right.size()) {
            merged.add(right.get(j++));
        }

        return merged;
    }

    // Standard comparators for FreshMart product views
    public static final Comparator<K2703047_Product> BY_ID =
            (p1, p2) -> p1.getProductId().compareToIgnoreCase(p2.getProductId());

    public static final Comparator<K2703047_Product> BY_NAME =
            (p1, p2) -> p1.getProductName().compareToIgnoreCase(p2.getProductName());

    public static final Comparator<K2703047_Product> BY_PRICE_ASC =
            Comparator.comparingDouble(K2703047_Product::getUnitPrice);

    public static final Comparator<K2703047_Product> BY_PRICE_DESC =
            (p1, p2) -> Double.compare(p2.getUnitPrice(), p1.getUnitPrice());

    public static final Comparator<K2703047_Product> BY_CATEGORY =
            Comparator.comparing(p -> p.getCategory().getDisplayName());
}
