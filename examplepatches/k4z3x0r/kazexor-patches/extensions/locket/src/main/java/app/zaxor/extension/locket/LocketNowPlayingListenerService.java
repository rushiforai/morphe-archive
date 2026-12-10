/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNowPlayingListenerService.java
// Java / Android API 26+ / Standard Non-Root NotificationListenerService + MediaSessionManager active track tracker

package app.zaxor.extension.locket;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.ArrayList;
import java.util.List;

/**
 * Standard Non-Root Android {@link NotificationListenerService} reading active {@link MediaSessionManager}
 * controllers from YouTube Music, ReVanced/RVX YT Music, Spotify, SoundCloud, Apple Music, Zing MP3,
 * and other media players using standard Android APIs without elevated privileges or network OAuth polling.
 */
@SuppressWarnings("unused")
public final class LocketNowPlayingListenerService extends NotificationListenerService {

    private final List<MediaController> trackedControllers = new ArrayList<>();
    private final List<MediaController.Callback> trackedCallbacks = new ArrayList<>();
    private MediaSessionManager sessionManager;
    private MediaSessionManager.OnActiveSessionsChangedListener sessionsListener;

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        LocketPatchesSettings.init(this);
        attachMediaSessions();
    }

    @Override
    public void onListenerDisconnected() {
        detachMediaSessions();
        super.onListenerDisconnected();
    }

    @Override
    public void onDestroy() {
        detachMediaSessions();
        super.onDestroy();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || !LocketNowPlayingSync.isFeatureActive()) {
            return;
        }
        // Opportunistically refresh active media sessions when a media notification updates.
        String pkg = sbn.getPackageName();
        if (pkg != null && isLikelyMusicPackage(pkg)) {
            refreshFromActiveSessions();
        }
    }

    private void attachMediaSessions() {
        detachMediaSessions();
        try {
            sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (sessionManager == null) {
                return;
            }
            ComponentName cn = new ComponentName(this, LocketNowPlayingListenerService.class);
            sessionsListener = this::bindControllers;
            sessionManager.addOnActiveSessionsChangedListener(sessionsListener, cn);
            bindControllers(sessionManager.getActiveSessions(cn));
        } catch (Throwable t) {
            LocketPatchesLogger.warn("NowPlayingSvc", "Session listener attach failed: " + t.getMessage());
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
            ComponentName cn = new ComponentName(this, LocketNowPlayingListenerService.class);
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
        // Never allow a paused/stopped background session to overwrite an actively playing track.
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

    private static boolean isLikelyMusicPackage(String pkg) {
        String l = pkg.toLowerCase(java.util.Locale.US);
        return l.contains("music") || l.contains("spotify") || l.contains("soundcloud")
                || l.contains("youtube") || l.contains("zing") || l.contains("nhaccuatui")
                || l.contains("rvx") || l.contains("revanced");
    }
}
