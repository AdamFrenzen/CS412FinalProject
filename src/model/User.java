package model;

public record User(int userId, String username, Role role, String name, String email) {
    public enum Role { ADMIN, CUSTOMER }
}
