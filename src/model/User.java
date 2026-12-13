package model;

public record User(int userId, String username, Role role, String name, String email) {
    public enum Role { ADMIN, CUSTOMER }

    public void requireAdmin() {
        if (role != Role.ADMIN) {
            throw new SecurityException("Administrator role required.");
        }
    }
}
