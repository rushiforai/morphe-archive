/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNowPlayingSync.java
// Java / Android API 26+ / Real-Time Now-Playing Media Sync (YouTube Music, ReVanced/RVX, Spotify, SoundCloud, Apple Music, Zing MP3)

package app.zaxor.extension.locket;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.provider.Settings;

import java.util.Locale;

/**
 * 100% Non-Root live "Now Playing" music synchronization engine (resolves GitHub Issue #12:
 * YouTube Music / ReVanced YT Music / Spotify / SoundCloud / Apple Music / Zing MP3).
 *
 * <p>Combines two standard Android mechanisms:
 * <ol>
 *   <li>Zero-permission media broadcast listener ({@code com.android.music.metachanged},
 *       {@code com.spotify.music.metadatachanged}, {@code com.google.android.apps.youtube.music.metachanged}, etc.).</li>
 *   <li>Standard Non-Root {@link LocketNowPlayingListenerService} ({@code NotificationListenerService}
 *       + {@code MediaSessionManager.getActiveSessions}) once the user grants Android Notification Access.</li>
 * </ol>
 *
 * <p>Whenever a live track changes, pushes {@code { type: "song_title", key: "<MusicCaptionJson>" }}
 * over {@link LocketJsChannel} so Locket's native "Now Playing" button populates the real song
 * instantaneously (&lt;1 ms) with zero restart and zero network wait.
 */
@SuppressWarnings("unused")
public final class LocketNowPlayingSync {

    public static final class LiveTrack {
        public final String title;
        public final String artist;
        public final String provider;
        public final String sourcePackage;
        public final String coverUrl;
        public final boolean playing;
        public final long updatedAtMs;

        public LiveTrack(String title, String artist, String provider, String sourcePackage,
                         String coverUrl, boolean playing, long updatedAtMs) {
            this.title = title != null ? title : "";
            this.artist = artist != null ? artist : "";
            this.provider = LocketMusicSpoofer.normalizeProvider(provider);
            this.sourcePackage = sourcePackage != null ? sourcePackage : "";
            this.coverUrl = coverUrl != null ? coverUrl : "";
            this.playing = playing;
            this.updatedAtMs = updatedAtMs;
        }

        public boolean isValid() {
            return !title.isEmpty();
        }
    }

    private static final long LIVE_TRACK_TTL_MS = 20L * 60L * 1000L;
    private static final Object INIT_LOCK = new Object();
    private static volatile boolean receiverRegistered;
    private static volatile LiveTrack latestTrack;

    private static final String[] BROADCAST_ACTIONS = {
            "com.android.music.metachanged",
            "com.android.music.playstatechanged",
            "com.spotify.music.metadatachanged",
            "com.spotify.music.playbackstatechanged",
            "com.google.android.apps.youtube.music.metachanged",
            "com.soundcloud.android.metachanged",
            "com.apple.android.music.metachanged",
            "com.zing.mp3.metachanged",
    };

    private LocketNowPlayingSync() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_NOW_PLAYING_SYNC)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LIVE_NOW_PLAYING_SYNC)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.NOW_PLAYING_AUTO_SYNC);
    }

    public static boolean isBadgeSyncEnabled() {
        return isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.NOW_PLAYING_SYNC_BADGE);
    }

    /** Registers zero-permission media metadata broadcast listeners once per process. */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        synchronized (INIT_LOCK) {
            if (receiverRegistered) {
                return;
            }
            try {
                Context app = context.getApplicationContext();
                Context target = app != null ? app : context;
                IntentFilter filter = new IntentFilter();
                for (String act : BROADCAST_ACTIONS) {
                    filter.addAction(act);
                }
                BroadcastReceiver receiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context ctx, Intent intent) {
                        try {
                            handleMediaBroadcast(intent);
                        } catch (Throwable t) {
                            LocketPatchesLogger.warn("NowPlaying", "Ignored malformed media broadcast: " + t.getMessage());
                        }
                    }
                };
                if (Build.VERSION.SDK_INT >= 33) {
                    // API 33+ RECEIVER_EXPORTED = 0x2 (invoked via reflection to preserve API 26 check)
                    receiverRegistered = registerReceiverCompat(target, receiver, filter);
                } else {
                    target.registerReceiver(receiver, filter);
                    receiverRegistered = true;
                }
                if (receiverRegistered) {
                    LocketPatchesLogger.debug("NowPlaying", "Registered media broadcast listener");
                }
            } catch (Throwable t) {
                LocketPatchesLogger.warn("NowPlaying", "Media broadcast registration skipped: " + t.getMessage());
            }
        }
    }

    private static boolean registerReceiverCompat(Context target, BroadcastReceiver receiver, IntentFilter filter) {
        try {
            java.lang.reflect.Method m = Context.class.getMethod(
                    "registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
            m.invoke(target, receiver, filter, 0x2); // Context.RECEIVER_EXPORTED
            return true;
        } catch (Throwable t) {
            // Never fall back to unflagged 2-arg registerReceiver on API 33+ (throws SecurityException on API 34+).
            LocketPatchesLogger.warn("NowPlaying", "API 33+ registerReceiverCompat skipped: " + t.getMessage());
            return false;
        }
    }

    static void handleMediaBroadcast(Intent intent) {
        if (intent == null || !isFeatureActive()) {
            return;
        }
        String action = intent.getAction();
        String track = firstNonEmpty(
                intent.getStringExtra("track"),
                intent.getStringExtra("title"),
                intent.getStringExtra("android.media.metadata.TITLE")
        );
        String artist = firstNonEmpty(
                intent.getStringExtra("artist"),
                intent.getStringExtra("android.media.metadata.ARTIST"),
                intent.getStringExtra("album")
        );
        if (track.isEmpty()) {
            return;
        }
        boolean playing = intent.getBooleanExtra("playing", true);
        LiveTrack current = getActiveLiveTrack();
        if (!playing && current != null && current.playing) {
            return;
        }
        String pkgHint = action != null && action.contains("spotify")
                ? "com.spotify.music"
                : (action != null && action.contains("youtube")
                ? "com.google.android.apps.youtube.music"
                : (action != null && action.contains("apple") ? "com.apple.android.music" : ""));
        updateDetectedTrack(track, artist, pkgHint, "", playing);
    }

    /** Maps any media player package name (including ReVanced/RVX/X0R clones) to a Locket provider badge. */
    public static String mapPackageToProvider(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC;
        }
        String lower = packageName.trim().toLowerCase(Locale.US);
        if (lower.contains("spotify")) {
            return LocketMusicSpoofer.PROVIDER_SPOTIFY;
        }
        if (lower.contains("apple.android.music")) {
            return LocketMusicSpoofer.PROVIDER_APPLE_MUSIC;
        }
        if (lower.contains("youtube") || lower.contains("ytm") || lower.contains("revanced")
                || lower.contains("rvx") || lower.contains("vanced") || lower.contains("metrolist")
                || lower.contains("innertune") || lower.contains("simpmusic")) {
            return LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC;
        }
        return LocketMusicSpoofer.PROVIDER_SPOTIFY;
    }

    /** Human-readable player label shown inside the Now Playing Studio status banner. */
    public static String formatPlayerDisplayName(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return "Media Player";
        }
        String lower = packageName.trim().toLowerCase(Locale.US);
        if (lower.contains("youtube") || lower.contains("rvx") || lower.contains("revanced")) {
            return "YouTube Music";
        }
        if (lower.contains("spotify")) {
            return "Spotify";
        }
        if (lower.contains("apple")) {
            return "Apple Music";
        }
        if (lower.contains("soundcloud")) {
            return "SoundCloud";
        }
        if (lower.contains("zing")) {
            return "Zing MP3";
        }
        if (lower.contains("nhaccuatui")) {
            return "NhacCuaTui";
        }
        return packageName;
    }

    /** Updates the live detected track and immediately pushes it to Hermes JS over {@link LocketJsChannel}. */
    public static void updateDetectedTrack(
            String rawTitle,
            String rawArtist,
            String sourcePackage,
            String rawCoverUrl,
            boolean isPlaying
    ) {
        String title = LocketMusicSpoofer.sanitizeField(rawTitle, 80);
        if (title.isEmpty()) {
            return;
        }
        String artist = LocketMusicSpoofer.sanitizeField(rawArtist, 64);
        String provider = mapPackageToProvider(sourcePackage);
        String cover = LocketMusicSpoofer.sanitizeUrl(rawCoverUrl);
        LiveTrack next = new LiveTrack(title, artist, provider, sourcePackage, cover, isPlaying, System.currentTimeMillis());
        latestTrack = next;
        LocketWaveVEngines.recordCaptionAndMusicHistory(null, artist, title);
        LocketPatchesLogger.debug("NowPlaying", "Updated live track [provider=" + provider + ", playing=" + isPlaying + "]");
        pushEffectiveMusicToJs();
    }

    /** Returns the active live detected track if non-expired, or {@code null}. */
    public static LiveTrack getActiveLiveTrack() {
        LiveTrack t = latestTrack;
        if (t == null || !t.isValid()) {
            return null;
        }
        if ((System.currentTimeMillis() - t.updatedAtMs) > LIVE_TRACK_TTL_MS) {
            return null;
        }
        return t;
    }

    /** Builds the live detected MusicCaption JSON if Live Sync is active and a fresh track exists. */
    public static String buildLiveTrackJsonOrNull() {
        if (!isFeatureActive()) {
            return null;
        }
        LiveTrack t = getActiveLiveTrack();
        if (t == null) {
            return null;
        }
        return LocketMusicSpoofer.buildMusicCaptionJson(t.title, t.artist, t.coverUrl, t.provider);
    }

    /** Pushes the currently effective music caption JSON (Live Sync > Manual Spoofer > Clear) to JS immediately. */
    public static void pushEffectiveMusicToJs() {
        String json = LocketMusicSpoofer.buildActiveJson();
        LocketBridgeDispatcher.pushLiveMusicTrackJson(json != null ? json : "");
    }

    /** Checks whether Android Notification Access has been granted to {@link LocketNowPlayingListenerService}. */
    public static boolean isNotificationAccessGranted(Context context) {
        if (context == null) {
            return false;
        }
        try {
            String flat = Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
            if (flat == null || flat.isEmpty()) {
                return false;
            }
            String pkg = context.getPackageName();
            String cls = LocketNowPlayingListenerService.class.getName();
            String shortCls = new ComponentName(pkg, cls).flattenToShortString();
            String fullCls = new ComponentName(pkg, cls).flattenToString();
            return flat.contains(fullCls) || flat.contains(shortCls) || flat.contains(pkg + "/");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Opens standard Android Notification Access settings so the user can enable YT Music / Spotify sync in 1 tap. */
    public static boolean openNotificationAccessSettings(Context context) {
        if (context == null) {
            return false;
        }
        try {
            Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("NowPlaying", "Could not open notification listener settings: " + t.getMessage());
            return false;
        }
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }
}
