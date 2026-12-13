import controller.LoginController;
import database.CheckoutDatabase;
import database.DatabaseConnection;
import database.Databases;
import database.EquipmentDatabase;
import database.Schema;
import database.UserDatabase;
import view.LoginView;

import javax.swing.SwingUtilities;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        Connection connection = DatabaseConnection.open("jdbc:sqlite:equipment.db");
        Schema.create(connection);
        Databases databases = new Databases(
                new UserDatabase(connection),
                new EquipmentDatabase(connection),
                new CheckoutDatabase(connection));
        databases.users().addDefaultUsers();
        databases.equipment().addDefaultEquipment();
        SwingUtilities.invokeLater(() -> new LoginController(new LoginView(), databases));
    }
}
