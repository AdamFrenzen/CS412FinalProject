package database;

import model.Equipment;
import model.InvalidOperationException;
import model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EquipmentDatabase {
    private final SqlRunner sql;

    public EquipmentDatabase(Connection connection) {
        sql = new SqlRunner(connection);
    }

    public List<Equipment> getAll(User user) {
        user.requireAdmin();
        return sql.query("""
                SELECT equipment_id, name, description
                FROM equipment
                WHERE removed = 0
                ORDER BY name
                """, this::toEquipment);
    }

    public List<Equipment> getAvailable() {
        return sql.query("""
                SELECT equipment_id, name, description
                FROM available_equipment
                ORDER BY name
                """, this::toEquipment);
    }

    public void add(User user, String name, String description) {
        user.requireAdmin();
        sql.update("""
                INSERT INTO equipment (name, description)
                VALUES (?, ?)
                """, name, description);
    }

    public void update(User user, int equipmentId, String name, String description) {
        user.requireAdmin();
        sql.update("""
                UPDATE equipment
                SET name = ?, description = ?
                WHERE equipment_id = ?
                """, name, description, equipmentId);
    }

    public void remove(User user, int equipmentId) throws InvalidOperationException {
        user.requireAdmin();
        int removed = sql.update("""
                UPDATE equipment
                SET removed = 1
                WHERE equipment_id IN (SELECT equipment_id FROM available_equipment WHERE equipment_id = ?)
                """, equipmentId);
        if (removed == 0) {
            throw new InvalidOperationException("Equipment that is checked out cannot be removed.");
        }
    }

    public void addDefaultEquipment() {
        sql.update("""
                INSERT INTO equipment (name, description)
                SELECT * FROM (VALUES
                    ('Camera', 'Canon EOS R6 with 24-105mm lens'),
                    ('Laptop', 'MacBook Pro 14 inch'),
                    ('Microphone', 'Rode NT-USB'),
                    ('Projector', 'Epson 1080p'),
                    ('Tripod', 'Carbon fiber, 60 inch'))
                WHERE NOT EXISTS (SELECT 1 FROM equipment)
                """);
    }

    private Equipment toEquipment(ResultSet row) throws SQLException {
        return new Equipment(
                row.getInt("equipment_id"),
                row.getString("name"),
                row.getString("description"));
    }
}
