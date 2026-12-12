package freshmart.repository;

import freshmart.model.K2703047_Category;
import freshmart.model.K2703047_Product;
import freshmart.model.K2703047_StockStatus;
import java.io.*;
import java.util.*;

/**
 * Concrete repository managing product entities with in-memory caching
 * and persistent disk synchronization.
 *
 * @author Student ID: 2703047
 */
public class K2703047_ProductRepository implements K2703047_IRepository<K2703047_Product, String> {

    private final Map<String, K2703047_Product> productStorage = new LinkedHashMap<>();
    private final File storageFile;

    public K2703047_ProductRepository() {
        this(new File("data/products.txt"));
    }

    public K2703047_ProductRepository(File storageFile) {
        this.storageFile = storageFile;
        File parent = storageFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        loadFromFile();
        if (productStorage.isEmpty()) {
            seedDefaultProducts();
            saveToFile();
        }
    }

    @Override
    public synchronized void save(K2703047_Product product) {
        if (product == null || product.getProductId() == null) {
            throw new IllegalArgumentException("Cannot save null product or product with null ID");
        }
        productStorage.put(product.getProductId().toUpperCase(), product);
        saveToFile();
    }

    @Override
    public synchronized K2703047_Product findById(String id) {
        if (id == null) return null;
        return productStorage.get(id.trim().toUpperCase());
    }

    @Override
    public synchronized List<K2703047_Product> findAll() {
        return new ArrayList<>(productStorage.values());
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null) return false;
        boolean removed = productStorage.remove(id.trim().toUpperCase()) != null;
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    @Override
    public synchronized boolean existsById(String id) {
        if (id == null) return false;
        return productStorage.containsKey(id.trim().toUpperCase());
    }

    @Override
    public synchronized int count() {
        return productStorage.size();
    }

    public synchronized List<K2703047_Product> findByCategory(K2703047_Category category) {
        List<K2703047_Product> results = new ArrayList<>();
        if (category == null) return results;
        for (K2703047_Product p : productStorage.values()) {
            if (p.getCategory() == category) {
                results.add(p);
            }
        }
        return results;
    }

    private void seedDefaultProducts() {
        // Vegetables
        saveWithoutFileUpdate(new K2703047_Product("PRD-V01", "Carrots (Nuwara Eliya)", K2703047_Category.VEGETABLES, 320.00, 50, "kg"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-V02", "Leeks (Fresh Cut)", K2703047_Category.VEGETABLES, 280.00, 35, "kg"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-V03", "Potatoes (Welimada)", K2703047_Category.VEGETABLES, 420.00, 80, "kg"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-V04", "Red Onions", K2703047_Category.VEGETABLES, 540.00, 45, "kg"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-V05", "Tomatoes (Ripe)", K2703047_Category.VEGETABLES, 360.00, 40, "kg"));

        // Fruits
        saveWithoutFileUpdate(new K2703047_Product("PRD-F01", "Cavendish Bananas", K2703047_Category.FRUITS, 280.00, 60, "kg"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-F02", "Red Fuji Apples (4 Pack)", K2703047_Category.FRUITS, 950.00, 30, "pack"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-F03", "Papaya (Red Lady)", K2703047_Category.FRUITS, 290.00, 25, "kg"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-F04", "Pineapple (Mauritius)", K2703047_Category.FRUITS, 450.00, 20, "unit"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-F05", "Fresh Oranges (Imported)", K2703047_Category.FRUITS, 850.00, 5, "kg")); // Low Stock for testing

        // Dairy
        saveWithoutFileUpdate(new K2703047_Product("PRD-D01", "Highland Fresh Milk 1L", K2703047_Category.DAIRY, 520.00, 40, "bottle"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-D02", "Pelwatte Buffalo Curd 1L", K2703047_Category.DAIRY, 680.00, 25, "pot"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-D03", "Kotmale Salted Butter 200g", K2703047_Category.DAIRY, 920.00, 30, "pack"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-D04", "Happy Cow Cheese Wedges", K2703047_Category.DAIRY, 1150.00, 20, "box"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-D05", "Anchor Milk Powder 400g", K2703047_Category.DAIRY, 1080.00, 0, "pack")); // Out of Stock for testing

        // Household Essentials
        saveWithoutFileUpdate(new K2703047_Product("PRD-H01", "Sunlight Dishwash Liquid 500ml", K2703047_Category.HOUSEHOLD_ESSENTIALS, 480.00, 35, "bottle"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-H02", "Surf Excel Detergent Powder 1kg", K2703047_Category.HOUSEHOLD_ESSENTIALS, 980.00, 40, "pack"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-H03", "Dettol Floor Cleaner 1L", K2703047_Category.HOUSEHOLD_ESSENTIALS, 1250.00, 25, "bottle"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-H04", "Harpic Toilet Cleaner 750ml", K2703047_Category.HOUSEHOLD_ESSENTIALS, 690.00, 30, "bottle"));
        saveWithoutFileUpdate(new K2703047_Product("PRD-H05", "Flora Kitchen Paper Towels 2-Pack", K2703047_Category.HOUSEHOLD_ESSENTIALS, 620.00, 20, "pack"));
    }

    private void saveWithoutFileUpdate(K2703047_Product p) {
        productStorage.put(p.getProductId().toUpperCase(), p);
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(storageFile))) {
            for (K2703047_Product p : productStorage.values()) {
                writer.println(String.format("%s|%s|%s|%.2f|%d|%s|%s",
                        p.getProductId(),
                        p.getProductName(),
                        p.getCategory().name(),
                        p.getUnitPrice(),
                        p.getStockQuantity(),
                        p.getStockStatus().name(),
                        p.getUnitOfMeasure()));
            }
        } catch (IOException e) {
            System.err.println("Failed to persist products: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        if (!storageFile.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(storageFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    String id = parts[0];
                    String name = parts[1];
                    K2703047_Category cat = K2703047_Category.valueOf(parts[2]);
                    double price = Double.parseDouble(parts[3]);
                    int qty = Integer.parseInt(parts[4]);
                    K2703047_StockStatus status = K2703047_StockStatus.valueOf(parts[5]);
                    String unit = parts[6];
                    K2703047_Product p = new K2703047_Product(id, name, cat, price, qty, status, unit);
                    productStorage.put(p.getProductId().toUpperCase(), p);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to read products file: " + e.getMessage());
        }
    }
}
