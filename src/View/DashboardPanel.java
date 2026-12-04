package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class DashboardPanel extends JFrame {

    private JTextArea output;
    private JButton logoutButton;

    public DashboardPanel() {
        output = new JTextArea(12, 40);
        output.setEditable(false);

        logoutButton = new JButton("Logout");

        JPanel buttons = new JPanel();
        buttons.add(logoutButton);

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        pack();
    }

    public void logoutButtonActionListener(ActionListener listener) {
        logoutButton.addActionListener(listener);
    }

    public void displayCustomers(ArrayList<String> customers) {
        output.setText("");

        for (String customer : customers) {
            output.append(customer + "\n");
        }
    }
}