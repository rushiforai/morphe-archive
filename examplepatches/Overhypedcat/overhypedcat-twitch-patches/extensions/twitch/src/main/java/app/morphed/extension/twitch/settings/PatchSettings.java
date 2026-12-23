package app.morphed.extension.twitch.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import app.morphed.extension.twitch.App;

/**
 * The patches' switches: the ad blocker, song removal and the quality unlock (the video player's Options), kept
 * across launches. Read on every playlist and audio buffer, so the values are cached in memory.
 */
public final class PatchSettings {
    public static final String PREFERENCES = "twitch_morphed";
    public static final String AD_BLOCK = "ad_block";
    public static final String SONG_REMOVAL = "song_removal";
    /** The streams song removal is on for: off until switched on, per channel (a past broadcast on its own). */
    static final String SONG_REMOVAL_STREAMS = "song_removal_streams";
    public static final String QUALITY_UNLOCK = "quality_unlock";
    public static final String HIGHEST_QUALITY = "highest_quality";
    /** The Ear condom (a loudness limit on every stream's sound) and its limit in dB of full scale. */
    public static final String EAR_CONDOM = "ear_condom";
    static final String EAR_CONDOM_DB = "ear_condom_db";
    public static final int EAR_CONDOM_DEFAULT_DB = -20;
    /** The Interface page's changes to Twitch's own screens, each off until switched on. */
    public static final String HIDE_STORIES = "hide_stories";
    public static final String HIDE_PLAYER_GIFTS = "hide_player_gifts";
    public static final String HIDE_CHAT_TOP = "hide_chat_top";
    public static final String HIDE_CELEBRATIONS = "hide_celebrations";
    public static final String HIDE_CHAT_MODE_MESSAGE = "hide_chat_mode_message";
    public static final java.util.List<String> INTERFACE = java.util.Collections.unmodifiableList(java.util.Arrays.asList(
            HIDE_STORIES, HIDE_PLAYER_GIFTS, HIDE_CHAT_TOP, HIDE_CELEBRATIONS, HIDE_CHAT_MODE_MESSAGE));
    /** The Behaviour page's switches: what Twitch does by itself, each off until switched on. */
    public static final String OPEN_FOLLOWING = "open_following";
    public static final String OPEN_FULL_SCREEN = "open_full_screen";
    public static final java.util.List<String> BEHAVIOUR = java.util.Collections.unmodifiableList(java.util.Arrays.asList(
            OPEN_FOLLOWING, OPEN_FULL_SCREEN));

    private static boolean onPage(String key) {
        return INTERFACE.contains(key) || BEHAVIOUR.contains(key);
    }

    public interface Listener {
        void changed(String key, boolean on);
    }

    private static volatile boolean loaded;
    private static volatile boolean adBlock = true;
    private static volatile Set<String> songStreams = new HashSet<>(); // copied on change
    private static volatile String watching; // the stream being watched: "channel:name" or "vod:id"
    private static volatile boolean qualityUnlock = false; // on once a VPN server is added
    private static volatile boolean highestQuality = false;
    private static volatile boolean earCondom = false;
    private static volatile int earCondomDb = EAR_CONDOM_DEFAULT_DB;
    private static volatile Set<String> pagesOn = new HashSet<>(); // (Interface and Behaviour) copied on change
    private static final CopyOnWriteArrayList<Listener> LISTENERS = new CopyOnWriteArrayList<>();

    private PatchSettings() {
    }

    private static void load() {
        if (loaded) return;
        synchronized (PatchSettings.class) {
            if (loaded) return;
            Context context = App.application();
            if (context == null) return; // too early: defaults until the app is there
            SharedPreferences preferences = preferences(context);
            adBlock = preferences.getBoolean(AD_BLOCK, true);
            Set<String> saved = preferences.getStringSet(SONG_REMOVAL_STREAMS, null);
            if (saved != null) songStreams = new HashSet<>(saved);
            qualityUnlock = preferences.getBoolean(QUALITY_UNLOCK, false);
            highestQuality = preferences.getBoolean(HIGHEST_QUALITY, false);
            earCondom = preferences.getBoolean(EAR_CONDOM, false);
            earCondomDb = preferences.getInt(EAR_CONDOM_DB, EAR_CONDOM_DEFAULT_DB);
            Set<String> on = new HashSet<>();
            for (java.util.List<String> page : java.util.Arrays.asList(INTERFACE, BEHAVIOUR)) {
                for (String key : page) {
                    if (preferences.getBoolean(key, false)) on.add(key);
                }
            }
            pagesOn = on;
            loaded = true;
        }
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public static boolean adBlock() {
        load();
        return adBlock;
    }

    /** Whether song removal is on for the stream being watched. */
    public static boolean songRemoval() {
        return songRemovalFor(watching);
    }

    public static boolean songRemovalFor(String stream) {
        load();
        return stream != null && songStreams.contains(stream);
    }

    /** The stream being watched changed: the song removal switch now speaks for it. */
    public static void watching(String stream) {
        if (stream == null || stream.equals(watching)) return;
        boolean before = songRemoval();
        watching = stream;
        boolean now = songRemoval();
        if (now != before) tell(SONG_REMOVAL, now);
    }

    /** The channel being watched (its name), or null when it's a past broadcast or nothing. */
    public static String watchingChannel() {
        String stream = watching;
        return stream != null && stream.startsWith("channel:") ? stream.substring("channel:".length()) : null;
    }

    /** Whether a past broadcast is being watched (its song removal switch is its own, not its channel's). */
    public static boolean watchingVideo() {
        String stream = watching;
        return stream != null && stream.startsWith("vod:");
    }

    public static boolean qualityUnlock() {
        load();
        return qualityUnlock;
    }

    /** Whether every stream starts at its highest quality (one switch for all channels). */
    public static boolean highestQuality() {
        load();
        return highestQuality;
    }

    public static boolean earCondom() {
        load();
        return earCondom;
    }

    /** The Ear condom's limit, dB of full scale. */
    public static int earCondomDb() {
        load();
        return earCondomDb;
    }

    /** The limit moved (the slider): kept, and used from the next sound buffer on. */
    public static void setEarCondomDb(int db) {
        load();
        if (db == earCondomDb) return;
        earCondomDb = db;
        Context context = App.application();
        if (context != null) preferences(context).edit().putInt(EAR_CONDOM_DB, db).apply();
    }

    public static boolean get(String key) {
        switch (key) {
            case AD_BLOCK: return adBlock();
            case SONG_REMOVAL: return songRemoval();
            case QUALITY_UNLOCK: return qualityUnlock();
            case HIGHEST_QUALITY: return highestQuality();
            case EAR_CONDOM: return earCondom();
            default:
                if (!onPage(key)) throw new IllegalArgumentException(key);
                load();
                return pagesOn.contains(key);
        }
    }

    public static void set(String key, boolean on) {
        load();
        switch (key) {
            case AD_BLOCK: adBlock = on; break;
            case SONG_REMOVAL: {
                String stream = watching;
                if (stream == null) { // no stream to switch it for: the switch goes back
                    Log.w(App.TAG, "Song removal switched with no stream playing");
                    tell(key, false);
                    App.onMain(() -> {
                        android.content.Context context = App.application();
                        if (context != null) android.widget.Toast.makeText(context,
                                "Song removal is set per stream: start a stream, then switch it on",
                                android.widget.Toast.LENGTH_LONG).show();
                    });
                    return;
                }
                Set<String> next = new HashSet<>(songStreams);
                if (on) next.add(stream);
                else next.remove(stream);
                songStreams = next;
                Context context = App.application();
                if (context != null) preferences(context).edit().putStringSet(SONG_REMOVAL_STREAMS, next).apply();
                tell(key, on);
                return;
            }
            case QUALITY_UNLOCK: qualityUnlock = on; break;
            case HIGHEST_QUALITY: highestQuality = on; break;
            case EAR_CONDOM: earCondom = on; break;
            default: {
                if (!onPage(key)) throw new IllegalArgumentException(key);
                Set<String> next = new HashSet<>(pagesOn);
                if (on) next.add(key);
                else next.remove(key);
                pagesOn = next;
                break;
            }
        }
        Context context = App.application();
        if (context != null) preferences(context).edit().putBoolean(key, on).apply();
        tell(key, on);
    }

    private static void tell(String key, boolean on) {
        for (Listener listener : LISTENERS) {
            try {
                listener.changed(key, on);
            } catch (Throwable t) { // one listener's failure mustn't stop the switch or crash the tap
                Log.e(App.TAG, "A settings listener failed", t);
            }
        }
    }

    public static void addListener(Listener listener) {
        LISTENERS.add(listener);
    }

    public static void removeListener(Listener listener) {
        LISTENERS.remove(listener);
    }

    /** For tests: values without an app. */
    public static void setForTest(boolean block, boolean unlock) {
        adBlock = block;
        qualityUnlock = unlock;
        songStreams = new HashSet<>();
        watching = null;
        earCondom = false;
        earCondomDb = EAR_CONDOM_DEFAULT_DB;
        pagesOn = new HashSet<>();
        loaded = true;
    }
}
