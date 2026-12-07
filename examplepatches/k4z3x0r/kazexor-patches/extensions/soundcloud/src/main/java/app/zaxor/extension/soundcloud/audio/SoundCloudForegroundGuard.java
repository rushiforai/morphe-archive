// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudForegroundGuard.java
// Java / Android API 26+ / Prevents Android 14-17 MediaService foreground demotion audio dropouts
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.app.Service;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudRuntime;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudForegroundGuard {

    private static final long REPIN_COOLDOWN_MS = 3_000L;
    private static final String START_NOTIFICATION_METHOD = "b";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile WeakReference<Object> notificationManager = new WeakReference<>(null);
    private static volatile WeakReference<Service> mediaService = new WeakReference<>(null);
    private static volatile long lastRepinAt;

    private SoundCloudForegroundGuard() {
    }

    public static boolean hasMediaPlaybackType(int fgsType) {
        return (fgsType & ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) != 0;
    }

    /** Pure decision helper for unit tests and runtime checks. */
    public static boolean isActuallyInForeground(boolean cachedInForeground, int sdkInt, int fgsType) {
        if (!cachedInForeground) return false;
        if (sdkInt < 29) return true;
        return hasMediaPlaybackType(fgsType);
    }

    /**
     * Injection point in MediaNotificationManager$mediaControllerCallback$1.onPlaybackStateChanged
     * immediately after reading MediaService's cached inForeground boolean.
     */
    public static boolean isActuallyInForeground(Object manager, Service service, boolean cachedInForeground) {
        if (manager != null) notificationManager = new WeakReference<>(manager);
        if (service != null) mediaService = new WeakReference<>(service);
        if (!SoundCloudSettings.isActive("fix_foreground_service")) return cachedInForeground;
        if (!cachedInForeground || service == null || Build.VERSION.SDK_INT < 29) return cachedInForeground;
        int fgsType = readForegroundServiceType(service);
        if (fgsType < 0) return cachedInForeground;
        if (!isActuallyInForeground(true, Build.VERSION.SDK_INT, fgsType)) {
            SoundCloudLogger.info("ForegroundGuard: MediaService lost mediaPlayback type (fgs=" + fgsType + "), re-pinning");
            return false;
        }
        return true;
    }

    /** Called periodically during playback progress to re-pin foreground state while Activity is visible. */
    public static void repinIfVisible() {
        if (!SoundCloudSettings.isActive("fix_foreground_service")) return;
        if (Build.VERSION.SDK_INT < 29) return;
        if (SoundCloudRuntime.getCurrentActivity() == null) return;
        Service service = mediaService.get();
        Object manager = notificationManager.get();
        if (service == null || manager == null) return;
        int fgsType = readForegroundServiceType(service);
        if (fgsType < 0 || hasMediaPlaybackType(fgsType)) return;
        long now = SystemClock.uptimeMillis();
        if (now - lastRepinAt < REPIN_COOLDOWN_MS) return;
        lastRepinAt = now;
        SoundCloudLogger.info("ForegroundGuard: re-pinning MediaService while app visible");
        MAIN.post(() -> {
            try {
                Method startNotification = manager.getClass().getMethod(START_NOTIFICATION_METHOD);
                startNotification.invoke(manager);
            } catch (Throwable t) {
                SoundCloudLogger.warn("ForegroundGuard: re-pin failed", t);
            }
        });
    }

    private static int readForegroundServiceType(Service service) {
        try {
            return service.getForegroundServiceType();
        } catch (Throwable ignored) {
            return -1;
        }
    }
}
