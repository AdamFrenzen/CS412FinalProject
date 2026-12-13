package view;

import model.Checkout;
import view.RecordTable.Column;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.List;

public class HistoryPanel extends TabPanel<Checkout> {
    private final JButton returnButton = new JButton("Return");

    public HistoryPanel() {
        super(List.of(
                new Column<>("Equipment", Checkout::equipmentName),
                new Column<>("Description", Checkout::equipmentDescription),
                new Column<>("Checked Out", Checkout::checkoutDate),
                new Column<>("Due", Checkout::dueDate),
                new Column<>("Returned", Checkout::returnDate)));
        JPanel buttons = new JPanel();
        buttons.add(returnButton);
        add(buttons, BorderLayout.SOUTH);
    }

    public void setReturnEnabled(boolean enabled) {
        returnButton.setEnabled(enabled);
    }

    public void addReturnListener(ActionListener listener) {
        returnButton.addActionListener(listener);
    }
}
