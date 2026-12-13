package view;

import model.Equipment;
import view.RecordTable.Column;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Optional;

public class AvailablePanel extends TabPanel {
    private final RecordTable<Equipment> table = new RecordTable<>(List.of(
            new Column<>("Name", Equipment::name),
            new Column<>("Description", Equipment::description)));
    private final JButton checkOutButton = new JButton("Check Out");

    public AvailablePanel() {
        JPanel buttons = new JPanel();
        buttons.add(checkOutButton);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void setEquipment(List<Equipment> equipment) {
        table.setRecords(equipment);
    }

    public Optional<Equipment> getSelected() {
        return table.getSelected();
    }

    public void setCheckOutEnabled(boolean enabled) {
        checkOutButton.setEnabled(enabled);
    }

    public void addCheckOutListener(ActionListener listener) {
        checkOutButton.addActionListener(listener);
    }

    public void addSelectionListener(ListSelectionListener listener) {
        table.getSelectionModel().addListSelectionListener(listener);
    }
}
