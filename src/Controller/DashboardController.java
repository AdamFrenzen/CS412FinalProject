package Controller;

import Database.Database;
import Model.User;
import View.DashboardPanel;
import View.LoginPanel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DashboardController {

    private DashboardPanel view;
    private User user;

    public DashboardController(DashboardPanel view, User user) {
        this.view = view;
        this.user = user;

        view.logoutButtonActionListener(new LogoutButtonListener());

        loadCustomers();
        view.setVisible(true);
    }

    private void loadCustomers() {
        // TODO:
        //  Retrieve customer information from Database
        //  and send it to be what is displayed
        view.displayCustomers(Database.getCustomers(this.user));
    }

    private class LogoutButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            view.dispose();
            LoginPanel loginView = new LoginPanel();
            new LoginController(loginView);
        }
    }
}