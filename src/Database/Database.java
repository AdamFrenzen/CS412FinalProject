package Database;

import Model.User;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.*;
import java.util.ArrayList;

public class Database {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private static Connection connection;

    public Database() {
        try {
            connection = DatabaseConnection.getConnection();
            initialize();
        } catch (SQLException e) {
            throw new RuntimeException("Could not initialize database", e);
        }
    }

    public static void initialize() {
        String createUser = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('ADMIN','CUSTOMER'))
                )
                """;

        String createCustomer = """
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER UNIQUE NOT NULL REFERENCES users(user_id),
                    name TEXT NOT NULL,
                    email TEXT NOT NULL
                )
                """;

        String createEquipment = """
                CREATE TABLE IF NOT EXISTS equipment (
                    equipment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL
                ) 
                """;

        String createEquipmentCheckout = """
                CREATE TABLE IF NOT EXISTS equipment_checkout (
                    equipment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL
                ) 
                """;

        try {
            Statement statement = connection.createStatement();
            statement.execute(createUser);
            statement.execute(createCustomer);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        /*
        try {
            insertDemoUser("admin", "Admin123!", "ADMIN", null, null);
            insertDemoUser("john","Customer123!", "CUSTOMER", "John Smith", "john@email.com");
            insertDemoUser("sarah", "Customer123!", "CUSTOMER", "Sarah Jones", "sarah@email.com");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
         */
    }

    public static User addUser(String username, String password) {
        try {
            insertDemoUser(username, password, User.Role.CUSTOMER.toString(), username, username);
            return findUser(username);
        } catch (SQLException err) {
            throw new RuntimeException(err);
        }
    }

    private static void insertDemoUser(String username, String password, String role, String name, String email) throws SQLException {
        String sql = """
                INSERT INTO users(username, password_hash, role)
                VALUES (?, ?, ?)
                """;
        try {
            PreparedStatement user = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            user.setString(1, username);
            user.setString(2, encoder.encode(password));
            user.setString(3, role);
            user.executeUpdate();

            if (name != null) {
                ResultSet keys = user.getGeneratedKeys();

                if (keys.next()) {
                    int userId = keys.getInt(1);

                    String customerSQL = """
                            INSERT INTO customers(user_id, name, email)
                            VALUES (?, ?, ?)
                            """;

                    PreparedStatement customer = connection.prepareStatement(customerSQL);
                    customer.setInt(1, userId);
                    customer.setString(2, name);
                    customer.setString(3, email);

                    customer.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static User authenticate(String username, String password) {
        User user = findUser(username);

        if (BCrypt.checkpw(password, user.getPasswordHash())) {
            System.out.println("It matches");
            return user;
        } else {
            System.out.println("It does not match");
            return null;
        }
    }

    private static User findUser(String username) {
        String sql = """
                SELECT user_id, username, password_hash, role
                FROM users
                WHERE username = ?
                """;

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, username);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return new User(
                        resultSet.getInt("user_id"),
                        resultSet.getString("username"),
                        resultSet.getString("password_hash"),
                        resultSet.getString("role")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not look up user", e);
        }

        return null;
    }

    public static ArrayList<String> getCustomers(User user) {

        if (user == null) {
            throw new SecurityException("Login required.");
        }

        ArrayList<String> customers = new ArrayList<>();

        String sql;

        if (user.getRole() == User.Role.ADMIN) {
            sql = "SELECT name, email FROM customers";
        } else {
            sql = "SELECT name, email FROM customers WHERE user_id = ?";
        }

        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            if (user.getRole() == User.Role.CUSTOMER) {
                ps.setInt(1, user.getUserId());
            }
            try {
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    customers.add(rs.getString("name") + " | " +
                            rs.getString("email"));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            System.out.println("Unable to retrieve customer data");
        }
        return customers;
    }
}
