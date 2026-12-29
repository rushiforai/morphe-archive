package app.template.extension.shared.settings;

import android.app.Activity;
import android.app.Application;
import android.content.Context;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Lifecycle controller installed by the generic Morphe menu provider and Phase AI init
 * provider. On every resumed host activity it republishes the launcher long-press
 * "Morphe settings" shortcut and decides whether the Morphe "M" FAB belongs on that
 * surface. The FAB is attached only when:
 *
 *  - the activity is a host native settings surface whose class name contains
 *    "Settings" or "Preference" (the extension's own activities are always excluded), or
 *  - the host explicitly marks its current route as a settings surface through
 *    {@link #setSettingsRouteVisible(boolean)}.
 *
 * Main/home/root activities match neither rule, so no FAB or hidden placeholder is added
 * there. Leaving a settings surface removes the FAB view from the tree immediately. The
 * controller performs no periodic view-tree scanning and never touches the extension's
 * own activities. All failures are swallowed.
 */
public final class MorpheMenuController implements Application.ActivityLifecycleCallbacks {

    private static boolean installed;
    private static String targetActivityClass = HostMorpheSettingsActivity.class.getName();
    private static String hostPackage;

    /** Foreground host activity for route-gated updates; weak so it never leaks. */
    private static WeakReference<Activity> activeActivity;
    /** Whether the active host route is a settings surface declared by its own hook. */
    private static boolean routeGateVisible;

    public static synchronized void install(Context context, String targetClass) {
        if (context == null) return;
        Application application = resolveApplication(context);
        if (application == null) return;
        if (targetClass != null && !targetClass.isEmpty()) {
            targetActivityClass = targetClass;
        }
        try {
            if (context.getPackageName() != null) hostPackage = context.getPackageName();
        } catch (Throwable ignored) {
        }
        if (installed) return;
        installed = true;
        try {
            application.registerActivityLifecycleCallbacks(new MorpheMenuController());
        } catch (Throwable failure) {
        }
    }

    /**
     * ContentProvider.onCreate runs during bindApplication; its Context is a
     * ContextImpl whose getApplicationContext() may still be null on some
     * vendors, so fall back to ActivityThread.currentApplication(). Returning
     * null here used to silently skip lifecycle registration and leave every
     * generic host without the Morphe FAB while its shortcut still published.
     */
    private static Application resolveApplication(Context context) {
        if (context instanceof Application) return (Application) context;
        try {
            Context app = context.getApplicationContext();
            if (app instanceof Application) return (Application) app;
        } catch (Throwable ignored) {
        }
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object current = activityThread.getMethod("currentApplication").invoke(null);
            if (current instanceof Application) return (Application) current;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void publishShortcutOnce(Context context) {
        try {
            // Additive and idempotent: hosts can clear their dynamic shortcut list on
            // startup/navigation, so re-ensure on every resumed activity.
            MorpheShortcut.ensure(context, targetActivityClass);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Pure FAB visibility rule. Native settings activities are eligible; route-gated
     * hosts are eligible only while their settings route is visible; main/home/root
     * activities are never eligible. Extension screens are always excluded.
     */
    static boolean shouldShowFab(String className, boolean routeGated, boolean routeVisible) {
        if (className == null || isExtensionActivityName(className)) return false;
        if (isNativeSettingsActivityName(className)) return true;
        return routeGated && routeVisible;
    }

    static boolean isNativeSettingsActivityName(String className) {
        if (className == null || className.isEmpty()) return false;
        String name = className.toLowerCase(Locale.US);
        return name.contains("settings") || name.contains("preference");
    }

    static boolean isExtensionActivityName(String className) {
        return className != null && className.startsWith("app.template.extension.");
    }

    /**
     * Host hook: mark whether the active activity currently shows its settings surface.
     * Called by route-gated hosts such as Sider's tab selector. Passing {@code false}
     * removes the FAB immediately; no hidden placeholder stays in the view tree.
     */
    public static void setSettingsRouteVisible(boolean visible) {
        final Activity activity;
        synchronized (MorpheMenuController.class) {
            routeGateVisible = visible;
            activity = activeActivity == null ? null : activeActivity.get();
        }
        if (activity != null) {
            runOnUiThread(activity, new Runnable() {
                @Override
                public void run() {
                    applyFabState(activity);
                }
            });
        }
    }

    /**
     * Host hook: clear route-gate visibility when the host activity is (re)created so a
     * stale settings-route FAB cannot survive a relaunch.
     */
    public static void resetSettingsRoute() {
        final Activity activity;
        synchronized (MorpheMenuController.class) {
            routeGateVisible = false;
            activity = activeActivity == null ? null : activeActivity.get();
        }
        if (activity != null) {
            runOnUiThread(activity, new Runnable() {
                @Override
                public void run() {
                    applyFabState(activity);
                }
            });
        }
    }

    private static void runOnUiThread(final Activity activity, final Runnable action) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            activity.runOnUiThread(action);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onActivityResumed(final Activity activity) {
        if (activity == null) return;
        try {
            final String className = activity.getClass().getName();
            if (isExtensionActivityName(className)) {
                synchronized (MorpheMenuController.class) {
                    activeActivity = null;
                }
                return;
            }
            synchronized (MorpheMenuController.class) {
                activeActivity = new WeakReference<>(activity);
            }
            publishShortcutOnce(activity);
            applyFabState(activity);
        } catch (Throwable ignored) {
        }
    }

    private static void applyFabState(final Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            String className = activity.getClass().getName();
            if (isExtensionActivityName(className)) return;

            final boolean routeGated;
            final boolean routeVisible;
            synchronized (MorpheMenuController.class) {
                Activity active = activeActivity == null ? null : activeActivity.get();
                if (active != activity) return;
                routeGated = hostPackage != null
                        && hostPackage.equals(activity.getPackageName());
                routeVisible = routeGated && routeGateVisible;
            }

            if (shouldShowFab(className, routeGated, routeVisible)) {
                int accent = MorpheTheme.fromHostTheme(activity).accent;
                MorpheFab.attach(activity, accent, targetActivityClass);
            } else {
                MorpheFab.detach(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void detachFromActivity(Activity activity) {
        try {
            if (activity == null) return;
            if (!isExtensionActivityName(activity.getClass().getName())) {
                MorpheFab.detach(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
        detachFromActivity(activity);
        clearActive(activity);
    }

    @Override
    public void onActivityStopped(Activity activity) {
        detachFromActivity(activity);
        clearActive(activity);
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        detachFromActivity(activity);
        clearActive(activity);
    }

    private static void clearActive(Activity activity) {
        synchronized (MorpheMenuController.class) {
            if (activity != null && activeActivity != null
                    && activeActivity.get() == activity) {
                activeActivity = null;
            }
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityCreated(Activity activity, android.os.Bundle savedInstanceState) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, android.os.Bundle outState) {
    }
}
