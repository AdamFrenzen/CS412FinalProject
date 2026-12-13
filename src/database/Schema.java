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

    private static final String CHECKOUT = """
            CREATE TABLE IF NOT EXISTS checkout (
                checkout_id INTEGER PRIMARY KEY,
                user_id INTEGER NOT NULL REFERENCES users (user_id),
                equipment_id INTEGER NOT NULL REFERENCES equipment (equipment_id),
                checkout_date TEXT NOT NULL,
                due_date TEXT NOT NULL,
                return_date TEXT
            )
            """;

    // The one definition of availability: not removed and not checked out.
    private static final String AVAILABLE_EQUIPMENT = """
            CREATE VIEW IF NOT EXISTS available_equipment AS
            SELECT equipment_id, name, description
            FROM equipment
            WHERE removed = 0
              AND equipment_id NOT IN (SELECT equipment_id FROM checkout WHERE return_date IS NULL)
            """;

    public static void create(Connection connection) {
        SqlRunner sql = new SqlRunner(connection);
        sql.update(USERS);
        sql.update(EQUIPMENT);
        sql.update(CHECKOUT);
        sql.update(AVAILABLE_EQUIPMENT);
    }
}
