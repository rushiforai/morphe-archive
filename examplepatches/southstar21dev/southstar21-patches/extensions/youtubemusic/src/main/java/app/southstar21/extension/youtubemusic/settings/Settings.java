package app.southstar21.extension.youtubemusic.settings;

import android.content.Context;
import android.content.SharedPreferences;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The settings of the southstar21 Patches menu, stored in YouTube Music's own preferences.
 * Values read while drawing are kept in fields, so a frame never waits on the preferences.
 * Whoever changes a setting redraws what shows it (see SettingsMenu).
 */
public final class Settings {
    private static final String PREFERENCES = "southstar21_patches";
    private static final String KEY_WELCOME_SHOWN = "welcome_shown";
    static final String KEY_BUTTON_ORDER = "player_button_order";
    /** The old single switch for both; read once, as both new ones' default. */
    private static final String KEY_HIDE_COVER = "player_hide_cover";
    private static final String KEY_LIBRARY_CHIP = "library_filter_chip";
    private static final String KEY_LIBRARY_CHIP_LABEL = "library_filter_chip_label";
    static final String KEY_LOGO_NAME = "logo_name";
    private static final String KEY_SONG_SPEEDS = "player_song_speeds";
    private static final String KEY_HIDDEN_SHELVES = "home_hidden_shelves";
    private static final String KEY_SEEN_SHELVES = "home_seen_shelves";
    /** How many shelf titles the menu remembers having seen. */
    private static final int SEEN_SHELVES_MAX = 40;

    private static volatile SharedPreferences preferences;
    private static Context appContext;
    /** Every switch and number below, loaded by init(). */
    private static final java.util.List<Stored> STORED = new java.util.ArrayList<>();

    // region Stored values

    /** A value kept under one key with one default, the only place either is spelled out. */
    abstract static class Stored {
        public final String key;

        Stored(String key) {
            this.key = key;
            STORED.add(this);
        }

        abstract void load(SharedPreferences prefs);
    }

    /**
     * A switch: its key, its default, and its value, which is the default until the preferences
     * are loaded. The menu's {@link BooleanSetting} for it takes all three from here.
     */
    public static final class StoredBoolean extends Stored {
        public final boolean defaultValue;
        private volatile boolean value;

        StoredBoolean(String key, boolean defaultValue) {
            super(key);
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public boolean get() {
            ensureLoaded();
            return value;
        }

        public void set(boolean on) {
            value = on;
            if (preferences != null) preferences.edit().putBoolean(key, on).apply();
        }

        @Override
        void load(SharedPreferences prefs) {
            load(prefs, defaultValue);
        }

        /** Loads it, with {@code fallback} for when it was never stored. */
        void load(SharedPreferences prefs, boolean fallback) {
            value = prefs.getBoolean(key, fallback);
        }
    }

    /**
     * A number (a choice's index, a size, a hue...): its key, its default, and its value, which is
     * the default until the preferences are loaded. The menu's settings take all three from here.
     */
    public static final class StoredInt extends Stored {
        public final int defaultValue;
        private volatile int value;

        StoredInt(String key, int defaultValue) {
            super(key);
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public int get() {
            ensureLoaded();
            return value;
        }

        public void set(int number) {
            value = number;
            if (preferences != null) preferences.edit().putInt(key, number).apply();
        }

        @Override
        void load(SharedPreferences prefs) {
            value = prefs.getInt(key, defaultValue);
        }
    }

    // Created in this order, and loaded in it.
    static final StoredBoolean LIGHTWEIGHT_GLASS = new StoredBoolean("liquid_glass_lightweight", true);
    static final StoredBoolean PLAYER_COLOR_ENABLED = new StoredBoolean("player_color_enabled", false);
    static final StoredInt PLAYER_COLOR_CHOICE = new StoredInt("player_color_choice", 0);
    static final StoredInt PLAYER_CUSTOM_HUE = new StoredInt("player_color_custom_hue", 220);
    static final StoredInt PLAYER_CUSTOM_SHADE = new StoredInt("player_color_custom_shade", 40);
    static final StoredBoolean HIDE_ASK_MUSIC = new StoredBoolean("hide_ask_music", true);
    static final StoredBoolean QUEUE_COLOR = new StoredBoolean("player_color_queue", false);
    static final StoredBoolean NOTIFICATION_REPEAT = new StoredBoolean("notification_repeat", true);
    static final StoredBoolean NOTIFICATION_HIDE_ART = new StoredBoolean("notification_hide_art", false);
    static final StoredBoolean ICON_ONLY_BUTTONS = new StoredBoolean("player_icon_only_buttons", false);
    static final StoredBoolean HIDE_DISLIKE = new StoredBoolean("player_hide_dislike", false);
    static final StoredInt FADE_IN = new StoredInt("player_fade_in", 0);
    static final StoredInt FADE_OUT = new StoredInt("player_fade_out", 0);
    static final StoredInt FADE_DEPTH = new StoredInt("player_fade_depth", 2);
    /** Both default to the old single switch (see init). */
    static final StoredBoolean HIDE_PLAYER_COVER = new StoredBoolean("player_hide_cover_player", false);
    static final StoredBoolean HIDE_MINI_COVER = new StoredBoolean("player_hide_cover_mini", false);
    static final StoredInt COVER_SIZE = new StoredInt("player_cover_size", 0);
    static final StoredInt MINI_COVER_SIZE = new StoredInt("player_mini_cover_size", 1);
    static final StoredInt LIST_COVER_SIZE = new StoredInt("list_cover_size", 1);
    static final StoredBoolean SEARCH_DOWNLOADS = new StoredBoolean("library_search_downloads", true);
    static final StoredBoolean REMEMBER_LIBRARY_FILTER = new StoredBoolean("library_remember_filter", true);
    static final StoredInt MINI_SEEK = new StoredInt("player_mini_seek_seconds", 2);
    static final StoredBoolean MINI_DRAG_SEEK = new StoredBoolean("player_mini_drag_seek", true);
    static final StoredBoolean LYRICS_COLOR = new StoredBoolean("player_color_lyrics_neutral", false);
    static final StoredInt NOTIFICATION_ART_COLOR = new StoredInt("notification_art_color", 1);
    static final StoredInt TIME_SIZE = new StoredInt("player_time_size", 0);
    static final StoredBoolean TIME_BOLD = new StoredBoolean("player_time_bold", false);
    static final StoredInt PROGRESS_BAR = new StoredInt("player_progress_bar", 0);
    static final StoredBoolean KEEP_PLAYER_ON_MIX = new StoredBoolean("player_keep_open_on_mix", true);
    static final StoredBoolean HIDE_HOME_BACKGROUND = new StoredBoolean("hide_home_background", true);
    static final StoredBoolean MENU_BUTTON = new StoredBoolean("menu_button_shown", true);
    /** Performance: the menu's page headers stay still (for older phones). Off by default. */
    static final StoredBoolean LIGHTER_MENU = new StoredBoolean("lighter_menu", false);
    static final StoredBoolean HIDE_SPEED_DIAL = new StoredBoolean("home_hide_speed_dial", false);
    static final StoredBoolean HIDE_SMART_DOWNLOADS = new StoredBoolean("home_hide_smart_downloads", true);
    static final StoredBoolean HIDE_YOUR_DOWNLOADS = new StoredBoolean("home_hide_your_downloads", false);
    static final StoredInt FADE_OUTPUT = new StoredInt("player_fade_output", 0);
    static final StoredBoolean HOLD_TO_SEEK = new StoredBoolean("player_hold_to_seek", false);
    static final StoredBoolean HIDE_SEEK_NOTICE = new StoredBoolean("player_hide_seek_notice", false);
    static final StoredBoolean FULL_PLAYER_SEEK = new StoredBoolean("player_full_seek", false);
    static final StoredInt SEEK_BAR_COLOR = new StoredInt("player_bar_color", 0);
    static final StoredInt SEEK_BAR_HUE = new StoredInt("player_bar_hue", 200);
    static final StoredInt PLAYER_BUTTON_SIZE = new StoredInt("player_button_size", 1);
    static final StoredInt QUEUE_COVER_SIZE = new StoredInt("player_queue_cover_size", 0);
    static final StoredBoolean SQUARE_ART = new StoredBoolean("player_square_art", false);
    static final StoredBoolean COVER_DOUBLE_TAP = new StoredBoolean("player_cover_double_tap", false);
    static final StoredBoolean TITLE_ALBUM = new StoredBoolean("player_title_album", false);
    static final StoredBoolean MINI_SAVE = new StoredBoolean("player_mini_save", false);
    static final StoredBoolean SPEED_BUTTON = new StoredBoolean("player_speed_button", false);
    static final StoredInt SPEED_MEMORY = new StoredInt("player_speed_memory", 0);
    /** The speed picked with that button, in percent. */
    private static final StoredInt SPEED = new StoredInt("player_speed", 100);
    static final StoredBoolean AUTO_PLAY_BLUETOOTH = new StoredBoolean("player_auto_play_bluetooth", false);
    static final StoredBoolean AUTO_PLAY_WIRED = new StoredBoolean("player_auto_play_wired", false);
    static final StoredBoolean AUTO_PLAY_OPEN = new StoredBoolean("player_auto_play_open", false);
    static final StoredBoolean HIDE_SEARCH_START = new StoredBoolean("library_hide_search_start", false);
    static final StoredBoolean HIDE_LIKED_SONGS = new StoredBoolean("library_hide_liked_songs", false);
    static final StoredInt LOGO_SHOW = new StoredInt("logo_show", 0);
    static final StoredInt LOGO_COLOR = new StoredInt("logo_color", 0);
    static final StoredInt LOGO_HUE = new StoredInt("logo_hue", 200);
    static final StoredBoolean LOGO_NAME_COLORED = new StoredBoolean("logo_name_colored", false);
    static final StoredInt LOGO_SIZE = new StoredInt("logo_size", 1);
    static final StoredInt LOCK_SCREEN_ART_STYLE = new StoredInt("notification_lock_wallpaper_style", 0);
    static final StoredInt LOCK_WALLPAPER_EFFECT = new StoredInt("notification_lock_wallpaper_effect", 0);
    static final StoredInt LOCK_ART_SIZE = new StoredInt("notification_lock_wallpaper_size", 78);
    static final StoredInt LOCK_ART_PLACE = new StoredInt("notification_lock_wallpaper_place", 45);
    static final StoredBoolean LOCK_ART_QUALITY = new StoredBoolean("notification_lock_wallpaper_quality", false);
    static final StoredBoolean MINI_SPIN = new StoredBoolean("player_mini_spin", false);
    static final StoredBoolean JELLY_MODE = new StoredBoolean("liquid_glass_jelly", true);

    // endregion

    private static volatile String logoName = "";
    private static volatile java.util.List<String> buttonOrder = java.util.Collections.emptyList();
    /** Replaced whole on each change, so Litho's threads can read them without a lock. */
    private static volatile java.util.Set<String> hiddenShelves = java.util.Collections.emptySet();
    private static volatile java.util.List<String> seenShelves = java.util.Collections.emptyList();

    private Settings() {
    }

    /** Loads the stored values. Safe to call again. */
    public static synchronized void init(Context context) {
        if (preferences != null) return;
        appContext = context.getApplicationContext();
        // Assigned last: other threads treat a set `preferences` as everything loaded.
        SharedPreferences prefs = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        for (Stored stored : STORED) {
            if (stored != HIDE_PLAYER_COVER && stored != HIDE_MINI_COVER) stored.load(prefs);
        }
        boolean hideCover = prefs.getBoolean(KEY_HIDE_COVER, false);
        HIDE_PLAYER_COVER.load(prefs, hideCover);
        HIDE_MINI_COVER.load(prefs, hideCover);
        logoName = prefs.getString(KEY_LOGO_NAME, "");
        buttonOrder = lines(prefs.getString(KEY_BUTTON_ORDER, ""));
        hiddenShelves = java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(
                lines(prefs.getString(KEY_HIDDEN_SHELVES, ""))));
        seenShelves = java.util.Collections.unmodifiableList(lines(prefs.getString(KEY_SEEN_SHELVES, "")));
        preferences = prefs;
        applyMenuLanguage(appContext);
    }

    /** The menu's language: {@link Tr#SYSTEM} (the default), {@link Tr#APP} or a language's code. Not reset by Reset all. */
    private static final String KEY_MENU_LANGUAGE = "menu_language";

    public static String menuLanguage() {
        ensureLoaded();
        SharedPreferences prefs = preferences;
        String value = prefs != null ? prefs.getString(KEY_MENU_LANGUAGE, Tr.SYSTEM) : Tr.SYSTEM;
        return value == null || value.isEmpty() ? Tr.SYSTEM : value;
    }

    public static void setMenuLanguage(String choice) {
        ensureLoaded();
        if (preferences != null) preferences.edit().putString(KEY_MENU_LANGUAGE, choice).apply();
    }

    /**
     * Uses the chosen language for the menu's text: only the menu and the patches' own notes, never
     * YouTube Music's. Called as the menu opens, so a change to the phone's language shows the next time.
     */
    public static void applyMenuLanguage(Context context) {
        try {
            Tr.use(context, menuLanguage());
        } catch (Throwable ignored) {
            // English, as before.
        }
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
    /** The preferences themselves, for values kept elsewhere (the glass look); null before they can be read. */
    public static android.content.SharedPreferences preferences() {
        ensureLoaded();
        return preferences;
    }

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
        return LIGHTWEIGHT_GLASS.get();
    }

    public static void setLightweightGlass(boolean on) {
        if (LIGHTWEIGHT_GLASS.value == on) return;
        LIGHTWEIGHT_GLASS.set(on);
    }

    /** Jelly mode: the glass parts melt out of each other and back as they move. On by default. */
    public static boolean jellyMode() {
        return JELLY_MODE.get();
    }

    /** Disable dynamic player color is switched on in the menu (off by default, even once the patch is included). */
    public static boolean playerColorEnabled() {
        return PLAYER_COLOR_ENABLED.get();
    }

    /** Neutral player color: the custom color's hue, 0 to 359. */
    public static int playerCustomHue() {
        return PLAYER_CUSTOM_HUE.get();
    }

    /** Neutral player color: the custom color's shade, 0 (darkest) to 100. */
    public static int playerCustomShade() {
        return PLAYER_CUSTOM_SHADE.get();
    }

    public static void setPlayerCustomColor(int hue, int shade) {
        PLAYER_CUSTOM_HUE.set(hue);
        PLAYER_CUSTOM_SHADE.set(shade);
    }

    /** The player's neutral color, an index into PlayerColorPatch.COLOR_NAMES. */
    public static int playerColorChoice() {
        return PLAYER_COLOR_CHOICE.get();
    }

    /** Hide Ask Music button is switched on (on by default, once the patch is included). */
    public static boolean hideAskMusic() {
        return HIDE_ASK_MUSIC.get();
    }

    /**
     * The Up next sheet keeps the neutral color too (Disable dynamic player color). Off by
     * default: it's a separate choice from the player's own background.
     */
    public static boolean queueColor() {
        return QUEUE_COLOR.get();
    }

    /**
     * The lyrics keep the neutral color too (Disable dynamic player color), without the song's
     * color and blurred art behind them. Off by default.
     */
    public static boolean lyricsColor() {
        return LYRICS_COLOR.get();
    }

    /** Notification tweaks: the repeat button takes the like button's place. On by default. */
    public static boolean notificationRepeat() {
        return NOTIFICATION_REPEAT.get();
    }

    /** Notification tweaks: no album art in the notification and on the lock screen. */
    public static boolean notificationHideArt() {
        return NOTIFICATION_HIDE_ART.get();
    }

    /**
     * Notification tweaks: what shows instead of the album art when it's hidden, an index into
     * NotificationTweaksPatch.ART_COLOR_NAMES. The album's color by default.
     */
    public static int notificationArtColor() {
        return NOTIFICATION_ART_COLOR.get();
    }

    /**
     * Notification tweaks: how the album art wallpaper shows the art, an index into
     * NotificationTweaksPatch.LOCK_ART_STYLE_NAMES. The blurred backdrop by default.
     */
    public static int lockScreenArtStyle() {
        return LOCK_SCREEN_ART_STYLE.get();
    }

    /**
     * Notification tweaks: the effect over the album art wallpaper, an index into
     * NotificationTweaksPatch.LOCK_EFFECT_NAMES. None by default.
     */
    public static int lockWallpaperEffect() {
        return LOCK_WALLPAPER_EFFECT.get();
    }

    /** Notification tweaks: the width of the album art wallpaper's sharp art, in percent of the screen's. */
    public static int lockArtSize() {
        return LOCK_ART_SIZE.get();
    }

    /** Notification tweaks: where that art's middle is, in percent of the screen's height. */
    public static int lockArtPlace() {
        return LOCK_ART_PLACE.get();
    }

    /** Notification tweaks: the playing song's codec, bitrate and sample rate on that art. */
    public static boolean lockArtQuality() {
        return LOCK_ART_QUALITY.get();
    }

    /** Player tweaks: the mini player's album art as a record that turns, in the song's progress ring. */
    public static boolean miniSpin() {
        return MINI_SPIN.get();
    }

    /** Player tweaks: the buttons under the song (like, lyrics, save...) show only their icons. */
    public static boolean iconOnlyButtons() {
        return ICON_ONLY_BUTTONS.get();
    }

    /** Player tweaks: no album art in the full player (a song's; videos still show). */
    public static boolean hidePlayerCover() {
        return HIDE_PLAYER_COVER.get();
    }

    /** Player tweaks: no album art in the mini player, which closes the gap it leaves. */
    public static boolean hideMiniCover() {
        return HIDE_MINI_COVER.get();
    }

    /** Player tweaks: the dislike button left out of the like and dislike pill under the song. */
    public static boolean hideDislike() {
        return HIDE_DISLIKE.get();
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
        return FADE_IN.get();
    }

    /** Player tweaks: the fade out at a song's end, an index into PlayerFade.FADE_OUT_NAMES. */
    public static int fadeOut() {
        return FADE_OUT.get();
    }

    /** Player tweaks: how low the fades go, an index into PlayerFade.DEPTH_NAMES. */
    public static int fadeDepth() {
        return FADE_DEPTH.get();
    }

    /** Player tweaks: what the fades play on, an index into PlayerFade.OUTPUT_NAMES. Everything by default. */
    public static int fadeOutput() {
        return FADE_OUTPUT.get();
    }

    /** Player tweaks: a long press on previous or next keeps seeking until it's let go. */
    public static boolean holdToSeek() {
        return HOLD_TO_SEEK.get();
    }

    /** Player tweaks: seeking with a long press shows no "+10 s". */
    public static boolean hideSeekNotice() {
        return HIDE_SEEK_NOTICE.get();
    }

    /** Player tweaks: the long press works on the full player's previous and next buttons too. */
    public static boolean fullPlayerSeek() {
        return FULL_PLAYER_SEEK.get();
    }

    /** Player tweaks: the seek bar's color, an index into SeekBarColor.NAMES (0 is YouTube Music's). */
    public static int seekBarColor() {
        return SEEK_BAR_COLOR.get();
    }

    /** Player tweaks: the custom seek bar color's hue, 0 to 359. */
    public static int seekBarHue() {
        return SEEK_BAR_HUE.get();
    }

    /** Player tweaks: the size of the player's buttons, an index into PlayerTweaksPatch.BUTTON_SIZE_NAMES. */
    public static int playerButtonSize() {
        return PLAYER_BUTTON_SIZE.get();
    }

    /** Player tweaks: the covers in Up next, an index into PlayerTweaksPatch.QUEUE_COVER_NAMES. */
    public static int queueCoverSize() {
        return QUEUE_COVER_SIZE.get();
    }

    /** Player tweaks: a double tap on the middle of the album art switches between song and video. */
    /** The full player keeps its framed cover where YouTube Music shows it across the screen. Read through SquareArt. */
    public static boolean squareArt() {
        return SQUARE_ART.get();
    }

    public static boolean coverDoubleTap() {
        return COVER_DOUBLE_TAP.get();
    }

    /** Player tweaks: a tap on the full player's title opens the song's album. */
    public static boolean titleOpensAlbum() {
        return TITLE_ALBUM.get();
    }

    /** Player tweaks: a Save button in the mini player, in place of the cast button. */
    public static boolean miniSave() {
        return MINI_SAVE.get();
    }

    /** Player tweaks: a playback speed button at the top of the player. */
    public static boolean speedButton() {
        return SPEED_BUTTON.get();
    }

    /** Player tweaks: what the speed is remembered for, an index into PlaybackSpeed.MEMORY_NAMES. */
    public static int speedMemory() {
        return SPEED_MEMORY.get();
    }

    /** Player tweaks: the speed for every song, in percent. */
    public static int speed() {
        return SPEED.get();
    }

    public static void setSpeed(int percent) {
        SPEED.set(percent);
    }

    /** Player tweaks: the speeds picked for single songs, as SpeedMemory writes them. */
    public static String songSpeeds() {
        ensureLoaded();
        return preferences == null ? "" : preferences.getString(KEY_SONG_SPEEDS, "");
    }

    public static void setSongSpeeds(String speeds) {
        if (preferences != null) preferences.edit().putString(KEY_SONG_SPEEDS, speeds).apply();
    }

    /** Player tweaks: forgets the speeds picked. */
    public static void forgetSpeeds() {
        SPEED.set(SPEED.defaultValue);
        if (preferences != null) preferences.edit().remove(KEY_SONG_SPEEDS).apply();
    }

    /** Player tweaks: the last song plays when Bluetooth headphones connect. */
    public static boolean autoPlayBluetooth() {
        return AUTO_PLAY_BLUETOOTH.get();
    }

    /** Player tweaks: the last song plays when a wired headset is plugged in. */
    public static boolean autoPlayWired() {
        return AUTO_PLAY_WIRED.get();
    }

    /** Player tweaks: the last song plays when YouTube Music is opened. */
    public static boolean autoPlayOpen() {
        return AUTO_PLAY_OPEN.get();
    }

    /** Player tweaks: the album art's size in the full player, an index into PlayerTweaksPatch.COVER_SIZE_NAMES. */
    public static int coverSize() {
        return COVER_SIZE.get();
    }

    /** Library tweaks: search has a Downloads tab. */
    public static boolean searchDownloads() {
        return SEARCH_DOWNLOADS.get();
    }

    /** Library tweaks: the Library opens with the chip last picked. */
    public static boolean rememberLibraryFilter() {
        return REMEMBER_LIBRARY_FILTER.get();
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

    /** Library tweaks: search opens without past searches and suggestions. */
    public static boolean hideSearchStart() {
        return HIDE_SEARCH_START.get();
    }

    /** Library tweaks: no Liked songs in the Library. */
    public static boolean hideLikedSongs() {
        return HIDE_LIKED_SONGS.get();
    }

    /** Custom logo: what shows, an index into CustomLogoPatch.SHOW_NAMES. */
    public static int logoShow() {
        return LOGO_SHOW.get();
    }

    /** Custom logo: its color, an index into CustomLogoPatch.COLOR_NAMES. */
    public static int logoColor() {
        return LOGO_COLOR.get();
    }

    /** Custom logo: the custom color's hue, 0 to 359. */
    public static int logoHue() {
        return LOGO_HUE.get();
    }

    /** Custom logo: the name has the logo's color too. */
    public static boolean logoNameColored() {
        return LOGO_NAME_COLORED.get();
    }

    /** Custom logo: its size, an index into CustomLogoPatch.SIZE_NAMES. */
    public static int logoSize() {
        return LOGO_SIZE.get();
    }

    /** Custom logo: the name next to it, or "" for YouTube Music's. */
    public static String logoName() {
        ensureLoaded();
        return logoName;
    }

    public static void setLogoName(String name) {
        logoName = name;
        if (preferences != null) preferences.edit().putString(KEY_LOGO_NAME, name).apply();
    }

    /** List cover size: an index into ListCoverSizePatch.SIZE_NAMES. */
    public static int listCoverSize() {
        return LIST_COVER_SIZE.get();
    }

    /** Player tweaks: the mini player's album art size, an index into PlayerTweaksPatch.MINI_COVER_SIZE_NAMES. */
    public static int miniCoverSize() {
        return MINI_COVER_SIZE.get();
    }

    /**
     * Player tweaks: how far a long press on the mini player's previous and next buttons skips,
     * an index into PlayerTweaksPatch.SEEK_NAMES (0 is off).
     */
    public static int miniSeek() {
        return MINI_SEEK.get();
    }

    /** Player tweaks: dragging along the mini player's progress line seeks. On by default. */
    public static boolean miniDragSeek() {
        return MINI_DRAG_SEEK.get();
    }

    /** Player tweaks: the size of the times under the seek bar, an index into PlayerTweaksPatch.TIME_SIZES. */
    public static int timeSize() {
        return TIME_SIZE.get();
    }

    /** Player tweaks: the times under the seek bar in bold, like the song's title. Off by default. */
    public static boolean timeBold() {
        return TIME_BOLD.get();
    }

    /** Player tweaks: how thick the seek bar is, an index into PlayerTweaksPatch.PROGRESS_BAR_NAMES. */
    public static int progressBar() {
        return PROGRESS_BAR.get();
    }

    /** Player tweaks: starting a mix from the player leaves it open. On by default. */
    public static boolean keepPlayerOnMix() {
        return KEEP_PLAYER_ON_MIX.get();
    }

    /** Hide Home background: Home's colored top is plain. On by default, once the patch is included. */
    public static boolean hideHomeBackground() {
        return HIDE_HOME_BACKGROUND.get();
    }

    /**
     * The menu's button in the top bar shows. Off, the menu opens only by long-pressing the
     * YouTube Music logo (which always works).
     */
    public static boolean menuButton() {
        return MENU_BUTTON.get();
    }

    /** Hide Home shelves: the speed dial (the grid of tiles at the top of Home) is hidden. Off by default. */
    public static boolean hideSpeedDial() {
        return HIDE_SPEED_DIAL.get();
    }

    /** Hide Home shelves: Premium's "Turn on Smart downloads" card is hidden. On by default. */
    public static boolean hideSmartDownloads() {
        return HIDE_SMART_DOWNLOADS.get();
    }

    /** Hide Home shelves: the Your downloads shelf is hidden. Off by default. */
    public static boolean hideYourDownloads() {
        return HIDE_YOUR_DOWNLOADS.get();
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
            list.add(0, title);
            while (list.size() > SEEN_SHELVES_MAX) list.remove(list.size() - 1);
            seenShelves = java.util.Collections.unmodifiableList(list);
            if (preferences != null) preferences.edit().putString(KEY_SEEN_SHELVES, String.join("\n", list)).apply();
        }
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

    /**
     * A stored set of strings that isn't a setting (Reset leaves it alone), e.g. the clashes the
     * Compatibility toast told about. A copy: change it, then {@link #storeSet}. Empty while the
     * preferences aren't loaded.
     */
    public static java.util.Set<String> storedSet(String key) {
        ensureLoaded();
        if (preferences == null) return new java.util.HashSet<>();
        return new java.util.HashSet<>(preferences.getStringSet(key, java.util.Collections.emptySet()));
    }

    public static void storeSet(String key, java.util.Set<String> values) {
        ensureLoaded();
        if (preferences != null) preferences.edit().putStringSet(key, new java.util.HashSet<>(values)).apply();
    }
}
