package android.database;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

public class MatrixCursor implements Cursor {
    private final String[] columns;
    private final List<Object[]> rows = new ArrayList<>();
    private int pos = -1;
    private boolean closed = false;

    public MatrixCursor(String[] columnNames) {
        this(columnNames, 16);
    }

    public MatrixCursor(String[] columnNames, int initialCapacity) {
        this.columns = columnNames != null ? columnNames : new String[0];
    }

    public void addRow(Object[] columnValues) {
        Object[] row = new Object[columns.length];
        if (columnValues != null) {
            System.arraycopy(columnValues, 0, row, 0, Math.min(columns.length, columnValues.length));
        }
        rows.add(row);
    }

    private Object getVal(int columnIndex) {
        if (pos < 0 || pos >= rows.size()) {
            throw new IndexOutOfBoundsException("Cursor pos " + pos + " out of bounds");
        }
        return rows.get(pos)[columnIndex];
    }

    @Override public int getCount() { return rows.size(); }
    @Override public int getPosition() { return pos; }
    @Override public boolean move(int offset) { return moveToPosition(pos + offset); }
    @Override public boolean moveToPosition(int position) {
        if (position < -1) { pos = -1; return false; }
        if (position >= rows.size()) { pos = rows.size(); return false; }
        pos = position;
        return pos >= 0;
    }
    @Override public boolean moveToFirst() { return moveToPosition(0); }
    @Override public boolean moveToLast() { return moveToPosition(rows.size() - 1); }
    @Override public boolean moveToNext() { return moveToPosition(pos + 1); }
    @Override public boolean moveToPrevious() { return moveToPosition(pos - 1); }
    @Override public boolean isFirst() { return pos == 0 && !rows.isEmpty(); }
    @Override public boolean isLast() { return pos == rows.size() - 1 && !rows.isEmpty(); }
    @Override public boolean isBeforeFirst() { return rows.isEmpty() || pos < 0; }
    @Override public boolean isAfterLast() { return rows.isEmpty() || pos >= rows.size(); }

    @Override
    public int getColumnIndex(String columnName) {
        if (columnName == null) return -1;
        for (int i = 0; i < columns.length; i++) {
            if (columnName.equalsIgnoreCase(columns[i])) return i;
        }
        return -1;
    }

    @Override
    public int getColumnIndexOrThrow(String columnName) {
        int idx = getColumnIndex(columnName);
        if (idx < 0) throw new IllegalArgumentException("Column not found: " + columnName);
        return idx;
    }

    @Override public String getColumnName(int columnIndex) { return columns[columnIndex]; }
    @Override public String[] getColumnNames() { return columns; }
    @Override public int getColumnCount() { return columns.length; }

    @Override
    public byte[] getBlob(int columnIndex) {
        Object v = getVal(columnIndex);
        return v instanceof byte[] ? (byte[]) v : null;
    }

    @Override
    public String getString(int columnIndex) {
        Object v = getVal(columnIndex);
        return v != null ? String.valueOf(v) : null;
    }

    @Override public void copyStringToBuffer(int columnIndex, CharArrayBuffer buffer) {}

    @Override
    public short getShort(int columnIndex) {
        return (short) getLong(columnIndex);
    }

    @Override
    public int getInt(int columnIndex) {
        return (int) getLong(columnIndex);
    }

    @Override
    public long getLong(int columnIndex) {
        Object v = getVal(columnIndex);
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.parseLong(String.valueOf(v)); } catch (NumberFormatException e) { return 0L; }
    }

    @Override
    public float getFloat(int columnIndex) {
        return (float) getDouble(columnIndex);
    }

    @Override
    public double getDouble(int columnIndex) {
        Object v = getVal(columnIndex);
        if (v == null) return 0.0;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return Double.parseDouble(String.valueOf(v)); } catch (NumberFormatException e) { return 0.0; }
    }

    @Override
    public int getType(int columnIndex) {
        Object v = getVal(columnIndex);
        if (v == null) return FIELD_TYPE_NULL;
        if (v instanceof Integer || v instanceof Long || v instanceof Short) return FIELD_TYPE_INTEGER;
        if (v instanceof Float || v instanceof Double) return FIELD_TYPE_FLOAT;
        if (v instanceof byte[]) return FIELD_TYPE_BLOB;
        return FIELD_TYPE_STRING;
    }

    @Override
    public boolean isNull(int columnIndex) {
        return getVal(columnIndex) == null;
    }

    @Override public void deactivate() {}
    @Override public boolean requery() { return true; }
    @Override public void close() { closed = true; }
    @Override public boolean isClosed() { return closed; }
    @Override public void registerContentObserver(ContentObserver observer) {}
    @Override public void unregisterContentObserver(ContentObserver observer) {}
    @Override public void registerDataSetObserver(DataSetObserver observer) {}
    @Override public void unregisterDataSetObserver(DataSetObserver observer) {}
    @Override public void setNotificationUri(ContentResolver cr, Uri uri) {}
    @Override public Uri getNotificationUri() { return null; }
    @Override public boolean getWantsAllOnMoveCalls() { return false; }
    @Override public void setExtras(Bundle extras) {}
    @Override public Bundle getExtras() { return new Bundle(); }
    @Override public Bundle respond(Bundle extras) { return new Bundle(); }
}
