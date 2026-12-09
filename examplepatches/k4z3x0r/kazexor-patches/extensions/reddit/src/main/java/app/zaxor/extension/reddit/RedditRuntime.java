// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditRuntime.java
// Java / Android API 26+ / Lifecycle coordinator, Dynamic Shortcut, Deep-Link & Sensitive Clipboard for Reddit X0R

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class RedditRuntime {

    public static final String SHORTCUT_ID = "zaxor_reddit_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-reddit";
    public static final String DEEP_LINK_HOST = "settings";
    public static final String EXTRA_OPEN_HUB = "zaxor_open_reddit_x0r_hub";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static volatile WeakReference<Activity> lastHostActivity = new WeakReference<>(null);

    private RedditRuntime() {
    }

    private static boolean isIsolatedProcess() {
        try {
            return Build.VERSION.SDK_INT >= 28 && android.os.Process.isIsolated();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || isIsolatedProcess() || !INITIALIZED.compareAndSet(false, true)) return;
        try {
            RedditSettings.init(app);
            RedditLogger.init(app);
            RedditLogger.installCrashHandler(app);
            registerActivityLifecycleCallbacks(app);
            registerDynamicShortcut(app);
            RedditLogger.info("Reddit X0R initialized (version=" + BuildConfig.BUNDLE_VERSION
                    + ", applied=" + RedditSettings.getAppliedCount()
                    + ", safeMode=" + RedditLogger.isSafeModeActive()
                    + ", pkg=" + app.getPackageName() + ")");
        } catch (Throwable ignored) {
        }
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        handleHubLaunchIntentIfPresent(activity, intent);
    }

    private static void handleHubLaunchIntentIfPresent(Activity activity, Intent intent) {
        if (intent == null || activity instanceof RedditSettingsActivity) return;
        boolean shouldOpen = intent.getBooleanExtra(EXTRA_OPEN_HUB, false);
        Uri data = intent.getData();
        if (!shouldOpen && data != null
                && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())
                && DEEP_LINK_HOST.equalsIgnoreCase(data.getHost())) {
            shouldOpen = true;
        }
        if (shouldOpen) {
            intent.removeExtra(EXTRA_OPEN_HUB);
            if (data != null && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())) {
                intent.setData(null);
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    openSettingsHub(activity);
                }
            });
        }
    }

    public static void openSettingsHub(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, RedditSettingsActivity.class);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable e) {
            RedditLogger.warn("Failed to open RedditSettingsActivity", e);
        }
    }

    public static void refreshActiveWindow() {
        Activity host = lastHostActivity.get();
        if (host != null && !host.isFinishing() && !host.isDestroyed()) {
            host.runOnUiThread(() -> RedditWindowController.applyToActivity(host));
        }
        Activity top = topActivity.get();
        if (top != null && top != host && !top.isFinishing() && !top.isDestroyed()) {
            top.runOnUiThread(() -> RedditWindowController.applyToActivity(top));
        }
    }

    public static boolean copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label != null ? label : "Reddit X0R", text);
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 33) {
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            }
            clip.getDescription().setExtras(extras);
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void registerActivityLifecycleCallbacks(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                RedditSettings.init(activity);
                RedditWindowController.applyToActivity(activity);
                handleHubLaunchIntentIfPresent(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof RedditSettingsActivity)) lastHostActivity = new WeakReference<>(activity);
                RedditWindowController.applyToActivity(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof RedditSettingsActivity)) lastHostActivity = new WeakReference<>(activity);
                RedditWindowController.applyToActivity(activity);
            }

            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (topActivity.get() == activity) topActivity = new WeakReference<>(null);
                if (lastHostActivity.get() == activity) lastHostActivity = new WeakReference<>(null);
            }
        });
    }

    private static void registerDynamicShortcut(Application app) {
        try {
            ShortcutManager sm = app.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch == null) return;
            launch.setAction(Intent.ACTION_VIEW);
            launch.setData(Uri.parse(DEEP_LINK_SCHEME + "://" + DEEP_LINK_HOST));
            launch.putExtra(EXTRA_OPEN_HUB, true);
            launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            int iconRes = app.getApplicationInfo().icon;
            ShortcutInfo.Builder b = new ShortcutInfo.Builder(app, SHORTCUT_ID)
                    .setShortLabel("Reddit X0R")
                    .setLongLabel("Reddit X0R · " + RedditI18n.t("Control Hub", "Trung tâm điều khiển"))
                    .setIntent(launch);
            if (iconRes != 0) b.setIcon(Icon.createWithResource(app, iconRes));
            sm.addDynamicShortcuts(Collections.singletonList(b.build()));
        } catch (Throwable ignored) {
        }
    }
}
