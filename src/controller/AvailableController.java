package controller;

import database.CheckoutDatabase;
import database.EquipmentDatabase;
import model.InvalidOperationException;
import model.User;
import view.AvailablePanel;

import javax.swing.JOptionPane;

public class AvailableController {
    private final AvailablePanel view;
    private final EquipmentDatabase equipment;
    private final CheckoutDatabase checkouts;
    private final User user;

    public AvailableController(AvailablePanel view, EquipmentDatabase equipment, CheckoutDatabase checkouts, User user) {
        this.view = view;
        this.equipment = equipment;
        this.checkouts = checkouts;
        this.user = user;
        view.addCheckOutListener(e -> checkOut());
        view.addSelectionListener(e -> view.setCheckOutEnabled(view.getSelected().isPresent()));
        view.addShownListener(this::refresh);
    }

    private void checkOut() {
        try {
            checkouts.checkOut(user, view.getSelected().orElseThrow().equipmentId());
        } catch (InvalidOperationException e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
        refresh();
    }

    private void refresh() {
        view.setEquipment(equipment.getAvailable());
        view.setCheckOutEnabled(false);
    }
}
