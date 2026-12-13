package database;

import java.sql.Connection;

public class Schema {
    private static final String USERS = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY,
                username TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER')),
                name TEXT NOT NULL,
                email TEXT NOT NULL
            )
            """;

    private static final String EQUIPMENT = """
            CREATE TABLE IF NOT EXISTS equipment (
                equipment_id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                removed INTEGER NOT NULL DEFAULT 0
            )
            """;

    public static void create(Connection connection) {
        SqlRunner sql = new SqlRunner(connection);
        sql.update(USERS);
        sql.update(EQUIPMENT);
    }
}
