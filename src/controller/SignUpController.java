package controller;

import database.UserDatabase;
import model.InvalidOperationException;
import view.SignUpView;

import javax.swing.JOptionPane;
import java.util.stream.Stream;

public class SignUpController {
    private final SignUpView view;
    private final UserDatabase users;

    public SignUpController(SignUpView view, UserDatabase users) {
        this.view = view;
        this.users = users;
        view.addCreateListener(e -> createAccount());
        view.setVisible(true);
    }

    private void createAccount() {
        if (hasBlankField()) {
            JOptionPane.showMessageDialog(view, "All fields are required.");
            return;
        }
        try {
            users.addUser(view.getUsername(), view.getPassword(), view.getFullName(), view.getEmail());
            JOptionPane.showMessageDialog(view, "Account created. You can now log in.");
            view.dispose();
        } catch (InvalidOperationException e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
    }

    private boolean hasBlankField() {
        return Stream.of(view.getUsername(), view.getPassword(), view.getFullName(), view.getEmail())
                .anyMatch(String::isBlank);
    }
}
