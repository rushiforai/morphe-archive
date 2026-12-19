package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.PatchSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * The Android side of Spicetify's desktop extensions: the {@link Port}s, with ids stable across
 * ports, each one's switch and the listener that hears it, and each one's latest status.
 */
public final class Extensions {
    public static final String TRASH_BIN = "trash_bin";
    public static final String RANDOM_SONG = "random_song";
    public static final String SHUFFLE_PLUS = "shuffle_plus";
    public static final String HIDE_PODCASTS = "hide_podcasts";
    public static final String ADBLOCKIFY = "adblockify";

    /** Every extension, in the order Spicetify settings lists them. Only {@link #add} fills it. */
    static final List<Port> PORTS = new ArrayList<>();
    private static final String PREFERENCES = "spicetify_extensions";
    private static final Map<String, SwitchListener> SWITCHES = new ConcurrentHashMap<>();
    private static final Map<String, String> STATUS = new ConcurrentHashMap<>();
    private static volatile Context appContext;

    // Each extension is added and registers its switch listener in a try of its own, so one that
    // throws can't stop the others or reach Spotify.
    static {
        add(() -> new Port(TRASH_BIN, "spicetify/cli/Extensions/trashbin.js", "Trash Bin",
                "Throw songs and artists in the trash from their menus, and Spotify skips them."));
        add(() -> new Port(RANDOM_SONG, null, "Play a random song",
                "Tap Random on Home, next to All, to play one random song from all of Spotify or from your library."));
        add(() -> new Port(SHUFFLE_PLUS, "spicetify/cli/Extensions/shuffle+.js", "Shuffle+",
                "Long-press the shuffle button in Now Playing, or choose Shuffle+ this playlist in a playlist's menu,"
                        + " to play a playlist, album or Liked Songs in a truly random order."));
        add(() -> new Port(HIDE_PODCASTS, "theRealPadster/spicetify-hide-podcasts/hidePodcasts.js", "Hide podcasts",
                "Hide podcasts and episodes on Home and in Search, and their filters there and in Your Library."));
        // New ports go here, one line each: add(MyPort::new);
        add(WikiFy::new);
        add(WhatItMeans::new);
        add(YtVideo::new);
        add(ExtendedCopy::new);
        add(ImageOpener::new);
        add(FullAlbumDate::new);
        add(WhatsThatGenre::new);
        add(WhoAdded::new);
        add(FindDuplicates::new);
        add(AutoSkip::new);
        add(SkipByDuration::new);
        add(SkipAfterTime::new);
        add(AiBandBlocker::new);
        add(Basify::new);
        add(SkipStats::new);
        add(SessionStats::new);
        add(StarRatings::new);
        add(Writeify::new);
        add(ListPlaylistsWithSong::new);
        add(PlaylistIntersection::new);
        add(FindDuplicateTracks::new);
        add(AllOfArtist::new);
        add(PlayWithoutContext::new);
        add(ContextSwitcher::new);
        add(LuckyLp::new);
        add(Autoplay::new);
        add(WeightedPlaylists::new);
        add(Bookmark::new);
        add(LoopyLoop::new);
        add(SkipSongPart::new);
        add(PlayNext::new);
        add(QueueTime::new);
        add(Adblockify::new);

        try {
            TrashBin.register();
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't register Trash Bin", e);
        }
        try {
            ShufflePlus.register();
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't register Shuffle+", e);
        }
    }

    /**
     * Hears extension {@code id} turned on or off. {@link #setOn} calls it on the UI thread, and
     * {@link #startEnabled} calls it with true on the bridge thread each time Spotify's core starts,
     * so the two can overlap: a listener should check {@link #isOn} again before it starts anything.
     */
    interface SwitchListener {
        void onSwitch(Context context, boolean on);
    }

    private Extensions() {}

    /** Lists a new extension and has {@link #setOn} and {@link #startEnabled} tell it. */
    static void add(Supplier<Port> port) {
        try {
            Port added = port.get();
            PORTS.add(added);
            onSwitch(added.id, added::onSwitch);
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't add an extension", e);
        }
    }

    /** The id of the Android port of desktop extension {@code source}, owner/repo/main in any case, or null. */
    public static String port(String source) {
        for (Port port : PORTS) if (port.source != null && port.source.equalsIgnoreCase(source)) return port.id;
        return null;
    }

    /** Whether repository {@code ownerRepo}, owner/repo in any case, holds a desktop extension ported here. */
    public static boolean hostsPort(String ownerRepo) {
        String prefix = ownerRepo + "/";
        for (Port port : PORTS) {
            if (port.source != null && port.source.regionMatches(true, 0, prefix, 0, prefix.length())) return true;
        }
        return false;
    }

    /** The extensions only Android has: no desktop Marketplace lists them, so the Extensions tab lists them first. */
    public static List<String> androidOnly() {
        List<String> ids = new ArrayList<>();
        for (Port port : PORTS) if (port.source == null) ids.add(port.id);
        return ids;
    }

    /** Extension {@code id}'s name on Android. */
    public static String title(String id) {
        return find(id).title;
    }

    /** What extension {@code id} does on Android. */
    public static String description(String id) {
        return find(id).description;
    }

    /** Adds extension {@code id}'s own rows to its settings sheet's {@code rows} and {@code whileOn}. */
    public static void settingsRows(String id, LinearLayout rows, LinearLayout whileOn) {
        try {
            find(id).settingsRows(rows, whileOn);
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't build the settings of " + id, e);
            status(id, "Couldn't build its settings: " + e);
        }
    }

    private static Port find(String id) {
        for (Port port : PORTS) if (port.id.equals(id)) return port;
        throw new IllegalArgumentException("No extension " + id);
    }

    /** The extensions that are on, in the order Spicetify settings lists them. */
    public static List<String> enabled(Context context) {
        List<String> on = new ArrayList<>();
        for (Port port : PORTS) if (isOn(context, port.id)) on.add(port.id);
        return on;
    }

    /** Whether the user turned extension {@code id} on; every extension starts off. */
    public static boolean isOn(Context context, String id) {
        return preferences(context).getBoolean(id, false);
    }

    /** Saves the switch, then tells the extension's listener. */
    public static void setOn(Context context, String id, boolean on) {
        preferences(context).edit().putBoolean(id, on).apply();
        SwitchListener listener = SWITCHES.get(id);
        if (listener != null) tell(id, listener, context, on);
    }

    /** Gives extension {@code id} the listener that {@link #setOn} and {@link #startEnabled} call. */
    static void onSwitch(String id, SwitchListener listener) {
        SWITCHES.put(id, listener);
    }

    /** Starts every extension that is on. The bridge calls this once Spotify's core is up. */
    static void startEnabled(Context context) {
        for (Map.Entry<String, SwitchListener> entry : SWITCHES.entrySet()) {
            if (isOn(context, entry.getKey())) tell(entry.getKey(), entry.getValue(), context, true);
        }
    }

    /** A failing listener is logged, so it can't undo the switch or stop the other extensions. */
    private static void tell(String id, SwitchListener listener, Context context, boolean on) {
        try {
            listener.onSwitch(context, on);
        } catch (Throwable e) {
            Log.w("Spicetify", "An extension switch listener failed", e);
            status(id, "Couldn't switch it: " + e);
        }
    }

    /** The switches, and options such as Hide podcasts' audiobook option. */
    static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Keeps {@code line} as extension {@code id}'s latest status. */
    static void status(String id, String line) {
        STATUS.put(id, line);
    }

    /** Extension {@code id}'s latest status, or "On" until it reports one. */
    public static String latestStatus(String id) {
        String last = STATUS.get(id);
        return last == null ? "On" : last;
    }

    /**
     * Spotify's application context. The bridge sets it when Spotify's core starts. Before that,
     * or if the bridge couldn't find it, it's the one {@link PatchSettings} got in Spotify's onCreate.
     */
    static Context appContext() {
        Context found = appContext;
        return found != null ? found : PatchSettings.applicationContext();
    }

    static void setAppContext(Context context) {
        appContext = context;
    }
}
