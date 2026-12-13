package view;

import model.User;
import view.RecordTable.Column;

import java.util.List;

public class BorrowersPanel extends TabPanel<User> {
    public BorrowersPanel() {
        super(List.of(
                new Column<>("Username", User::username),
                new Column<>("Name", User::name),
                new Column<>("Email", User::email)));
    }
}
