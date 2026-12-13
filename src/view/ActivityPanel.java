package view;

import model.Checkout;
import view.RecordTable.Column;

import java.util.List;

public class ActivityPanel extends TabPanel<Checkout> {
    public ActivityPanel() {
        super(List.of(
                new Column<>("Borrower", Checkout::borrowerUsername),
                new Column<>("Equipment", Checkout::equipmentName),
                new Column<>("Description", Checkout::equipmentDescription),
                new Column<>("Checked Out", Checkout::checkoutDate),
                new Column<>("Due", Checkout::dueDate),
                new Column<>("Returned", Checkout::returnDate)));
    }
}
