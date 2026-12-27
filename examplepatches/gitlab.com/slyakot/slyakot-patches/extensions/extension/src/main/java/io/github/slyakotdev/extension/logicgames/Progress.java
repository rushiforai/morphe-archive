package io.github.slyakotdev.extension.logicgames;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/** SAF backup of progress only. Xamarin loads the board cache once per process. */
@SuppressWarnings("deprecation")
public final class Progress extends Fragment {
    private static final String TAG = "LogicGamesProgress";
    private static final String META = "progress.json";
    private static final int EXPORT = 31, IMPORT = 32;
    private static final int LIMIT = 64 * 1024 * 1024;
    // More than any of the apps has levels (LogicGames has the most, 10863).
    private static final int MAX_BOARDS = 11000;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean busy;

    static void install(Activity a) {
        if (a.getFragmentManager().findFragmentByTag(TAG) == null) {
            a.getFragmentManager().beginTransaction().add(new Progress(), TAG).commit();
        }
    }

    static void show(Activity a) {
        if (busy) {
            message(a, "A progress transfer is running.");
            return;
        }
        Play.dialog(a).setTitle("Puzzle progress")
                .setItems(new String[]{"Export progress", "Restore progress"}, (d, item) -> {
                    boolean save = item == 0;
                    Intent picker = new Intent(save ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                            .addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip");
                    if (save) picker.putExtra(Intent.EXTRA_TITLE, Game.of(a).name() + "-progress.zip");
                    Fragment owner = a.getFragmentManager().findFragmentByTag(TAG);
                    try {
                        if (owner != null) owner.startActivityForResult(picker, save ? EXPORT : IMPORT);
                    } catch (ActivityNotFoundException e) {
                        message(a, "No file picker is available.");
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    @Override public void onActivityResult(int request, int result, Intent intent) {
        if (request != EXPORT && request != IMPORT) return;
        if (result != Activity.RESULT_OK || intent == null || intent.getData() == null || busy) return;
        Activity a = getActivity();
        if (a == null) return;
        Uri uri = intent.getData();
        Context app = a.getApplicationContext();
        busy = true;
        IO.execute(() -> {
            try {
                if (request == EXPORT) {
                    int saved = export(app, uri);
                    message(app, "Exported progress and " + saved + " saved boards.");
                } else {
                    File stage = directory(app, "stage");
                    require(!directory(app, "pending").exists());
                    clear(directory(app, "previous"));
                    JSONObject data = unpack(app, uri, stage);
                    MAIN.post(() -> confirm(a, stage, data));
                    return;
                }
            } catch (Exception error) {
                if (request == IMPORT) discard(directory(app, "stage"));
                message(app, request == EXPORT ? "Export failed. Check available storage."
                        : "Cannot restore this file. Choose a valid " + Game.of(app).title + " "
                                + Game.of(app).version + " backup.");
            }
            MAIN.post(() -> busy = false);
        });
    }

    private static void confirm(Activity a, File stage, JSONObject data) {
        if (a.isDestroyed() || a.isFinishing()) {
            IO.execute(() -> discard(stage));
            busy = false;
            return;
        }
        Play.dialog(a).setTitle("Restore progress?")
                .setMessage("Replace all saved boards and favorites with this backup of "
                        + data.optInt("boards") + " boards and " + data.optJSONArray("solved").length()
                        + " solved puzzles? The game will close. Open it again to finish restoring.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Restore and close", (d, w) -> {
                    if (!stage.renameTo(directory(a, "pending"))) {
                        message(a, "Could not prepare restore.");
                        return;
                    }
                    // A warm activity restart retains the old Xamarin puzzleStatuses dictionary.
                    // The user has explicitly chosen to close. Apply on the next cold start,
                    // before any managed activity can overwrite the restored preferences.
                    a.finishAffinity();
                    MAIN.postDelayed(() -> android.os.Process.killProcess(android.os.Process.myPid()), 400);
                }).setOnDismissListener(d -> {
                    IO.execute(() -> discard(stage));
                    busy = false;
                }).show();
    }

    private static File directory(Context app, String name) {
        return new File(app.getNoBackupFilesDir(), "logicgames-" + name);
    }

    private static boolean isBoard(Game game, String name) {
        return name.startsWith("SaveGame") && game.isPuzzle(name.substring(8));
    }

    private static int export(Context app, Uri uri) throws Exception {
        Game game = Game.of(app);
        SharedPreferences p = Play.prefs(app);
        JSONObject data = new JSONObject().put("format", game.backup)
                .put("solved", new JSONArray(p.getStringSet("SolvedPuzzles", Collections.emptySet())))
                .put("daily", new JSONArray(p.getStringSet("SolvedDailyPuzzles", Collections.emptySet())))
                .put("favorites", new JSONArray(p.getStringSet("FavoritePuzzles", Collections.emptySet())))
                .put("score", p.getInt("PuzzlesSolvedScore", 0)).put("time", p.getInt("PlaytimeSeconds", 0))
                .put("hints", p.getInt("HintCount", 0)).put("recent", p.getInt("RecentGameType", 0));
        int count = 0, remaining = LIMIT;
        try (OutputStream stream = app.getContentResolver().openOutputStream(uri, "wt");
             ZipOutputStream zip = new ZipOutputStream(stream)) {
            for (File file : files(app.getFilesDir())) {
                if (!isBoard(game, file.getName())) continue;
                zip.putNextEntry(new ZipEntry(file.getName()));
                try (FileInputStream in = new FileInputStream(file)) {
                    remaining -= copyBoard(game, in, zip, remaining);
                }
                zip.closeEntry();
                require(++count <= MAX_BOARDS);
            }
            zip.putNextEntry(new ZipEntry(META));
            zip.write(data.put("boards", count).toString().getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return count;
    }

    private static JSONObject unpack(Context app, Uri uri, File stage) throws Exception {
        Game game = Game.of(app);
        clear(stage);
        require(stage.mkdir());
        int count = 0, remaining = LIMIT;
        try (InputStream stream = app.getContentResolver().openInputStream(uri);
             ZipInputStream zip = new ZipInputStream(stream)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                boolean meta = META.equals(name);
                require(meta || (isBoard(game, name) && ++count <= MAX_BOARDS));
                File target = new File(stage, name);
                require(target.createNewFile());
                try (FileOutputStream out = new FileOutputStream(target)) {
                    if (meta) copy(zip, out, 1024 * 1024);
                    else remaining -= copyBoard(game, zip, out, remaining);
                }
                zip.closeEntry();
            }
        }
        JSONObject data = metadata(game, stage);
        require(data.get("boards") instanceof Integer && data.getInt("boards") == count);
        return data;
    }

    private static int copyBoard(Game game, InputStream in, OutputStream out, int remaining) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int size = copy(in, bytes, Math.min(remaining, 2 * 1024 * 1024));
        BoardFile.validate(bytes.toByteArray(), game);
        bytes.writeTo(out);
        return size;
    }

    private static JSONObject metadata(Game game, File dir) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream in = new FileInputStream(new File(dir, META))) {
            copy(in, bytes, 1024 * 1024);
        }
        JSONObject data = new JSONObject(bytes.toString("UTF-8"));
        require(game.backup.equals(data.getString("format")));
        values(data, "solved", game);
        // Backups made before daily puzzles were included have no such list.
        if (data.has("daily")) values(data, "daily", game);
        values(data, "favorites", null);
        for (String key : new String[]{"score", "time", "hints", "recent"}) {
            require(data.get(key) instanceof Integer);
            long value = data.getLong(key);
            require(value >= 0 && value <= (key.equals("recent") ? game.types - 1 : Integer.MAX_VALUE));
        }
        return data;
    }

    private static Set<String> values(JSONObject data, String key, Game ids) throws Exception {
        JSONArray items = data.getJSONArray(key);
        require(items.length() <= (ids != null ? MAX_BOARDS : 116));
        Set<String> result = new HashSet<>();
        for (int i = 0; i < items.length(); i++) {
            require(items.get(i) instanceof String);
            String value = items.getString(i);
            require(ids != null ? ids.isPuzzle(value) : value.length() <= 100);
            require(result.add(value));
        }
        return result;
    }

    static void applyPending(Context app) {
        File pending = directory(app, "pending");
        if (!pending.isDirectory()) return;
        File previous = directory(app, "previous");
        File live = app.getFilesDir();
        // The metadata is removed only after success or a completed rollback.
        if (!new File(pending, META).exists()) {
            discard(pending);
            IO.execute(() -> discard(previous));
            return;
        }
        Game game = Game.of(app);
        try {
            JSONObject data = metadata(game, pending);
            SharedPreferences prefs = Play.prefs(app);
            SharedPreferences.Editor edit = prefs.edit()
                    .putStringSet("SolvedPuzzles", values(data, "solved", game))
                    .putStringSet("FavoritePuzzles", values(data, "favorites", null))
                    .putInt("PuzzlesSolvedScore", data.getInt("score"))
                    .putInt("PlaytimeSeconds", data.getInt("time"))
                    .putInt("HintCount", data.getInt("hints"))
                    .putInt("RecentGameType", data.getInt("recent"))
                    .putString("GameTypeToResume", "");
            if (data.has("daily")) edit.putStringSet("SolvedDailyPuzzles", values(data, "daily", game));
            // Keep the original files until all replacements and the preference commit succeed.
            if (!previous.exists()) require(previous.mkdir());
            if (!new File(previous, "ready").exists()) {
                moveBoards(game, live, previous);
                require(new File(previous, "ready").createNewFile());
            }
            moveBoards(game, pending, live);
            // Android updates the in-memory map even if writing to disk fails.
            SharedPreferences.Editor rollback = prefs.edit()
                    .putStringSet("SolvedPuzzles", prefs.getStringSet("SolvedPuzzles", null))
                    .putStringSet("SolvedDailyPuzzles", prefs.getStringSet("SolvedDailyPuzzles", null))
                    .putStringSet("FavoritePuzzles", prefs.getStringSet("FavoritePuzzles", null))
                    .putString("GameTypeToResume", prefs.getString("GameTypeToResume", null));
            for (String key : new String[]{"PuzzlesSolvedScore", "PlaytimeSeconds", "HintCount", "RecentGameType"}) {
                if (prefs.contains(key)) rollback.putInt(key, prefs.getInt(key, 0));
                else rollback.remove(key);
            }
            if (!edit.commit()) {
                rollback.apply();
                throw new IOException("Cannot write progress");
            }
        } catch (Exception error) {
            try {
                if (new File(previous, "ready").exists()) moveBoards(game, live, pending);
                if (previous.exists()) moveBoards(game, previous, live);
                clear(previous);
                clear(pending);
            } catch (IOException ignored) {
                // Keep the recovery directories if storage is unavailable.
            }
            message(app, "Restore failed. Check available storage.");
            return;
        }
        // Never roll back a committed restore because cleanup failed. If interrupted
        // before removing pending, the ready marker makes reapplying it idempotent.
        discard(pending);
        if (!pending.exists()) IO.execute(() -> discard(previous));
        message(app, "Progress restored. Select a level to continue.");
    }

    private static void discard(File dir) {
        try {
            clear(dir);
        } catch (IOException ignored) {
            // Retry cleanup on the next import.
        }
    }

    private static File[] files(File dir) throws IOException {
        File[] contents = dir.listFiles();
        require(contents != null);
        return contents;
    }

    private static void moveBoards(Game game, File from, File to) throws IOException {
        for (File file : files(from)) {
            if (isBoard(game, file.getName())) require(file.renameTo(new File(to, file.getName())));
        }
    }

    private static void clear(File dir) throws IOException {
        if (!dir.isDirectory()) return;
        for (File file : files(dir)) require(file.delete());
        require(dir.delete());
    }

    private static int copy(InputStream in, OutputStream out, int limit) throws IOException {
        int total = 0;
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            total += n;
            require(total <= limit);
            out.write(buffer, 0, n);
        }
        return total;
    }

    private static void require(boolean valid) throws IOException {
        if (!valid) throw new IOException("Invalid or incomplete backup");
    }

    private static void message(Context app, String text) {
        MAIN.post(() -> Toast.makeText(app, text, Toast.LENGTH_LONG).show());
    }
}
