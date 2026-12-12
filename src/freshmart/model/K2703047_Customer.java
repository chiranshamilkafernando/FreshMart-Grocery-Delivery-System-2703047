package freshmart.model;

import java.time.LocalDate;

/**
 * Concrete Customer class extending K2703047_User.
 * Encapsulates customer-specific attributes: National Identity Card (NIC),
 * delivery address, and registration date.
 *
 * @author Student ID: 2703047
 */
public class K2703047_Customer extends K2703047_User {
    private static final long serialVersionUID = 1L;

    private String nic;
    private String deliveryAddress;
    private LocalDate registrationDate;

    public K2703047_Customer(String userId, String nic, String fullName, String contactNumber,
                              String deliveryAddress, String email) {
        super(userId, fullName, contactNumber, email, "CUSTOMER");
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
        this.registrationDate = LocalDate.now();
    }

    public K2703047_Customer(String userId, String nic, String fullName, String contactNumber,
                              String deliveryAddress, String email, LocalDate registrationDate) {
        super(userId, fullName, contactNumber, email, "CUSTOMER");
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
        this.registrationDate = registrationDate != null ? registrationDate : LocalDate.now();
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public String getProfileSummary() {
        return String.format("Customer ID: %s | Name: %s | NIC: %s | Phone: %s | Email: %s | Address: %s",
                userId, fullName, nic, contactNumber, email, deliveryAddress);
    }
}
