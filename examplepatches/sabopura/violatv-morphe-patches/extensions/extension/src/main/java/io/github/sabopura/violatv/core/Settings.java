package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;

/**
 * Each feature's switch and each choice, list and check under a switch. The values are read once into arrays and
 * again only when one changes (goal E3), so a hook pays one array read. Until the app's start hands
 * over a context, every feature and choice has its registry default. While ViolaTV is paused, every feature
 * outside the core reads as off, and each switch keeps the value the viewer set.
 */
public final class Settings {
    static final String FILE = "violatv_settings";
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
        paused = preferences.getBoolean(PAUSED, false);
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
    public static synchronized void reset(Context context) {
        load(context);
        preferences.edit().clear().commit();
        readAll();
    }

    /** Pauses ViolaTV or carries on; hooks see it at once (a feature that works from the start needs a restart). */
    public static synchronized void pause(Context context, boolean on) {
        load(context);
        preferences.edit().putBoolean(PAUSED, on).apply();
        paused = on;
    }

    /** Saves a switch from the settings screen; hooks see it at once. */
    public static synchronized void set(Context context, int feature, boolean on) {
        load(context);
        preferences.edit().putBoolean(Features.KEYS[feature], on).apply();
        boolean[] next = enabled.clone();
        next[feature] = on;
        enabled = next;
    }

    /** Saves a choice from the settings screen; hooks see it at once. */
    public static synchronized void choose(Context context, int choice, String value) {
        load(context);
        preferences.edit().putString(Features.CHOICE_KEYS[choice], value).apply();
        String[] next = chosen.clone();
        next[choice] = value;
        chosen = next;
    }

    /** Saves a check from the settings screen; hooks see it at once. */
    public static synchronized void tick(Context context, int check, boolean on) {
        load(context);
        preferences.edit().putBoolean(Features.CHECK_KEYS[check], on).apply();
        boolean[] next = checked.clone();
        next[check] = on;
        checked = next;
    }

    /** Saves a list from the settings screen, one entry per line of [text]; hooks see it at once. */
    public static synchronized void keep(Context context, int list, String text) {
        load(context);
        String[] words = split(text);
        preferences.edit().putString(Features.LIST_KEYS[list], String.join("\n", words)).apply();
        String[][] next = lists.clone();
        next[list] = words;
        lists = next;
    }

    /** The entries of [text]: its lines, trimmed, without blank or repeated ones. */
    static String[] split(String text) {
        java.util.LinkedHashSet<String> words = new java.util.LinkedHashSet<>();
        for (String line : (text == null ? "" : text).split("\n")) {
            String word = line.trim();
            if (!word.isEmpty()) words.add(word);
        }
        return words.toArray(new String[0]);
    }

    static String[][] readLists(SharedPreferences stored) {
        String[][] values = new String[Features.LIST_COUNT][];
        for (int i = 0; i < Features.LIST_COUNT; i++) values[i] = split(stored.getString(Features.LIST_KEYS[i], ""));
        return values;
    }

    static boolean[] readChecks(SharedPreferences stored) {
        boolean[] values = new boolean[Features.CHECK_COUNT];
        for (int i = 0; i < Features.CHECK_COUNT; i++) values[i] = stored.getBoolean(Features.CHECK_KEYS[i], Features.CHECK_DEFAULT[i]);
        return values;
    }

    static boolean[] read(SharedPreferences stored) {
        boolean[] values = new boolean[Features.COUNT];
        for (int i = 0; i < Features.COUNT; i++) values[i] = stored.getBoolean(Features.KEYS[i], Features.DEFAULT_ON[i]);
        return values;
    }

    /** Each choice's stored value, or its default when none is stored or the stored one is no longer offered. */
    static String[] readChoices(SharedPreferences stored) {
        String[] values = new String[Features.CHOICE_COUNT];
        for (int i = 0; i < Features.CHOICE_COUNT; i++) {
            String value = stored.getString(Features.CHOICE_KEYS[i], Features.CHOICE_DEFAULT[i]);
            values[i] = Arrays.asList(Features.CHOICE_VALUES[i]).contains(value) ? value : Features.CHOICE_DEFAULT[i];
        }
        return values;
    }
}
