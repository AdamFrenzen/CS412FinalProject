package controller;

import database.UserDatabase;
import view.HomeView;
import view.LoginView;

public class HomeController {
    private final HomeView view;
    private final UserDatabase users;

    public HomeController(HomeView view, UserDatabase users) {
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
