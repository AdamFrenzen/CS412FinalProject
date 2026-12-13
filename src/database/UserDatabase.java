package database;

import model.InvalidOperationException;
import model.User;
import model.User.Role;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDatabase {
    // BCrypt refuses to hash anything longer.
    private static final int MAX_PASSWORD_BYTES = 72;

    private final Connection connection;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserDatabase(Connection connection) {
        this.connection = connection;
    }

    public Optional<User> authenticate(String username, String password) {
        String sql = """
                SELECT user_id, username, password_hash, role, name, email
                FROM users
                WHERE username = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet row = statement.executeQuery();
            if (row.next() && encoder.matches(password, row.getString("password_hash"))) {
                return Optional.of(toUser(row));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Could not authenticate user", e);
        }
    }

    public void addUser(String username, String password, String name, String email) throws InvalidOperationException {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new InvalidOperationException("That password is too long.");
        }
        if (!insert(username, password, Role.CUSTOMER, name, email)) {
            throw new InvalidOperationException("That username is taken.");
        }
    }

    public void addDefaultAdmin() {
        insert("admin", "admin", Role.ADMIN, "Administrator", "admin@example.edu");
    }

    private boolean insert(String username, String password, Role role, String name, String email) {
        String sql = """
                INSERT OR IGNORE INTO users (username, password_hash, role, name, email)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, encoder.encode(password));
            statement.setString(3, role.name());
            statement.setString(4, name);
            statement.setString(5, email);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Could not add user", e);
        }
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
