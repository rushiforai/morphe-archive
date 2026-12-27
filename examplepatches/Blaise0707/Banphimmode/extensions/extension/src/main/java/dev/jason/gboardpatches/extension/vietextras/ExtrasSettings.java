package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class ExtrasSettings {
    static final String FEATURE_SWIPE = "dev.jason.gboardpatches.feature.vietnamese_telex_swipe";
    static final String FEATURE_STICKERS = "dev.jason.gboardpatches.feature.image_stickers";
    static final String FEATURE_SHORTCUTS = "dev.jason.gboardpatches.feature.text_shortcuts";
    static final String FEATURE_SHAKE = "dev.jason.gboardpatches.feature.shake_to_undo";

    static final String FEATURE_LANGUAGE_KEY = "dev.jason.gboardpatches.feature.language_key";
    static final String FEATURE_TRACKPAD = "dev.jason.gboardpatches.feature.cursor_trackpad";

    static final String FEATURE_HAPTICS = "dev.jason.gboardpatches.feature.keypress_haptics";

    static final int SWIPE_AUTO = 0;
    static final int SWIPE_ALWAYS = 1;
    static final int SWIPE_OFF = 2;

    static final String KEY_SWIPE_MODE = "swipe_mode";
    static final String KEY_EMOJI_BAR = "emoji_bar";
    static final String KEY_SWIPE_CHOICES = "swipe_choices";
    static final String KEY_EQUAL_PANELS = "equal_panels";
    static final String KEY_SHAKE = "shake_to_undo";
    static final String KEY_SHORTCUTS = "text_shortcuts";
    static final String KEY_HORN = "horn_fix";
    static final String KEY_TAILS = "keep_tails";
    static final String KEY_COMMA = "comma_hold";
    static final String KEY_SPACE_LANGUAGES = "space_languages";
    static final String KEY_CALCULATOR = "calculator";
    static final String KEY_STICKER_HINTS = "sticker_hints";
    static final String KEY_MEMORY = "typing_memory";
    /** Of 5.3.0, where the comma key could only have languages or stay as it is. */
    private static final String KEY_LANGUAGE_KEY = "language_key";
    private static final String KEY_PICK = "pick:";

    private static String parsedFrom;
    private static Map<String, String> parsed = new HashMap<>();

    private ExtrasSettings() {
    }

    /** Something the user chose or taught, and nothing that was measured on this phone. */
    static boolean isChoice(String key) {
        return key.startsWith(KEY_PICK) || Arrays.asList(KEY_SWIPE_MODE, KEY_EMOJI_BAR,
                KEY_SWIPE_CHOICES, KEY_EQUAL_PANELS, KEY_SHAKE, KEY_HORN,
                KEY_TAILS, KEY_COMMA, KEY_SPACE_LANGUAGES, KEY_LANGUAGE_KEY, KEY_CALCULATOR,
                KEY_STICKER_HINTS, KEY_MEMORY).contains(key);
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("viet_extras", Context.MODE_PRIVATE);
    }

    static int swipeMode(Context context) {
        return prefs(context).getInt(KEY_SWIPE_MODE, SWIPE_AUTO);
    }

    static boolean swipeChoices(Context context) {
        return prefs(context).getBoolean(KEY_SWIPE_CHOICES, false);
    }

    static boolean equalPanels(Context context) {
        return prefs(context).getBoolean(KEY_EQUAL_PANELS, true);
    }

    static boolean emojiBar(Context context) {
        return prefs(context).getBoolean(KEY_EMOJI_BAR, true);
    }

    /** "đưojc" gives "được". */
    static boolean hornFix(Context context) {
        return prefs(context).getBoolean(KEY_HORN, true);
    }

    /** "bawnggggg" gives "bănggggg". */
    static boolean keepTails(Context context) {
        return prefs(context).getBoolean(KEY_TAILS, true);
    }

    /** What the middle button of the held comma key does, see {@link LanguageKey}. */
    static int commaKey(Context context) {
        SharedPreferences prefs = prefs(context);
        return prefs.getInt(KEY_COMMA, prefs.getBoolean(KEY_LANGUAGE_KEY, true)
                ? LanguageKey.LANGUAGE : LanguageKey.EMOJI);
    }

    /** Whether the held space bar shows the languages if it does not move the cursor. */
    static boolean spaceLanguages(Context context) {
        return prefs(context).getBoolean(KEY_SPACE_LANGUAGES, true);
    }

    /** "125*3" offers "375". */
    static boolean calculator(Context context) {
        return prefs(context).getBoolean(KEY_CALCULATOR, true);
    }

    /** A word that was given to a sticker offers it. */
    static boolean stickerHints(Context context) {
        return prefs(context).getBoolean(KEY_STICKER_HINTS, true);
    }

    /** Learns the user's words and phrases, for swipes and to offer them. */
    static boolean memory(Context context) {
        return prefs(context).getBoolean(KEY_MEMORY, true);
    }

    static boolean shakeToUndo(Context context) {
        return prefs(context).getBoolean(KEY_SHAKE, true);
    }

    static synchronized Map<String, String> shortcuts(Context context) {
        String text = prefs(context).getString(KEY_SHORTCUTS, "");
        if (!text.equals(parsedFrom)) {
            parsed = parseShortcuts(text);
            parsedFrom = text;
        }
        return parsed;
    }

    /** One "shortcut = full text" per line. */
    static Map<String, String> parseShortcuts(String text) {
        Map<String, String> result = new HashMap<>();
        for (String line : text.split("\n")) {
            int equals = line.indexOf('=');
            if (equals <= 0) continue;
            String key = normalize(line.substring(0, equals).trim());
            String value = line.substring(equals + 1).trim();
            if (!key.isEmpty() && !value.isEmpty() && key.indexOf(' ') < 0) result.put(key, value);
        }
        return result;
    }

    static String normalize(String word) {
        return Normalizer.normalize(word, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }

    /** Remembers that the user corrected {@code guessed} to {@code chosen}. */
    static void recordPick(Context context, String guessed, String chosen) {
        String key = KEY_PICK + normalize(guessed);
        String value = normalize(chosen);
        SharedPreferences prefs = prefs(context);
        String old = prefs.getString(key, "");
        int count = old.startsWith(value + "/") ? Integer.parseInt(old.substring(value.length() + 1)) : 0;
        prefs.edit().putString(key, value + "/" + Math.min(9, count + 1)).apply();
    }

    /** The word to prefer over {@code guessed}, once it was picked twice in a row; else null. */
    static String learnedPick(Context context, String guessed) {
        String value = prefs(context).getString(KEY_PICK + normalize(guessed), "");
        int slash = value.indexOf('/');
        return slash > 0 && Integer.parseInt(value.substring(slash + 1)) >= 2
                ? value.substring(0, slash) : null;
    }

    static void forgetPicks(Context context) {
        SharedPreferences prefs = prefs(context);
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : prefs.getAll().keySet()) {
            if (key.startsWith(KEY_PICK)) editor.remove(key);
        }
        editor.apply();
    }
}
