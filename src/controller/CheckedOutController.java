package controller;

import database.CheckoutDatabase;
import model.InvalidOperationException;
import model.User;
import view.CheckedOutPanel;

import javax.swing.JOptionPane;

public class CheckedOutController {
    private final CheckedOutPanel view;
    private final CheckoutDatabase checkouts;
    private final User user;

    public CheckedOutController(CheckedOutPanel view, CheckoutDatabase checkouts, User user) {
        this.view = view;
        this.checkouts = checkouts;
        this.user = user;
        view.addReturnListener(e -> returnSelected());
        view.addSelectionListener(e -> view.setReturnEnabled(view.getSelected().isPresent()));
        view.addShownListener(this::refresh);
    }

    private void returnSelected() {
        try {
            checkouts.returnEquipment(user, view.getSelected().orElseThrow().checkoutId());
        } catch (InvalidOperationException e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
        refresh();
    }

    private void refresh() {
        view.setRecords(checkouts.getCheckedOut(user));
        view.setReturnEnabled(false);
    }
}
