package freshmart.model;

import java.io.Serializable;

/**
 * Abstract base class representing a user within the FreshMart system.
 * Demonstrates Abstraction and Inheritance as core Object-Oriented principles.
 * Subclasses specialize this class into Customer and Administrator personas.
 *
 * @author Student ID: 2703047
 */
public abstract class K2703047_User implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String userId;
    protected String fullName;
    protected String contactNumber;
    protected String email;
    protected String role;

    public K2703047_User(String userId, String fullName, String contactNumber, String email, String role) {
        this.userId = userId;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Abstract method enforcing Polymorphism: Subclasses must provide their
     * specific display profile summary representation.
     */
    public abstract String getProfileSummary();

    @Override
    public String toString() {
        return String.format("[%s] %s (%s, %s)", role, fullName, email, contactNumber);
    }
}
