package view;

import model.Equipment;
import view.RecordTable.Column;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.List;

public class AvailablePanel extends TabPanel<Equipment> {
    private final JButton checkOutButton = new JButton("Check Out");

    public AvailablePanel() {
        super(List.of(
                new Column<>("Name", Equipment::name),
                new Column<>("Description", Equipment::description)));
        JPanel buttons = new JPanel();
        buttons.add(checkOutButton);
        add(buttons, BorderLayout.SOUTH);
    }

    public void setCheckOutEnabled(boolean enabled) {
        checkOutButton.setEnabled(enabled);
    }

    public void addCheckOutListener(ActionListener listener) {
        checkOutButton.addActionListener(listener);
    }
}
