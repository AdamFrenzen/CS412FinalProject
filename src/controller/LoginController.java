package controller;

import database.EquipmentDatabase;
import database.UserDatabase;
import model.User;
import view.HomeView;
import view.LoginView;
import view.SignUpView;

import javax.swing.JOptionPane;

public class LoginController {
    private final LoginView view;
    private final UserDatabase users;
    private final EquipmentDatabase equipment;

    public LoginController(LoginView view, UserDatabase users, EquipmentDatabase equipment) {
        this.view = view;
        this.users = users;
        this.equipment = equipment;
        view.addLoginListener(e -> login());
        view.addSignUpListener(e -> showSignUp());
        view.setVisible(true);
    }

    private void login() {
        users.authenticate(view.getUsername(), view.getPassword()).ifPresentOrElse(
                this::showHome,
                () -> JOptionPane.showMessageDialog(view, "Wrong username or password."));
    }

    private void showSignUp() {
        new SignUpController(new SignUpView(view), users);
    }

    private void showHome(User user) {
        view.dispose();
        new HomeController(new HomeView(user.username()), user, users, equipment);
    }
}
