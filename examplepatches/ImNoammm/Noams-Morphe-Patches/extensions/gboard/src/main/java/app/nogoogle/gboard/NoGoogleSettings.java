package app.nogoogle.gboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateFormat;

import app.nogoogle.gboard.extras.PortedFeatures;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Runtime switches for every patch that can be toggled after install (mod menu).
 * Stored in device-protected storage because the keyboard runs before first unlock.
 */
@SuppressWarnings("unused")
public final class NoGoogleSettings {
    private static final String PREFS = "nogoogle_mod";

    public static final String BLOCK_SERVICES = "block_services";
    public static final String BLOCK_BROADCASTS = "block_broadcasts";
    public static final String BLOCK_ACTIVITIES = "block_activities";
    public static final String BLOCK_PROVIDERS = "block_providers";
    public static final String BLOCK_SYSTEM_AI = "block_system_ai";
    public static final String REPORT_GMS_MISSING = "report_gms_missing";
    public static final String DISABLE_ONLINE_FEATURES = "disable_online_features";
    public static final String HIDE_STICKER_TAB = "hide_sticker_tab";
    public static final String HIDE_EMOTICON_TAB = "hide_emoticon_tab";
    // One switch per GIF source ("gif_" + id, see GifBridge.SOURCES), off by default
    public static final String GIF_SOURCE_PREFIX = "gif_";
    public static final String EMOJI_KITCHEN = "emoji_kitchen"; // gif.EmojiKitchen
    public static final String GIF_KEY_KLIPY = "gif_key_klipy";
    public static final String GIF_KEY_GIPHY = "gif_key_giphy";
    // Keyboard: right-to-left languages change only the letters (KeyboardDirection)
    public static final String KEEP_LTR = "keep_ltr";
    // Keyboard: the bottom row's height (BottomRow): "stock" | percent of Gboard's
    public static final String BOTTOM_ROW_HEIGHT = "bottom_row_height";
    public static final String OWN_FONT = "own_font"; // Fonts
    // Keyboard: options behind Gboard's feature flags (KeyboardExtras)
    public static final String LANGUAGE_KEY_AT_ONCE = "language_key_at_once";
    public static final String LANGUAGE_PER_APP = "language_per_app";
    public static final String LANGUAGE_SWIPE = "language_swipe";
    public static final String CALCULATOR = "calculator";
    public static final String WRAP_SELECTION = "wrap_selection";
    public static final String VOLUME_CURSOR = "volume_cursor"; // VolumeCursor
    public static final String EDIT_BUTTONS = "edit_buttons"; // ToolbarButton
    public static final String NO_AUTOCORRECT = "no_autocorrect"; // AppAutocorrect: the apps, with spaces between them
    public static final String EMAIL_ENDINGS = "email_endings";
    public static final String OTHER_CURRENCIES = "other_currencies"; // Currencies
    public static final String BLACK_THEME = "black_theme";
    public static final String ROUNDED_TOP = "rounded_top";
    public static final String HIDE_SYMBOLS = "hide_symbols";
    public static final String EMOJI_ROW = "emoji_row";
    public static final String NEW_EMOJIS = "new_emojis"; // EmojiFont, in every app
    public static final String HIDE_BOTTOM_BAR = "hide_bottom_bar";
    public static final String SWIPE_CLOSES = "swipe_closes"; // ToolbarSwipe
    public static final String ALWAYS_INCOGNITO = "always_incognito";
    public static final String INCOGNITO_CLIPBOARD = "incognito_clipboard"; // copied text still kept while it is on
    // Clipboard history (ClipboardHistory): "stock" keeps Gboard's own value
    public static final String CLIPBOARD_KEEP = "clipboard_keep";       // "stock" | hours | "forever"
    public static final String CLIPBOARD_RECENT = "clipboard_recent";   // "stock" | recent copies shown
    public static final String CLIPBOARD_PINNED_FIRST = "clipboard_pinned_first"; // PinnedClipboard
    public static final String CLIPBOARD_CLEAR = "clipboard_clear";     // ClipboardClear
    // Other languages' dictionaries and the handwriting models from Google, through the network helper (Dictionaries)
    public static final String DICTIONARY_DOWNLOADS = "dictionary_downloads";
    public static final String GRAMMAR_HINT = "grammar_hint"; // still to be shown
    public static final String HANDWRITING_DOWNLOADS = "handwriting_downloads";
    public static final String THEME_DOWNLOADS = "theme_downloads";
    public static final String VOICE_ENGINE = "voice_engine";          // "whisper" | "stock" | one from VoiceKeyboards
    public static final String VOICE_MIC = "voice_mic";                // "" for Android's choice | "phone" | "bluetooth"
    public static final String VOICE_MODEL = "voice_model";            // "auto" | file name
    public static final String VOICE_THREADS = "voice_threads";
    public static final String VOICE_AUTO_STOP = "voice_auto_stop";
    public static final String VOICE_PAUSE_MUSIC = "voice_pause_music";
    public static final String VOICE_SLIM = "voice_slim";
    public static final String VOICE_LANGUAGE_PREFIX = "voice_for_";   // + language, see voice.VoiceLanguages
    public static final String TRANSLATE_ENGINE = "translate_engine";  // "llm" | "firefox" | "stock"

    /** Gboard's own switches that share data with Google ("Share usage statistics", "Improve for everyone"). */
    private static final String[] SHARING = {"enable_user_metrics", "user_enable_federated_training"};

    private static volatile SharedPreferences prefs;
    // Every blocked call once, with how often and when last. The newest is at the end
    private static final LinkedHashMap<String, long[]> BLOCKED = new LinkedHashMap<>();

    private NoGoogleSettings() {
    }

    /** The application context (for code outside this package). */
    public static Context context() {
        return ContextHolder.get();
    }

    public static SharedPreferences prefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        Context c = ContextHolder.get();
        if (c == null) return null;
        try {
            Context dp = c.createDeviceProtectedStorageContext();
            p = dp.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            prefs = p;
            // Gboard has them on until the user chooses, and collects statistics for them. Here they start off.
            SharedPreferences gboard = KeyboardExtras.gboardSettings();
            for (String key : SHARING) if (!gboard.contains(key)) gboard.edit().putBoolean(key, false).apply();
        } catch (Throwable ignored) {
        }
        return p;
    }

    public static boolean bool(String key) {
        SharedPreferences p = prefs();
        boolean def = defaultBool(key);
        try {
            return p == null ? def : p.getBoolean(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static String str(String key) {
        SharedPreferences p = prefs();
        String def = defaultStr(key);
        try {
            return p == null ? def : p.getString(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static int integer(String key) {
        try {
            return Integer.parseInt(str(key));
        } catch (Throwable t) {
            return Integer.parseInt(defaultStr(key));
        }
    }

    public static void put(String key, Object value) {
        SharedPreferences p = prefs();
        if (p == null) return;
        SharedPreferences.Editor e = p.edit();
        if (value instanceof Boolean) e.putBoolean(key, (Boolean) value);
        else e.putString(key, String.valueOf(value));
        e.apply();
    }

    static boolean defaultBool(String key) {
        // On, but for the GIF sources and those listed here; the ported Gboard-patches features as in Gboard-patches.
        if (key.startsWith(PortedFeatures.PREF_PREFIX)) return PortedFeatures.defaultOn(key);
        switch (key) {
            case ALWAYS_INCOGNITO:
            case DICTIONARY_DOWNLOADS:
            case HANDWRITING_DOWNLOADS:
            case THEME_DOWNLOADS:
            case LANGUAGE_KEY_AT_ONCE:
            case LANGUAGE_PER_APP:
            case LANGUAGE_SWIPE:
            case CALCULATOR:
            case WRAP_SELECTION:
            case VOLUME_CURSOR:
            case EDIT_BUTTONS:
            case EMAIL_ENDINGS:
            case BLACK_THEME:
            case ROUNDED_TOP:
            case OWN_FONT:
            case HIDE_SYMBOLS:
            case EMOJI_ROW:
            case NEW_EMOJIS:
            case HIDE_BOTTOM_BAR:
            case SWIPE_CLOSES:
            case CLIPBOARD_CLEAR:
            case HIDE_EMOTICON_TAB:
            case EMOJI_KITCHEN:
            case CLIPBOARD_PINNED_FIRST:
            case OTHER_CURRENCIES:
            case VOICE_PAUSE_MUSIC:
            case VOICE_SLIM:
                return false;
            default:
                return !key.startsWith(GIF_SOURCE_PREFIX);
        }
    }

    static String defaultStr(String key) {
        switch (key) {
            case VOICE_ENGINE:
                return "whisper";
            case VOICE_MODEL:
                return "auto";
            case VOICE_THREADS:
                return "4";
            case TRANSLATE_ENGINE:
                return "llm";
            case CLIPBOARD_KEEP:
            case CLIPBOARD_RECENT:
            case BOTTOM_ROW_HEIGHT:
                return "stock";
            default:
                return "";
        }
    }

    /** Folder the user fills with model files (no network access is ever used to fetch them). */
    public static File modelsDir() {
        Context c = ContextHolder.get();
        if (c == null) return null;
        File base = c.getExternalFilesDir(null);
        if (base == null) base = c.getFilesDir();
        File dir = new File(base, "models");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return dir;
    }

    static void logBlocked(String call) {
        synchronized (BLOCKED) {
            long[] seen = BLOCKED.remove(call);
            if (seen == null) seen = new long[2];
            if (BLOCKED.size() >= 100) BLOCKED.remove(BLOCKED.keySet().iterator().next());
            seen[0]++;
            seen[1] = System.currentTimeMillis();
            BLOCKED.put(call, seen);
        }
    }

    /** The blocked calls, the newest first, as "12:34:56  call (3 times)". */
    public static List<String> blockedLog() {
        List<String> log = new ArrayList<>();
        synchronized (BLOCKED) {
            BLOCKED.forEach((call, seen) -> log.add(0, DateFormat.format("HH:mm:ss", seen[1]) + "  " + call
                    + (seen[0] > 1 ? " (" + seen[0] + " times)" : "")));
        }
        return log;
    }
}
