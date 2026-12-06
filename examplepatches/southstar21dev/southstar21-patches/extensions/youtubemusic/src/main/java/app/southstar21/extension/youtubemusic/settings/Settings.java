package app.southstar21.extension.youtubemusic.settings;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The settings of the southstar21 Patches menu, stored in YouTube Music's own preferences.
 * Values read while drawing are kept in fields, so a frame never waits on the preferences.
 * Whoever changes a setting redraws what shows it (see SettingsMenu).
 */
public final class Settings {
    private static final String PREFERENCES = "southstar21_patches";
    private static final String KEY_LIGHTWEIGHT_GLASS = "liquid_glass_lightweight";
    private static final String KEY_PLAYER_COLOR_ENABLED = "player_color_enabled";
    private static final String KEY_PLAYER_COLOR_CHOICE = "player_color_choice";
    private static final String KEY_PLAYER_CUSTOM_HUE = "player_color_custom_hue";
    private static final String KEY_PLAYER_CUSTOM_SHADE = "player_color_custom_shade";
    private static final String KEY_HIDE_ASK_MUSIC = "hide_ask_music";
    private static final String KEY_WELCOME_SHOWN = "welcome_shown";
    private static final String KEY_QUEUE_COLOR = "player_color_queue";
    private static final String KEY_NOTIFICATION_REPEAT = "notification_repeat";
    private static final String KEY_NOTIFICATION_HIDE_ART = "notification_hide_art";
    private static final String KEY_ICON_ONLY_BUTTONS = "player_icon_only_buttons";
    private static final String KEY_HIDE_DISLIKE = "player_hide_dislike";
    private static final String KEY_BUTTON_ORDER = "player_button_order";
    private static final String KEY_FADE_IN = "player_fade_in";
    private static final String KEY_FADE_OUT = "player_fade_out";
    private static final String KEY_FADE_DEPTH = "player_fade_depth";
    /** The old single switch for both; read once, as both new ones' default. */
    private static final String KEY_HIDE_COVER = "player_hide_cover";
    private static final String KEY_HIDE_PLAYER_COVER = "player_hide_cover_player";
    private static final String KEY_HIDE_MINI_COVER = "player_hide_cover_mini";
    private static final String KEY_COVER_SIZE = "player_cover_size";
    private static final String KEY_MINI_COVER_SIZE = "player_mini_cover_size";
    private static final String KEY_MINI_SEEK = "player_mini_seek_seconds";
    private static final String KEY_MINI_DRAG_SEEK = "player_mini_drag_seek";
    private static final String KEY_LYRICS_COLOR = "player_color_lyrics_neutral";
    private static final String KEY_NOTIFICATION_ART_COLOR = "notification_art_color";
    private static final String KEY_TIME_SIZE = "player_time_size";
    private static final String KEY_TIME_BOLD = "player_time_bold";
    private static final String KEY_PROGRESS_BAR = "player_progress_bar";
    private static final String KEY_KEEP_PLAYER_ON_MIX = "player_keep_open_on_mix";
    private static final String KEY_HIDE_HOME_BACKGROUND = "hide_home_background";
    private static final String KEY_MENU_BUTTON = "menu_button_shown";
    private static final String KEY_HIDE_SPEED_DIAL = "home_hide_speed_dial";
    private static final String KEY_LIST_COVER_SIZE = "list_cover_size";
    private static final String KEY_SEARCH_DOWNLOADS = "library_search_downloads";
    private static final String KEY_REMEMBER_FILTER = "library_remember_filter";
    private static final String KEY_LIBRARY_CHIP = "library_filter_chip";
    private static final String KEY_LIBRARY_CHIP_LABEL = "library_filter_chip_label";
    private static final String KEY_HIDE_SMART_DOWNLOADS = "home_hide_smart_downloads";
    private static final String KEY_HIDDEN_SHELVES = "home_hidden_shelves";
    private static final String KEY_SEEN_SHELVES = "home_seen_shelves";
    /** How many shelf titles the menu remembers having seen. */
    private static final int SEEN_SHELVES_MAX = 40;

    private static SharedPreferences preferences;
    private static Context appContext;
    private static volatile boolean lightweightGlass = true;
    private static volatile boolean playerColorEnabled;
    private static volatile int playerColorChoice;
    private static volatile int playerCustomHue = 220;
    private static volatile int playerCustomShade = 40;
    private static volatile boolean hideAskMusic = true;
    private static volatile boolean queueColor;
    private static volatile boolean notificationRepeat = true;
    private static volatile boolean notificationHideArt;
    private static volatile boolean iconOnlyButtons;
    private static volatile boolean hideDislike;
    private static volatile java.util.List<String> buttonOrder = java.util.Collections.emptyList();
    private static volatile int fadeIn;
    private static volatile int fadeOut;
    private static volatile int fadeDepth = 2;
    private static volatile boolean hidePlayerCover;
    private static volatile boolean hideMiniCover;
    private static volatile int coverSize;
    private static volatile int miniCoverSize = 1;
    private static volatile int listCoverSize = 1;
    private static volatile boolean searchDownloads = true;
    private static volatile boolean rememberLibraryFilter = true;
    private static volatile int miniSeek = 2;
    private static volatile boolean miniDragSeek = true;
    private static volatile boolean lyricsColor;
    private static volatile int notificationArtColor = 1;
    private static volatile int timeSize;
    private static volatile boolean timeBold;
    private static volatile int progressBar;
    private static volatile boolean keepPlayerOnMix = true;
    private static volatile boolean hideHomeBackground = true;
    private static volatile boolean menuButton = true;
    private static volatile boolean hideSpeedDial;
    private static volatile boolean hideSmartDownloads = true;
    /** Replaced whole on each change, so Litho's threads can read them without a lock. */
    private static volatile java.util.Set<String> hiddenShelves = java.util.Collections.emptySet();
    private static volatile java.util.List<String> seenShelves = java.util.Collections.emptyList();

    private Settings() {
    }

    /** Loads the stored values. Safe to call again. */
    public static void init(Context context) {
        if (preferences != null) return;
        appContext = context.getApplicationContext();
        preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        lightweightGlass = preferences.getBoolean(KEY_LIGHTWEIGHT_GLASS, true);
        playerColorEnabled = preferences.getBoolean(KEY_PLAYER_COLOR_ENABLED, false);
        playerColorChoice = preferences.getInt(KEY_PLAYER_COLOR_CHOICE, 0);
        playerCustomHue = preferences.getInt(KEY_PLAYER_CUSTOM_HUE, 220);
        playerCustomShade = preferences.getInt(KEY_PLAYER_CUSTOM_SHADE, 40);
        hideAskMusic = preferences.getBoolean(KEY_HIDE_ASK_MUSIC, true);
        queueColor = preferences.getBoolean(KEY_QUEUE_COLOR, false);
        notificationRepeat = preferences.getBoolean(KEY_NOTIFICATION_REPEAT, true);
        notificationHideArt = preferences.getBoolean(KEY_NOTIFICATION_HIDE_ART, false);
        iconOnlyButtons = preferences.getBoolean(KEY_ICON_ONLY_BUTTONS, false);
        hideDislike = preferences.getBoolean(KEY_HIDE_DISLIKE, false);
        buttonOrder = lines(preferences.getString(KEY_BUTTON_ORDER, ""));
        fadeIn = preferences.getInt(KEY_FADE_IN, 0);
        fadeOut = preferences.getInt(KEY_FADE_OUT, 0);
        fadeDepth = preferences.getInt(KEY_FADE_DEPTH, 2);
        boolean hideCover = preferences.getBoolean(KEY_HIDE_COVER, false);
        hidePlayerCover = preferences.getBoolean(KEY_HIDE_PLAYER_COVER, hideCover);
        hideMiniCover = preferences.getBoolean(KEY_HIDE_MINI_COVER, hideCover);
        coverSize = preferences.getInt(KEY_COVER_SIZE, 0);
        miniCoverSize = preferences.getInt(KEY_MINI_COVER_SIZE, 1);
        listCoverSize = preferences.getInt(KEY_LIST_COVER_SIZE, 1);
        searchDownloads = preferences.getBoolean(KEY_SEARCH_DOWNLOADS, true);
        rememberLibraryFilter = preferences.getBoolean(KEY_REMEMBER_FILTER, true);
        miniSeek = preferences.getInt(KEY_MINI_SEEK, 2);
        miniDragSeek = preferences.getBoolean(KEY_MINI_DRAG_SEEK, true);
        lyricsColor = preferences.getBoolean(KEY_LYRICS_COLOR, false);
        notificationArtColor = preferences.getInt(KEY_NOTIFICATION_ART_COLOR, 1);
        timeSize = preferences.getInt(KEY_TIME_SIZE, 0);
        timeBold = preferences.getBoolean(KEY_TIME_BOLD, false);
        progressBar = preferences.getInt(KEY_PROGRESS_BAR, 0);
        keepPlayerOnMix = preferences.getBoolean(KEY_KEEP_PLAYER_ON_MIX, true);
        hideHomeBackground = preferences.getBoolean(KEY_HIDE_HOME_BACKGROUND, true);
        menuButton = preferences.getBoolean(KEY_MENU_BUTTON, true);
        hideSpeedDial = preferences.getBoolean(KEY_HIDE_SPEED_DIAL, false);
        hideSmartDownloads = preferences.getBoolean(KEY_HIDE_SMART_DOWNLOADS, true);
        hiddenShelves = java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(
                lines(preferences.getString(KEY_HIDDEN_SHELVES, ""))));
        seenShelves = java.util.Collections.unmodifiableList(lines(preferences.getString(KEY_SEEN_SHELVES, "")));
    }

    /** The non-empty lines of a stored list. */
    private static java.util.List<String> lines(String stored) {
        java.util.List<String> list = new java.util.ArrayList<>();
        for (String line : stored.split("\n")) if (!line.isEmpty()) list.add(line);
        return list;
    }

    /**
     * Some hooks run before the main activity has focus (YouTube Music colors its player while
     * starting up), so this loads the preferences from the application if init() hasn't run yet.
     */
    private static void ensureLoaded() {
        if (preferences != null) return;
        try {
            Context app = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (app != null) init(app);
        } catch (Throwable ignored) {
            // The defaults stand until the activity calls init().
        }
    }

    /** The application, or null this early. */
    public static Context context() {
        ensureLoaded();
        return appContext;
    }

    /**
     * Lightweight glass: one blur and painted shading everywhere, no refraction shaders, no
     * edge blur. Off: the full Liquid Glass effect. On by default.
     */
    public static boolean lightweightGlass() {
        return lightweightGlass;
    }

    public static void setLightweightGlass(boolean on) {
        if (lightweightGlass == on) return;
        lightweightGlass = on;
        if (preferences != null) preferences.edit().putBoolean(KEY_LIGHTWEIGHT_GLASS, on).apply();
    }

    /** Disable dynamic player color is switched on in the menu (off by default, even once the patch is included). */
    public static boolean playerColorEnabled() {
        ensureLoaded();
        return playerColorEnabled;
    }

    public static void setPlayerColorEnabled(boolean on) {
        playerColorEnabled = on;
        if (preferences != null) preferences.edit().putBoolean(KEY_PLAYER_COLOR_ENABLED, on).apply();
    }

    /** The player's neutral color, an index into PlayerColorPatch.COLOR_NAMES. */
    /** Neutral player color: the custom color's hue, 0 to 359. */
    public static int playerCustomHue() {
        ensureLoaded();
        return playerCustomHue;
    }

    /** Neutral player color: the custom color's shade, 0 (darkest) to 100. */
    public static int playerCustomShade() {
        ensureLoaded();
        return playerCustomShade;
    }

    public static void setPlayerCustomColor(int hue, int shade) {
        playerCustomHue = hue;
        playerCustomShade = shade;
        putInt(KEY_PLAYER_CUSTOM_HUE, hue);
        putInt(KEY_PLAYER_CUSTOM_SHADE, shade);
    }

    public static int playerColorChoice() {
        ensureLoaded();
        return playerColorChoice;
    }

    public static void setPlayerColorChoice(int choice) {
        playerColorChoice = choice;
        if (preferences != null) preferences.edit().putInt(KEY_PLAYER_COLOR_CHOICE, choice).apply();
    }

    /** Hide Ask Music button is switched on (on by default, once the patch is included). */
    public static boolean hideAskMusic() {
        ensureLoaded();
        return hideAskMusic;
    }

    public static void setHideAskMusic(boolean on) {
        hideAskMusic = on;
        if (preferences != null) preferences.edit().putBoolean(KEY_HIDE_ASK_MUSIC, on).apply();
    }

    /**
     * The Up next sheet keeps the neutral color too (Disable dynamic player color). Off by
     * default: it's a separate choice from the player's own background.
     */
    public static boolean queueColor() {
        ensureLoaded();
        return queueColor;
    }

    public static void setQueueColor(boolean on) {
        queueColor = on;
        put(KEY_QUEUE_COLOR, on);
    }

    /**
     * The lyrics keep the neutral color too (Disable dynamic player color), without the song's
     * color and blurred art behind them. Off by default.
     */
    public static boolean lyricsColor() {
        ensureLoaded();
        return lyricsColor;
    }

    public static void setLyricsColor(boolean on) {
        lyricsColor = on;
        put(KEY_LYRICS_COLOR, on);
    }

    /** Notification tweaks: the repeat button takes the like button's place. On by default. */
    public static boolean notificationRepeat() {
        ensureLoaded();
        return notificationRepeat;
    }

    public static void setNotificationRepeat(boolean on) {
        notificationRepeat = on;
        put(KEY_NOTIFICATION_REPEAT, on);
    }

    /** Notification tweaks: no album art in the notification and on the lock screen. */
    public static boolean notificationHideArt() {
        ensureLoaded();
        return notificationHideArt;
    }

    public static void setNotificationHideArt(boolean on) {
        notificationHideArt = on;
        put(KEY_NOTIFICATION_HIDE_ART, on);
    }

    /**
     * Notification tweaks: what shows instead of the album art when it's hidden, an index into
     * NotificationTweaksPatch.ART_COLOR_NAMES. The album's color by default.
     */
    public static int notificationArtColor() {
        ensureLoaded();
        return notificationArtColor;
    }

    public static void setNotificationArtColor(int choice) {
        notificationArtColor = choice;
        putInt(KEY_NOTIFICATION_ART_COLOR, choice);
    }

    /** Player tweaks: the buttons under the song (like, lyrics, save...) show only their icons. */
    public static boolean iconOnlyButtons() {
        ensureLoaded();
        return iconOnlyButtons;
    }

    public static void setIconOnlyButtons(boolean on) {
        iconOnlyButtons = on;
        put(KEY_ICON_ONLY_BUTTONS, on);
    }

    /** Player tweaks: no album art in the full player (a song's; videos still show). */
    public static boolean hidePlayerCover() {
        ensureLoaded();
        return hidePlayerCover;
    }

    public static void setHidePlayerCover(boolean on) {
        hidePlayerCover = on;
        put(KEY_HIDE_PLAYER_COVER, on);
    }

    /** Player tweaks: no album art in the mini player, which closes the gap it leaves. */
    public static boolean hideMiniCover() {
        ensureLoaded();
        return hideMiniCover;
    }

    public static void setHideMiniCover(boolean on) {
        hideMiniCover = on;
        put(KEY_HIDE_MINI_COVER, on);
    }

    /** Player tweaks: the dislike button left out of the like and dislike pill under the song. */
    public static boolean hideDislike() {
        ensureLoaded();
        return hideDislike;
    }

    public static void setHideDislike(boolean on) {
        hideDislike = on;
        put(KEY_HIDE_DISLIKE, on);
    }

    /**
     * Player tweaks: the buttons under the song, by key (ButtonOrder.KEYS), in the order picked.
     * Empty for YouTube Music's own order.
     */
    public static java.util.List<String> buttonOrder() {
        ensureLoaded();
        return buttonOrder;
    }

    public static void setButtonOrder(java.util.List<String> keys) {
        buttonOrder = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(keys));
        if (preferences != null) preferences.edit().putString(KEY_BUTTON_ORDER, String.join("\n", keys)).apply();
    }

    /** Player tweaks: the fade in at a song's start, an index into PlayerFade.FADE_IN_NAMES. */
    public static int fadeIn() {
        ensureLoaded();
        return fadeIn;
    }

    public static void setFadeIn(int index) {
        fadeIn = index;
        putInt(KEY_FADE_IN, index);
    }

    /** Player tweaks: the fade out at a song's end, an index into PlayerFade.FADE_OUT_NAMES. */
    public static int fadeOut() {
        ensureLoaded();
        return fadeOut;
    }

    public static void setFadeOut(int index) {
        fadeOut = index;
        putInt(KEY_FADE_OUT, index);
    }

    /** Player tweaks: how low the fades go, an index into PlayerFade.DEPTH_NAMES. */
    public static int fadeDepth() {
        ensureLoaded();
        return fadeDepth;
    }

    public static void setFadeDepth(int index) {
        fadeDepth = index;
        putInt(KEY_FADE_DEPTH, index);
    }

    /** Player tweaks: the album art's size in the full player, an index into PlayerTweaksPatch.COVER_SIZE_NAMES. */
    public static int coverSize() {
        ensureLoaded();
        return coverSize;
    }

    public static void setCoverSize(int size) {
        coverSize = size;
        putInt(KEY_COVER_SIZE, size);
    }

    /** Library tweaks: search has a Downloads tab. */
    public static boolean searchDownloads() {
        ensureLoaded();
        return searchDownloads;
    }

    public static void setSearchDownloads(boolean on) {
        searchDownloads = on;
        put(KEY_SEARCH_DOWNLOADS, on);
    }

    /** Library tweaks: the Library opens with the chip last picked. */
    public static boolean rememberLibraryFilter() {
        ensureLoaded();
        return rememberLibraryFilter;
    }

    public static void setRememberLibraryFilter(boolean on) {
        rememberLibraryFilter = on;
        put(KEY_REMEMBER_FILTER, on);
    }

    /** Library tweaks: where the last Library chip picked sits along the chips, in pixels, or -1. */
    public static int libraryChip() {
        ensureLoaded();
        return preferences == null ? -1 : preferences.getInt(KEY_LIBRARY_CHIP, -1);
    }

    /** Library tweaks: the last Library chip picked, by its label (its content description), or null. */
    public static String libraryChipLabel() {
        ensureLoaded();
        return preferences == null ? null : preferences.getString(KEY_LIBRARY_CHIP_LABEL, null);
    }

    /** Notes the chip picked (its position along the chips, its label), or none with -1. */
    public static void setLibraryChip(int position, String label) {
        if (preferences == null) return;
        android.content.SharedPreferences.Editor editor = preferences.edit().putInt(KEY_LIBRARY_CHIP, position);
        if (position < 0 || label == null || label.isEmpty()) editor.remove(KEY_LIBRARY_CHIP_LABEL);
        else editor.putString(KEY_LIBRARY_CHIP_LABEL, label);
        editor.apply();
    }

    /** List cover size: an index into ListCoverSizePatch.SIZE_NAMES. */
    public static int listCoverSize() {
        ensureLoaded();
        return listCoverSize;
    }

    public static void setListCoverSize(int size) {
        listCoverSize = size;
        putInt(KEY_LIST_COVER_SIZE, size);
    }

    /** Player tweaks: the mini player's album art size, an index into PlayerTweaksPatch.MINI_COVER_SIZE_NAMES. */
    public static int miniCoverSize() {
        ensureLoaded();
        return miniCoverSize;
    }

    public static void setMiniCoverSize(int size) {
        miniCoverSize = size;
        putInt(KEY_MINI_COVER_SIZE, size);
    }

    /**
     * Player tweaks: how far a long press on the mini player's previous and next buttons skips,
     * an index into PlayerTweaksPatch.SEEK_NAMES (0 is off).
     */
    public static int miniSeek() {
        ensureLoaded();
        return miniSeek;
    }

    public static void setMiniSeek(int choice) {
        miniSeek = choice;
        putInt(KEY_MINI_SEEK, choice);
    }

    /** Player tweaks: dragging along the mini player's progress line seeks. On by default. */
    public static boolean miniDragSeek() {
        ensureLoaded();
        return miniDragSeek;
    }

    public static void setMiniDragSeek(boolean on) {
        miniDragSeek = on;
        put(KEY_MINI_DRAG_SEEK, on);
    }

    /** Player tweaks: the size of the times under the seek bar, an index into PlayerTweaksPatch.TIME_SIZES. */
    public static int timeSize() {
        ensureLoaded();
        return timeSize;
    }

    public static void setTimeSize(int size) {
        timeSize = size;
        if (preferences != null) preferences.edit().putInt(KEY_TIME_SIZE, size).apply();
    }

    /** Player tweaks: the times under the seek bar in bold, like the song's title. Off by default. */
    public static boolean timeBold() {
        ensureLoaded();
        return timeBold;
    }

    public static void setTimeBold(boolean on) {
        timeBold = on;
        put(KEY_TIME_BOLD, on);
    }

    /** Player tweaks: how thick the seek bar is, an index into PlayerTweaksPatch.PROGRESS_BAR_NAMES. */
    public static int progressBar() {
        ensureLoaded();
        return progressBar;
    }

    public static void setProgressBar(int size) {
        progressBar = size;
        if (preferences != null) preferences.edit().putInt(KEY_PROGRESS_BAR, size).apply();
    }

    /** Player tweaks: starting a mix from the player leaves it open. On by default. */
    public static boolean keepPlayerOnMix() {
        ensureLoaded();
        return keepPlayerOnMix;
    }

    public static void setKeepPlayerOnMix(boolean on) {
        keepPlayerOnMix = on;
        put(KEY_KEEP_PLAYER_ON_MIX, on);
    }

    /** Hide Home background: Home's colored top is plain. On by default, once the patch is included. */
    public static boolean hideHomeBackground() {
        ensureLoaded();
        return hideHomeBackground;
    }

    public static void setHideHomeBackground(boolean on) {
        hideHomeBackground = on;
        put(KEY_HIDE_HOME_BACKGROUND, on);
    }

    /**
     * The menu's button in the top bar shows. Off, the menu opens only by long-pressing the
     * YouTube Music logo (which always works).
     */
    public static boolean menuButton() {
        ensureLoaded();
        return menuButton;
    }

    public static void setMenuButton(boolean on) {
        menuButton = on;
        put(KEY_MENU_BUTTON, on);
    }

    /** Hide Home shelves: the speed dial (the grid of tiles at the top of Home) is hidden. Off by default. */
    public static boolean hideSpeedDial() {
        ensureLoaded();
        return hideSpeedDial;
    }

    public static void setHideSpeedDial(boolean on) {
        hideSpeedDial = on;
        put(KEY_HIDE_SPEED_DIAL, on);
    }

    /** Hide Home shelves: Premium's "Turn on smart downloads" card is hidden. On by default. */
    public static boolean hideSmartDownloads() {
        ensureLoaded();
        return hideSmartDownloads;
    }

    public static void setHideSmartDownloads(boolean on) {
        hideSmartDownloads = on;
        put(KEY_HIDE_SMART_DOWNLOADS, on);
    }

    /** Hide Home shelves: the titles of the shelves to hide. */
    public static java.util.Set<String> hiddenShelves() {
        ensureLoaded();
        return hiddenShelves;
    }

    public static synchronized void setShelfHidden(String title, boolean hidden) {
        java.util.Set<String> set = new java.util.LinkedHashSet<>(hiddenShelves);
        if (hidden ? !set.add(title) : !set.remove(title)) return;
        hiddenShelves = java.util.Collections.unmodifiableSet(set);
        if (preferences != null) preferences.edit().putString(KEY_HIDDEN_SHELVES, String.join("\n", set)).apply();
    }

    public static synchronized void showAllShelves() {
        hiddenShelves = java.util.Collections.emptySet();
        if (preferences != null) preferences.edit().remove(KEY_HIDDEN_SHELVES).apply();
    }

    /** The shelf titles seen lately, newest first (for the menu to list). */
    public static java.util.List<String> seenShelves() {
        ensureLoaded();
        return seenShelves;
    }

    /** Notes a shelf title just seen. Called from Litho's threads; stores only when the list changes. */
    public static void noteShelf(String title) {
        java.util.List<String> seen = seenShelves();
        if (!seen.isEmpty() && seen.get(0).equals(title)) return;
        int index = seen.indexOf(title);
        // Already listed near the top: not worth a write each time Home loads.
        if (index >= 0 && index < SEEN_SHELVES_MAX / 2) return;
        synchronized (Settings.class) {
            java.util.List<String> list = new java.util.ArrayList<>(seenShelves);
            list.remove(title);
            list.add(0, title.replace('\n', ' '));
            while (list.size() > SEEN_SHELVES_MAX) list.remove(list.size() - 1);
            seenShelves = java.util.Collections.unmodifiableList(list);
            if (preferences != null) preferences.edit().putString(KEY_SEEN_SHELVES, String.join("\n", list)).apply();
        }
    }

    private static void put(String key, boolean value) {
        if (preferences != null) preferences.edit().putBoolean(key, value).apply();
    }

    private static void putInt(String key, int value) {
        if (preferences != null) preferences.edit().putInt(key, value).apply();
    }

    /**
     * Whether the welcome (see {@link WelcomeBanner}) was shown already. Not a setting: resetting
     * the settings leaves it alone. True while the preferences aren't loaded, so it never shows then.
     */
    static boolean welcomeShown() {
        return preferences == null || preferences.getBoolean(KEY_WELCOME_SHOWN, false);
    }

    static void setWelcomeShown() {
        if (preferences != null) preferences.edit().putBoolean(KEY_WELCOME_SHOWN, true).apply();
    }
}
