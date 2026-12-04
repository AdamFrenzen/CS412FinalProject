package Model;

public class User {
    public enum Role { ADMIN, CUSTOMER }

    private final int userId;
    private final String username;
    private final String passwordHash;
    private final Role role;

    public User(int userId, String username, String passwordHash, String role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = Role.valueOf(role);
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
}