package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection open(String url) {
        try {
            Connection connection = DriverManager.getConnection(url);
            new SqlRunner(connection).update("PRAGMA foreign_keys = ON");
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException("Could not open database", e);
        }
    }
}
