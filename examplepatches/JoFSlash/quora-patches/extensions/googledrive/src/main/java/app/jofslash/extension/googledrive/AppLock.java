package app.jofslash.extension.googledrive;

import android.app.Activity;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;

/**
 * Used by the App lock patch. While the app is locked, every screen that comes up is made
 * invisible and covered by {@link LockActivity}. The app locks when its process starts and when
 * none of its screens were visible for longer than the time set in the patch's options.
 */
@SuppressWarnings("unused")
public final class AppLock implements Application.ActivityLifecycleCallbacks {
    private final Application app;
    private final long graceMillis;

    private static boolean locked = true;
    private int started;
    private long hiddenAt;

    private AppLock(Application app, long graceMillis) {
        this.app = app;
        this.graceMillis = graceMillis;
    }

    public static void install(Application app, int graceSeconds) {
        // Printing, surveys and the clipboard helper run in processes of their own, which can't see
        // whether the app is unlocked. They are opened from the app.
        if (!app.getPackageName().equals(Application.getProcessName())) return;
        app.registerActivityLifecycleCallbacks(new AppLock(app, graceSeconds * 1000L));
    }

    static boolean isLocked() {
        return locked;
    }

    static void unlock() {
        locked = false;
    }

    /** Whether the phone has a PIN, pattern or password. Without one there is nothing to ask for. */
    private boolean canLock() {
        KeyguardManager keyguard = app.getSystemService(KeyguardManager.class);
        return keyguard != null && keyguard.isDeviceSecure();
    }

    private boolean covers(Activity activity) {
        return locked && !(activity instanceof LockActivity) && canLock();
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {
        // Keeps the files out of the recent apps' preview, without blocking screenshots.
        if (Build.VERSION.SDK_INT >= 33) activity.setRecentsScreenshotEnabled(false);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (started++ == 0 && hiddenAt != 0
                && SystemClock.elapsedRealtime() - hiddenAt >= graceMillis) {
            locked = true;
        }
        if (covers(activity)) activity.getWindow().getDecorView().setAlpha(0f);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (covers(activity)) {
            if (activity.isFinishing()) return;
            activity.startActivity(new Intent(activity, LockActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } else {
            activity.getWindow().getDecorView().setAlpha(1f);
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
        // Turning the phone stops and starts the same screen.
        if (--started == 0 && !activity.isChangingConfigurations()) {
            hiddenAt = SystemClock.elapsedRealtime();
        } else if (started == 0) {
            hiddenAt = 0;
        }
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}
