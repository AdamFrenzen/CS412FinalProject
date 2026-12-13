package view;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class RecordTable<T> extends JTable {
    public record Column<T>(String header, Function<T, Object> value) {}

    private final List<Column<T>> columns;
    private final RecordModel model = new RecordModel();
    private List<T> records = List.of();

    public RecordTable(List<Column<T>> columns) {
        this.columns = columns;
        setModel(model);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    public void setRecords(List<T> records) {
        this.records = records;
        model.fireTableDataChanged();
    }

    public Optional<T> getSelected() {
        int row = getSelectedRow();
        return row < 0 ? Optional.empty() : Optional.of(records.get(row));
    }

    private class RecordModel extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return records.size();
        }

        @Override
        public int getColumnCount() {
            return columns.size();
        }

        @Override
        public String getColumnName(int column) {
            return columns.get(column).header();
        }

        @Override
        public Object getValueAt(int row, int column) {
            return columns.get(column).value().apply(records.get(row));
        }
    }
}
