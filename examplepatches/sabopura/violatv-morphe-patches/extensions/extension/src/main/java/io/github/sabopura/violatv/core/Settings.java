package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Each feature's switch and each choice, list and check under a switch. The values are read once into arrays and
 * again only when one changes (goal E3), so a hook pays one array read. Until the app's start hands
 * over a context, every feature and choice has its registry default. While ViolaTV is paused, every feature
 * outside the core reads as off, and each switch keeps the value the viewer set.
 */
public final class Settings {
    static final String FILE = "violatv_settings";
    static final String FAVORITES = "core.favorite_settings";
    static final String PAUSED = "core.paused";
    private static volatile boolean[] enabled = Features.DEFAULT_ON.clone();
    private static volatile String[] chosen = Features.CHOICE_DEFAULT.clone();
    private static volatile String[][] lists = new String[Features.LIST_COUNT][0];
    private static volatile boolean[] checked = Features.CHECK_DEFAULT.clone();
    private static volatile boolean paused;
    private static SharedPreferences preferences;

    private Settings() {
    }

    /**
     * What a hook reads: whether [feature] works now, as [working] says. While the detailed log is on, the first
     * read of each feature is noted there, so a hook that never runs on a phone shows as missing (Trace).
     */
    public static boolean enabled(int feature) {
        boolean on = working(feature);
        if (Trace.active) Trace.reached(feature, on);
        return on;
    }

    /**
     * Whether [feature] works now: its switch, unless ViolaTV is paused (the core keeps working). The settings
     * screen and its previews read this, as their reads are not the feature's code running.
     */
    public static boolean working(int feature) {
        return enabled[feature] && !(paused && Features.GROUP[feature] != Features.GROUP_CORE);
    }

    /** The switch of [feature] as the viewer set it, paused or not: what the settings screen shows. */
    public static boolean switched(int feature) {
        return enabled[feature];
    }

    public static boolean paused() {
        return paused;
    }

    /** The value picked for [choice], one of its Features.CHOICE_VALUES. */
    public static String choice(int choice) {
        return chosen[choice];
    }

    /** The words or names kept in [list], one per entry, trimmed and without blanks. */
    public static String[] words(int list) {
        return lists[list];
    }

    /** Whether [check] is ticked. */
    public static boolean checked(int check) {
        return checked[check];
    }

    /** Called once per process, at the app's start. */
    static synchronized void load(Context context) {
        if (preferences != null) return;
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        readAll();
    }

    private static void readAll() {
        enabled = read(preferences);
        chosen = readChoices(preferences);
        lists = readLists(preferences);
        checked = readChecks(preferences);
        paused = bool(preferences, PAUSED, false);
    }

    /** The stored file, for a backup (Backup). */
    static synchronized SharedPreferences stored(Context context) {
        load(context);
        return preferences;
    }

    /** Reads every setting again from the stored file, after a backup was restored into it. */
    static synchronized void reread() {
        readAll();
    }

    /** Every setting back to its registry default, unpaused (the totals and the start's records are other files). */
    public static synchronized boolean reset(Context context) {
        load(context);
        if (!preferences.edit().clear().commit()) return false;
        readAll();
        return true;
    }

    private static SharedPreferences.Editor edit(Context context) {
        load(context);
        Backup.edited();
        return preferences.edit();
    }

    /** A missing value means the starter set; an empty one means the viewer removed every shortcut. */
    public static synchronized java.util.List<Integer> favorites(Context context) {
        String stored = text(stored(context), FAVORITES, null);
        if (stored != null) return decodeFavorites(stored);
        return new java.util.ArrayList<>(Arrays.asList(Features.PLAYBACK_DEFAULT_QUALITY, Features.PLAYBACK_BACKGROUND_AUDIO,
                Features.INTERFACE_CLEAR_STAGE, Features.PLAYBACK_GESTURES, Features.CHAT_LOOK, Features.INTERFACE_NOCTURNE));
    }

    static java.util.List<Integer> decodeFavorites(String value) {
        java.util.List<Integer> order = new java.util.ArrayList<>();
        java.util.List<String> keys = Arrays.asList(Features.KEYS);
        for (String key : value.split(",")) {
            int id = keys.indexOf(key);
            if (id >= 0 && Features.SWITCH[id] && !order.contains(id)) order.add(id);
        }
        return order;
    }

    static String encodeFavorites(java.util.List<Integer> order) {
        StringBuilder encoded = new StringBuilder();
        for (int feature : order) {
            if (encoded.length() > 0) encoded.append(',');
            encoded.append(Features.KEYS[feature]);
        }
        return encoded.toString();
    }

    public static synchronized void resetFavorites(Context context) {
        edit(context).remove(FAVORITES).apply();
    }

    public static synchronized void saveFavorites(Context context, java.util.List<Integer> order) {
        edit(context).putString(FAVORITES, encodeFavorites(order)).apply();
    }

    /** Pauses ViolaTV or carries on; hooks see it at once (a feature that works from the start needs a restart). */
    public static synchronized void pause(Context context, boolean on) {
        edit(context).putBoolean(PAUSED, on).apply();
        paused = on;
    }

    /** Saves a switch from the settings screen; hooks see it at once. */
    public static synchronized void set(Context context, int feature, boolean on) {
        saveSwitch(edit(context), feature, on);
    }

    private static void saveSwitch(SharedPreferences.Editor changes, int feature, boolean on) {
        changes.putBoolean(Features.KEYS[feature], on).apply();
        boolean[] next = enabled.clone();
        next[feature] = on;
        enabled = next;
    }

    /** Saves a choice from the settings screen; hooks see it at once. */
    public static synchronized void choose(Context context, int choice, String value) {
        edit(context).putString(Features.CHOICE_KEYS[choice], value).apply();
        String[] next = chosen.clone();
        next[choice] = value;
        chosen = next;
    }

    /** Saves a check from the settings screen; hooks see it at once. */
    public static synchronized void tick(Context context, int check, boolean on) {
        edit(context).putBoolean(Features.CHECK_KEYS[check], on).apply();
        boolean[] next = checked.clone();
        next[check] = on;
        checked = next;
    }

    /** Saves a list from the settings screen, one entry per line of [text]; hooks see it at once. */
    public static void keep(Context context, int list, String text) {
        keep(context, list, text, -1);
    }

    /** Commit the menu choice and any newly enabled prerequisite together. */
    public static synchronized void keep(Context context, int list, String text, int enable) {
        String[] words = split(text);
        SharedPreferences.Editor changes = edit(context).putString(Features.LIST_KEYS[list], String.join("\n", words));
        if (enable >= 0) saveSwitch(changes, enable, true);
        else changes.apply();
        String[][] next = lists.clone();
        next[list] = words;
        lists = next;
    }

    /** The entries of [text]: its lines, trimmed, without blank or repeated ones. */
    static String[] split(String text) {
        java.util.LinkedHashSet<String> words = new java.util.LinkedHashSet<>();
        for (String line : (text == null ? "" : text).split("\n")) {
            String word = trim(line);
            if (!word.isEmpty()) words.add(word);
        }
        return words.toArray(new String[0]);
    }

    /**
     * Whether [c] is a space, as every list and note reads one: Unicode's white space (the full-width space a Japanese
     * keyboard types, the no-break spaces of copied text and of phone keyboards, the line ends) and the zero-width
     * spaces. A line of those alone would be a word every message holds once matched, as NFKC turns the no-break ones
     * into a plain space (QA 1.1.0, R2-02 and Q6-V4).
     */
    public static boolean space(int c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == 0x85 || c == 0x200B || c == 0x2060 || c == 0xFEFF;
    }

    /** [text] without the spaces (see space) at its ends; "" for null. */
    public static String trim(String text) {
        if (text == null) return "";
        int start = 0;
        int end = text.length();
        while (start < end && space(text.codePointAt(start))) start += Character.charCount(text.codePointAt(start));
        while (end > start && space(text.codePointBefore(end))) end -= Character.charCount(text.codePointBefore(end));
        return text.substring(start, end);
    }

    /** A run of spaces as space tells them, to split words at or to make one plain space. */
    public static final Pattern SPACES = Pattern.compile("[\\p{javaWhitespace}\\p{javaSpaceChar}\\u0085\\u200B\\u2060\\uFEFF]+");

    /** [text] with each run of spaces (see space) made one plain space, and its ends trimmed; "" for null. */
    public static String oneSpace(String text) {
        return SPACES.matcher(trim(text)).replaceAll(" ");
    }

    /**
     * A channel's or user's name as a list of names compares it: trimmed, without an @ in front, full-width letters and
     * digits as their plain forms (NFKC, as a Japanese keyboard may type them; the chat's lists of people read names
     * so too) and in lower case; "" for null (QA 1.1.0, R1a-4).
     */
    public static String name(String text) {
        String trimmed = trim(text == null ? null : Normalizer.normalize(text, Normalizer.Form.NFKC));
        if (trimmed.startsWith("@")) trimmed = trim(trimmed.substring(1));
        return trimmed.toLowerCase(Locale.ROOT);
    }

    /**
     * The yes or no stored under [key], or [otherwise] when there is none or it was stored as another type (a file
     * edited by hand, or a key an older version kept as text): Android throws on that read, and the start's read of
     * every setting would stop there (QA 1.1.0, R3-4).
     */
    static boolean bool(SharedPreferences stored, String key, boolean otherwise) {
        try {
            return stored.getBoolean(key, otherwise);
        } catch (ClassCastException otherType) {
            return otherwise;
        }
    }

    /** The text stored under [key], or [otherwise] when there is none or it was stored as another type (see bool). */
    static String text(SharedPreferences stored, String key, String otherwise) {
        try {
            return stored.getString(key, otherwise);
        } catch (ClassCastException otherType) {
            return otherwise;
        }
    }

    static String[][] readLists(SharedPreferences stored) {
        String[][] values = new String[Features.LIST_COUNT][];
        for (int i = 0; i < Features.LIST_COUNT; i++) values[i] = split(text(stored, Features.LIST_KEYS[i], ""));
        return values;
    }

    static boolean[] readChecks(SharedPreferences stored) {
        boolean[] values = new boolean[Features.CHECK_COUNT];
        for (int i = 0; i < Features.CHECK_COUNT; i++) values[i] = bool(stored, Features.CHECK_KEYS[i], Features.CHECK_DEFAULT[i]);
        return values;
    }

    static boolean[] read(SharedPreferences stored) {
        boolean[] values = new boolean[Features.COUNT];
        for (int i = 0; i < Features.COUNT; i++) values[i] = bool(stored, Features.KEYS[i], Features.DEFAULT_ON[i]);
        return values;
    }

    /** Each choice's stored value, or its default when none is stored or the stored one is no longer offered. */
    static String[] readChoices(SharedPreferences stored) {
        String[] values = new String[Features.CHOICE_COUNT];
        for (int i = 0; i < Features.CHOICE_COUNT; i++) {
            String value = text(stored, Features.CHOICE_KEYS[i], Features.CHOICE_DEFAULT[i]);
            values[i] = Arrays.asList(Features.CHOICE_VALUES[i]).contains(value) ? value : Features.CHOICE_DEFAULT[i];
        }
        return values;
    }
}
