package controller;

import database.UserDatabase;
import view.DashboardView;
import view.LoginView;

public class DashboardController {
    private final DashboardView view;
    private final UserDatabase users;

    public DashboardController(DashboardView view, UserDatabase users) {
        this.view = view;
        this.users = users;
        view.addLogoutListener(e -> logout());
        view.setVisible(true);
    }

    private void logout() {
        view.dispose();
        new LoginController(new LoginView(), users);
    }
}
