package view;

import model.Equipment;
import view.RecordTable.Column;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Optional;

public class EquipmentPanel extends JPanel {
    private final RecordTable<Equipment> table = new RecordTable<>(List.of(
            new Column<>("Name", Equipment::name),
            new Column<>("Description", Equipment::description)));
    private final JTextField nameField = new JTextField(12);
    private final JTextField descriptionField = new JTextField(24);
    private final JButton addButton = new JButton("Add");
    private final JButton saveButton = new JButton("Save Changes");
    private final JButton removeButton = new JButton("Remove");

    public EquipmentPanel() {
        super(new BorderLayout());
        JPanel fields = new JPanel();
        fields.add(new JLabel("Name:"));
        fields.add(nameField);
        fields.add(new JLabel("Description:"));
        fields.add(descriptionField);
        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(saveButton);
        buttons.add(removeButton);
        JPanel form = new JPanel(new GridLayout(2, 1));
        form.add(fields);
        form.add(buttons);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
    }

    public void setEquipment(List<Equipment> equipment) {
        table.setRecords(equipment);
    }

    public Optional<Equipment> getSelected() {
        return table.getSelected();
    }

    // Not getName: that would override Component.getName.
    public String getEquipmentName() {
        return nameField.getText();
    }

    public String getDescription() {
        return descriptionField.getText();
    }

    public void setForm(String name, String description) {
        nameField.setText(name);
        descriptionField.setText(description);
    }

    public void setEditEnabled(boolean enabled) {
        saveButton.setEnabled(enabled);
        removeButton.setEnabled(enabled);
    }

    public void addAddListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    public void addSaveListener(ActionListener listener) {
        saveButton.addActionListener(listener);
    }

    public void addRemoveListener(ActionListener listener) {
        removeButton.addActionListener(listener);
    }

    public void addSelectionListener(ListSelectionListener listener) {
        table.getSelectionModel().addListSelectionListener(listener);
    }
}
