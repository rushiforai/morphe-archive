// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderRuntime.java
// Java / Android API 26+ / Application & Activity lifecycle coordinator, Dynamic Shortcut, Deep-Link & Sensitive Clipboard

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.view.KeyEvent;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class TinderRuntime {

    public static final String SHORTCUT_ID = "zaxor_tinder_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-tinder";
    public static final String DEEP_LINK_HOST = "settings";
    public static final String EXTRA_OPEN_HUB = "zaxor_open_tinder_x0r_hub";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean PENDING_HUB_OPEN = new AtomicBoolean(false);
    private static final AtomicInteger STARTED_ACTIVITIES = new AtomicInteger(0);
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static volatile WeakReference<Activity> lastHostActivity = new WeakReference<>(null);

    private TinderRuntime() {
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INITIALIZED.compareAndSet(false, true)) return;
        TinderSettings.init(app);
        TinderSignature.init(app);
        TinderAppLock.init(app);
        TinderSwipeStats.init(app);
        TinderVaultStore.init(app);
        TinderWaveVController.init(app);
        TinderLogger.init(app);
        TinderProxyRouter.applyIfConfigured();

        if (TinderSettings.isFeatureActive(TinderPatchFeature.CRASH_HANDLER_LOGS)) {
            TinderLogger.installCrashHandler(app);
        }

        registerActivityLifecycleCallbacks(app);
        registerNoisyAudioReceiver(app);
        registerDynamicShortcut(app);

        TinderLogger.info("Tinder X0R initialized (version=" + BuildConfig.BUNDLE_VERSION
                + ", applied=" + TinderSettings.getAppliedCount()
                + ", safeMode=" + TinderLogger.isSafeModeActive()
                + ", pkg=" + app.getPackageName() + ")");
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        handleHubLaunchIntentIfPresent(activity, intent);
    }

    private static void handleHubLaunchIntentIfPresent(Activity activity, Intent intent) {
        if (intent == null || activity instanceof TinderSettingsActivity) return;
        boolean shouldOpen = intent.getBooleanExtra(EXTRA_OPEN_HUB, false);
        Uri data = intent.getData();
        if (!shouldOpen && data != null
                && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())
                && DEEP_LINK_HOST.equalsIgnoreCase(data.getHost())) {
            shouldOpen = true;
        }
        if (shouldOpen) {
            // Clear trigger so configuration changes don't re-open endlessly.
            intent.removeExtra(EXTRA_OPEN_HUB);
            if (data != null && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())) {
                intent.setData(null);
            }
            PENDING_HUB_OPEN.set(true);
            boolean isLaunchTrampoline = activity.getClass().getName().endsWith("LaunchActivity");
            long delayMs = isLaunchTrampoline ? 300L : 0L;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Activity target = topActivity.get();
                if (target == null || target.isFinishing() || target.isDestroyed() || target instanceof TinderSettingsActivity) {
                    target = activity;
                }
                if (target != null && !target.isFinishing() && !target.isDestroyed()
                        && !(target instanceof TinderSettingsActivity)
                        && PENDING_HUB_OPEN.compareAndSet(true, false)) {
                    Activity finalTarget = target;
                    TinderAppLock.runWhenUnlocked(finalTarget, () -> openSettingsHub(finalTarget));
                }
            }, delayMs);
        }
    }

    public static void openSettingsHub(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, TinderSettingsActivity.class);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable e) {
            TinderLogger.warn("Failed to open TinderSettingsActivity", e);
        }
    }

    public static Activity getTopHostActivity() {
        Activity a = lastHostActivity.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        Activity t = topActivity.get();
        return (t != null && !t.isFinishing() && !t.isDestroyed()) ? t : null;
    }

    public static void refreshActiveWindow() {
        Activity host = lastHostActivity.get();
        if (host != null && !host.isFinishing() && !host.isDestroyed()) {
            host.runOnUiThread(() -> TinderWindowController.applyToActivity(host));
        }
        Activity top = topActivity.get();
        if (top != null && top != host && !top.isFinishing() && !top.isDestroyed()) {
            top.runOnUiThread(() -> TinderWindowController.applyToActivity(top));
        }
    }

    /**
     * Copies sensitive data (JSON backup / redacted diagnostics) to clipboard with EXTRA_IS_SENSITIVE = true (API 24+).
     */
    public static boolean copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label != null ? label : "Tinder X0R", text);
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 33) {
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            }
            clip.getDescription().setExtras(extras);
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable e) {
            TinderLogger.warn("Clipboard write failed", e);
            return false;
        }
    }

    private static void registerActivityLifecycleCallbacks(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                TinderSettings.init(activity);
                TinderWindowController.applyToActivity(activity);
                handleHubLaunchIntentIfPresent(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                if (STARTED_ACTIVITIES.getAndIncrement() == 0) {
                    TinderAppLock.onAppForegrounded();
                }
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof TinderSettingsActivity)) {
                    lastHostActivity = new WeakReference<>(activity);
                }
                TinderWindowController.applyToActivity(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof TinderSettingsActivity)) {
                    lastHostActivity = new WeakReference<>(activity);
                }
                TinderWindowController.applyToActivity(activity);
                if (!(activity instanceof TinderSettingsActivity)) {
                    TinderWindowController.onMainActivityResumed(activity);
                    TinderAppLock.checkAndPromptIfLocked(activity);
                    if (!activity.getClass().getName().endsWith("LaunchActivity")
                            && PENDING_HUB_OPEN.compareAndSet(true, false)) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                TinderAppLock.runWhenUnlocked(activity, () -> openSettingsHub(activity));
                            }
                        });
                    }
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
                int remaining = STARTED_ACTIVITIES.decrementAndGet();
                if (remaining < 0) {
                    STARTED_ACTIVITIES.set(0);
                    remaining = 0;
                }
                if (remaining == 0 && !activity.isChangingConfigurations()) {
                    TinderAppLock.onAppBackgrounded();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                TinderAppLock.onActivityDestroyed(activity);
                TinderWaveVController.onActivityDestroyed(activity);
                if (topActivity.get() == activity) {
                    topActivity = new WeakReference<>(null);
                }
                if (lastHostActivity.get() == activity) {
                    lastHostActivity = new WeakReference<>(null);
                }
            }
        });
    }

    private static void registerNoisyAudioReceiver(Application app) {
        try {
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || !AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
                        return;
                    }
                    if (STARTED_ACTIVITIES.get() <= 0) return;
                    if (!TinderSettings.isFeatureActive(TinderPatchFeature.HEADPHONE_AUTOPAUSE)) return;
                    try {
                        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                        if (am != null && am.isMusicActive()) {
                            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
                            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
                            TinderHooks.recordHit(TinderPatchFeature.HEADPHONE_AUTOPAUSE.featureId);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            };
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                app.registerReceiver(receiver, filter);
            }
        } catch (Throwable e) {
            TinderLogger.warn("Headphone noisy receiver registration skipped", e);
        }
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
                    .setShortLabel("Tinder X0R")
                    .setLongLabel("Tinder X0R · " + TinderI18n.t("Control Hub", "Trung tâm điều khiển"))
                    .setIntent(launch);
            if (iconRes != 0) {
                b.setIcon(Icon.createWithResource(app, iconRes));
            }
            sm.addDynamicShortcuts(Collections.singletonList(b.build()));
        } catch (Throwable e) {
            TinderLogger.warn("Dynamic shortcut registration skipped", e);
        }
    }
}
