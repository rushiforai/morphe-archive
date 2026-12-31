package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * ViolaTV's settings as one JSON file the viewer keeps, to carry them to a reinstall or another phone: every
 * switch, choice, check and non-secret list, and whether ViolaTV is paused. Every secret list (Features.LIST_SECRET:
 * proxy addresses that may hold tokens and API keys) is left out of exported files and kept in memory only for Undo.
 * Restoring takes only keys this version knows and values it offers, so a file from an older or newer ViolaTV
 * restores what still fits and leaves the rest as it is.
 */
public final class Backup {
    static final String APP = "ViolaTV";
    static final int VERSION = 1;
    /** The most bytes of a backup read: one with every setting is about 20 kB. */
    static final int MOST = 1 << 20;
    static final long UNDO_MILLIS = 60_000;
    static BiConsumer<Runnable, Long> later = (work, millis) -> new Handler(Looper.getMainLooper()).postDelayed(work, millis);

    private Backup() {
    }

    // All settings writes are serialized on Settings.class. An old Undo must never replace a newer edit,
    // including one made from a different screen or before the file worker's result reached the UI.
    private static WeakReference<Change> latest = new WeakReference<>(null);

    static void edited() {
        Change previous = latest.get();
        if (previous != null) previous.forget();
    }

    /** One successful operation owns its Undo. No key or handle for it is ever read from a file or written to one. */
    public static final class Change {
        public final int count;
        private volatile Map<String, ?> before;

        private Change(int count, Map<String, ?> before) {
            this.count = count;
            this.before = before;
            if (before != null) {
                edited();
                // Replacing a message can make Undo unreachable well before the timeout.
                WeakReference<Change> held = new WeakReference<>(this);
                latest = held;
                later.accept(() -> {
                    Change change = held.get();
                    if (change != null) change.forget();
                }, UNDO_MILLIS);
            }
        }

        public void forget() {
            before = null;
        }

        public boolean available() {
            return before != null;
        }

        public boolean undo(Context context) {
            synchronized (Settings.class) {
                Map<String, ?> saved = before;
                if (saved == null) return false;
                SharedPreferences store = Settings.stored(context);
                Map<String, ?> current = store.getAll();
                if (!putBack(store, saved).commit()) {
                    rollback(store, current);
                    return false;
                }
                forget();
                Settings.reread();
                return true;
            }
        }
    }

    private static final Change FAILED = new Change(-1, null);

    /** Restore the exact preference types, including settings that this version no longer writes. */
    @SuppressWarnings("unchecked")
    private static SharedPreferences.Editor putBack(SharedPreferences store, Map<String, ?> saved) {
        SharedPreferences.Editor editor = store.edit().clear();
        for (Map.Entry<String, ?> entry : saved.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
            else if (value instanceof String) editor.putString(key, (String) value);
            else if (value instanceof Integer) editor.putInt(key, (Integer) value);
            else if (value instanceof Long) editor.putLong(key, (Long) value);
            else if (value instanceof Float) editor.putFloat(key, (Float) value);
            else if (value instanceof Set) editor.putStringSet(key, (Set<String>) value);
        }
        return editor;
    }

    /** Android can change the in-memory preferences even when the disk write fails. */
    private static void rollback(SharedPreferences store, Map<String, ?> saved) {
        if (!store.getAll().equals(saved)) putBack(store, saved).apply();
    }

    public static Change reset(Context context) {
        synchronized (Settings.class) {
            SharedPreferences store = Settings.stored(context);
            Map<String, ?> before = store.getAll();
            if (Settings.reset(context)) return new Change(0, before);
            rollback(store, before);
            return FAILED;
        }
    }

    /** Writes this app's settings to the file the viewer picked (without what it leaves out); false when it couldn't. */
    public static boolean save(Context context, Uri file) {
        try {
            JSONObject snapshot;
            synchronized (Settings.class) {
                snapshot = export(Settings.stored(context));
            }
            byte[] bytes = snapshot.toString(2).getBytes(StandardCharsets.UTF_8);
            return bytes.length <= MOST && write(context, file, bytes);
        } catch (Exception unreadable) {
            return false;
        }
    }

    /** Truncate an existing document so a shorter export leaves no data from the previous one. */
    public static boolean write(Context context, Uri file, byte[] bytes) {
        try (OutputStream out = context.getContentResolver().openOutputStream(file, "wt")) {
            out.write(bytes);
            return true;
        } catch (IOException | RuntimeException failed) {
            return false;
        }
    }

    /** Read and close the whole document before changing settings. An empty result is never a backup. */
    public static String read(Context context, Uri file) {
        try (InputStream in = context.getContentResolver().openInputStream(file)) {
            ByteArrayOutputStream read = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int n = in.read(chunk); n > 0; n = in.read(chunk)) {
                read.write(chunk, 0, n);
                // A file picked by mistake (a video) is not read whole (QA 1.1.0, R3-7).
                if (read.size() > MOST || Thread.currentThread().isInterrupted()) return "";
            }
            return read.toString("UTF-8");
        } catch (IOException | RuntimeException failed) {
            return "";
        }
    }

    /** Validate the whole document first. Only the snapshot and commit share the lock used by settings edits. */
    public static Change restore(Context context, String text) {
        try {
            JSONTokener reader = new JSONTokener(text);
            JSONObject backup = new JSONObject(reader);
            if (reader.nextClean() != 0) return FAILED;
            SharedPreferences store = Settings.stored(context);
            SharedPreferences.Editor editor = store.edit();
            int set = restore(backup, editor);
            if (set == 0) return FAILED;
            synchronized (Settings.class) {
                Map<String, ?> before = store.getAll();
                if (!editor.commit()) {
                    rollback(store, before);
                    return FAILED;
                }
                Settings.reread();
                return new Change(set, before);
            }
        } catch (Exception | StackOverflowError notABackup) {
            // Some JSON readers use recursion for nested arrays and objects in an incorrectly picked file.
            return FAILED;
        }
    }

    static JSONObject export(SharedPreferences stored) throws JSONException {
        JSONObject backup = new JSONObject().put("app", APP).put("version", VERSION).put("paused", stored.getBoolean(Settings.PAUSED, false));
        String favorites = Settings.text(stored, Settings.FAVORITES, null);
        if (favorites != null) backup.put("favorites", Settings.encodeFavorites(Settings.decodeFavorites(favorites)));
        JSONObject switches = new JSONObject();
        for (int i = 0; i < Features.COUNT; i++) if (Features.SWITCH[i]) switches.put(Features.KEYS[i], stored.getBoolean(Features.KEYS[i], Features.DEFAULT_ON[i]));
        JSONObject choices = new JSONObject();
        for (int i = 0; i < Features.CHOICE_COUNT; i++) choices.put(Features.CHOICE_KEYS[i], stored.getString(Features.CHOICE_KEYS[i], Features.CHOICE_DEFAULT[i]));
        JSONObject checks = new JSONObject();
        for (int i = 0; i < Features.CHECK_COUNT; i++) checks.put(Features.CHECK_KEYS[i], stored.getBoolean(Features.CHECK_KEYS[i], Features.CHECK_DEFAULT[i]));
        JSONObject lists = new JSONObject();
        for (int i = 0; i < Features.LIST_COUNT; i++) {
            if (leftOut(i)) continue;
            JSONArray words = new JSONArray();
            for (String word : Settings.split(stored.getString(Features.LIST_KEYS[i], ""))) words.put(word);
            lists.put(Features.LIST_KEYS[i], words);
        }
        return backup.put("switches", switches).put("choices", choices).put("checks", checks).put("lists", lists);
    }

    /** Puts what [backup] holds and this version knows into [editor]; the number of settings put. */
    static int restore(JSONObject backup, SharedPreferences.Editor editor) throws JSONException {
        if (!APP.equals(backup.optString("app"))) throw new JSONException("not a ViolaTV backup");
        int set = 0;
        if (backup.opt("paused") instanceof Boolean) {
            editor.putBoolean(Settings.PAUSED, backup.getBoolean("paused"));
            set++;
        }
        Object favorites = backup.opt("favorites");
        if (favorites instanceof String && ((String) favorites).length() <= 16384) {
            editor.putString(Settings.FAVORITES, Settings.encodeFavorites(Settings.decodeFavorites((String) favorites)));
            set++;
        }
        JSONObject switches = backup.optJSONObject("switches");
        for (int i = 0; switches != null && i < Features.COUNT; i++) {
            if (Features.SWITCH[i] && switches.opt(Features.KEYS[i]) instanceof Boolean) {
                editor.putBoolean(Features.KEYS[i], switches.getBoolean(Features.KEYS[i]));
                set++;
            }
        }
        JSONObject choices = backup.optJSONObject("choices");
        for (int i = 0; choices != null && i < Features.CHOICE_COUNT; i++) {
            String value = choices.optString(Features.CHOICE_KEYS[i], null);
            if (value != null && Arrays.asList(Features.CHOICE_VALUES[i]).contains(value)) {
                editor.putString(Features.CHOICE_KEYS[i], value);
                set++;
            }
        }
        JSONObject checks = backup.optJSONObject("checks");
        for (int i = 0; checks != null && i < Features.CHECK_COUNT; i++) {
            if (checks.opt(Features.CHECK_KEYS[i]) instanceof Boolean) {
                editor.putBoolean(Features.CHECK_KEYS[i], checks.getBoolean(Features.CHECK_KEYS[i]));
                set++;
            }
        }
        JSONObject lists = backup.optJSONObject("lists");
        for (int i = 0; lists != null && i < Features.LIST_COUNT; i++) {
            JSONArray words = lists.optJSONArray(Features.LIST_KEYS[i]);
            if (words == null || leftOut(i)) continue;
            StringBuilder text = new StringBuilder();
            // A null in the array is no entry (optString would read it as the word "null").
            for (int w = 0; w < words.length(); w++) if (!words.isNull(w)) text.append(words.optString(w)).append('\n');
            editor.putString(Features.LIST_KEYS[i], String.join("\n", Settings.split(text.toString())));
            set++;
        }
        return set;
    }

    static boolean leftOut(int list) {
        return Features.LIST_SECRET[list];
    }
}
