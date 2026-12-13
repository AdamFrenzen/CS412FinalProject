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

    public static void create(Connection connection) {
        new SqlRunner(connection).update(USERS);
    }
}
