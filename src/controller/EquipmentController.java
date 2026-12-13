package controller;

import database.EquipmentDatabase;
import model.Equipment;
import model.InvalidOperationException;
import model.User;
import view.EquipmentPanel;

import javax.swing.JOptionPane;
import java.util.Optional;

public class EquipmentController {
    private final EquipmentPanel view;
    private final EquipmentDatabase equipment;
    private final User user;

    public EquipmentController(EquipmentPanel view, EquipmentDatabase equipment, User user) {
        this.view = view;
        this.equipment = equipment;
        this.user = user;
        view.addAddListener(e -> add());
        view.addSaveListener(e -> save());
        view.addRemoveListener(e -> remove());
        view.addSelectionListener(e -> showSelected());
        view.addShownListener(this::refresh);
    }

    private void add() {
        if (hasName()) {
            equipment.add(user, view.getEquipmentName(), view.getDescription());
            refresh();
        }
    }

    private void save() {
        if (hasName()) {
            equipment.update(user, selectedId(), view.getEquipmentName(), view.getDescription());
            refresh();
        }
    }

    private void remove() {
        try {
            equipment.remove(user, selectedId());
            refresh();
        } catch (InvalidOperationException e) {
            JOptionPane.showMessageDialog(view, e.getMessage());
        }
    }

    private void showSelected() {
        Optional<Equipment> selected = view.getSelected();
        view.setEditEnabled(selected.isPresent());
        selected.ifPresent(item -> view.setForm(item.name(), item.description()));
    }

    private void refresh() {
        view.setEquipment(equipment.getAll(user));
        view.setForm("", "");
        view.setEditEnabled(false);
    }

    private boolean hasName() {
        if (view.getEquipmentName().isBlank()) {
            JOptionPane.showMessageDialog(view, "Name is required.");
            return false;
        }
        return true;
    }

    // Save and Remove are enabled only while a row is selected.
    private int selectedId() {
        return view.getSelected().orElseThrow().equipmentId();
    }
}
