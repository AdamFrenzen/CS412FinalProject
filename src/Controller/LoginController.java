package Controller;

import Database.Database;
import Database.DatabaseConnection;
import Model.User;
import View.DashboardPanel;
import View.LoginPanel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginController {

    private LoginPanel view;

    public LoginController(LoginPanel view) {
        this.view = view;

        view.addActionListenerLogin(new LoginButtonListener());
    }

    private class LoginButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = view.getUsername();
            String password = view.getPassword();

            //TODO:
            // create a user by authenticating through the database
            // pass the user to the dashboard
            User user = Database.authenticate(username, password);
            showDashboard(user);
        }
    }

    private void showDashboard(User user) {
        DashboardPanel dashboard = new DashboardPanel();
        new DashboardController(dashboard, user);
        view.dispose();
    }

}