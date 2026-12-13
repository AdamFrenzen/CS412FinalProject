import controller.LoginController;
import database.DatabaseConnection;
import database.Schema;
import database.UserDatabase;
import view.LoginView;

import javax.swing.SwingUtilities;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        Connection connection = DatabaseConnection.open("jdbc:sqlite:equipment.db");
        Schema.create(connection);
        UserDatabase users = new UserDatabase(connection);
        users.addDefaultAdmin();
        SwingUtilities.invokeLater(() -> new LoginController(new LoginView(), users));
    }
}
