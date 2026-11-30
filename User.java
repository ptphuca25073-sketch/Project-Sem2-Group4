package bugreportingsystem.model;

/**
 * User account model representing staff members across departments.
 */
public class User {
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String role; // ADMIN, DISPATCH_ORDER, ACCOUNTS, CALL_CENTER, TECH_SUPPORT
    private String email;
    private String status;
    private String region; // "North Region", "Central Region", "South Region", or "ALL"

    public User() {}

    public User(int userId, String username, String password, String fullName, String role, String email, String status) {
        this(userId, username, password, fullName, role, email, status, "ALL");
    }

    public User(int userId, String username, String password, String fullName, String role, String email, String status, String region) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.status = status;
        this.region = region;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
