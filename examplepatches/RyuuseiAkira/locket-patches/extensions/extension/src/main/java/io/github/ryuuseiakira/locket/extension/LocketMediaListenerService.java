// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketMediaListenerService.java
// Java / Android API 26+ / Non-root NotificationListenerService backing MediaSessionManager active track reading
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Non-root NotificationListenerService + MediaSessionManager live music reader concept)

package io.github.ryuuseiakira.locket.extension;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Standard non-root {@link NotificationListenerService} registered in {@code AndroidManifest.xml}
 * by {@code MusicCaptionSpooferPatch}. Allows {@link MediaSessionManager#getActiveSessions} to
 * read currently playing music tracks from YouTube Music, ReVanced/RVX YT Music, Spotify,
 * SoundCloud, Apple Music, Zing MP3, Poweramp, and other audio players while strictly filtering
 * out browsers, messaging apps, social feeds, and dialers so private titles never leak.
 */
@SuppressWarnings("unused")
public final class LocketMediaListenerService extends NotificationListenerService {

    private static final String[] BLOCKED_PACKAGE_PREFIXES = {
            "com.android.chrome",
            "com.chrome.",
            "org.mozilla.",
            "com.brave.browser",
            "com.microsoft.emmx",
            "com.opera.",
            "com.sec.android.app.sbrowser",
            "com.kiwibrowser.",
            "com.vivaldi.",
            "com.duckduckgo.",
            "com.facebook.orca",
            "com.facebook.katana",
            "com.facebook.lite",
            "com.whatsapp",
            "org.telegram.",
            "org.thunderdog.",
            "com.zing.zalo",
            "com.discord",
            "com.instagram.",
            "com.snapchat.",
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.",
            "com.twitter.",
            "com.reddit.",
            "com.google.android.dialer",
            "com.samsung.android.dialer",
            "com.android.dialer",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.locket.Locket"
    };

    private static volatile boolean serviceConnected;
    private static final long FALLBACK_REFRESH_MIN_INTERVAL_MS = 2_000L;

    private final List<MediaController> trackedControllers = new ArrayList<>();
    private final List<MediaController.Callback> trackedCallbacks = new ArrayList<>();
    private volatile MediaSessionManager sessionManager;
    private volatile MediaSessionManager.OnActiveSessionsChangedListener sessionsListener;
    private final java.util.concurrent.atomic.AtomicLong lastFallbackRefreshMs = new java.util.concurrent.atomic.AtomicLong(0L);

    /** Returns {@code true} when Android Notification Access is granted for this service. */
    public static boolean isPermissionGranted(Context context) {
        if (context == null) {
            return false;
        }
        try {
            String enabled = Settings.Secure.getString(
                    context.getContentResolver(),
                    "enabled_notification_listeners"
            );
            if (TextUtils.isEmpty(enabled)) {
                return false;
            }
            ComponentName self = new ComponentName(context, LocketMediaListenerService.class);
            String full = self.flattenToString();
            String shortName = self.flattenToShortString();
            for (String entry : enabled.split(":")) {
                if (full.equalsIgnoreCase(entry) || shortName.equalsIgnoreCase(entry)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return serviceConnected;
    }

    /** Returns {@code true} when a package is explicitly blocked for privacy (browsers/chat/social). */
    static boolean isPrivacyBlockedPackage(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return true;
        }
        String lower = packageName.trim().toLowerCase(Locale.US);
        for (String prefix : BLOCKED_PACKAGE_PREFIXES) {
            if (lower.startsWith(prefix.toLowerCase(Locale.US))) {
                return true;
            }
        }
        return false;
    }

    /** Queries active media sessions directly on demand (safe from background threads). */
    static List<MediaController> queryActiveSessions(Context context) {
        if (context == null || !isPermissionGranted(context)) {
            return null;
        }
        try {
            MediaSessionManager mgr = (MediaSessionManager)
                    context.getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (mgr == null) {
                return null;
            }
            ComponentName cn = new ComponentName(context, LocketMediaListenerService.class);
            return mgr.getActiveSessions(cn);
        } catch (Throwable t) {
            LocketPatchesLogger.debug("MediaListener", "getActiveSessions skipped: " + t.getMessage());
            return null;
        }
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        serviceConnected = true;
        LocketPatchesSettings.init(this);
        attachMediaSessions();
    }

    @Override
    public void onListenerDisconnected() {
        serviceConnected = false;
        detachMediaSessions();
        super.onListenerDisconnected();
    }

    @Override
    public void onDestroy() {
        serviceConnected = false;
        detachMediaSessions();
        super.onDestroy();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || LocketPatchesSettings.isPaused()) {
            return;
        }
        if (sessionsListener != null) {
            return;
        }
        String pkg = sbn.getPackageName();
        if (pkg == null || isPrivacyBlockedPackage(pkg)) {
            return;
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MUSIC_AUTO_SYNC_LIVE)) {
            long now = android.os.SystemClock.uptimeMillis();
            long prev = lastFallbackRefreshMs.get();
            if (now - prev >= FALLBACK_REFRESH_MIN_INTERVAL_MS
                    && lastFallbackRefreshMs.compareAndSet(prev, now)) {
                refreshTrackedSessions();
            }
        }
    }

    private void attachMediaSessions() {
        detachMediaSessions();
        try {
            sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (sessionManager == null) {
                return;
            }
            ComponentName cn = new ComponentName(this, LocketMediaListenerService.class);
            sessionsListener = new MediaSessionManager.OnActiveSessionsChangedListener() {
                @Override
                public void onActiveSessionsChanged(List<MediaController> controllers) {
                    bindControllers(controllers);
                }
            };
            sessionManager.addOnActiveSessionsChangedListener(sessionsListener, cn);
            bindControllers(sessionManager.getActiveSessions(cn));
        } catch (Throwable t) {
            LocketPatchesLogger.debug("MediaListener", "Session attach skipped: " + t.getMessage());
        }
    }

    private void refreshTrackedSessions() {
        try {
            if (sessionManager == null) {
                sessionManager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
            }
            if (sessionManager != null) {
                ComponentName cn = new ComponentName(this, LocketMediaListenerService.class);
                LocketLiveMusicReader.updateFromControllers(sessionManager.getActiveSessions(cn));
            }
        } catch (Throwable ignored) {
        }
    }

    private synchronized void bindControllers(List<MediaController> controllers) {
        clearTrackedControllers();
        if (controllers == null || controllers.isEmpty()) {
            return;
        }
        LocketLiveMusicReader.updateFromControllers(controllers);
        for (final MediaController controller : controllers) {
            if (controller == null || isPrivacyBlockedPackage(controller.getPackageName())) {
                continue;
            }
            MediaController.Callback cb = new MediaController.Callback() {
                @Override
                public void onMetadataChanged(MediaMetadata metadata) {
                    LocketLiveMusicReader.onControllerMetadataUpdate(
                            controller.getPackageName(),
                            metadata,
                            controller.getPlaybackState()
                    );
                }

                @Override
                public void onPlaybackStateChanged(PlaybackState state) {
                    LocketLiveMusicReader.onControllerMetadataUpdate(
                            controller.getPackageName(),
                            controller.getMetadata(),
                            state
                    );
                }
            };
            try {
                controller.registerCallback(cb);
                trackedControllers.add(controller);
                trackedCallbacks.add(cb);
            } catch (Throwable ignored) {
            }
        }
    }

    private synchronized void clearTrackedControllers() {
        for (int i = 0; i < trackedControllers.size(); i++) {
            try {
                trackedControllers.get(i).unregisterCallback(trackedCallbacks.get(i));
            } catch (Throwable ignored) {
            }
        }
        trackedControllers.clear();
        trackedCallbacks.clear();
    }

    private void detachMediaSessions() {
        clearTrackedControllers();
        if (sessionManager != null && sessionsListener != null) {
            try {
                sessionManager.removeOnActiveSessionsChangedListener(sessionsListener);
            } catch (Throwable ignored) {
            }
        }
        sessionsListener = null;
    }
}
