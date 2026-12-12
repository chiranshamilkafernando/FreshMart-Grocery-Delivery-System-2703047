package freshmart.service;

import freshmart.algorithm.K2703047_Validator;
import freshmart.model.K2703047_Customer;
import freshmart.repository.K2703047_CustomerRepository;
import java.util.List;

/**
 * Service managing customer accounts, registration, profile maintenance,
 * and authentication lookups.
 *
 * @author Student ID: 2703047
 */
public class K2703047_CustomerService {

    private final K2703047_CustomerRepository customerRepository;

    public K2703047_CustomerService(K2703047_CustomerRepository customerRepository) {
        this.customerRepository = customerRepository != null ? customerRepository : new K2703047_CustomerRepository();
    }

    /**
     * Registers a new customer after rigorous business validation.
     *
     * @return K2703047_Customer on success, or throws IllegalArgumentException with error message
     */
    public synchronized K2703047_Customer registerCustomer(String nic, String fullName, String phone,
                                                           String address, String email) {
        String validationError = K2703047_Validator.validateCustomerRegistration(nic, fullName, phone, address, email);
        if (validationError != null) {
            throw new IllegalArgumentException(validationError);
        }

        String cleanNic = nic.trim().toUpperCase();
        if (customerRepository.findByNic(cleanNic) != null) {
            throw new IllegalArgumentException("A customer with NIC '" + cleanNic + "' is already registered.");
        }

        String cleanEmail = email.trim().toLowerCase();
        if (customerRepository.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("A customer with email '" + cleanEmail + "' is already registered.");
        }

        String customerId = generateCustomerId();
        K2703047_Customer customer = new K2703047_Customer(customerId, cleanNic, fullName.trim(),
                phone.trim(), address.trim(), cleanEmail);
        customerRepository.save(customer);
        return customer;
    }

    /**
     * Updates an existing customer's account profile.
     */
    public synchronized String updateCustomerProfile(String customerId, String fullName, String phone,
                                                     String address, String email) {
        K2703047_Customer customer = customerRepository.findById(customerId);
        if (customer == null) {
            return "Customer not found.";
        }

        if (fullName != null && fullName.trim().length() >= 2) {
            customer.setFullName(fullName.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            if (!K2703047_Validator.isValidPhone(phone)) {
                return "Invalid contact number format.";
            }
            customer.setContactNumber(phone.trim());
        }
        if (address != null && address.trim().length() >= 5) {
            customer.setDeliveryAddress(address.trim());
        }
        if (email != null && !email.trim().isEmpty()) {
            if (!K2703047_Validator.isValidEmail(email)) {
                return "Invalid email address format.";
            }
            K2703047_Customer existing = customerRepository.findByEmail(email);
            if (existing != null && !existing.getUserId().equalsIgnoreCase(customer.getUserId())) {
                return "Email address is already in use by another customer.";
            }
            customer.setEmail(email.trim().toLowerCase());
        }

        customerRepository.save(customer);
        return null; // Success
    }

    public K2703047_Customer getCustomerById(String customerId) {
        return customerRepository.findById(customerId);
    }

    public K2703047_Customer getCustomerByNic(String nic) {
        return customerRepository.findByNic(nic);
    }

    public K2703047_Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public List<K2703047_Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    private String generateCustomerId() {
        int count = customerRepository.count() + 1;
        String id;
        do {
            id = String.format("CUST-%04d", count++);
        } while (customerRepository.existsById(id));
        return id;
    }
}
