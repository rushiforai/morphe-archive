package io.github.slyakotdev.extension.unolingo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Framework fragment owns the document picker result across activity recreation. */
@SuppressWarnings("deprecation")
public final class Progress extends Fragment {
    private static final String TAG = "UnolingoProgress";
    private static final String FORMAT = "unolingo-progress-v1";
    private static final int EXPORT = 1, IMPORT = 2;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final String[] FIELDS = {"state", "time", "lastPlayed", "hints", "audits", "moves", "audited"};
    private static final String[] TABLES = {"puzzles", "scores"};

    public static void install(Activity a) {
        if (a.getFragmentManager().findFragmentByTag(TAG) == null) {
            a.getFragmentManager().beginTransaction().add(new Progress(), TAG).commit();
        }
        View preferences = a.findViewById(Puzzles.id(a, "preferences"));
        ((LinearLayout) preferences.getParent()).setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = Puzzles.toolbar(preferences);
        Puzzles.button(row, "Export progress", v -> picker(a, EXPORT));
        Puzzles.button(row, "Restore progress", v -> picker(a, IMPORT));
    }

    private static void picker(Activity a, int request) {
        Intent intent = new Intent(request == EXPORT ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("application/json");
        if (request == EXPORT) intent.putExtra(Intent.EXTRA_TITLE, "Unolingo-progress.json");
        Fragment owner = a.getFragmentManager().findFragmentByTag(TAG);
        if (owner == null) return;
        try {
            owner.startActivityForResult(intent, request);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(a, "No document picker available.", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onActivityResult(int request, int result, Intent data) {
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Activity a = getActivity();
        Context app = a.getApplicationContext();
        Uri file = data.getData();
        if (request == EXPORT) {
            IO.execute(() -> transfer(app, file, false));
        } else if (request == IMPORT) {
            new AlertDialog.Builder(a).setTitle("Restore progress?")
                    .setMessage("This replaces progress for puzzles in the file. Other puzzles are kept.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Restore", (d, w) -> IO.execute(() -> transfer(app, file, true))).show();
        }
    }

    private static void transfer(Context app, Uri file, boolean restore) {
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(app.getDatabasePath("unolingo.db").getPath(),
                null, restore ? SQLiteDatabase.OPEN_READWRITE : SQLiteDatabase.OPEN_READONLY)) {
            if (restore) {
                JSONObject backup = read(app, file);
                int count = restore(db, backup);
                long last = backup.optLong("last", 0);
                if (last > 0 && contains(backup.getJSONArray("puzzles"), last)) {
                    PreferenceManager.getDefaultSharedPreferences(app).edit()
                            .putLong("last_puzzle", last).putLong("last_level", last / 1000).apply();
                }
                message(app, "Restored progress for " + count + " puzzles.");
            } else {
                JSONObject backup = new JSONObject().put("format", FORMAT).put("last",
                        PreferenceManager.getDefaultSharedPreferences(app).getLong("last_puzzle", 0));
                for (String table : TABLES) {
                    JSONArray rows = new JSONArray();
                    String where = table.equals("puzzles") ? "state!=0 OR resets!=0 OR moves IS NOT NULL" : null;
                    try (Cursor c = db.query(table, null, where, null, null, null, "_id")) {
                        while (c.moveToNext()) {
                            JSONObject row = new JSONObject().put("_id", c.getLong(c.getColumnIndexOrThrow("_id")));
                            for (String key : FIELDS) {
                                int index = c.getColumnIndexOrThrow(key);
                                if (c.isNull(index)) row.put(key, JSONObject.NULL);
                                else if (c.getType(index) == Cursor.FIELD_TYPE_STRING) row.put(key, c.getString(index));
                                else row.put(key, c.getLong(index));
                            }
                            if (table.equals("puzzles")) row.put("resets", c.getInt(c.getColumnIndexOrThrow("resets")));
                            rows.put(row);
                        }
                    }
                    backup.put(table, rows);
                }
                try (OutputStream out = app.getContentResolver().openOutputStream(file, "wt")) {
                    out.write(backup.toString().getBytes(StandardCharsets.UTF_8));
                }
                message(app, "Exported progress for " + backup.getJSONArray("puzzles").length() + " puzzles.");
            }
        } catch (Exception e) {
            Log.w(TAG, "Progress transfer failed", e);
            message(app, restore ? "Restore failed. Check the file and puzzle availability." : "Export failed.");
        }
    }

    private static JSONObject read(Context app, Uri file) throws Exception {
        try (InputStream in = app.getContentResolver().openInputStream(file)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int n;
            while ((n = in.read(chunk)) != -1) {
                if (bytes.size() + n > 2 * 1024 * 1024) throw new IllegalArgumentException("File too large");
                bytes.write(chunk, 0, n);
            }
            return new JSONObject(bytes.toString("UTF-8"));
        }
    }

    private static boolean contains(JSONArray rows, long id) throws Exception {
        for (int i = 0; i < rows.length(); i++) if (rows.getJSONObject(i).getLong("_id") == id) return true;
        return false;
    }

    private static int restore(SQLiteDatabase db, JSONObject backup) throws Exception {
        if (!FORMAT.equals(backup.getString("format"))) throw new IllegalArgumentException("Unknown format");
        HashSet<Long> ids = new HashSet<>();
        HashSet<Long> replayIds = new HashSet<>();
        db.beginTransaction();
        try {
            for (String table : TABLES) {
                boolean main = table.equals("puzzles");
                JSONArray rows = backup.getJSONArray(table);
                if (rows.length() > 1472) throw new IllegalArgumentException("Invalid row count");
                for (int i = 0; i < rows.length(); i++) {
                    JSONObject row = rows.getJSONObject(i);
                    long id = row.getLong("_id");
                    if (main ? !ids.add(id) : !replayIds.remove(id)) throw new IllegalArgumentException("Invalid puzzle");
                    String[] key = {Long.toString(id)};
                    String board;
                    try (Cursor c = db.rawQuery("SELECT data FROM puzzles WHERE _id=?", key)) {
                        if (!c.moveToFirst()) throw new IllegalArgumentException("Puzzle not available");
                        board = c.getString(0);
                    }
                    ContentValues values = new ContentValues();
                    for (String field : FIELDS) {
                        if (field.equals("moves") || field.equals("audited")) {
                            if (row.get(field) == JSONObject.NULL) values.putNull(field);
                            else {
                                String grid = row.getString(field);
                                validateGrid(board, grid, field.equals("moves"));
                                values.put(field, grid);
                            }
                        } else {
                            long value = row.getLong(field);
                            if (value < (field.equals("time") ? -5000 : 0)
                                    || (field.equals("state") && value > 2)
                                    || ((field.equals("hints") || field.equals("audits")) && value > 1000000))
                                throw new IllegalArgumentException("Invalid counter");
                            values.put(field, value);
                        }
                    }
                    String moves = values.getAsString("moves");
                    if (values.getAsInteger("state") == 2 && (moves == null || moves.indexOf('#') >= 0))
                        throw new IllegalArgumentException("Incomplete solution");
                    if (main) {
                        int resets = row.getInt("resets");
                        if (resets < 0) throw new IllegalArgumentException("Invalid replay count");
                        if (resets > 0) replayIds.add(id);
                        values.put("resets", resets);
                        db.update("puzzles", values, "_id=?", key);
                        db.delete("scores", "_id=?", key);
                    } else {
                        values.put("_id", id);
                        db.insertOrThrow("scores", null, values);
                    }
                }
            }
            db.setTransactionSuccessful();
            return ids.size();
        } finally {
            db.endTransaction();
        }
    }

    private static void validateGrid(String board, String grid, boolean moves) {
        if (grid.length() != 100) throw new IllegalArgumentException("Invalid board size");
        int used = 0;
        for (int i = 0; i < 100; i++) {
            char original = board.charAt(i), move = grid.charAt(i);
            if (Character.isLowerCase(original) ? move != '#' && (move < 'a' || move > 'z') : original != move)
                throw new IllegalArgumentException("Invalid board cell");
            if (moves && move >= 'a' && move <= 'z') {
                int bit = 1 << (move - 'a');
                if ((used & bit) != 0) throw new IllegalArgumentException("Duplicate letter");
                used |= bit;
            }
        }
    }

    private static void message(Context context, String text) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }
}
