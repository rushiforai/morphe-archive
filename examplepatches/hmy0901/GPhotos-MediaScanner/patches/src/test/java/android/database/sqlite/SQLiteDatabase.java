package android.database.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Real SQLite-backed implementation of android.database.sqlite.SQLiteDatabase for JVM testing,
 * powered by org.xerial:sqlite-jdbc on the actual database file on disk.
 */
public final class SQLiteDatabase {
    public static final int CONFLICT_REPLACE = 5;

    public interface CursorFactory {}

    private final Connection conn;
    private boolean open = true;

    private SQLiteDatabase(Connection conn) {
        this.conn = conn;
    }

    public static SQLiteDatabase openOrCreateDatabase(File file, CursorFactory factory) {
        try {
            Class.forName("org.sqlite.JDBC");
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            Connection c = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
            return new SQLiteDatabase(c);
        } catch (Exception e) {
            throw new RuntimeException("Failed opening SQLite database at " + file, e);
        }
    }

    public boolean enableWriteAheadLogging() {
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA journal_mode=WAL;");
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean isOpen() {
        try {
            return open && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public synchronized void execSQL(String sql) {
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("SQLite execSQL failed: " + sql, e);
        }
    }

    public synchronized long insertWithOnConflict(
            String table,
            String nullColumnHack,
            ContentValues initialValues,
            int conflictAlgorithm
    ) {
        StringBuilder cols = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        List<Object> args = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Object> entry : initialValues.valueSet()) {
            if (i > 0) {
                cols.append(", ");
                placeholders.append(", ");
            }
            cols.append(entry.getKey());
            placeholders.append("?");
            args.add(entry.getValue());
            i++;
        }
        String verb = (conflictAlgorithm == CONFLICT_REPLACE) ? "INSERT OR REPLACE INTO " : "INSERT INTO ";
        String sql = verb + table + " (" + cols + ") VALUES (" + placeholders + ")";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, args);
            ps.executeUpdate();
            return 1L;
        } catch (SQLException e) {
            throw new RuntimeException("insertWithOnConflict failed: " + sql, e);
        }
    }

    public synchronized int update(
            String table,
            ContentValues values,
            String whereClause,
            String[] whereArgs
    ) {
        StringBuilder setPart = new StringBuilder();
        List<Object> args = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Object> entry : values.valueSet()) {
            if (i > 0) setPart.append(", ");
            setPart.append(entry.getKey()).append(" = ?");
            args.add(entry.getValue());
            i++;
        }
        if (whereArgs != null) {
            for (String w : whereArgs) args.add(w);
        }
        String sql = "UPDATE " + table + " SET " + setPart
                + (whereClause != null && !whereClause.isEmpty() ? (" WHERE " + whereClause) : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, args);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("update failed: " + sql, e);
        }
    }

    public synchronized Cursor rawQuery(String sql, String[] selectionArgs) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (selectionArgs != null) {
                for (int i = 0; i < selectionArgs.length; i++) {
                    ps.setString(i + 1, selectionArgs[i]);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                String[] colNames = new String[colCount];
                for (int i = 0; i < colCount; i++) {
                    String label = meta.getColumnLabel(i + 1);
                    colNames[i] = (label != null && !label.isEmpty()) ? label : meta.getColumnName(i + 1);
                }
                MatrixCursor mc = new MatrixCursor(colNames);
                while (rs.next()) {
                    Object[] row = new Object[colCount];
                    for (int i = 0; i < colCount; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    mc.addRow(row);
                }
                return mc;
            }
        } catch (SQLException e) {
            throw new RuntimeException("rawQuery failed: " + sql, e);
        }
    }

    private static void bindParams(PreparedStatement ps, List<Object> args) throws SQLException {
        for (int i = 0; i < args.size(); i++) {
            Object v = args.get(i);
            ps.setObject(i + 1, v);
        }
    }

    public synchronized void close() {
        open = false;
        try {
            conn.close();
        } catch (SQLException ignored) {
        }
    }
}
