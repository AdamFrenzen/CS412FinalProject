package database;

import model.Checkout;
import model.InvalidOperationException;
import model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CheckoutDatabase {
    private static final int LOAN_DAYS = 14;

    private static final String CHECKOUTS = """
            SELECT checkout_id, username, equipment.name AS equipment_name, description,
                   checkout_date, due_date, return_date
            FROM checkout
            JOIN users USING (user_id)
            JOIN equipment USING (equipment_id)
            """;

    private final SqlRunner sql;

    public CheckoutDatabase(Connection connection) {
        sql = new SqlRunner(connection);
    }

    public List<Checkout> getAll(User user) {
        user.requireAdmin();
        return sql.query(CHECKOUTS + "ORDER BY checkout_id DESC", this::toCheckout);
    }

    public List<Checkout> getCheckedOut(User user) {
        return sql.query(
                CHECKOUTS + "WHERE user_id = ? AND return_date IS NULL ORDER BY checkout_id DESC",
                this::toCheckout, user.userId());
    }

    public List<Checkout> getHistory(User user) {
        return sql.query(
                CHECKOUTS + "WHERE user_id = ? AND return_date IS NOT NULL ORDER BY checkout_id DESC",
                this::toCheckout, user.userId());
    }

    public void checkOut(User user, int equipmentId) throws InvalidOperationException {
        LocalDate today = LocalDate.now();
        int checkedOut = sql.update("""
                INSERT INTO checkout (user_id, equipment_id, checkout_date, due_date)
                SELECT ?, equipment_id, ?, ?
                FROM available_equipment
                WHERE equipment_id = ?
                """, user.userId(), today, today.plusDays(LOAN_DAYS), equipmentId);
        if (checkedOut == 0) {
            throw new InvalidOperationException("That equipment is not available.");
        }
    }

    public void returnEquipment(User user, int checkoutId) throws InvalidOperationException {
        int returned = sql.update("""
                UPDATE checkout
                SET return_date = ?
                WHERE checkout_id = ? AND user_id = ? AND return_date IS NULL
                """, LocalDate.now(), checkoutId, user.userId());
        if (returned == 0) {
            throw new InvalidOperationException("That checkout is already returned.");
        }
    }

    private Checkout toCheckout(ResultSet row) throws SQLException {
        return new Checkout(
                row.getInt("checkout_id"),
                row.getString("username"),
                row.getString("equipment_name"),
                row.getString("description"),
                row.getObject("checkout_date", LocalDate.class),
                row.getObject("due_date", LocalDate.class),
                row.getObject("return_date", LocalDate.class));
    }
}
