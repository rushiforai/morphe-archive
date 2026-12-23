package app.template.extension.shared.settings;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

/**
 * Lifecycle controller installed by the generic Morphe menu provider. It publishes
 * the launcher shortcut lazily and attaches the Morphe "M" FAB:
 *
 *  - always on native settings activities (class name contains Settings/Preferences),
 *  - opportunistically on RN/JS settings screens when a visible "Settings" /
 *    "Preferences" text marker appears in the view tree.
 *
 * It never touches the extension's own activities and all failures are swallowed.
 */
public final class MorpheMenuController implements Application.ActivityLifecycleCallbacks {

    private static final long SCAN_INTERVAL_MS = 250;
    private static final String[] MARKERS = { "settings", "preferences", "preference" };

    private static boolean installed;
    private static boolean shortcutPublished;
    private static String targetActivityClass = HostMorpheSettingsActivity.class.getName();

    private static WeakReference<Activity> markerActivity;
    private static FrameLayout markerFab;
    private static ViewGroup markerRoot;
    private static Runnable markerTicker;
    private static int markerGeneration;
    private static long lastScan;
    private static boolean markerAlwaysVisible;

    public static synchronized void install(Context context, String targetClass) {
        if (context == null) return;
        Application application = resolveApplication(context);
        if (application == null) return;
        if (targetClass != null && !targetClass.isEmpty()) {
            targetActivityClass = targetClass;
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

    private static boolean isNativeSettingsActivity(Activity activity) {
        String name = activity.getClass().getName().toLowerCase(java.util.Locale.US);
        return name.contains("settings") || name.contains("preference");
    }

    /**
     * WebView/React-Native hosts that have no native settings layout to inject a
     * row into. Their main activity gets the FAB fallback as a visible entry point;
     * Ninja VPN is intentionally absent because its native settings sheet carries
     * a real "Morphe settings" row instead.
     */
    public static boolean isFallbackHostActivity(String className) {
        return "com.vmi.apneo.android.MainActivity".equals(className)
                || "com.shuowang.stamina.MainActivity".equals(className);
    }

    // Flutter renders the whole app into one FlutterView and only exposes its
    // semantics tree while an accessibility service is active, so the settings
    // route cannot be detected from the view/accessibility tree. Keep the FAB
    // reachable on every Flutter activity instead of shipping an inert menu.
    private static Boolean flutterHost;

    private static boolean isFlutterHost() {
        Boolean cached = flutterHost;
        if (cached != null) return cached;
        boolean detected = false;
        try {
            Class.forName("io.flutter.embedding.android.FlutterActivity");
            detected = true;
        } catch (Throwable ignored) {
        }
        flutterHost = detected;
        return detected;
    }

    @Override
    public void onActivityResumed(final Activity activity) {
        if (activity == null) return;
        try {
            final String className = activity.getClass().getName();
            if (className.startsWith("app.template.extension.")) return;
            publishShortcutOnce(activity);
            final int accent = MorpheTheme.fromHostTheme(activity).accent;
            if (isFallbackHostActivity(className)) {
                attachMarkerFab(activity, accent, true);
                return;
            }
            if (isNativeSettingsActivity(activity) || isFlutterHost()) {
                cleanupMarkerFab(activity);
                FrameLayout fab = MorpheFab.attach(activity, accent, targetActivityClass);
                return;
            }
            attachMarkerFab(activity, accent, false);
        } catch (Throwable ignored) {
        }
    }

    private static void attachMarkerFab(final Activity activity, final int accent,
                                        final boolean alwaysVisible) {
        final Activity current = markerActivity == null ? null : markerActivity.get();
        if (markerTicker == null || markerFab == null || current != activity) {
            cleanupMarkerFab(null);
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            markerActivity = ref;
            markerFab = MorpheFab.create(activity, accent, targetActivityClass);
            markerAlwaysVisible = alwaysVisible;
            markerFab.setVisibility(alwaysVisible ? View.VISIBLE : View.GONE);
            markerFab.setTag(MorpheFab.TAG + "_marker");
            markerRoot = null;
            final int generation = ++markerGeneration;
            markerTicker = new Runnable() {
                @Override
                public void run() {
                    if (generation != markerGeneration) return;
                    Activity a = ref.get();
                    if (a == null || a.isDestroyed() || a.isFinishing()) {
                        cleanupMarkerFab(a);
                        return;
                    }
                    reconcileMarkerFab(a);
                    if (!markerAlwaysVisible) {
                        syncMarkerFab(a);
                    } else if (markerFab != null) {
                        markerFab.setVisibility(View.VISIBLE);
                    }
                    try {
                        a.getWindow().getDecorView().postDelayed(this, 300);
                    } catch (Throwable ignored) {
                    }
                }
            };
            activity.getWindow().getDecorView().post(markerTicker);
        }
        if (alwaysVisible) markerAlwaysVisible = true;
        reconcileMarkerFab(activity);
        if (!markerAlwaysVisible) {
            syncMarkerFab(activity);
        } else if (markerFab != null) {
            markerFab.setVisibility(View.VISIBLE);
        }
    }

    private static void reconcileMarkerFab(final Activity activity) {
        try {
            if (markerFab == null) return;
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            if (content != markerRoot || markerFab.getParent() == null) {
                if (markerFab.getParent() instanceof ViewGroup) {
                    ((ViewGroup) markerFab.getParent()).removeView(markerFab);
                }
                markerRoot = content;
                content.addView(markerFab, MorpheFab.fabParams(activity));
                MorpheFab.applyInsets(activity, markerFab);
                markerFab.setVisibility(markerAlwaysVisible ? View.VISIBLE : View.GONE);
                if (content.getViewTreeObserver() != null) {
                    content.getViewTreeObserver().addOnGlobalLayoutListener(
                            new ViewTreeObserver.OnGlobalLayoutListener() {
                                @Override
                                public void onGlobalLayout() {
                                    if (markerAlwaysVisible) {
                                        if (markerFab != null) markerFab.setVisibility(View.VISIBLE);
                                    } else {
                                        syncMarkerFab(activity);
                                    }
                                }
                            });
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void syncMarkerFab(final Activity activity) {
        try {
            if (markerFab == null || markerRoot == null) return;
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastScan < SCAN_INTERVAL_MS) return;
            lastScan = now;
            boolean visible = hasSettingsMarker(markerRoot);
            // Sider's Compose screen reports its active route from the patched
            // root composition: keep the FAB off the home page and show it only
            // on the Profile/settings screen.
            if (!visible && isSiderHost(activity)
                    && app.template.extension.phaseai.sider.SiderHooks.settingsRouteVisible()) {
                visible = true;
            }
            // Custom-drawn hosts (e.g. Compose with R8-renamed platform views)
            // expose no native TextView children, so the title marker cannot be
            // scanned. Use the same always-visible fallback as Flutter rather
            // than leaving the settings entry unreachable, except Sider where the
            // profile marker above identifies the settings surface reliably.
            if (!visible && !isSiderHost(activity)
                    && !hasAnyTextView(markerRoot) && markerRoot.getChildCount() > 0) {
                visible = true;
            }
            markerFab.setVisibility(visible ? View.VISIBLE : View.GONE);
        } catch (Throwable ignored) {
        }
    }

    private static void cleanupMarkerFab(Activity keep) {
        try {
            Activity current = markerActivity == null ? null : markerActivity.get();
            if (current != null && current != keep && markerFab != null
                    && markerFab.getParent() instanceof ViewGroup) {
                ((ViewGroup) markerFab.getParent()).removeView(markerFab);
            }
        } catch (Throwable ignored) {
        }
        if (keep == null || (markerActivity != null && markerActivity.get() != keep)) {
            markerGeneration++;
            markerTicker = null;
            markerFab = null;
            markerRoot = null;
            markerActivity = null;
            markerAlwaysVisible = false;
        }
    }

    private static boolean hasAnyTextView(ViewGroup root) {
        if (root == null) return false;
        final ArrayDeque<View> queue = new ArrayDeque<>(128);
        queue.add(root);
        int visited = 0;
        while (!queue.isEmpty() && visited++ < 12_000) {
            View node = queue.poll();
            if (node == markerFab) continue;
            if (node instanceof TextView) return true;
            if (!(node instanceof ViewGroup)) continue;
            ViewGroup group = (ViewGroup) node;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child != null && child != markerFab) queue.add(child);
            }
        }
        return false;
    }

    private static boolean hasSettingsMarker(ViewGroup root) {
        if (root == null) return false;
        // Virtual accessibility trees (Compose / Flutter / custom hosts) have no
        // TextView children, but their AccessibilityNodeProvider can answer a text
        // lookup for the screen title (checked per view in hasVirtualMarker).
        final int budget = 30_000;
        ArrayDeque<View> queue = new ArrayDeque<>(512);
        queue.add(root);
        int visited = 0;
        while (!queue.isEmpty() && visited++ < budget) {
            View node = queue.poll();
            if (node != markerFab && hasVirtualMarker(node)) return true;
            if (!(node instanceof ViewGroup)) continue;
            ViewGroup group = (ViewGroup) node;
            if (group.getVisibility() != View.VISIBLE) continue;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child == markerFab) continue;
                CharSequence text = null;
                if (child instanceof TextView) {
                    text = ((TextView) child).getText();
                }
                if (text == null) text = child.getContentDescription();
                if (isMarkerText(text)) return true;
                if (child instanceof ViewGroup) queue.add(child);
            }
        }
        return false;
    }

    private static boolean isSiderHost(Activity activity) {
        return activity != null
                && "ai.sider.ChatGPT.android".equals(activity.getPackageName());
    }

    private static boolean hasVirtualMarker(View view) {
        return hasVirtualLabels(view, new String[] { "Settings", "Preferences", "App Settings" });
    }

    private static boolean hasVirtualLabels(View view, String[] labels) {
        try {
            android.view.accessibility.AccessibilityNodeProvider provider =
                    view.getAccessibilityNodeProvider();
            if (provider == null) return false;
            for (String label : labels) {
                java.util.List<android.view.accessibility.AccessibilityNodeInfo> nodes =
                        provider.findAccessibilityNodeInfosByText(
                                label, android.view.accessibility.AccessibilityNodeProvider.HOST_VIEW_ID);
                if (nodes != null && !nodes.isEmpty()) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static boolean isMarkerText(CharSequence text) {
        if (text == null) return false;
        String value = text.toString().trim().toLowerCase(java.util.Locale.US);
        if (value.isEmpty()) return false;
        for (String marker : MARKERS) {
            if (value.equals(marker)) return true;
            // Screen titles vary by app ("App Settings", "Capsule settings", ...).
            if (("settings".equals(marker) || "preferences".equals(marker))
                    && value.contains(marker)) return true;
        }
        return false;
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        try {
            Activity current = markerActivity == null ? null : markerActivity.get();
            if (current == activity) cleanupMarkerFab(null);
        } catch (Throwable ignored) {
        }
    }
}
