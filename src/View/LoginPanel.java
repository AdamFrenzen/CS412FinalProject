package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class LoginPanel extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPanel jPanel;
    private JButton loginButton;
    private JButton signupButton;

    public LoginPanel() {
        jPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        jPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        loginButton = new JButton("Login");
        signupButton = new JButton("Sign Up");
        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);

        initializeLogin();
    }

    public void initializeLogin(){
        jPanel.add(new JLabel("Username:"));
        jPanel.add(usernameField);
        jPanel.add(new JLabel("Password:"));
        jPanel.add(passwordField);
        jPanel.add(loginButton);
        jPanel.add(signupButton);

        add(jPanel);

        pack();
        setVisible(true);
    }

    public String getUsername() {
        return usernameField.getText();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public void addActionListenerLogin(ActionListener listener){
        loginButton.addActionListener(listener);
    }

    public void addActionListenerSignup(ActionListener listener){
        signupButton.addActionListener(listener);
    }
}
