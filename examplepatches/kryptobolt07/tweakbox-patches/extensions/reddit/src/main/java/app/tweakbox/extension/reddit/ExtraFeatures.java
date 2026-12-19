package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Which installed features are switched on. A feature that is off leaves Reddit as it is: no UI, hooks return at
 * once and nothing works in the background (interaction contract I12 of search).
 */
final class ExtraFeatures {
    private static final String FILE = "tweakbox_features";
    static final String FEED_FILTERS = "feed_filters";
    static final String COMMENT_FILTERS = "comment_filters";
    static final String SEARCH = "chat_search";
    static final String SLIDE_CHATS = "slide_chats";
    /** Content recovery (ADR 0019). The archive is a third-party service, so it starts off. */
    static final String ARCHIVE = "archive";
    static final String RECOVER_THREADS = "recover_threads";
    static final String RECOVER_PROFILES = "recover_profiles";
    static final String COMMUNITIES = "recover_communities";
    static final String SHAPES = "recovery_shapes";
    /** Adds archived comments Reddit leaves out of threads. Asks the archive for whole threads, so starts off. */
    static final String DISCOVER = "discover_replies";
    /** Keeps Google Play's update page closed. */
    static final String HIDE_UPDATE_PROMPT = "hide_update_prompt";

    /** Opens profiles the viewer blocked without Reddit's "You have blocked" screen. Starts off. */
    static final String OPEN_BLOCKED = "open_blocked_profiles";

    /** Lays out the bottom navigation bar as saved. Starts off. */
    static final String DOCK = "custom_dock";

    /**
     * The few switches that start on once their patch is applied: each patch's main behaviour, nothing that sends
     * data elsewhere or changes how Reddit lays out or orders things. A value the user saved always wins.
     */
    private static final java.util.Set<String> STARTS_ON = new java.util.HashSet<>(java.util.Arrays.asList(
            SEARCH, FEED_FILTERS, ChatSpeed.JOIN, ChatSpeed.CREATE, RECOVER_PROFILES, RECOVER_THREADS, HIDE_UPDATE_PROMPT));

    private static volatile Context app;
    private static final java.util.Map<String, Boolean> KNOWN = new java.util.concurrent.ConcurrentHashMap<>();

    private ExtraFeatures() {}

    static void bind(Context context) {
        if (app == null && context != null) app = context.getApplicationContext();
    }

    static boolean search() { return read(SEARCH); }

    /** The archive may be asked: its own switch is on. */
    static boolean archive() { return read(ARCHIVE); }

    static boolean enabled(Context context, String key) {
        bind(context);
        return read(key);
    }

    static void set(Context context, String key, boolean value) {
        bind(context);
        KNOWN.put(key, value);
        if (!value && (FEED_FILTERS.equals(key) || COMMENT_FILTERS.equals(key))) ActivityFilters.disable(key);
        if (!value && (ARCHIVE.equals(key) || RECOVER_PROFILES.equals(key) || COMMUNITIES.equals(key))) Archive.clear();
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().putBoolean(key, value).apply();
    }

    static boolean read(String key) {
        Boolean known = KNOWN.get(key);
        if (known != null) return known;
        SharedPreferences preferences = preferences();
        boolean fallback = startsOn(key);
        if (preferences == null) return fallback;
        if (SLIDE_CHATS.equals(key) && preferences.contains("reddit_slide"))
            fallback = !preferences.getBoolean("reddit_slide", true);
        boolean value = preferences.getBoolean(key, fallback);
        Boolean concurrent = KNOWN.putIfAbsent(key, value);
        return concurrent == null ? value : concurrent;
    }

    /** Only a few switches start on; see {@link #STARTS_ON}. The archive always waits for consent. */
    static boolean startsOn(String key) {
        return STARTS_ON.contains(key);
    }

    private static SharedPreferences preferences() {
        Context context = app;
        if (context == null) context = app = AppContext.get();
        if (context == null) return null;
        SharedPreferences preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(DEFAULTS, false)) keepEarlierDefaults(context, preferences);
        return preferences;
    }

    /** Marks that switches the user never touched follow {@link #STARTS_ON}. */
    private static final String DEFAULTS = "defaults_v2";
    /** Switches that started on before {@link #STARTS_ON} and start off now. */
    private static final String[] EARLIER_ON = {ChatSpeed.PAGE, ChatSpeed.PINS};
    private static final String[] EARLIER_FILES = {FILE, "tweakbox_chat_speed", "tweakbox_chat_search_prefs",
            "tweakbox_signed_out_prefs", "tweakbox_dock"};

    /** An install that ran an earlier version keeps what it had: switches it never touched stay as they were. */
    static synchronized void keepEarlierDefaults(Context context, SharedPreferences preferences) {
        if (preferences.getBoolean(DEFAULTS, false)) return;
        boolean earlier = false;
        for (String file : EARLIER_FILES)
            earlier |= !context.getSharedPreferences(file, Context.MODE_PRIVATE).getAll().isEmpty();
        SharedPreferences.Editor editor = preferences.edit().putBoolean(DEFAULTS, true);
        if (earlier) for (String key : EARLIER_ON) if (!preferences.contains(key)) editor.putBoolean(key, true);
        editor.apply();
    }
}
