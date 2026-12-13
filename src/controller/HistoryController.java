package controller;

import database.CheckoutDatabase;
import model.User;
import view.HistoryPanel;

public class HistoryController {
    public HistoryController(HistoryPanel view, CheckoutDatabase checkouts, User user) {
        view.addShownListener(() -> view.setRecords(checkouts.getHistory(user)));
    }
}
