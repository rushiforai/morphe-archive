package dev.jason.gboardpatches.extension.prefs;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gboard's suggested defaults, written once, only where the user has not set a value.
 *
 * <p>Called from patched bytecode at Application start, before any keyboard is built and so
 * before anything reads these preferences. Every key is guarded by
 * {@link SharedPreferences#contains} individually rather than behind one "already seeded"
 * marker: turning any of these off in Gboard's own settings sticks, and a later release can add
 * another default without touching the ones already written.
 *
 * <p>The preference keys are string resources whose values are the keys themselves, so the ids
 * below are pinned against Gboard 18.8.1. A stale id would make {@code getString} throw inside
 * {@code Application.onCreate} — a crash loop on a keyboard — so each lookup is guarded and a
 * missing key simply skips that one preference.
 */
public final class SuggestedSettings {

    /** `pref_enable_flick_symbols` — pull down on a key to enter the symbol in its corner. */
    private static final int ENABLE_FLICK_SYMBOLS = 0x7f140942;

    /** `enable_secondary_digits` — "Touch &amp; hold keys for numbers"; un-greys the flick row. */
    private static final int ENABLE_SECONDARY_DIGITS = 0x7f14096b;

    /** `block_offensive_words` — off means Gboard does not suppress words it considers offensive. */
    private static final int BLOCK_OFFENSIVE_WORDS = 0x7f1408fc;

    /** `show_suggestions` — off removes word suggestions but keeps the strip and its buttons. */
    private static final int SHOW_SUGGESTIONS = 0x7f140a88;

    /** `show_suggestion_strip` — the strip itself, explicitly on so the above cannot remove it. */
    private static final int SHOW_SUGGESTION_STRIP = 0x7f140a87;

    /** `pref_key_enable_grammar_checker` — underlines grammatical errors. */
    private static final int ENABLE_GRAMMAR_CHECKER = 0x7f140948;

    /** `enable_smart_reply` — reply suggestions in supported apps. */
    private static final int ENABLE_SMART_REPLY = 0x7f140972;

    private static final String PREFS_SUFFIX = "_preferences";

    private SuggestedSettings() {
    }

    /**
     * Seeds the defaults, swallowing every failure.
     *
     * <p>Reached from {@code Application.onCreate}: a throw here is not a settings screen failing,
     * it is the whole keyboard failing to start. A default that could not be applied is still a
     * preference the user can set by hand.
     */
    public static void apply(Context context) {
        try {
            seed(context);
        } catch (Throwable ignored) {
        }
    }

    private static void seed(Context context) {
        if (context == null) {
            return;
        }
        SharedPreferences preferences = preferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        boolean wrote = false;

        wrote |= seedBoolean(context, preferences, editor, ENABLE_FLICK_SYMBOLS, true);
        wrote |= seedBoolean(context, preferences, editor, ENABLE_SECONDARY_DIGITS, true);
        wrote |= seedBoolean(context, preferences, editor, BLOCK_OFFENSIVE_WORDS, false);
        wrote |= seedBoolean(context, preferences, editor, SHOW_SUGGESTIONS, false);
        wrote |= seedBoolean(context, preferences, editor, SHOW_SUGGESTION_STRIP, true);
        wrote |= seedBoolean(context, preferences, editor, ENABLE_GRAMMAR_CHECKER, true);
        wrote |= seedBoolean(context, preferences, editor, ENABLE_SMART_REPLY, true);

        if (wrote) {
            editor.apply();
        }
    }

    private static boolean seedBoolean(Context context, SharedPreferences preferences,
            SharedPreferences.Editor editor, int id, boolean value) {
        String key = keyOrNull(context, id);
        if (key == null || preferences.contains(key)) {
            return false;
        }
        editor.putBoolean(key, value);
        return true;
    }

    /**
     * Gboard's own preference file, opened the way Gboard opens it.
     *
     * <p>Gboard builds its store from {@code PreferenceManager.getDefaultSharedPreferences} on a
     * device-protected context, because the keyboard has to work before the first unlock. The same
     * {@code <package>_preferences} name on the credential-protected context is a different file,
     * so both halves of that matter.
     */
    private static SharedPreferences preferences(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        Context device = app.createDeviceProtectedStorageContext();
        if (device != null) {
            app = device;
        }
        return app.getSharedPreferences(app.getPackageName() + PREFS_SUFFIX, Context.MODE_PRIVATE);
    }

    private static String keyOrNull(Context context, int id) {
        try {
            return context.getString(id);
        } catch (Throwable missing) {
            return null;
        }
    }
}
