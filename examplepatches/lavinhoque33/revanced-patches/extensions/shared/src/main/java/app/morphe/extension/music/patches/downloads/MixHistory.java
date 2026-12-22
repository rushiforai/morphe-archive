/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The listening history the mixes use: for each downloaded song, how often it played and when it last did. It is
 * off until the user turns it on, it stays in the app's private storage on this device, it counts nothing while the
 * app is in incognito, and it is forgotten with the copy of the song or all at once. It is separate from the
 * session only "recently played" order of the Downloads view, which is never stored.
 */
public final class MixHistory {
    private static final String PREFERENCES = "rvx_mix_history";
    private static final PlayMeter meter = new PlayMeter();
    private static volatile boolean incognito;
    private static boolean listening;

    private MixHistory() {}

    /**
     * Whether the app tells this class when it enters incognito. The patch turns this on together with the hook that
     * calls {@link #onIncognito}; without it the history stays off, as incognito plays could not be told apart.
     */
    static boolean knowsIncognito() {
        return false;
    }

    /** Injection point: the app selected an identity. */
    public static void onIncognito(boolean newIncognito) {
        incognito = newIncognito;
    }

    static boolean enabled() {
        return knowsIncognito() && Settings.MIX_HISTORY.get();
    }

    /** Starts following the playback position. Costs one check a second while the history is off. */
    static synchronized void listen() {
        if (listening) return;
        listening = true;
        VideoInformation.addVideoTimeListener(MixHistory::onTime);
    }

    private static void onTime(long positionMs) {
        if (incognito || !enabled()) return;

        String played;
        synchronized (meter) {
            played = meter.sample(VideoInformation.getVideoId(), positionMs);
        }
        if (played != null) Utils.runOnBackgroundThread(() -> count(played));
    }

    private static void count(String videoId) {
        try {
            DownloadedRegistry registry = DownloadedMarkers.loadedRegistry();
            if (registry == null || !registry.isDownloaded(videoId)) return;

            String songId = registry.canonicalId(videoId);
            SharedPreferences store = store();
            synchronized (MixHistory.class) {
                Play before = parse(store.getString(songId, null));
                store.edit().putString(songId, (before.count() + 1) + "," + System.currentTimeMillis()).apply();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "MixHistory: could not count a play of " + videoId, ex);
        }
    }

    /** The plays counted so far, by song id; empty while the history is off. */
    static Map<String, Play> plays() {
        Map<String, Play> plays = new HashMap<>();
        if (!enabled()) return plays;

        for (Map.Entry<String, ?> entry : store().getAll().entrySet()) {
            Play play = parse(entry.getValue() instanceof String text ? text : null);
            if (play.count() > 0) plays.put(entry.getKey(), play);
        }
        return plays;
    }

    /** How many songs have plays stored, whether or not the history is on: what Clear would remove. */
    static int stored() {
        return store().getAll().size();
    }

    /** {@code count,lastPlayedAt}; anything else is no play. */
    static Play parse(@Nullable String text) {
        if (text == null) return Play.NONE;

        int comma = text.indexOf(',');
        if (comma <= 0) return Play.NONE;
        try {
            int count = Integer.parseInt(text.substring(0, comma));
            long last = Long.parseLong(text.substring(comma + 1));
            return count > 0 && last >= 0 ? new Play(count, last) : Play.NONE;
        } catch (NumberFormatException damaged) {
            return Play.NONE;
        }
    }

    /** The copy of the song is gone, and what was counted for it goes with it. */
    static void forget(String songId) {
        SharedPreferences store = store();
        if (store.contains(songId)) store.edit().remove(songId).apply();
    }

    static void clear() {
        store().edit().clear().apply();
    }

    private static SharedPreferences store() {
        return Utils.getContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
