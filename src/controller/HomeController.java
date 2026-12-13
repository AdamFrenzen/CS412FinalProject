package controller;

import database.Databases;
import model.User;
import model.User.Role;
import view.ActivityPanel;
import view.AvailablePanel;
import view.BorrowersPanel;
import view.CheckedOutPanel;
import view.EquipmentPanel;
import view.HistoryPanel;
import view.HomeView;
import view.LoginView;

public class HomeController {
    private final HomeView view;
    private final User user;
    private final Databases databases;

    public HomeController(HomeView view, User user, Databases databases) {
        this.view = view;
        this.user = user;
        this.databases = databases;
        if (user.role() == Role.ADMIN) {
            addAdminTabs();
        } else {
            addCustomerTabs();
        }
        view.addLogoutListener(e -> logout());
        view.setVisible(true);
    }

    private void addAdminTabs() {
        EquipmentPanel equipmentPanel = new EquipmentPanel();
        new EquipmentController(equipmentPanel, databases.equipment(), user);
        view.addTab("Equipment", equipmentPanel);

        BorrowersPanel borrowersPanel = new BorrowersPanel();
        new BorrowersController(borrowersPanel, databases.users(), user);
        view.addTab("Borrowers", borrowersPanel);

        ActivityPanel activityPanel = new ActivityPanel();
        new ActivityController(activityPanel, databases.checkouts(), user);
        view.addTab("Checkout Activity", activityPanel);
    }

    private void addCustomerTabs() {
        AvailablePanel availablePanel = new AvailablePanel();
        new AvailableController(availablePanel, databases.equipment(), databases.checkouts(), user);
        view.addTab("Available Equipment", availablePanel);

        CheckedOutPanel checkedOutPanel = new CheckedOutPanel();
        new CheckedOutController(checkedOutPanel, databases.checkouts(), user);
        view.addTab("Current Checkouts", checkedOutPanel);

        HistoryPanel historyPanel = new HistoryPanel();
        new HistoryController(historyPanel, databases.checkouts(), user);
        view.addTab("Checkout History", historyPanel);
    }

    private void logout() {
        view.dispose();
        new LoginController(new LoginView(), databases);
    }
}
