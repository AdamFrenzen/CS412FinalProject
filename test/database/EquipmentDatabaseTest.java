package database;

import model.Equipment;
import model.User;
import model.User.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentDatabaseTest {
    private static final User ADMIN = new User(1, "admin", Role.ADMIN, "Administrator", "admin@example.edu");
    private static final User CUSTOMER = new User(2, "john", Role.CUSTOMER, "John Smith", "john@example.edu");

    private EquipmentDatabase equipment;

    @BeforeEach
    void createEmptyDatabase() {
        Connection connection = DatabaseConnection.open("jdbc:sqlite::memory:");
        Schema.create(connection);
        equipment = new EquipmentDatabase(connection);
    }

    @Test
    void addedEquipmentIsListed() {
        equipment.add(ADMIN, "Camera", "Canon EOS R6");

        Equipment camera = equipment.getAll(ADMIN).getFirst();

        assertEquals(new Equipment(camera.equipmentId(), "Camera", "Canon EOS R6"), camera);
    }

    @Test
    void equipmentIsListedByName() {
        equipment.add(ADMIN, "Tripod", "Carbon fiber");
        equipment.add(ADMIN, "Camera", "Canon EOS R6");

        assertEquals(List.of("Camera", "Tripod"), equipment.getAll(ADMIN).stream().map(Equipment::name).toList());
    }

    @Test
    void updateChangesNameAndDescription() {
        equipment.add(ADMIN, "Camera", "Canon EOS R6");
        int id = equipment.getAll(ADMIN).getFirst().equipmentId();

        equipment.update(ADMIN, id, "Video Camera", "Sony FX30");

        assertEquals(List.of(new Equipment(id, "Video Camera", "Sony FX30")), equipment.getAll(ADMIN));
    }

    @Test
    void removedEquipmentIsNotListed() {
        equipment.add(ADMIN, "Camera", "Canon EOS R6");
        int id = equipment.getAll(ADMIN).getFirst().equipmentId();

        equipment.remove(ADMIN, id);

        assertTrue(equipment.getAll(ADMIN).isEmpty());
    }

    @Test
    void customerCannotUseAdminMethods() {
        assertThrows(SecurityException.class, () -> equipment.getAll(CUSTOMER));
        assertThrows(SecurityException.class, () -> equipment.add(CUSTOMER, "Camera", "Canon EOS R6"));
        assertThrows(SecurityException.class, () -> equipment.update(CUSTOMER, 1, "Camera", "Canon EOS R6"));
        assertThrows(SecurityException.class, () -> equipment.remove(CUSTOMER, 1));
    }
}
