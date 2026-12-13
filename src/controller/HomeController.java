package controller;

import database.EquipmentDatabase;
import database.UserDatabase;
import model.User;
import model.User.Role;
import view.EquipmentPanel;
import view.HomeView;
import view.LoginView;

public class HomeController {
    private final HomeView view;
    private final User user;
    private final UserDatabase users;
    private final EquipmentDatabase equipment;

    public HomeController(HomeView view, User user, UserDatabase users, EquipmentDatabase equipment) {
        this.view = view;
        this.user = user;
        this.users = users;
        this.equipment = equipment;
        if (user.role() == Role.ADMIN) {
            addAdminTabs();
        }
        view.addLogoutListener(e -> logout());
        view.setVisible(true);
    }

    private void addAdminTabs() {
        EquipmentPanel equipmentPanel = new EquipmentPanel();
        new EquipmentController(equipmentPanel, equipment, user);
        view.addTab("Equipment", equipmentPanel);
    }

    private void logout() {
        view.dispose();
        new LoginController(new LoginView(), users, equipment);
    }
}
