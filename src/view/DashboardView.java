package view;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

public class DashboardView extends JFrame {
    private final JButton logoutButton = new JButton("Log Out");

    public DashboardView(String username) {
        super("Equipment Checkout: " + username);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        header.add(logoutButton);
        add(header, BorderLayout.NORTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    public void addLogoutListener(ActionListener listener) {
        logoutButton.addActionListener(listener);
    }
}
