package app.eviepatches.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicBoolean;

public final class EvieBackupActivity extends Activity {
    public static final String EXPORT = "app.eviepatches.EXPORT";
    public static final String IMPORT = "app.eviepatches.IMPORT";
    private static final String TAG = "EviePatches";
    private static final int PICK_DOCUMENT = 7201;
    private static final String PROFILE = "com.voxel.simplesearchlauncher.model.managers.UserProfileManager";
    private static final String MANAGER = "com.voxel.simplesearchlauncher.model.managers.BackupRestoreManager";
    private static final AtomicBoolean OPERATION_ACTIVE = new AtomicBoolean();
    private boolean working;
    private boolean pickerStarted;
    private boolean exportRecovery;

    @Override public void onCreate(Bundle state) {
        if (EvieAppearance.available(this)) EvieAppearance.prepareRecovery(this);
        super.onCreate(state);
        TextView status = new TextView(this);
        status.setPadding(32, 32, 32, 32);
        status.setText("Evie backup and restore");
        setContentView(status);
        if (Build.VERSION.SDK_INT < 30) {
            showFailure("Local backup and restore requires Android 11 or newer.", null);
            return;
        }
        if (OPERATION_ACTIVE.get()) {
            showBusy();
            return;
        }
        pickerStarted = state != null && state.getBoolean("pickerStarted");
        exportRecovery = state != null && state.getBoolean("exportRecovery");
        if (state != null && state.getBoolean("working")) {
            showFailure("The previous operation was interrupted. No success was recorded.", null);
            return;
        }
        if (pendingFile().exists() && !pickerStarted) {
            new AlertDialog.Builder(this).setTitle("Interrupted restore")
                    .setMessage("Recover the layout saved before the interrupted restore?")
                    .setPositiveButton("Recover", (dialog, which) -> runWork(() -> restore(recoveryFile(), false)))
                    .setNegativeButton("Cancel", (dialog, which) -> finish()).setCancelable(false).show();
        } else if (!pickerStarted) {
            pickDocument();
        }
    }

    @Override public void onSaveInstanceState(Bundle state) {
        state.putBoolean("pickerStarted", pickerStarted);
        state.putBoolean("exportRecovery", exportRecovery);
        state.putBoolean("working", working);
        super.onSaveInstanceState(state);
    }

    private void pickDocument() {
        boolean exporting = EXPORT.equals(getIntent().getAction()) || exportRecovery;
        Intent intent = new Intent(exporting ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType(exporting ? "application/zip" : "*/*");
        if (exporting) intent.putExtra(Intent.EXTRA_TITLE, exportRecovery ? "evie-recovery.zip" : "evie-backup.zip");
        if (!exporting) intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/octet-stream"});
        pickerStarted = true;
        startActivityForResult(intent, PICK_DOCUMENT);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_DOCUMENT) return;
        pickerStarted = false;
        if (result != RESULT_OK || data == null || data.getData() == null) {
            finish();
            return;
        }
        Uri uri = data.getData();
        if (EXPORT.equals(getIntent().getAction()) || exportRecovery) {
            runWork(() -> export(uri));
        } else {
            new AlertDialog.Builder(this).setTitle("Replace current Evie layout?")
                    .setMessage("Import a ZIP exported by this patch. Current layout and settings will be replaced. "
                            + "A recovery snapshot is kept privately on this device.")
                    .setPositiveButton("Restore", (dialog, which) -> runWork(() -> {
                        File input = File.createTempFile("evie-import-", ".zip", getCacheDir());
                        try {
                            try (InputStream source = requireInput(uri); OutputStream target = new FileOutputStream(input)) {
                                BackupArchive.copyArchive(source, target);
                            }
                            restore(input, true);
                        } finally { remove(input); }
                    }))
                    .setNegativeButton("Cancel", (dialog, which) -> finish()).setCancelable(false).show();
        }
    }

    private interface Work { void run() throws IOException, ReflectiveOperationException, JSONException; }

    private void runWork(Work work) {
        if (!OPERATION_ACTIVE.compareAndSet(false, true)) {
            showBusy();
            return;
        }
        working = true;
        new Thread(() -> {
            try {
                work.run();
                runOnUiThread(() -> {
                    working = false;
                    Toast.makeText(this, "Evie backup operation completed.", Toast.LENGTH_LONG).show();
                    finish();
                });
            } catch (IOException | ReflectiveOperationException | JSONException | SQLiteException | SecurityException error) {
                runOnUiThread(() -> {
                    working = false;
                    showFailure("Backup operation failed: " + error.getMessage(), error);
                });
            } finally {
                OPERATION_ACTIVE.set(false);
            }
        }, "Evie-local-backup").start();
    }

    private void showBusy() {
        Log.w(TAG, "A backup operation is already running.");
        Toast.makeText(this, "Another backup operation is running. Please wait.", Toast.LENGTH_LONG).show();
        finish();
    }

    private void showFailure(String message, Exception error) {
        Log.e(TAG, message, error);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle("Evie backup").setMessage(message)
                .setNegativeButton("Close", (ignored, which) -> finish()).setCancelable(false);
        if (recoveryFile().isFile()) {
            dialog.setPositiveButton("Save recovery ZIP", (ignored, which) -> {
                exportRecovery = true;
                pickDocument();
            });
        }
        dialog.show();
    }

    private File recoveryFile() { return new File(getFilesDir(), "evie-restore-recovery.zip"); }
    private File pendingFile() { return new File(getFilesDir(), "evie-restore-pending"); }

    private File temporaryDirectory() throws IOException {
        File directory = new File(getCacheDir(), "evie-backup-" + UUID.randomUUID());
        if (!directory.mkdir()) throw new IOException("Cannot create backup staging directory.");
        return directory;
    }

    private static void remove(File file) {
        if (file.exists() && !file.delete()) Log.w(TAG, "Cannot remove temporary backup file: " + file.getName());
    }

    private static void clean(File directory) {
        for (String name : BackupArchive.ENTRIES) remove(new File(directory, name));
        remove(directory);
    }

    private String[] preferenceNames() throws ReflectiveOperationException {
        Class<?> profileClass = Class.forName(PROFILE);
        Object profile = profileClass.getMethod("getInstance").invoke(null);
        Object names = profileClass.getMethod("getRestorableUserDataTypeIds").invoke(profile);
        if (!(names instanceof String[])) throw new ReflectiveOperationException("Unknown Evie preferences format.");
        return Arrays.stream((String[]) names).filter(name -> !"launcher_data_favorites".equals(name)).toArray(String[]::new);
    }

    private JSONObject preferences() throws ReflectiveOperationException, JSONException {
        JSONArray list = new JSONArray();
        for (String name : preferenceNames()) {
            JSONObject values = new JSONObject();
            for (Map.Entry<String, ?> entry : getSharedPreferences(name, MODE_PRIVATE).getAll().entrySet()) {
                Object value = entry.getValue();
                String type;
                if (value instanceof Boolean) type = "boolean";
                else if (value instanceof Integer) type = "int";
                else if (value instanceof Long) type = "long";
                else if (value instanceof Float) type = "float";
                else if (value instanceof String) type = "string";
                else if (value instanceof Set<?>) {
                    type = "strings";
                    JSONArray strings = new JSONArray();
                    for (Object item : (Set<?>) value) {
                        if (!(item instanceof String)) throw new JSONException("Non-string preference set.");
                        strings.put(item);
                    }
                    value = strings;
                } else throw new JSONException("Unsupported preference type: " + entry.getKey());
                values.put(entry.getKey(), new JSONObject().put("type", type).put("value", value));
            }
            list.put(new JSONObject().put("name", name).put("values", values));
        }
        return new JSONObject().put("format", "load-patches-evie").put("version", 1).put("preferences", list);
    }

    private void snapshot(File output) throws IOException, ReflectiveOperationException, JSONException {
        File directory = temporaryDirectory();
        try {
            FutureTask<JSONObject> capture = new FutureTask<>(this::preferences);
            runOnUiThread(capture);
            try {
                Files.write(new File(directory, "prefs.json").toPath(), capture.get().toString().getBytes(StandardCharsets.UTF_8));
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IOException("Backup interrupted.", error);
            } catch (ExecutionException error) {
                throw new IOException("Could not read Evie preferences.", error.getCause());
            }
            snapshotDatabase("launcher.db", new File(directory, "launcher.db"));
            snapshotDatabase("APPS_INFO_DB", new File(directory, "apps_info.db"));
            BackupArchive.write(directory, output);
        } finally { clean(directory); }
    }

    private void snapshotDatabase(String name, File output) throws IOException {
        File source = getDatabasePath(name);
        if (!source.isFile()) throw new IOException("Open Evie and finish setup before backing up: " + name);
        try (SQLiteDatabase database = SQLiteDatabase.openDatabase(source.getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            database.execSQL("VACUUM INTO ?", new Object[]{output.getPath()});
        }
    }

    private void export(Uri uri) throws IOException, ReflectiveOperationException, JSONException {
        File temporary = File.createTempFile("evie-export-", ".zip", getCacheDir());
        try {
            if (!exportRecovery) snapshot(temporary);
            File source = exportRecovery ? recoveryFile() : temporary;
            try (InputStream input = new FileInputStream(source); OutputStream output = requireOutput(uri)) {
                BackupArchive.copyArchive(input, output);
            }
        } finally { remove(temporary); }
    }

    private InputStream requireInput(Uri uri) throws IOException {
        InputStream input = getContentResolver().openInputStream(uri);
        if (input == null) throw new IOException("Document provider did not open the backup.");
        return input;
    }

    private OutputStream requireOutput(Uri uri) throws IOException {
        OutputStream output = getContentResolver().openOutputStream(uri, "wt");
        if (output == null) throw new IOException("Document provider did not open the destination.");
        return output;
    }

    private void restore(File archive, boolean saveRecovery) throws IOException, ReflectiveOperationException, JSONException {
        File directory = temporaryDirectory();
        try {
            BackupArchive.stage(archive, directory);
            JSONObject prefs = new JSONObject(new String(Files.readAllBytes(new File(directory, "prefs.json").toPath()),
                    StandardCharsets.UTF_8));
            validatePreferences(prefs);
            for (String name : new String[]{"launcher.db", "apps_info.db"}) {
                try (SQLiteDatabase database = SQLiteDatabase.openDatabase(new File(directory, name).getPath(), null,
                        SQLiteDatabase.OPEN_READONLY);
                     Cursor check = database.rawQuery("PRAGMA quick_check", null)) {
                    if (!check.moveToFirst() || !"ok".equals(check.getString(0)) || check.moveToNext()) {
                        throw new IOException("Invalid launcher database: " + name);
                    }
                    String target = "apps_info.db".equals(name) ? "APPS_INFO_DB" : name;
                    try (SQLiteDatabase current = SQLiteDatabase.openDatabase(getDatabasePath(target).getPath(), null,
                            SQLiteDatabase.OPEN_READONLY)) {
                        if (database.getVersion() != current.getVersion() || !schema(database).equals(schema(current))) {
                            throw new IOException("Backup database does not match this Evie version: " + name);
                        }
                    }
                }
            }
            if (saveRecovery) {
                File recovery = File.createTempFile("evie-recovery-", ".zip", getFilesDir());
                try {
                    snapshot(recovery);
                    if (!recovery.renameTo(recoveryFile())) throw new IOException("Cannot keep the recovery snapshot.");
                } finally { remove(recovery); }
            }
            try (OutputStream marker = new FileOutputStream(pendingFile())) { marker.write(1); }
            restoreDatabase(new File(directory, "launcher.db"), "launcher.db");
            restoreDatabase(new File(directory, "apps_info.db"), "APPS_INFO_DB");
            closeProviders();
            FutureTask<Void> apply = new FutureTask<>(() -> {
                applyPreferences(prefs);
                Class<?> managerClass = Class.forName(MANAGER);
                Object manager = managerClass.getConstructor(Activity.class).newInstance(this);
                managerClass.getMethod("lambda$restoreFromZipInputStream$4", managerClass, Activity.class)
                        .invoke(null, manager, this);
                return null;
            });
            runOnUiThread(apply);
            try { apply.get(); }
            catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IOException("Restore interrupted; recovery snapshot retained.", error);
            } catch (ExecutionException error) {
                throw new IOException("Could not reload Evie; recovery snapshot retained.", error.getCause());
            }
            if (!pendingFile().delete()) throw new IOException("Could not clear the restore recovery marker.");
        } finally { clean(directory); }
    }

    private void validatePreferences(JSONObject prefs) throws JSONException, IOException, ReflectiveOperationException {
        if (!"load-patches-evie".equals(prefs.getString("format")) || prefs.getInt("version") != 1) {
            throw new IOException("Choose a ZIP exported by this patch.");
        }
        Set<String> expected = new HashSet<>(Arrays.asList(preferenceNames()));
        JSONArray list = prefs.getJSONArray("preferences");
        for (int i = 0; i < list.length(); i++) {
            JSONObject group = list.getJSONObject(i);
            String name = group.getString("name");
            if (!expected.remove(name)) throw new IOException("Unknown or duplicate preference group.");
            JSONObject values = group.getJSONObject("values");
            java.util.Iterator<String> keys = values.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject entry = values.getJSONObject(key);
                Object value = entry.get("value");
                EviePreferences.validate(name, key, entry.getString("type"), value);
                switch (entry.getString("type")) {
                    case "boolean": if (!(value instanceof Boolean)) throw new JSONException("Invalid boolean."); break;
                    case "int":
                        if (!(value instanceof Number) || ((Number) value).longValue() < Integer.MIN_VALUE
                                || ((Number) value).longValue() > Integer.MAX_VALUE
                                || ((Number) value).doubleValue() != ((Number) value).longValue()) throw new JSONException("Invalid integer.");
                        break;
                    case "long":
                        if (!(value instanceof Integer) && !(value instanceof Long)) throw new JSONException("Invalid long.");
                        break;
                    case "float":
                        if (!(value instanceof Number) || !Float.isFinite(((Number) value).floatValue())) throw new JSONException("Invalid float.");
                        break;
                    case "string": if (!(value instanceof String)) throw new JSONException("Invalid string."); break;
                    case "strings":
                        if (!(value instanceof JSONArray)) throw new JSONException("Invalid string set.");
                        JSONArray strings = (JSONArray) value;
                        for (int index = 0; index < strings.length(); index++) {
                            if (!(strings.get(index) instanceof String)) throw new JSONException("Invalid string set item.");
                        }
                        break;
                    default: throw new JSONException("Unknown preference value type.");
                }
            }
        }
        if (!expected.isEmpty()) throw new IOException("Backup is missing Evie preference groups.");
    }

    private void applyPreferences(JSONObject prefs) throws JSONException, IOException {
        JSONArray list = prefs.getJSONArray("preferences");
        for (int i = 0; i < list.length(); i++) {
            JSONObject group = list.getJSONObject(i);
            SharedPreferences.Editor editor = getSharedPreferences(group.getString("name"), MODE_PRIVATE).edit().clear();
            JSONObject values = group.getJSONObject("values");
            java.util.Iterator<String> keys = values.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject entry = values.getJSONObject(key);
                switch (entry.getString("type")) {
                    case "boolean": editor.putBoolean(key, entry.getBoolean("value")); break;
                    case "int": editor.putInt(key, entry.getInt("value")); break;
                    case "long": editor.putLong(key, entry.getLong("value")); break;
                    case "float": editor.putFloat(key, (float) entry.getDouble("value")); break;
                    case "string": editor.putString(key, entry.getString("value")); break;
                    case "strings":
                        JSONArray array = entry.getJSONArray("value");
                        Set<String> strings = new HashSet<>();
                        for (int index = 0; index < array.length(); index++) strings.add(array.getString(index));
                        editor.putStringSet(key, strings);
                        break;
                    default: throw new JSONException("Unknown preference value type.");
                }
            }
            if (!editor.commit()) throw new IOException("Could not persist restored preferences.");
        }
    }

    private void closeProviders() throws ReflectiveOperationException {
        for (String provider : new String[]{"com.voxel.launcher3.LauncherProvider",
                "com.voxel.simplesearchlauncher.model.AppsInfoProvider"}) {
            Class.forName(provider).getMethod("closeDB", Context.class).invoke(null, this);
        }
    }

    private static String schema(SQLiteDatabase database) {
        StringBuilder schema = new StringBuilder();
        try (Cursor cursor = database.rawQuery(
                "SELECT type, name, sql FROM sqlite_master WHERE name NOT LIKE 'sqlite_%' ORDER BY type, name", null)) {
            while (cursor.moveToNext()) {
                for (int column = 0; column < 3; column++) {
                    schema.append(cursor.getString(column)).append('\n');
                }
            }
        }
        return schema.toString();
    }

    private void restoreDatabase(File source, String name) {
        // Keep the database inode: Evie's live providers can still hold connections to it.
        try (SQLiteDatabase database = SQLiteDatabase.openDatabase(getDatabasePath(name).getPath(), null,
                SQLiteDatabase.OPEN_READWRITE)) {
            ArrayList<String> tables = new ArrayList<>();
            boolean sequence;
            try (Cursor cursor = database.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name", null)) {
                while (cursor.moveToNext()) tables.add("\"" + cursor.getString(0).replace("\"", "\"\"") + "\"");
            }
            try (Cursor cursor = database.rawQuery("SELECT name FROM sqlite_master WHERE name='sqlite_sequence'", null)) {
                sequence = cursor.moveToFirst();
            }
            database.execSQL("ATTACH DATABASE ? AS evie_restore", new Object[]{source.getPath()});
            database.beginTransaction();
            try {
                for (String table : tables) database.execSQL("DELETE FROM main." + table);
                for (String table : tables) {
                    database.execSQL("INSERT INTO main." + table + " SELECT * FROM evie_restore." + table);
                }
                if (sequence) {
                    database.execSQL("DELETE FROM main.sqlite_sequence");
                    database.execSQL("INSERT INTO main.sqlite_sequence SELECT * FROM evie_restore.sqlite_sequence");
                }
                database.setTransactionSuccessful();
            } finally {
                database.endTransaction();
            }
        }
    }

    @Override public void onBackPressed() {
        if (working) Toast.makeText(this, "Please wait for the backup operation.", Toast.LENGTH_SHORT).show();
        else super.onBackPressed();
    }
}
