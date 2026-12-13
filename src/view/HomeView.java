package view;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

public class HomeView extends JFrame {
    private final JTabbedPane tabs = new JTabbedPane();
    private final JButton logoutButton = new JButton("Log Out");

    public HomeView(String username) {
        super("Equipment Checkout: " + username);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        header.add(logoutButton);
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    public void addTab(String title, TabPanel<?> panel) {
        tabs.addTab(title, panel);
    }

    public void addLogoutListener(ActionListener listener) {
        logoutButton.addActionListener(listener);
    }
}
