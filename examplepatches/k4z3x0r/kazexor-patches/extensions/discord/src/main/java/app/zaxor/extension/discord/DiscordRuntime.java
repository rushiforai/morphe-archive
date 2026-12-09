// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordRuntime.java
// Java / Android API 26+ / Lifecycle coordinator, Dynamic Shortcut, Deep-Link & EXTRA_IS_SENSITIVE Clipboard

package app.zaxor.extension.discord;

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
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class DiscordRuntime {

    public static final String SHORTCUT_ID = "zaxor_discord_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-discord";
    public static final String DEEP_LINK_HOST = "settings";
    public static final String EXTRA_OPEN_HUB = "zaxor_open_discord_x0r_hub";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean PENDING_HUB_OPEN = new AtomicBoolean(false);
    private static final AtomicInteger STARTED_ACTIVITIES = new AtomicInteger(0);
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static volatile WeakReference<Activity> lastHostActivity = new WeakReference<>(null);

    private DiscordRuntime() {
    }

    public static void onAttachBaseContext(Context base) {
        if (base == null) return;
        DiscordSettings.registerBuildMetadata();
        DiscordSettings.init(base);
        DiscordLogger.init(base);
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INITIALIZED.compareAndSet(false, true)) return;
        DiscordSettings.registerBuildMetadata();
        DiscordSettings.init(app);
        DiscordNativeWaveO.init(app);
        DiscordAppLock.init(app);
        DiscordLogger.init(app);

        if (DiscordSettings.isFeatureActive(DiscordPatchFeature.CRASH_GUARD_CLEANER)) {
            DiscordLogger.installCrashHandler(app);
        }

        registerActivityLifecycleCallbacks(app);
        registerDynamicShortcut(app);

        DiscordLogger.info("Discord X0R initialized (version=" + BuildConfig.BUNDLE_VERSION
                + ", applied=" + DiscordSettings.getAppliedCount()
                + ", safeMode=" + DiscordLogger.isSafeModeActive()
                + ", pkg=" + app.getPackageName() + ")");
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity != null) handleHubLaunchIntentIfPresent(activity, intent);
    }

    public static Activity getTopActivity() {
        return topActivity.get();
    }

    public static void openHubFromBridge() {
        Activity a = lastHostActivity.get();
        if (a == null) a = topActivity.get();
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        final Activity target = a;
        new Handler(Looper.getMainLooper()).post(() ->
                DiscordAppLock.runWhenUnlocked(target, () -> openSettingsHub(target)));
    }

    private static void handleHubLaunchIntentIfPresent(Activity activity, Intent intent) {
        if (intent == null || activity instanceof DiscordSettingsActivity) return;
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
            PENDING_HUB_OPEN.set(true);
            new Handler(Looper.getMainLooper()).post(() -> {
                Activity target = topActivity.get();
                if (target == null || target.isFinishing() || target.isDestroyed() || target instanceof DiscordSettingsActivity) {
                    target = activity;
                }
                if (target != null && !target.isFinishing() && !target.isDestroyed()
                        && !(target instanceof DiscordSettingsActivity)
                        && PENDING_HUB_OPEN.compareAndSet(true, false)) {
                    final Activity finalTarget = target;
                    DiscordAppLock.runWhenUnlocked(finalTarget, () -> openSettingsHub(finalTarget));
                }
            });
        }
    }

    public static void openSettingsHub(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, DiscordSettingsActivity.class);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable e) {
            DiscordLogger.error("Failed to open DiscordSettingsActivity", e);
        }
    }

    public static void refreshActiveWindow() {
        Activity host = lastHostActivity.get();
        if (host != null && !host.isFinishing() && !host.isDestroyed()) {
            host.runOnUiThread(() -> {
                DiscordAppLock.applyRecentsShield(host);
                DiscordWindowController.applyToActivity(host);
            });
        }
        Activity top = topActivity.get();
        if (top != null && top != host && !top.isFinishing() && !top.isDestroyed()) {
            top.runOnUiThread(() -> {
                DiscordAppLock.applyRecentsShield(top);
                DiscordWindowController.applyToActivity(top);
            });
        }
    }

    public static boolean copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label != null ? label : "Discord X0R", text);
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 33) {
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            }
            clip.getDescription().setExtras(extras);
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable e) {
            DiscordLogger.error("Sensitive clipboard copy failed", e);
            return false;
        }
    }

    private static void registerActivityLifecycleCallbacks(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                DiscordSettings.init(activity);
                DiscordAppLock.applyRecentsShield(activity);
                handleHubLaunchIntentIfPresent(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                if (STARTED_ACTIVITIES.getAndIncrement() == 0) {
                    DiscordAppLock.onAppForegrounded();
                }
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof DiscordSettingsActivity)) {
                    lastHostActivity = new WeakReference<>(activity);
                }
                DiscordAppLock.applyRecentsShield(activity);
                if (DiscordAppLock.isCurrentlyLocked()) {
                    DiscordAppLock.showLockCover(activity);
                }
                DiscordWindowController.applyToActivity(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof DiscordSettingsActivity)) {
                    lastHostActivity = new WeakReference<>(activity);
                }
                DiscordWindowController.applyToActivity(activity);
                if (!(activity instanceof DiscordSettingsActivity)) {
                    DiscordAppLock.checkAndPromptIfLocked(activity);
                    if (PENDING_HUB_OPEN.compareAndSet(true, false)) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                DiscordAppLock.runWhenUnlocked(activity, () -> openSettingsHub(activity));
                            }
                        });
                    }
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                DiscordAppLock.applyRecentsShield(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                int remaining = STARTED_ACTIVITIES.decrementAndGet();
                if (remaining < 0) {
                    STARTED_ACTIVITIES.set(0);
                    remaining = 0;
                }
                if (remaining == 0 && !activity.isChangingConfigurations()) {
                    DiscordAppLock.onAppBackgrounded();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                DiscordAppLock.onActivityDestroyed(activity);
                DiscordWindowController.onActivityDestroyed(activity);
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
                    .setShortLabel("Discord X0R")
                    .setLongLabel("Discord X0R · " + DiscordI18n.t("Trung tâm điều khiển", "Control Hub"))
                    .setIntent(launch);
            if (iconRes != 0) b.setIcon(Icon.createWithResource(app, iconRes));
            sm.addDynamicShortcuts(Collections.singletonList(b.build()));
        } catch (Throwable e) {
            DiscordLogger.warn("Dynamic shortcut registration skipped");
        }
    }
}
