package app.nicoidextra.refresh;

import android.app.Activity;
import android.app.Application;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.preference.PreferenceManager;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Locale;

/** A scoped, best-effort vendor vote. Does not modify system settings. */
public final class ColorOsRefresh implements Application.ActivityLifecycleCallbacks {
    private final WeakReference<Activity> player;
    private final IBinder token = new Binder();
    private Object proxy;
    private Method request;
    private boolean held;

    private ColorOsRefresh(Activity activity) {
        player = new WeakReference<>(activity);
    }

    public static void attach(Activity activity) {
        // Confirmed on ColorOS 17; unrelated devices retain normal behavior.
        if (Build.VERSION.SDK_INT < 36) return;
        String manufacturer = Build.MANUFACTURER.toLowerCase(Locale.ROOT);
        if (!manufacturer.equals("oppo") && !manufacturer.equals("oneplus")) return;
        activity.getApplication().registerActivityLifecycleCallbacks(new ColorOsRefresh(activity));
    }

    private boolean configured(Activity activity) {
        try {
            return Integer.parseInt(PreferenceManager.getDefaultSharedPreferences(activity)
                    .getString("comment_fps", "60")) == 120;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private void acquire() {
        if (held) return;
        try {
            Class<?> api = Class.forName("com.oplus.screenmode.IOplusScreenMode");
            IBinder service = (IBinder) Class.forName("android.os.ServiceManager")
                    .getMethod("getService", String.class).invoke(null, "oplusscreenmode");
            if (service == null) return;
            proxy = Class.forName(api.getName() + "$Stub").getMethod("asInterface", IBinder.class)
                    .invoke(null, service);
            request = api.getMethod("requestRefreshRateWithToken", boolean.class, int.class, IBinder.class);
            held = Boolean.TRUE.equals(request.invoke(proxy, true, 3, token));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Unsupported firmware or restricted vendor interface: leave stock behavior intact.
        }
    }

    private void release() {
        if (!held) return;
        try {
            if (Boolean.TRUE.equals(request.invoke(proxy, false, 3, token))) held = false;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // A later pause/destroy can retry; service also removes the vote on process death.
        }
        if (!held) { proxy = null; request = null; }
    }

    @Override public void onActivityResumed(Activity activity) {
        if (player.get() == activity) {
            if (configured(activity)) acquire(); else release();
        }
    }
    @Override public void onActivityPaused(Activity activity) {
        if (player.get() == activity) release();
    }
    @Override public void onActivityDestroyed(Activity activity) {
        if (player.get() == activity) {
            release();
            activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        }
    }
    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {
        if (player.get() == activity) release();
    }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
