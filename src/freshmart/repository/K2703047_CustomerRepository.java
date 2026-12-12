package freshmart.repository;

import freshmart.model.K2703047_Customer;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Repository implementation for customer persistence and account lookups.
 *
 * @author Student ID: 2703047
 */
public class K2703047_CustomerRepository implements K2703047_IRepository<K2703047_Customer, String> {

    private final Map<String, K2703047_Customer> customerStorage = new LinkedHashMap<>();
    private final File storageFile;

    public K2703047_CustomerRepository() {
        this(new File("data/customers.txt"));
    }

    public K2703047_CustomerRepository(File storageFile) {
        this.storageFile = storageFile;
        File parent = storageFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        loadFromFile();
        if (customerStorage.isEmpty()) {
            seedDefaultCustomers();
            saveToFile();
        }
    }

    @Override
    public synchronized void save(K2703047_Customer customer) {
        if (customer == null || customer.getUserId() == null) {
            throw new IllegalArgumentException("Cannot save null customer");
        }
        customerStorage.put(customer.getUserId().toUpperCase(), customer);
        saveToFile();
    }

    @Override
    public synchronized K2703047_Customer findById(String id) {
        if (id == null) return null;
        return customerStorage.get(id.trim().toUpperCase());
    }

    @Override
    public synchronized List<K2703047_Customer> findAll() {
        return new ArrayList<>(customerStorage.values());
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null) return false;
        boolean removed = customerStorage.remove(id.trim().toUpperCase()) != null;
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    @Override
    public synchronized boolean existsById(String id) {
        if (id == null) return false;
        return customerStorage.containsKey(id.trim().toUpperCase());
    }

    @Override
    public synchronized int count() {
        return customerStorage.size();
    }

    public synchronized K2703047_Customer findByNic(String nic) {
        if (nic == null) return null;
        String clean = nic.trim().toUpperCase();
        for (K2703047_Customer c : customerStorage.values()) {
            if (c.getNic().equalsIgnoreCase(clean)) {
                return c;
            }
        }
        return null;
    }

    public synchronized K2703047_Customer findByEmail(String email) {
        if (email == null) return null;
        String clean = email.trim().toLowerCase();
        for (K2703047_Customer c : customerStorage.values()) {
            if (c.getEmail().equalsIgnoreCase(clean)) {
                return c;
            }
        }
        return null;
    }

    private void seedDefaultCustomers() {
        K2703047_Customer c1 = new K2703047_Customer("CUST-1001", "199412345678", "Kasun Wickramasinghe",
                "0771234567", "No. 45, Galle Road, Colombo 03", "kasun.w@example.com", LocalDate.now().minusDays(30));
        K2703047_Customer c2 = new K2703047_Customer("CUST-1002", "199856781234", "Amali Fernando",
                "0719876543", "No. 12, Kandy Road, Malabe", "amali.f@example.com", LocalDate.now().minusDays(15));
        customerStorage.put(c1.getUserId().toUpperCase(), c1);
        customerStorage.put(c2.getUserId().toUpperCase(), c2);
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(storageFile))) {
            for (K2703047_Customer c : customerStorage.values()) {
                writer.println(String.format("%s|%s|%s|%s|%s|%s|%s",
                        c.getUserId(),
                        c.getNic(),
                        c.getFullName(),
                        c.getContactNumber(),
                        c.getDeliveryAddress().replace("|", " "),
                        c.getEmail(),
                        c.getRegistrationDate().toString()));
            }
        } catch (IOException e) {
            System.err.println("Failed to persist customers: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        if (!storageFile.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(storageFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|");
                if (p.length >= 7) {
                    K2703047_Customer c = new K2703047_Customer(p[0], p[1], p[2], p[3], p[4], p[5], LocalDate.parse(p[6]));
                    customerStorage.put(c.getUserId().toUpperCase(), c);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to read customers file: " + e.getMessage());
        }
    }
}
