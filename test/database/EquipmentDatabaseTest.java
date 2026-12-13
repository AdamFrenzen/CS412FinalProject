package database;

import model.Equipment;
import model.InvalidOperationException;
import model.User;
import model.User.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    void equipmentIsListedInNameOrder() {
        equipment.add(ADMIN, "Tripod", "Carbon fiber");
        equipment.add(ADMIN, "Camera", "Canon EOS R6");

        assertEquals(List.of("Camera", "Tripod"), names());
    }

    @Test
    void updateChangesOnlyTheGivenEquipment() {
        equipment.add(ADMIN, "Camera", "Canon EOS R6");
        equipment.add(ADMIN, "Tripod", "Carbon fiber");
        int cameraId = equipment.getAll(ADMIN).getFirst().equipmentId();

        equipment.update(ADMIN, cameraId, "Video Camera", "Sony FX30");

        assertEquals(new Equipment(cameraId, "Video Camera", "Sony FX30"), equipment.getAll(ADMIN).getLast());
        assertEquals(List.of("Tripod", "Video Camera"), names());
    }

    @Test
    void removeHidesOnlyTheGivenEquipment() throws InvalidOperationException {
        equipment.add(ADMIN, "Camera", "Canon EOS R6");
        equipment.add(ADMIN, "Tripod", "Carbon fiber");
        int cameraId = equipment.getAll(ADMIN).getFirst().equipmentId();

        equipment.remove(ADMIN, cameraId);

        assertEquals(List.of("Tripod"), names());
    }

    @Test
    void customerCannotReadOrChangeEquipment() {
        equipment.add(ADMIN, "Camera", "Canon EOS R6");
        List<Equipment> before = equipment.getAll(ADMIN);
        int cameraId = before.getFirst().equipmentId();

        assertThrows(SecurityException.class, () -> equipment.getAll(CUSTOMER));
        assertThrows(SecurityException.class, () -> equipment.add(CUSTOMER, "Tripod", "Carbon fiber"));
        assertThrows(SecurityException.class, () -> equipment.update(CUSTOMER, cameraId, "Stolen", "Stolen"));
        assertThrows(SecurityException.class, () -> equipment.remove(CUSTOMER, cameraId));
        assertEquals(before, equipment.getAll(ADMIN));
    }

    @Test
    void defaultEquipmentFillsOnlyAnEmptyTable() {
        equipment.addDefaultEquipment();
        equipment.addDefaultEquipment();

        assertEquals(List.of("Camera", "Laptop", "Microphone", "Projector", "Tripod"), names());
    }

    private List<String> names() {
        return equipment.getAll(ADMIN).stream().map(Equipment::name).toList();
    }
}
