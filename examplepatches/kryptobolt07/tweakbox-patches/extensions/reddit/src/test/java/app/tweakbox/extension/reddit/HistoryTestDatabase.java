package app.tweakbox.extension.reddit;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Execute the production SQL on a real file without depending on Android framework stubs. */
final class HistoryTestDatabase implements ChatHistoryStore.Database {
    private final Connection connection;
    boolean failStream;

    HistoryTestDatabase(File file) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + file);
    }

    @Override public void write(String sql, Object... values) {
        if (failStream && sql.contains("INTO stream")) throw new IllegalStateException("Simulated full disk");
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) stmt.setObject(i + 1, values[i]);
            stmt.execute();
        } catch (SQLException error) { throw new AssertionError(error); }
    }

    @Override public void read(String sql, ChatHistoryStore.Reader reader, String... values) {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) stmt.setString(i + 1, values[i]);
            try (ResultSet results = stmt.executeQuery()) {
                while (results.next()) if (!reader.accept(new ChatHistoryStore.Row() {
                    @Override public String text(int index) {
                        try { return results.getString(index + 1); }
                        catch (SQLException error) { throw new AssertionError(error); }
                    }
                    @Override public long number(int index) {
                        try { return results.getLong(index + 1); }
                        catch (SQLException error) { throw new AssertionError(error); }
                    }
                })) return;
            }
        } catch (SQLException error) { throw new AssertionError(error); }
    }

    @Override public void transaction(Runnable work) {
        write("BEGIN");
        try {
            work.run();
            write("COMMIT");
        } catch (RuntimeException | Error failure) {
            write("ROLLBACK");
            throw failure;
        }
    }

    long count(String table) {
        long[] value = {0};
        read("SELECT count(*) FROM " + table, row -> {
            value[0] = row.number(0);
            return false;
        });
        return value[0];
    }

    @Override public void close() {
        try { connection.close(); }
        catch (SQLException error) { throw new AssertionError(error); }
    }
}
