package controller;

import database.CheckoutDatabase;
import model.User;
import view.ActivityPanel;

public class ActivityController {
    public ActivityController(ActivityPanel view, CheckoutDatabase checkouts, User user) {
        view.addShownListener(() -> view.setCheckouts(checkouts.getAll(user)));
    }
}
