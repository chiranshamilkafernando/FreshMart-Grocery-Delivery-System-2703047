package freshmart.repository;

import freshmart.model.K2703047_Order;
import freshmart.model.K2703047_OrderStatus;
import java.io.*;
import java.util.*;

/**
 * Concrete repository managing customer delivery orders and invoice persistence.
 * Employs Java object serialization for robust persistent preservation of complete
 * order graphs, including line items and invoices.
 *
 * @author Student ID: 2703047
 */
public class K2703047_OrderRepository implements K2703047_IRepository<K2703047_Order, String> {

    private final Map<String, K2703047_Order> orderStorage = new LinkedHashMap<>();
    private final File storageFile;

    public K2703047_OrderRepository() {
        this(new File("data/orders.dat"));
    }

    public K2703047_OrderRepository(File storageFile) {
        this.storageFile = storageFile;
        File parent = storageFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        loadFromFile();
    }

    @Override
    public synchronized void save(K2703047_Order order) {
        if (order == null || order.getOrderId() == null) {
            throw new IllegalArgumentException("Cannot save null order");
        }
        orderStorage.put(order.getOrderId().toUpperCase(), order);
        saveToFile();
    }

    @Override
    public synchronized K2703047_Order findById(String id) {
        if (id == null) return null;
        return orderStorage.get(id.trim().toUpperCase());
    }

    @Override
    public synchronized List<K2703047_Order> findAll() {
        return new ArrayList<>(orderStorage.values());
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null) return false;
        boolean removed = orderStorage.remove(id.trim().toUpperCase()) != null;
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    @Override
    public synchronized boolean existsById(String id) {
        if (id == null) return false;
        return orderStorage.containsKey(id.trim().toUpperCase());
    }

    @Override
    public synchronized int count() {
        return orderStorage.size();
    }

    public synchronized List<K2703047_Order> findByCustomerId(String customerId) {
        List<K2703047_Order> customerOrders = new ArrayList<>();
        if (customerId == null) return customerOrders;
        String cleanId = customerId.trim();
        for (K2703047_Order o : orderStorage.values()) {
            if (o.getCustomer() != null && o.getCustomer().getUserId().equalsIgnoreCase(cleanId)) {
                customerOrders.add(o);
            }
        }
        return customerOrders;
    }

    public synchronized List<K2703047_Order> findByStatus(K2703047_OrderStatus status) {
        List<K2703047_Order> matched = new ArrayList<>();
        if (status == null) return matched;
        for (K2703047_Order o : orderStorage.values()) {
            if (o.getStatus() == status) {
                matched.add(o);
            }
        }
        return matched;
    }

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(storageFile))) {
            oos.writeObject(new ArrayList<>(orderStorage.values()));
        } catch (IOException e) {
            System.err.println("Failed to serialize orders: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        if (!storageFile.exists() || storageFile.length() == 0) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(storageFile))) {
            List<K2703047_Order> loaded = (List<K2703047_Order>) ois.readObject();
            for (K2703047_Order o : loaded) {
                orderStorage.put(o.getOrderId().toUpperCase(), o);
            }
        } catch (Exception e) {
            System.err.println("Note: Starting fresh order repository (data/orders.dat initialized): " + e.getMessage());
        }
    }
}
