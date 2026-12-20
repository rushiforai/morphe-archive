package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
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
    /** Lists a backup never carries (every secret or token list in the registry). */
    static final int[] LEFT_OUT = secretLists();
    /**
     * The left-out lists as they were at each of the last [UNDOS] snapshots taken for Undo, by the snapshot's mark:
     * kept in memory only, never in a file, and put back when that snapshot is (QA 1.1.0, Q6-R3-6: Reset everything,
     * then Undo, left the proxy's address and the DeepL key empty). One goes once its Undo was used, [UNDO_MILLIS]
     * after it was taken (its Undo is long gone), or when the settings close ([forgetUndos]) (QA 1.1.0, Q13b).
     */
    static final int UNDOS = 4;
    static final long UNDO_MILLIS = 60_000;
    static BiConsumer<Runnable, Long> later = (work, millis) -> new Handler(Looper.getMainLooper()).postDelayed(work, millis);
    static final String MARK = "undo";
    static final Map<String, String[]> SECRETS = new LinkedHashMap<String, String[]>(8, 0.75f, false) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String[]> eldest) {
            return size() > UNDOS;
        }
    };

    private Backup() {
    }

    /**
     * This app's settings as a backup's text, to put back with Undo, or "" when a stored value isn't of its setting's
     * type. Its mark finds the left-out lists of the moment in memory.
     */
    public static String current(Context context) {
        try {
            SharedPreferences stored = Settings.stored(context);
            String[] secrets = new String[LEFT_OUT.length];
            for (int i = 0; i < LEFT_OUT.length; i++) secrets[i] = stored.getString(Features.LIST_KEYS[LEFT_OUT[i]], "");
            String mark = UUID.randomUUID().toString();
            JSONObject snapshot = export(stored).put(MARK, mark);
            synchronized (SECRETS) {
                SECRETS.put(mark, secrets);
            }
            later.accept(() -> forget(mark), UNDO_MILLIS);
            return snapshot.toString(2);
        } catch (JSONException | ClassCastException unreadable) {
            return "";
        }
    }

    /** Writes this app's settings to the file the viewer picked (without what it leaves out); false when it couldn't. */
    public static boolean save(Context context, Uri file) {
        try {
            return write(context, file, export(Settings.stored(context)).toString(2));
        } catch (JSONException | ClassCastException unreadable) {
            return write(context, file, "");
        }
    }

    /** Writes [text] to the file the viewer picked; false when it couldn't. */
    public static boolean write(Context context, Uri file, String text) {
        try (OutputStream out = context.getContentResolver().openOutputStream(file)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException | RuntimeException failed) {
            return false;
        }
    }

    /** Restores the settings from the file the viewer picked; the number of settings set, or -1 when it couldn't. */
    public static int load(Context context, Uri file) {
        try (InputStream in = context.getContentResolver().openInputStream(file)) {
            ByteArrayOutputStream read = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int n = in.read(chunk); n > 0; n = in.read(chunk)) {
                read.write(chunk, 0, n);
                // A file picked by mistake (a video) is not read whole on the main thread (QA 1.1.0, R3-7).
                if (read.size() > MOST) return -1;
            }
            return restore(context, read.toString("UTF-8"));
        } catch (IOException | RuntimeException failed) {
            return -1;
        }
    }

    /** Restores the backup [text] into this app's settings; the number of settings set, or -1 for a text that isn't one. */
    public static int restore(Context context, String text) {
        try {
            SharedPreferences.Editor editor = Settings.stored(context).edit();
            JSONObject backup = new JSONObject(text);
            int set = restore(backup, editor);
            String[] secrets;
            synchronized (SECRETS) {
                secrets = SECRETS.remove(backup.optString(MARK, ""));
            }
            // A snapshot of this app's own, put back with Undo: the left-out lists of its moment come back too.
            for (int i = 0; secrets != null && i < LEFT_OUT.length; i++) editor.putString(Features.LIST_KEYS[LEFT_OUT[i]], secrets[i]);
            editor.commit();
            Settings.reread();
            return set;
        } catch (JSONException notABackup) {
            return -1;
        }
    }

    /** The left-out lists of the snapshot [mark] are let go. */
    static void forget(String mark) {
        synchronized (SECRETS) {
            SECRETS.remove(mark);
        }
    }

    /** The settings closed: no Undo is left, and the left-out lists of every snapshot are let go. */
    public static void forgetUndos() {
        synchronized (SECRETS) {
            SECRETS.clear();
        }
    }

    static JSONObject export(SharedPreferences stored) throws JSONException {
        JSONObject backup = new JSONObject().put("app", APP).put("version", VERSION).put("paused", stored.getBoolean(Settings.PAUSED, false));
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
        editor.putBoolean(Settings.PAUSED, backup.optBoolean("paused", false));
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

    private static int[] secretLists() {
        int count = 0;
        for (boolean secret : Features.LIST_SECRET) if (secret) count++;
        int[] out = new int[count];
        int at = 0;
        for (int i = 0; i < Features.LIST_SECRET.length; i++) if (Features.LIST_SECRET[i]) out[at++] = i;
        return out;
    }

    static boolean leftOut(int list) {
        return Features.LIST_SECRET[list];
    }
}
