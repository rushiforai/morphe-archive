package app.template.extension.hevalcontrols.ui;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

/**
 * Opens the Patch settings screen, also on a Root Mount install. Mount keeps the stock manifest, so
 * {@link #ACTIVITY} is not registered there; the patched dex still runs. On API 28+ the screen is
 * then started under the name of a stock, non-exported activity of the app (the "host", written into
 * {@link #hostActivity()} at patch time) with the private action {@link #ACTION}. The patch makes the
 * app's AppComponentFactory call {@link #className(String, Intent)} first in
 * {@code instantiateActivity}, which swaps the host's class name for the screen's when, and only
 * when, both the host name and the action match.
 *
 * <p>Lives in the core (package {@code ...hevalcontrols.ui}) so the per-app entry points, which only
 * compile against the core, can use {@link #canOpen(Context)} and {@link #open(Context)}.
 */
@SuppressWarnings("unused")
public final class MountHost {
    private static final String TAG = "HevalControls";

    /** The private action that marks a hosted start. Fixed, not per build. */
    public static final String ACTION = "app.template.extension.hevalcontrols.OPEN";

    /** The Patch settings screen (in the hevalcontrols extension, so only named here). */
    public static final String ACTIVITY = "app.template.extension.hevalcontrols.ui.HevalControlsActivity";

    /** Set by the first {@link #className(String, Intent)} call: the factory hook is in place. */
    static volatile boolean armed;

    /** True once the screen's own component resolved (only the positive answer is cached). */
    private static volatile boolean registered;

    private MountHost() {
    }

    /**
     * The host activity's class name, or "" when the patch chose none. Rewritten at patch time to
     * {@code return "<name>"}; keep it a plain static String getter without overloads.
     */
    public static String hostActivity() {
        return "";
    }

    /**
     * Called first in the app's AppComponentFactory.instantiateActivity, on every activity start
     * (direct boot included), so it reads nothing but its arguments. Returns the screen's class name
     * for a hosted start, else {@code className} unchanged. Never throws.
     */
    public static String className(String className, Intent intent) {
        armed = true;
        try {
            if (intent == null) return className;
            return className(className, intent.getAction(), hostActivity());
        } catch (Throwable failure) {
            return className;
        }
    }

    /** The decision, for tests: swaps only when {@code className} is the host and the action is ours. */
    static String className(String className, String action, String host) {
        if (className != null && host != null && !host.isEmpty() && className.equals(host) && ACTION.equals(action)) {
            return ACTIVITY;
        }
        return className;
    }

    /**
     * Whether {@link #open(Context)} can show the screen: its own component is registered, or on
     * API 28+ the factory hook is armed and the host is a declared, non-exported activity. Never throws.
     */
    public static boolean canOpen(Context context) {
        try {
            if (context == null) return false;
            if (isRegistered(context)) return true;
            return hostedComponent(context) != null;
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Opens the screen (registered or hosted) on top of the current activity. Never throws. */
    public static void open(Context context) {
        if (context == null) return;
        try {
            Intent intent = intent(context);
            if (intent == null) {
                Log.w(TAG, "Patch settings not opened: the screen is not in the manifest and no host is available");
                notice(context);
                return;
            }
            Activity activity = activityOf(context);
            if (activity != null) {
                activity.startActivity(intent);
            } else {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Cannot open Patch settings: " + failure.getClass().getName());
            notice(context);
        }
    }

    /** Starts the screen, registered or hosted; null when neither works. */
    public static Intent intent(Context context) {
        if (isRegistered(context)) return new Intent().setClassName(context.getPackageName(), ACTIVITY);
        ComponentName host = hostedComponent(context);
        return host == null ? null : new Intent(ACTION).setComponent(host);
    }

    /** Whether the screen runs under the host's name (started with {@link #ACTION}). */
    public static boolean isHosted(Intent intent) {
        try {
            return intent != null && ACTION.equals(intent.getAction());
        } catch (Throwable failure) {
            return false;
        }
    }

    private static boolean isRegistered(Context context) {
        if (registered) return true;
        try {
            context.getPackageManager().getActivityInfo(new ComponentName(context.getPackageName(), ACTIVITY), 0);
            registered = true;
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    /** The host component when a hosted start can work, else null. */
    private static ComponentName hostedComponent(Context context) {
        if (Build.VERSION.SDK_INT < 28) return null;
        String host = hostActivity();
        if (host == null || host.isEmpty() || !armed) return null;
        try {
            ComponentName component = new ComponentName(context.getPackageName(), host);
            ActivityInfo info = context.getPackageManager().getActivityInfo(component, 0);
            return info != null && !info.exported ? component : null;
        } catch (PackageManager.NameNotFoundException missing) {
            return null;
        }
    }

    /** The activity behind {@code context} (fragment contexts are ContextWrappers, e.g. Hilt's). */
    private static Activity activityOf(Context context) {
        Context current = context;
        for (int depth = 0; current != null && depth < 10; depth++) {
            if (current instanceof Activity) return (Activity) current;
            if (!(current instanceof ContextWrapper)) return null;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static void notice(Context context) {
        try {
            Toast.makeText(context, "Patch settings could not be opened", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // The notice is optional.
        }
    }
}
