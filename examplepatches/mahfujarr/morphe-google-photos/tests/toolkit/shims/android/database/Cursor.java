package android.database;

import java.util.ArrayList;
import java.util.List;

public interface Cursor extends java.io.Closeable {
    boolean moveToFirst();
    boolean moveToNext();
    int getColumnIndex(String columnName);
    String getString(int columnIndex);
    long getLong(int columnIndex);
    int getInt(int columnIndex);
    int getCount();
    @Override void close();
}
