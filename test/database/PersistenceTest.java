package database;

import model.InvalidOperationException;
import model.User;
import model.User.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersistenceTest {
    private static final User ADMIN = new User(0, "admin", Role.ADMIN, "Administrator", "admin@example.edu");

    @Test
    void dataSurvivesARestart(@TempDir Path folder) throws InvalidOperationException, SQLException {
        String url = "jdbc:sqlite:" + folder.resolve("equipment.db");
        try (Connection connection = start(url)) {
            UserDatabase users = new UserDatabase(connection);
            users.addUser("john", "secret", "John Smith", "john@example.edu");
            EquipmentDatabase equipment = new EquipmentDatabase(connection);
            equipment.add(ADMIN, "Camera", "Canon EOS R6");
            new CheckoutDatabase(connection).checkOut(
                    users.authenticate("john", "secret").orElseThrow(),
                    equipment.getAvailable().getFirst().equipmentId());
        }

        try (Connection connection = start(url)) {
            User john = new UserDatabase(connection).authenticate("john", "secret").orElseThrow();
            assertEquals("Camera", new CheckoutDatabase(connection).getCheckedOut(john).getFirst().equipmentName());
        }
    }

    private Connection start(String url) {
        Connection connection = DatabaseConnection.open(url);
        Schema.create(connection);
        return connection;
    }
}
