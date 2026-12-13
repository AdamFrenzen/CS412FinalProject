package view;

import model.User;
import view.RecordTable.Column;

import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.List;

public class BorrowersPanel extends TabPanel {
    private final RecordTable<User> table = new RecordTable<>(List.of(
            new Column<>("Username", User::username),
            new Column<>("Name", User::name),
            new Column<>("Email", User::email)));

    public BorrowersPanel() {
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setBorrowers(List<User> borrowers) {
        table.setRecords(borrowers);
    }
}
