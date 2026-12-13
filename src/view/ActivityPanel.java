package view;

import model.Checkout;
import view.RecordTable.Column;

import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.List;

public class ActivityPanel extends TabPanel {
    private final RecordTable<Checkout> table = new RecordTable<>(List.of(
            new Column<>("Borrower", Checkout::borrowerUsername),
            new Column<>("Equipment", Checkout::equipmentName),
            new Column<>("Checked Out", Checkout::checkoutDate),
            new Column<>("Due", Checkout::dueDate),
            new Column<>("Returned", Checkout::returnDate)));

    public ActivityPanel() {
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setCheckouts(List<Checkout> checkouts) {
        table.setRecords(checkouts);
    }
}
