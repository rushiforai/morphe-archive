package app.nogoogle.gboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.preference.PreferenceManager;
import android.util.TypedValue;
import android.view.View;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Keyboard options that Gboard already has behind its feature flags (No-Google settings → Keyboard), turned on
 * through the flag hook by the "Keyboard extras" patch.
 */
@SuppressWarnings("unused")
public final class KeyboardExtras {
    /** Gboard's own setting for its row of emojis above the toolbar. */
    static final String EMOJI_ROW = "enable_fast_access_bar";
    // Gboard's own settings that none of its screens show while their flags are off.
    /** Gboard turns it off when the floating keyboard is dragged back to the bottom in landscape. */
    static final String FLOAT_IN_LANDSCAPE = "float_keyboard_in_landscape";
    /** A space after a suggestion that was picked. */
    static final String AUTO_SPACE = "enable_auto_spacing";
    /** How far a swipe on the space bar goes to change the language, in Gboard's steps of 8 points: 8.5 mm in all. */
    private static final int LANGUAGE_STEPS = 3;

    private KeyboardExtras() {
    }

    /** True when the "Keyboard extras" patch was applied: the patch makes this return true. */
    public static boolean patched() {
        return false;
    }

    static Object apply(String flag, Object value) {
        switch (flag) {
            case "globe_key_ignore_time_interval": // how long after a letter the language key is ignored
                return patched() && NoGoogleSettings.bool(NoGoogleSettings.LANGUAGE_KEY_AT_ONCE) ? (Object) 0L : value;
            case "persist_languages_apps_whitelist": // the apps Gboard remembers the language for: none
                return patched() && NoGoogleSettings.bool(NoGoogleSettings.LANGUAGE_PER_APP) ? "*" : value;
            case "enable_auto_space_setting": // with it on, Gboard follows AUTO_SPACE, but takes it as off when never set
                return patched() && !gboardSetting(AUTO_SPACE) ? Boolean.TRUE : value;
            case "enable_auto_float_keyboard_in_landscape": // with it on, Gboard floats, unless the setting was turned off
                return patched() && gboardSetting(FLOAT_IN_LANDSCAPE) ? Boolean.TRUE : value;
            case "enable_email_provider_completion":
                return patched() && NoGoogleSettings.bool(NoGoogleSettings.EMAIL_ENDINGS) ? Boolean.TRUE : value;
            case "fast_access_bar_app_whitelist": // the apps that can have the emoji row: twelve
                return patched() && NoGoogleSettings.bool(NoGoogleSettings.EMOJI_ROW) ? "*" : value;
            case "emoji_compat_app_whitelist": // the apps that get every emoji of the font (EmojiFont): none
                return NoGoogleSettings.bool(NoGoogleSettings.NEW_EMOJIS) ? "*" : value;
            case "top_rounded_keyboard":
            case "always_top_rounded_keyboard_for_debug": // in every app, not only in a list of them
                return patched() && NoGoogleSettings.bool(NoGoogleSettings.ROUNDED_TOP) ? Boolean.TRUE : value;
            default:
                return value;
        }
    }

    /** Called with the background colors of a theme that takes them from the wallpaper: dark grays in dark mode. */
    public static int background(int color, boolean light) {
        return light || !NoGoogleSettings.bool(NoGoogleSettings.BLACK_THEME) ? color : Color.BLACK;
    }

    /** Called before Gboard shows or hides the bar with the arrow under the keyboard: false hides it. */
    public static boolean bottomBar(boolean show) {
        return show && !NoGoogleSettings.bool(NoGoogleSettings.HIDE_BOTTOM_BAR);
    }

    /** Called with each text of a key and its view. @param symbol the id of the small one, which touch & hold types */
    public static CharSequence keyText(View view, CharSequence text, int symbol) {
        return view.getId() == symbol && NoGoogleSettings.bool(NoGoogleSettings.HIDE_SYMBOLS) ? null : text;
    }

    /** Called with how long a finger has to be on a key before it can swipe: no time at all to change the language. */
    public static long swipeDelay(Object handler, long millis) {
        return changesLanguage(handler) ? 0 : millis;
    }

    /** Called with how far a finger went on a key: false while that is too little to change the language. */
    public static boolean swipes(Object handler, float pixels) {
        return !changesLanguage(handler) || Math.abs(pixels) >= TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_PT,
                LANGUAGE_STEPS * 8, Resources.getSystem().getDisplayMetrics());
    }

    private static boolean changesLanguage(Object handler) { // the space bar's, not the delete key's
        return handler.getClass().getSimpleName().equals("ScrubMoveMotionEventHandler")
                && NoGoogleSettings.bool(NoGoogleSettings.LANGUAGE_SWIPE);
    }

    /** Called with every event a swipe on a key sends: the key to send in its place, 0 for none. */
    public static int swipe(int key, Object steps) {
        switch (key) {
            case -10061: // the space bar's swipe, which moves the cursor: its start,
            case -10053: // a move,
            case -10062: // the finger left the keyboard's bottom row,
                return NoGoogleSettings.bool(NoGoogleSettings.LANGUAGE_SWIPE) ? 0 : key;
            case -10054: // the finger went up this many steps away
                return !NoGoogleSettings.bool(NoGoogleSettings.LANGUAGE_SWIPE) ? key
                        : steps instanceof Integer && Math.abs((Integer) steps) >= LANGUAGE_STEPS ? -10011 // the language key
                        : 0;
            default: // the delete key's swipe
                return key;
        }
    }

    static boolean gboardSetting(String key) {
        SharedPreferences p = gboardSettings();
        boolean def = key.equals(AUTO_SPACE);
        return p == null ? def : p.getBoolean(key, def);
    }

    static void gboardSetting(String key, boolean on) {
        SharedPreferences p = gboardSettings();
        if (p != null) p.edit().putBoolean(key, on).apply();
    }

    /** The installed keyboards' languages from Gboard's own list: before version 14, Android doesn't know them. */
    public static List<String> languages() {
        SharedPreferences p = gboardSettings();
        String tags = p == null ? "" : p.getString("enabled_ime_language_tags", "");
        return tags.isEmpty() ? Collections.emptyList() : Arrays.asList(tags.split(";"));
    }

    static SharedPreferences gboardSettings() {
        Context c = ContextHolder.get();
        return c == null ? null : PreferenceManager.getDefaultSharedPreferences(c.createDeviceProtectedStorageContext());
    }
}
