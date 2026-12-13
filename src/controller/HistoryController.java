package controller;

import database.CheckoutDatabase;
import model.Checkout;
import model.InvalidOperationException;
import model.User;
import view.HistoryPanel;

import javax.swing.JOptionPane;

public class HistoryController {
    private final HistoryPanel view;
    private final CheckoutDatabase checkouts;
    private final User user;

    public HistoryController(HistoryPanel view, CheckoutDatabase checkouts, User user) {
        this.view = view;
        this.checkouts = checkouts;
        this.user = user;
        view.addReturnListener(e -> returnSelected());
        view.addSelectionListener(e -> view.setReturnEnabled(view.getSelected().filter(Checkout::isOpen).isPresent()));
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
        view.setCheckouts(checkouts.getHistory(user));
        view.setReturnEnabled(false);
    }
}
