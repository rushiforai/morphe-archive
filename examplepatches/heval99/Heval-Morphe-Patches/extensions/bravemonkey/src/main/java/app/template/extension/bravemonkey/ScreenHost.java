package app.template.extension.bravemonkey;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.WindowManager;

/**
 * Opens the Userscripts screens, also on a Root Mount install. Mount keeps the stock manifest, so our
 * activities are not registered there and starting them throws ActivityNotFoundException (issue
 * #289). On API 28+ they are then started under the name of a stock, non-exported activity
 * ({@link #hostActivity()}, written at patch time) with a private action per screen; the patched
 * AppComponentFactory calls {@link #className(String, Intent)} first and creates our class instead
 * when, and only when, both match. Same technique as Heval Controls' MountHost.
 */
@SuppressWarnings("unused")
public final class ScreenHost {
    private static final String ACTION_PREFIX = "app.template.extension.bravemonkey.OPEN.";
    private static final Class<?>[] SCREENS = {
            UserscriptManagerActivity.class, UserscriptEditorActivity.class, UserscriptInstallActivity.class,
    };

    /** True once our own activities were found in the manifest (only the positive answer is kept). */
    private static volatile boolean registered;

    private ScreenHost() { }

    /** The host's class name, or "" when the patch found none. Rewritten at patch time. */
    public static String hostActivity() {
        return "";
    }

    /** Called for every activity the app creates: reads only its arguments and never throws. */
    public static String className(String className, Intent intent) {
        try {
            return intent == null ? className : className(className, intent.getAction(), hostActivity());
        } catch (Throwable failure) {
            return className;
        }
    }

    /** The decision, for tests: swaps only the host's name, and only for one of our actions. */
    static String className(String className, String action, String host) {
        if (className == null || action == null || host == null || host.isEmpty()) return className;
        if (!className.equals(host) || !action.startsWith(ACTION_PREFIX)) return className;
        for (Class<?> screen : SCREENS) {
            if (action.equals(action(screen))) return screen.getName();
        }
        return className;
    }

    static String action(Class<?> screen) {
        return ACTION_PREFIX + screen.getSimpleName();
    }

    /** An intent for {@code screen}: its own component when registered, else the host's. */
    static Intent intent(Context context, Class<?> screen) {
        String host = hostActivity();
        if (Build.VERSION.SDK_INT < 28 || host.isEmpty() || isRegistered(context, screen)) {
            return new Intent(context, screen);
        }
        return new Intent(action(screen)).setComponent(new ComponentName(context.getPackageName(), host));
    }

    /** Gives a hosted screen the theme and keyboard mode its own manifest entry would have. */
    static void prepare(Activity activity) {
        Intent intent = activity.getIntent();
        String action = intent == null ? null : intent.getAction();
        if (action == null || !action.startsWith(ACTION_PREFIX)) return;
        activity.setTheme(android.R.style.Theme_Material_NoActionBar);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    private static boolean isRegistered(Context context, Class<?> screen) {
        if (registered) return true;
        try {
            context.getPackageManager().getActivityInfo(new ComponentName(context.getPackageName(), screen.getName()), 0);
            registered = true;
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }
}
