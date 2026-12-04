package View;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class DashboardPanel extends JFrame {

    private JTextArea output;
    private JTable equipmentTable;
    private JButton logoutButton;

    public DashboardPanel() {
        output = new JTextArea(12, 40);
        output.setEditable(false);

        logoutButton = new JButton("Logout");

        TableModel dataModel = new AbstractTableModel() {
            public int getColumnCount() { return 10; }
            public int getRowCount() { return 10;}
            public Object getValueAt(int row, int col) { return Integer.valueOf(row*col); }
        };
        equipmentTable = new JTable(dataModel);
        JScrollPane scrollpane = new JScrollPane(equipmentTable);

        JPanel buttons = new JPanel();
        buttons.add(logoutButton);

        add(buttons, BorderLayout.NORTH);
//        add(equipmentTable, BorderLayout.NORTH);
        add(equipmentTable, BorderLayout.CENTER);
//        add(new JScrollPane(output), BorderLayout.CENTER);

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