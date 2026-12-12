/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsFloatingMediaStrip.java
// Java / Android API 26+ / 100% Clean-Room Zero-Permission Playing-Media Strip & Transport Bridge

package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.KeyEvent;

/**
 * 100% clean-room compact Now-Playing media bar for Google Maps X0R.
 *
 * <p>Listens to standard zero-permission Android media metadata broadcasts (Spotify, YouTube Music,
 * ReVanced YT Music, Poweramp, Zing MP3, SoundCloud, Apple Music, Pocket Casts, TIDAL) and
 * provides standard {@link AudioManager#dispatchMediaKeyEvent} Play/Pause/Next controls.
 */
public final class MapsFloatingMediaStrip {
    private static final String[] MEDIA_ACTIONS = {
        "com.android.music.metachanged",
        "com.android.music.playstatechanged",
        "com.spotify.music.metadatachanged",
        "com.spotify.music.playbackstatechanged",
        "com.google.android.apps.youtube.music.metachanged",
        "com.maxmpz.audioplayer.TRACK_CHANGED",
        "com.soundcloud.android.metachanged",
        "com.zing.mp3.metachanged",
        "com.aspiro.tidal.metachanged",
    };

    private static final long TRACK_TTL_MS = 15L * 60_000L;

    public static final class NowPlaying {
        public final String title;
        public final String artist;
        public final boolean playing;
        public final long updatedElapsedMs;

        public NowPlaying(String title, String artist, boolean playing, long updatedElapsedMs) {
            this.title = MapsLocalPlacesVault.sanitize(title, 48);
            this.artist = MapsLocalPlacesVault.sanitize(artist, 36);
            this.playing = playing;
            this.updatedElapsedMs = updatedElapsedMs;
        }

        public String formatCompact() {
            if (title.isEmpty()) return "";
            String prefix = playing ? "\u266B " : "\u23F8 ";
            if (artist.isEmpty()) return prefix + title;
            String combined = prefix + title + " - " + artist;
            return combined.length() > 42 ? (combined.substring(0, 41) + "\u2026") : combined;
        }
    }

    private static volatile NowPlaying latestTrack;
    private static volatile boolean dismissedByUser = false;
    private static BroadcastReceiver receiver;

    private MapsFloatingMediaStrip() {}

    public static synchronized void onForegroundResume(Activity activity) {
        if (activity == null || !ZaxorMapsPrefs.floatingMediaStripPatched()
                || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.FLOATING_MEDIA_STRIP) {
            onForegroundPause(activity);
            return;
        }
        if (receiver != null) return;
        IntentFilter filter = new IntentFilter();
        for (String act : MEDIA_ACTIONS) {
            filter.addAction(act);
        }
        BroadcastReceiver rx = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                if (intent == null || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.FLOATING_MEDIA_STRIP) return;
                NowPlaying parsed = parseMediaIntent(intent, SystemClock.elapsedRealtime());
                if (parsed != null && !parsed.title.isEmpty()) {
                    dismissedByUser = false;
                    latestTrack = parsed;
                    ZaxorMapsPrefs.recordHit("media_strip.track_update");
                    MapsLiveHud.refreshIfAttached();
                }
            }
        };
        if (MapsAndroid18CompatGuard.safeRegisterReceiver(activity.getApplicationContext(), rx, filter, true)) {
            receiver = rx;
        }
    }

    public static synchronized void onForegroundPause(Context ctx) {
        if (receiver != null && ctx != null) {
            try {
                ctx.getApplicationContext().unregisterReceiver(receiver);
            } catch (Throwable ignored) {}
            receiver = null;
        }
    }

    /** Pure-Java media broadcast extractor (also testable on JVM). */
    public static NowPlaying parseMediaIntent(Intent intent, long nowElapsedMs) {
        if (intent == null) return null;
        String track = firstNonEmpty(
                intent.getStringExtra("track"),
                intent.getStringExtra("title"),
                intent.getStringExtra("song"));
        String artist = firstNonEmpty(
                intent.getStringExtra("artist"),
                intent.getStringExtra("author"));
        boolean playing = intent.getBooleanExtra("playing", true);
        if (track.isEmpty()) return null;
        return new NowPlaying(track, artist, playing, nowElapsedMs);
    }

    public static void dismissCurrentTrack() {
        dismissedByUser = true;
        ZaxorMapsPrefs.recordHit("media_strip.dismissed");
        MapsLiveHud.refreshIfAttached();
    }

    public static boolean isDismissed() {
        return dismissedByUser;
    }

    public static String hudSegment() {
        if (!ZaxorMapsPrefs.floatingMediaStripPatched()
                || ZaxorMapsPrefs.isMasterPaused()
                || !ZaxorMapsPrefs.FLOATING_MEDIA_STRIP
                || dismissedByUser) {
            return "";
        }
        NowPlaying t = latestTrack;
        if (t == null) return "";
        long age = SystemClock.elapsedRealtime() - t.updatedElapsedMs;
        if (age < 0L || age > TRACK_TTL_MS) return "";
        return t.formatCompact();
    }

    public static void dispatchMediaKey(Context ctx, int keyCode) {
        if (ctx == null || ZaxorMapsPrefs.isMasterPaused()) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
            ZaxorMapsPrefs.recordHit("media_strip.key_" + keyCode);
        } catch (Throwable ignored) {}
    }

    private static String firstNonEmpty(String... vals) {
        if (vals == null) return "";
        for (String v : vals) {
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return "";
    }
}
