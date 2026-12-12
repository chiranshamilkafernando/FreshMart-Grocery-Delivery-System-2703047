package freshmart.model;

/**
 * Concrete Administrator class extending K2703047_User.
 * Represents inventory and system managers with elevated permissions.
 *
 * @author Student ID: 2703047
 */
public class K2703047_Admin extends K2703047_User {
    private static final long serialVersionUID = 1L;

    private String employeeId;
    private String department;

    public K2703047_Admin(String userId, String employeeId, String fullName, String contactNumber,
                           String email, String department) {
        super(userId, fullName, contactNumber, email, "ADMIN");
        this.employeeId = employeeId;
        this.department = department;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getProfileSummary() {
        return String.format("Admin ID: %s | Staff ID: %s | Name: %s | Dept: %s | Email: %s",
                userId, employeeId, fullName, department, email);
    }
}
