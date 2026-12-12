package android.database;

import java.util.ArrayList;
import java.util.List;

public class MatrixCursor implements Cursor {
    private final String[] columns;
    private final List<Object[]> rows = new ArrayList<>();
    private int pos = -1;

    public MatrixCursor(String[] columnNames) {
        this(columnNames, 4);
    }

    public MatrixCursor(String[] columnNames, int initialCapacity) {
        this.columns = columnNames != null ? columnNames : new String[0];
    }

    public void addRow(Object[] columnValues) {
        rows.add(columnValues);
    }

    @Override public boolean moveToFirst() { pos = rows.isEmpty() ? -1 : 0; return !rows.isEmpty(); }
    @Override public boolean moveToNext() { if (pos + 1 < rows.size()) { pos++; return true; } return false; }
    @Override public int getColumnIndex(String columnName) {
        for (int i = 0; i < columns.length; i++) if (columns[i].equals(columnName)) return i;
        return -1;
    }
    @Override public String getString(int c) { Object v = rows.get(pos)[c]; return v != null ? v.toString() : null; }
    @Override public long getLong(int c) { Object v = rows.get(pos)[c]; return v instanceof Number ? ((Number) v).longValue() : 0L; }
    @Override public int getInt(int c) { Object v = rows.get(pos)[c]; return v instanceof Number ? ((Number) v).intValue() : 0; }
    @Override public int getCount() { return rows.size(); }
    @Override public void close() {}
}
