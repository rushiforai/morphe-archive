package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * ViolaTV's settings as one JSON file the viewer keeps, to carry them to a reinstall or another phone: every
 * switch, choice, check and list, and whether ViolaTV is paused. An address typed for the playlist proxy is
 * left out, as it may hold a token. Restoring takes only keys this version knows and values it offers, so a
 * file from an older or newer ViolaTV restores what still fits and leaves the rest at its default.
 */
public final class Backup {
    static final String APP = "ViolaTV";
    static final int VERSION = 1;
    /** Lists a backup never carries. */
    static final int[] LEFT_OUT = {Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS};

    private Backup() {
    }

    /** The settings of this app as a backup's text, or "" when a stored value isn't of its setting's type. */
    public static String current(Context context) {
        try {
            return export(Settings.stored(context)).toString(2);
        } catch (JSONException | ClassCastException unreadable) {
            return "";
        }
    }

    /** Writes this app's settings to the file the viewer picked; false when it couldn't. */
    public static boolean save(Context context, Uri file) {
        return write(context, file, current(context));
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
            for (int n = in.read(chunk); n > 0; n = in.read(chunk)) read.write(chunk, 0, n);
            return restore(context, read.toString("UTF-8"));
        } catch (IOException | RuntimeException failed) {
            return -1;
        }
    }

    /** Restores the backup [text] into this app's settings; the number of settings set, or -1 for a text that isn't one. */
    public static int restore(Context context, String text) {
        try {
            SharedPreferences.Editor editor = Settings.stored(context).edit();
            int set = restore(new JSONObject(text), editor);
            editor.commit();
            Settings.reread();
            return set;
        } catch (JSONException notABackup) {
            return -1;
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
            for (int w = 0; w < words.length(); w++) text.append(words.optString(w)).append('\n');
            editor.putString(Features.LIST_KEYS[i], String.join("\n", Settings.split(text.toString())));
            set++;
        }
        return set;
    }

    static boolean leftOut(int list) {
        for (int left : LEFT_OUT) if (left == list) return true;
        return false;
    }
}
