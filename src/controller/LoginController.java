package controller;

import database.Databases;
import model.User;
import view.HomeView;
import view.LoginView;
import view.SignUpView;

import javax.swing.JOptionPane;

public class LoginController {
    private final LoginView view;
    private final Databases databases;

    public LoginController(LoginView view, Databases databases) {
        this.view = view;
        this.databases = databases;
        view.addLoginListener(e -> login());
        view.addSignUpListener(e -> showSignUp());
        view.setVisible(true);
    }

    private void login() {
        databases.users().authenticate(view.getUsername(), view.getPassword()).ifPresentOrElse(
                this::showHome,
                () -> JOptionPane.showMessageDialog(view, "Wrong username or password."));
    }

    private void showSignUp() {
        new SignUpController(new SignUpView(view), databases.users());
    }

    private void showHome(User user) {
        view.dispose();
        new HomeController(new HomeView(user.username()), user, databases);
    }
}
