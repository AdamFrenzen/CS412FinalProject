import Controller.LoginController;
import Database.Database;
import View.LoginPanel;

public class Main {
    public static void main(String[] args) {
        new Database();
        LoginPanel login = new LoginPanel();

        new LoginController(login);
    }
}