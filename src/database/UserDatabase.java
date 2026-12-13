package database;

import model.InvalidOperationException;
import model.User;
import model.User.Role;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDatabase {
    private record Login(User user, String passwordHash) {}

    private final SqlRunner sql;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserDatabase(Connection connection) {
        sql = new SqlRunner(connection);
    }

    public Optional<User> authenticate(String username, String password) {
        List<Login> logins = sql.query("""
                SELECT user_id, username, password_hash, role, name, email
                FROM users
                WHERE username = ?
                """, this::toLogin, username);
        return logins.stream()
                .filter(login -> encoder.matches(password, login.passwordHash()))
                .map(Login::user)
                .findFirst();
    }

    public List<User> getBorrowers(User user) {
        user.requireAdmin();
        return sql.query("""
                SELECT user_id, username, role, name, email
                FROM users
                WHERE role = 'CUSTOMER'
                ORDER BY username
                """, this::toUser);
    }

    public void addUser(String username, String password, String name, String email) throws InvalidOperationException {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidOperationException("Password is too long.");
        }
        if (!insert(username, password, Role.CUSTOMER, name, email)) {
            throw new InvalidOperationException("That username is taken.");
        }
    }

    public void addDefaultUsers() {
        insert("admin", "admin", Role.ADMIN, "Administrator", "admin@example.edu");
        insert("customer", "customer", Role.CUSTOMER, "Sample Customer", "customer@example.edu");
        insert("customer2", "customer2", Role.CUSTOMER, "Second Customer", "customer2@example.edu");
    }

    private boolean insert(String username, String password, Role role, String name, String email) {
        return sql.update("""
                INSERT OR IGNORE INTO users (username, password_hash, role, name, email)
                VALUES (?, ?, ?, ?, ?)
                """, username, encoder.encode(password), role.name(), name, email) == 1;
    }

    private Login toLogin(ResultSet row) throws SQLException {
        return new Login(toUser(row), row.getString("password_hash"));
    }

    private User toUser(ResultSet row) throws SQLException {
        return new User(
                row.getInt("user_id"),
                row.getString("username"),
                Role.valueOf(row.getString("role")),
                row.getString("name"),
                row.getString("email"));
    }
}
