package app.ayham.extension.music.features;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.ayham.extension.music.addons.AddonSettings;
import app.ayham.extension.music.automix.Json;

/**
 * Our settings in Morphe's Import / Export text (and in its automatic export, which writes the same
 * text): each under its own key, which a Morphe without these patches ignores. A setting the listener
 * never touched is written as null, so an import can tell "not set" from "not in this text": a key
 * that is missing (an older export, a partly copied one) leaves the setting here as it is.
 *
 * <p>Left out: caches and analyses, one-time markers, learned values, the Spotify sign-in, and saved
 * mixes (they have their own mix file export). SettingsBackupTest fails on a setting in neither list.
 *
 * <p>The text can hold add-on links, and those can hold personal tokens: never log any of it.
 */
public final class SettingsBackup {
    private static final String TAG = "AyhamBackup";
    private static final String MORPHE_SETTING = "app.morphe.extension.shared.settings.Setting";

    /** Every exported setting in Morphe's prefs file, with its type. */
    static final Map<String, Class<?>> KEYS;

    static {
        Map<String, Class<?>> m = new LinkedHashMap<>();
        for (String k : new String[]{
                "ui", "fullArt", "stats", "bestPartButton", "canvas", "canvasSpotify", "canvas_mobile", "artist_images",
                "eq", "native", "dl_lossless", "dl_lyrics", "dl_art", "dl_canvas",
                "automix_enabled", "automix_apple_analysis", "addons", "addon_mobile", "addon_atmos"}) {
            m.put("ayham_" + k, Boolean.class);
        }
        for (String k : new String[]{
                "canvas_order", "canvas_on", "canvas_apple_quality", "canvas_yt_quality", "canvas_yt_mode",
                "artist_videos", "artist_video_quality", "eq_preset", "dl_tier", "automix_bars", "addon_links", "addon_slack"}) {
            m.put("ayham_" + k, String.class);
        }
        KEYS = Collections.unmodifiableMap(m);
    }

    /** Choices kept per song, each in its own prefs file: song id to value. */
    static final String SONG_CANVAS = "ayham_song_canvas", SONG_BEST_PART = "ayham_song_best_part";
    static final String CANVAS_FILE = "ayham_canvas_choices", BEST_PART_FILE = "ayham_bestpart";
    /** Morphe's own lyrics offsets per song (its order of use beside them), which its export leaves out. */
    static final String SONG_LYRICS_OFFSET = "ayham_song_lyrics_offset", LYRICS_OFFSET_FILE = "morphe_lyrics_offsets";

    static final String NOTE = "Fork settings are in this text too. Add-on links in it can hold your personal tokens, so don't share it. "
            + "Your Spotify sign-in is not in it: sign in again after an import.";

    private static boolean changed;
    /** Held here: SharedPreferences keeps its listeners weakly. */
    private static SharedPreferences.OnSharedPreferenceChangeListener settingListener, songListener;

    private SettingsBackup() {
    }

    // ---- the text ----

    /** Our lines of the export, without a comma at the end; empty when nothing of ours is set. */
    static String write(Map<String, ?> prefs, Map<String, ?> canvas, Map<String, ?> bestPart, Map<String, ?> offsets) {
        boolean any = !canvas.isEmpty() || !bestPart.isEmpty();
        for (Object v : offsets.values()) any |= v instanceof Integer;
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Class<?>> k : KEYS.entrySet()) {
            Object v = prefs.get(k.getKey());
            if (!k.getValue().isInstance(v)) v = null;
            any |= v != null;
            lines.add(Json.write(k.getKey()) + ": " + Json.write(v));
        }
        if (!any) return "";
        lines.add(Json.write(SONG_CANVAS) + ": " + Json.write(new TreeMap<>(canvas)));
        lines.add(Json.write(SONG_BEST_PART) + ": " + Json.write(new TreeMap<>(bestPart)));
        lines.add(Json.write(SONG_LYRICS_OFFSET) + ": " + Json.write(new TreeMap<>(offsets)));
        return String.join(",\n", lines);
    }

    /** Morphe's export with our lines after its own, in its format (no outer braces, a comma at the end). */
    static String join(String morphe, String ours) {
        if (ours.isEmpty()) return morphe;
        return (morphe.isEmpty() ? "" : morphe + "\n") + ours + ",";
    }

    /** What an import sets: only what its text holds. */
    static final class Plan {
        /** Key to value; null: back to not set. */
        final Map<String, Object> settings = new LinkedHashMap<>();
        /** Song id to value, or null when the text has none. */
        Map<String, String> canvas;
        Map<String, Long> bestPart;
        /** Offsets in ms (Integer), and Morphe's order of use (String). */
        Map<String, Object> offsets;

        boolean empty() {
            return settings.isEmpty() && canvas == null && bestPart == null && offsets == null;
        }
    }

    /** Checks all of ours in the text. IllegalArgumentException, naming only the key, when a part is wrong. */
    static Plan read(Map<String, ?> json) {
        Plan p = new Plan();
        for (Map.Entry<String, Class<?>> k : KEYS.entrySet()) {
            if (!json.containsKey(k.getKey())) continue;
            Object v = json.get(k.getKey());
            if (v != null && !k.getValue().isInstance(v)) throw new IllegalArgumentException(k.getKey());
            p.settings.put(k.getKey(), v);
        }
        if (json.containsKey(SONG_CANVAS)) {
            p.canvas = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : songs(json, SONG_CANVAS).entrySet()) {
                if (!(e.getValue() instanceof String) || !isObject((String) e.getValue())) throw new IllegalArgumentException(SONG_CANVAS);
                p.canvas.put((String) e.getKey(), (String) e.getValue());
            }
        }
        if (json.containsKey(SONG_BEST_PART)) {
            p.bestPart = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : songs(json, SONG_BEST_PART).entrySet()) {
                if (!(e.getValue() instanceof Number) || ((Number) e.getValue()).longValue() < 0) throw new IllegalArgumentException(SONG_BEST_PART);
                p.bestPart.put((String) e.getKey(), ((Number) e.getValue()).longValue());
            }
        }
        if (json.containsKey(SONG_LYRICS_OFFSET)) {
            p.offsets = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : songs(json, SONG_LYRICS_OFFSET).entrySet()) {
                Object v = e.getValue();
                if (v instanceof Number && ((Number) v).doubleValue() == ((Number) v).intValue()) v = ((Number) v).intValue();
                else if (!(v instanceof String)) throw new IllegalArgumentException(SONG_LYRICS_OFFSET);
                p.offsets.put((String) e.getKey(), v);
            }
        }
        return p;
    }

    private static Map<?, ?> songs(Map<String, ?> json, String key) {
        Object v = json.get(key);
        if (!(v instanceof Map)) throw new IllegalArgumentException(key);
        return (Map<?, ?>) v;
    }

    private static boolean isObject(String json) {
        try {
            return Json.parse(json) instanceof Map;
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ---- hooks in Morphe's Setting ----

    /** Injection point: Setting.exportToJson's result. */
    public static String exported(String morphe) {
        try {
            Context c = context();
            if (c == null) return morphe;
            return join(morphe, write(settings(c).getAll(), file(c, CANVAS_FILE).getAll(), file(c, BEST_PART_FILE).getAll(),
                    file(c, LYRICS_OFFSET_FILE).getAll()));
        } catch (Throwable t) {
            Log.e(TAG, "our settings are not in the export: " + t.getClass().getSimpleName());
            return morphe;
        }
    }

    /** Injection point: Setting.exportIncludesSensitiveSettings. True shows Morphe's private data warning. */
    public static boolean holdsPrivateData() {
        try {
            return !AddonSettings.links(context()).isEmpty();
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Injection point: the start of Setting.importFromJSON. The whole text is checked first, Morphe's
     * part too (it saves setting by setting and would stop halfway at a wrong value), then ours is
     * set. True: the text is refused and nothing changes.
     */
    public static boolean refuses(String text) {
        changed = false;
        JSONObject json;
        try {
            json = parse(text);
        } catch (JSONException | RuntimeException e) {
            return false; // not JSON: Morphe says so itself, before it changes anything
        }
        try {
            checkMorphe(json);
            Plan p = read(ours(json));
            Context c = context();
            if (p.empty() || c == null) return false;
            apply(c, p);
            Log.i(TAG, "imported: " + p.settings.size() + " settings, changed " + changed);
            toast(c, "Fork settings imported." + (SpotifySession.signedIn(c) ? "" : " For Spotify's canvas, sign in again."));
            return false;
        } catch (Throwable t) {
            Log.w(TAG, "import refused: " + t.getClass().getSimpleName());
            toast(context(), "Import failed: the text is damaged. Nothing was changed.");
            return true;
        }
    }

    /** Injection point: Setting.importFromJSON's result (a restart is needed). */
    public static boolean imported(boolean restart) {
        boolean r = restart || changed;
        changed = false;
        return r;
    }

    /** The text as Setting.importFromJSON reads it: the outer braces may be missing. */
    private static JSONObject parse(String text) throws JSONException {
        String t = text.trim();
        if (t.endsWith(",")) t = t.substring(0, t.length() - 1);
        if (!t.trim().startsWith("{")) t = "{\n" + t + "\n}";
        return new JSONObject(t);
    }

    /** Reads each of Morphe's settings from the text without saving it; throws at the first wrong one. */
    private static void checkMorphe(JSONObject json) throws Throwable {
        List<?> all;
        Method key, read;
        try {
            Class<?> setting = Class.forName(MORPHE_SETTING);
            all = new ArrayList<>((List<?>) setting.getMethod("allLoadedSettings").invoke(null));
            key = setting.getDeclaredMethod("getImportExportKey");
            read = setting.getDeclaredMethod("readFromJSON", JSONObject.class, String.class);
            key.setAccessible(true);
            read.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            Log.w(TAG, "Morphe's settings can't be checked before the import: " + e);
            return;
        }
        for (Object s : all) {
            String k = (String) key.invoke(s);
            if (!json.has(k)) continue;
            try {
                read.invoke(s, json, k);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static Map<String, Object> ours(JSONObject json) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (Iterator<String> it = json.keys(); it.hasNext(); ) {
            String k = it.next();
            if (!k.startsWith("ayham_")) continue;
            Object v = json.opt(k);
            if (v instanceof JSONObject) {
                Map<String, Object> songs = new LinkedHashMap<>();
                for (Iterator<String> s = ((JSONObject) v).keys(); s.hasNext(); ) {
                    String id = s.next();
                    songs.put(id, ((JSONObject) v).opt(id));
                }
                v = songs;
            }
            m.put(k, v == JSONObject.NULL ? null : v);
        }
        return m;
    }

    /** commit, not apply: Morphe's restart after an import ends the process. */
    private static void apply(Context c, Plan p) {
        SharedPreferences sp = settings(c);
        Map<String, ?> was = sp.getAll();
        SharedPreferences.Editor e = sp.edit();
        for (Map.Entry<String, Object> s : p.settings.entrySet()) {
            Object v = s.getValue();
            if (v == null ? !was.containsKey(s.getKey()) : v.equals(was.get(s.getKey()))) continue;
            changed = true;
            if (v == null) e.remove(s.getKey());
            else if (v instanceof Boolean) e.putBoolean(s.getKey(), (Boolean) v);
            else e.putString(s.getKey(), (String) v);
        }
        e.commit();
        if (p.canvas != null && !p.canvas.equals(file(c, CANVAS_FILE).getAll())) {
            changed = true;
            e = file(c, CANVAS_FILE).edit().clear();
            for (Map.Entry<String, String> s : p.canvas.entrySet()) e.putString(s.getKey(), s.getValue());
            e.commit();
        }
        if (p.bestPart != null && !p.bestPart.equals(file(c, BEST_PART_FILE).getAll())) {
            changed = true;
            e = file(c, BEST_PART_FILE).edit().clear();
            for (Map.Entry<String, Long> s : p.bestPart.entrySet()) e.putLong(s.getKey(), s.getValue());
            e.commit();
        }
        if (p.offsets != null && !p.offsets.equals(file(c, LYRICS_OFFSET_FILE).getAll())) {
            changed = true;
            e = file(c, LYRICS_OFFSET_FILE).edit().clear();
            for (Map.Entry<String, Object> s : p.offsets.entrySet()) {
                if (s.getValue() instanceof Integer) e.putInt(s.getKey(), (Integer) s.getValue());
                else e.putString(s.getKey(), (String) s.getValue());
            }
            e.commit();
        }
        Features.invalidate();
    }

    // ---- the screen ----

    /** Injection point: AbstractPreferenceFragment.showImportExportTextDialog. The note goes in once the dialog is up. */
    public static void onExportDialog(Object fragment) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Class<?> k = fragment.getClass();
                while (!k.getSimpleName().equals("AbstractPreferenceFragment")) k = k.getSuperclass();
                java.lang.reflect.Field f = k.getDeclaredField("currentImportExportEditText");
                f.setAccessible(true);
                EditText text = (EditText) f.get(fragment);
                if (text == null) return;
                // the text sits in a scroll view of its own, a row of the dialog: the note is the row above
                View row = text;
                while (!(row instanceof android.widget.ScrollView)) row = (View) row.getParent();
                ViewGroup dialog = (ViewGroup) row.getParent();
                if (dialog.findViewWithTag(TAG) != null) return;
                TextView note = new TextView(text.getContext());
                note.setTag(TAG);
                note.setText(NOTE);
                note.setTextSize(13);
                note.setTextColor(text.getCurrentTextColor());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = Math.round(8 * text.getResources().getDisplayMetrics().density);
                dialog.addView(note, dialog.indexOfChild(row), lp);
            } catch (Throwable t) {
                Log.w(TAG, "no note on the export screen: " + t);
            }
        });
    }

    // ---- Morphe's automatic export ----

    /** Morphe writes its file when one of its own settings changes; a change of ours asks for it too. */
    static void watch(Context c) {
        if (settingListener != null) return;
        settingListener = (sp, key) -> {
            if (key != null && KEYS.containsKey(key)) autoExport();
        };
        songListener = (sp, key) -> autoExport();
        settings(c).registerOnSharedPreferenceChangeListener(settingListener);
        file(c, CANVAS_FILE).registerOnSharedPreferenceChangeListener(songListener);
        file(c, BEST_PART_FILE).registerOnSharedPreferenceChangeListener(songListener);
        file(c, LYRICS_OFFSET_FILE).registerOnSharedPreferenceChangeListener(songListener);
    }

    /** Does nothing without a folder picked; else Morphe writes the file 1.5 s after the last call. */
    private static void autoExport() {
        try {
            Class.forName("app.morphe.extension.shared.settings.autoexport.AutoExportSettings").getMethod("registerIfEnabled").invoke(null);
        } catch (Throwable t) {
            Log.w(TAG, "automatic export not asked: " + t);
        }
    }

    // ---- small things ----

    /** The app's context; the settings screen can be up before the main screen ever was. */
    private static Context context() {
        if (Features.appContext != null) return Features.appContext;
        try {
            return ((Context) Class.forName("app.morphe.extension.shared.Utils").getMethod("getContext").invoke(null)).getApplicationContext();
        } catch (Throwable t) {
            return null;
        }
    }

    private static SharedPreferences settings(Context c) {
        return file(c, "morphe_prefs");
    }

    private static SharedPreferences file(Context c, String name) {
        return c.getSharedPreferences(name, Context.MODE_PRIVATE);
    }

    private static void toast(Context c, String text) {
        if (c != null) new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(c, text, Toast.LENGTH_LONG).show());
    }
}
