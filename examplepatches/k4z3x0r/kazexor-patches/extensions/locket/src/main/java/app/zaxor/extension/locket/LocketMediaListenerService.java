/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMediaListenerService.java
// Java / Android API 26+ / Unified non-root NotificationListenerService + MediaSessionManager live track sync

package app.zaxor.extension.locket;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Single unified non-root {@link NotificationListenerService} for Locket's "Now Playing" stack:
 * <ol>
 *   <li>Acts as the verified {@link ComponentName} token required by
 *       {@link MediaSessionManager#getActiveSessions} for {@link LocketLiveMusicReader}.</li>
 *   <li>Subscribes to active {@link MediaController} metadata/playback-state transitions and
 *       streams live track updates into {@link LocketNowPlayingSync} (&lt;1 ms) whenever live
 *       auto-sync is enabled.</li>
 * </ol>
 *
 * <p>Privacy invariant: Never reads, stores, or logs notification content (text/title/extras).
 * Only checks package hints to trigger a standard {@link MediaSessionManager} session refresh.
 */
@SuppressWarnings("unused")
public final class LocketMediaListenerService extends NotificationListenerService {

    private static volatile boolean connected;

    private final List<MediaController> trackedControllers = new ArrayList<>();
    private final List<MediaController.Callback> trackedCallbacks = new ArrayList<>();
    private MediaSessionManager sessionManager;
    private MediaSessionManager.OnActiveSessionsChangedListener sessionsListener;

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        connected = true;
        LocketPatchesSettings.init(this);
        attachMediaSessions();
    }

    @Override
    public void onListenerDisconnected() {
        connected = false;
        detachMediaSessions();
        super.onListenerDisconnected();
    }

    @Override
    public void onDestroy() {
        connected = false;
        detachMediaSessions();
        super.onDestroy();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        // Privacy-safe: never read notification body/extras; only nudge MediaSession refresh on music packages.
        if (sbn == null || !LocketNowPlayingSync.isFeatureActive()) {
            return;
        }
        String pkg = sbn.getPackageName();
        if (pkg != null && isLikelyMusicPackage(pkg)) {
            refreshFromActiveSessions();
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        // Strict privacy no-op.
    }

    public static boolean isConnected() {
        return connected;
    }

    public static ComponentName componentName(Context context) {
        if (context == null) {
            return null;
        }
        Context target = context.getApplicationContext();
        if (target == null) {
            target = context;
        }
        return new ComponentName(target, LocketMediaListenerService.class);
    }

    /**
     * Checks whether the user has granted Notification Access to {@link LocketMediaListenerService}
     * in Android Settings ({@code Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS}).
     */
    public static boolean isPermissionGranted(Context context) {
        if (context == null) {
            return false;
        }
        ComponentName cn = componentName(context);
        if (cn == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            try {
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                    return nm.isNotificationListenerAccessGranted(cn);
                }
            } catch (Throwable ignored) {
                // Fall through to Settings.Secure fallback below.
            }
        }
        try {
            String enabled = Settings.Secure.getString(
                    context.getContentResolver(),
                    "enabled_notification_listeners"
            );
            return matchesEnabledListeners(enabled, cn.getPackageName());
        } catch (Throwable t) {
            return connected;
        }
    }

    /** Pure-JVM helper matching {@code enabled_notification_listeners} colon-separated tokens. */
    static boolean matchesEnabledListeners(String rawEnabled, String packageName) {
        if (rawEnabled == null || rawEnabled.isEmpty() || packageName == null || packageName.isEmpty()) {
            return false;
        }
        String fullClass = LocketMediaListenerService.class.getName();
        String expectedFull = packageName + "/" + fullClass;
        String suffix = "/" + fullClass;
        String shortSuffix = "." + LocketMediaListenerService.class.getSimpleName();
        String[] parts = rawEnabled.split(":");
        for (String rawPart : parts) {
            if (rawPart == null) {
                continue;
            }
            String token = rawPart.trim();
            if (token.isEmpty()) {
                continue;
            }
            if (expectedFull.equals(token)) {
                return true;
            }
            if (token.startsWith(packageName + "/")
                    && (token.endsWith(suffix) || token.endsWith(shortSuffix))) {
                return true;
            }
        }
        return false;
    }

    static boolean isLikelyMusicPackage(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return false;
        }
        String l = pkg.toLowerCase(Locale.ROOT);
        return l.contains("music") || l.contains("spotify") || l.contains("soundcloud")
                || l.contains("youtube") || l.contains("zing") || l.contains("nhaccuatui")
                || l.contains("rvx") || l.contains("revanced") || l.contains("metrolist")
                || l.contains("innertune") || l.contains("simpmusic");
    }

    private void attachMediaSessions() {
        detachMediaSessions();
        try {
            sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (sessionManager == null) {
                return;
            }
            ComponentName cn = new ComponentName(this, LocketMediaListenerService.class);
            sessionsListener = this::bindControllers;
            sessionManager.addOnActiveSessionsChangedListener(sessionsListener, cn);
            bindControllers(sessionManager.getActiveSessions(cn));
        } catch (Throwable t) {
            LocketPatchesLogger.warn("MediaListenerSvc", "Session listener attach failed: " + t.getMessage());
        }
    }

    private void refreshFromActiveSessions() {
        try {
            if (sessionManager == null) {
                sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
            }
            if (sessionManager == null) {
                return;
            }
            ComponentName cn = new ComponentName(this, LocketMediaListenerService.class);
            List<MediaController> list = sessionManager.getActiveSessions(cn);
            if (list != null) {
                publishBestController(list);
            }
        } catch (Throwable ignored) {
        }
    }

    private void bindControllers(List<MediaController> controllers) {
        clearTrackedCallbacks();
        if (controllers == null || controllers.isEmpty()) {
            return;
        }
        for (final MediaController controller : controllers) {
            if (controller == null) continue;
            MediaController.Callback cb = new MediaController.Callback() {
                @Override
                public void onMetadataChanged(MediaMetadata metadata) {
                    publishController(controller, metadata, controller.getPlaybackState());
                }

                @Override
                public void onPlaybackStateChanged(PlaybackState state) {
                    publishController(controller, controller.getMetadata(), state);
                }
            };
            try {
                controller.registerCallback(cb);
                trackedControllers.add(controller);
                trackedCallbacks.add(cb);
            } catch (Throwable ignored) {
            }
        }
        publishBestController(controllers);
    }

    private void publishBestController(List<MediaController> controllers) {
        if (!LocketNowPlayingSync.isFeatureActive()) {
            return;
        }
        MediaController fallback = null;
        for (MediaController mc : controllers) {
            if (mc == null) continue;
            String pkg = mc.getPackageName();
            if (pkg == null || !isLikelyMusicPackage(pkg)) continue;
            MediaMetadata meta = mc.getMetadata();
            if (meta == null) continue;
            String title = extractTitle(meta);
            if (title.isEmpty()) continue;
            PlaybackState st = mc.getPlaybackState();
            boolean playing = st != null && st.getState() == PlaybackState.STATE_PLAYING;
            if (playing) {
                publishController(mc, meta, st);
                return;
            }
            if (fallback == null) {
                fallback = mc;
            }
        }
        if (fallback != null) {
            publishController(fallback, fallback.getMetadata(), fallback.getPlaybackState());
        }
    }

    private void publishController(MediaController controller, MediaMetadata metadata, PlaybackState state) {
        if (!LocketNowPlayingSync.isFeatureActive() || controller == null || metadata == null) {
            return;
        }
        String pkg = controller.getPackageName();
        if (pkg == null || !isLikelyMusicPackage(pkg)) {
            return;
        }
        String title = extractTitle(metadata);
        if (title.isEmpty()) {
            return;
        }
        boolean playing = state != null && state.getState() == PlaybackState.STATE_PLAYING;
        LocketNowPlayingSync.LiveTrack current = LocketNowPlayingSync.getActiveLiveTrack();
        if (!playing && current != null && current.playing) {
            return;
        }
        String artist = extractArtist(metadata);
        String cover = extractCoverUrl(metadata);
        LocketNowPlayingSync.updateDetectedTrack(title, artist, pkg, cover, playing);
    }

    private void detachMediaSessions() {
        clearTrackedCallbacks();
        if (sessionManager != null && sessionsListener != null) {
            try {
                sessionManager.removeOnActiveSessionsChangedListener(sessionsListener);
            } catch (Throwable ignored) {
            }
        }
        sessionsListener = null;
    }

    private void clearTrackedCallbacks() {
        for (int i = 0; i < trackedControllers.size() && i < trackedCallbacks.size(); i++) {
            try {
                trackedControllers.get(i).unregisterCallback(trackedCallbacks.get(i));
            } catch (Throwable ignored) {
            }
        }
        trackedControllers.clear();
        trackedCallbacks.clear();
    }

    private static String extractTitle(MediaMetadata meta) {
        CharSequence t = meta.getText(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        if (t == null || t.length() == 0) {
            t = meta.getText(MediaMetadata.METADATA_KEY_TITLE);
        }
        return t != null ? t.toString().trim() : "";
    }

    private static String extractArtist(MediaMetadata meta) {
        CharSequence a = meta.getText(MediaMetadata.METADATA_KEY_ARTIST);
        if (a == null || a.length() == 0) {
            a = meta.getText(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
        }
        if (a == null || a.length() == 0) {
            a = meta.getText(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        }
        return a != null ? a.toString().trim() : "";
    }

    private static String extractCoverUrl(MediaMetadata meta) {
        String u = meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI);
        if (u == null || !u.startsWith("https://")) {
            u = meta.getString(MediaMetadata.METADATA_KEY_ART_URI);
        }
        if (u == null || !u.startsWith("https://")) {
            u = meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI);
        }
        return (u != null && u.startsWith("https://")) ? u : "";
    }
}
