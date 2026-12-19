package app.tweakbox.extension.reddit;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** Private extension storage. Reuse compiled statements for an entire batch of pages. */
final class ChatHistoryDatabase implements ChatHistoryStore.Database {
    private final SQLiteDatabase database;
    private final Map<String, SQLiteStatement> statements = new HashMap<>();

    ChatHistoryDatabase(File file, boolean readOnly) {
        database = readOnly ? SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY)
                : SQLiteDatabase.openOrCreateDatabase(file, null);
        if (readOnly) return;
        try {
            try (Cursor setting = database.rawQuery("PRAGMA secure_delete=ON", null)) { setting.moveToFirst(); }
        } catch (RuntimeException error) {
            database.close();
            throw error;
        }
    }

    @Override public void transaction(Runnable work) {
        database.beginTransaction();
        try {
            work.run();
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    @Override public void write(String sql, Object... values) {
        SQLiteStatement statement = statements.computeIfAbsent(sql, database::compileStatement);
        statement.clearBindings();
        for (int i = 0; i < values.length; i++) {
            Object value = values[i];
            if (value == null) statement.bindNull(i + 1);
            else if (value instanceof Number) statement.bindLong(i + 1, ((Number) value).longValue());
            else statement.bindString(i + 1, (String) value);
        }
        statement.execute();
    }

    @Override public void read(String sql, ChatHistoryStore.Reader reader, String... values) {
        try (Cursor cursor = database.rawQuery(sql, values)) {
            ChatHistoryStore.Row row = new ChatHistoryStore.Row() {
                @Override public String text(int i) { return cursor.getString(i); }
                @Override public long number(int i) { return cursor.getLong(i); }
            };
            while (cursor.moveToNext()) {
                if (Thread.currentThread().isInterrupted()) throw new IllegalStateException();
                if (!reader.accept(row)) return;
            }
        }
    }

    @Override public void close() {
        for (SQLiteStatement statement : statements.values()) statement.close();
        database.close();
    }
}
