package view;

import model.Checkout;
import view.RecordTable.Column;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Optional;

public class HistoryPanel extends TabPanel {
    private final RecordTable<Checkout> table = new RecordTable<>(List.of(
            new Column<>("Equipment", Checkout::equipmentName),
            new Column<>("Checked Out", Checkout::checkoutDate),
            new Column<>("Due", Checkout::dueDate),
            new Column<>("Returned", Checkout::returnDate)));
    private final JButton returnButton = new JButton("Return");

    public HistoryPanel() {
        JPanel buttons = new JPanel();
        buttons.add(returnButton);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void setCheckouts(List<Checkout> checkouts) {
        table.setRecords(checkouts);
    }

    public Optional<Checkout> getSelected() {
        return table.getSelected();
    }

    public void setReturnEnabled(boolean enabled) {
        returnButton.setEnabled(enabled);
    }

    public void addReturnListener(ActionListener listener) {
        returnButton.addActionListener(listener);
    }

    public void addSelectionListener(ListSelectionListener listener) {
        table.getSelectionModel().addListSelectionListener(listener);
    }
}
