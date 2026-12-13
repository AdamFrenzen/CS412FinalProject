package view;

import view.RecordTable.Column;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.Optional;

public abstract class TabPanel<T> extends JPanel {
    private final RecordTable<T> table;

    protected TabPanel(List<Column<T>> columns) {
        super(new BorderLayout());
        table = new RecordTable<>(columns);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setRecords(List<T> records) {
        table.setRecords(records);
    }

    public Optional<T> getSelected() {
        return table.getSelected();
    }

    public void addSelectionListener(ListSelectionListener listener) {
        table.getSelectionModel().addListSelectionListener(listener);
    }

    public void addShownListener(Runnable listener) {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                listener.run();
            }
        });
    }
}
