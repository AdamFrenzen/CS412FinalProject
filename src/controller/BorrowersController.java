package controller;

import database.UserDatabase;
import model.User;
import view.BorrowersPanel;

public class BorrowersController {
    public BorrowersController(BorrowersPanel view, UserDatabase users, User user) {
        view.addShownListener(() -> view.setBorrowers(users.getBorrowers(user)));
    }
}
