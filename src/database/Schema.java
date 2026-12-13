package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class Schema {
    private static final String USERS = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER')),
                name TEXT NOT NULL,
                email TEXT NOT NULL
            )
            """;

    public static void create(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.execute(USERS);
        } catch (SQLException e) {
            throw new RuntimeException("Could not create schema", e);
        }
    }
}
