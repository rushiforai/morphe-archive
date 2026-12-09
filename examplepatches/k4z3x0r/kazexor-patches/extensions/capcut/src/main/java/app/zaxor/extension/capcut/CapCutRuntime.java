// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutRuntime.java
// Java / Android API 26+ / Application lifecycle bootstrap, ActivityLifecycleCallbacks, Launcher Shortcut & Deep Link

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraSupportCenterDialog;

@SuppressWarnings("unused")
public final class CapCutRuntime {
    public static final String SHORTCUT_ID = "zaxor_capcut_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-capcut";
    public static final String DEEP_LINK_HOST = "settings";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static volatile WeakReference<Activity> topActivityRef = new WeakReference<>(null);
    private static volatile int startedActivities = 0;

    private CapCutRuntime() { }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INITIALIZED.compareAndSet(false, true)) return;
        CapCutSettings.init(app);
        CapCutSignature.init(app);
        CapCutLogger.init(app);
        CapCutProxyRouter.applyIfConfigured();
        CapCutAudioController.registerNoisyReceiver(app);
        CapCutDraftManager.ensureNoMediaGuards(app);
        app.registerComponentCallbacks(new ComponentCallbacks2() {
            @Override
            public void onTrimMemory(int level) {
                CapCutWaveVEngine.onApplicationTrimMemory(app, level);
            }

            @Override
            public void onConfigurationChanged(Configuration newConfig) { }

            @Override
            public void onLowMemory() {
                CapCutWaveVEngine.onApplicationTrimMemory(app, ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
            }
        });

        AuroraSupportCenterDialog.registerDiagnosticsProvider("CapCut X0R",
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return CapCutSettings.buildNonSensitiveFlagsSummary();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return CapCutLogger.getLastErrorSummary();
                    }
                });

        publishLauncherShortcut(app);
        try {
            android.util.Log.i("CapCutX0R", "Aurora v3.5 runtime attached (applied=" + CapCutSettings.getAppliedCount() + ")");
        } catch (Throwable ignored) { }

        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                topActivityRef = new WeakReference<>(activity);
                handleIncomingDeepLink(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                startedActivities++;
                topActivityRef = new WeakReference<>(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                topActivityRef = new WeakReference<>(activity);
                CapCutWindowController.applyToActivity(activity);
                if (CapCutWindowController.isEditorActivity(activity)) {
                    CapCutAudioController.onEnterEditor(activity);
                }
                handleIncomingDeepLink(activity, activity.getIntent());
                CapCutAppLock.enforceIfLocked(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                CapCutWaveVEngine.onActivityPaused(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                startedActivities = Math.max(0, startedActivities - 1);
                boolean changingConfigs = activity != null && activity.isChangingConfigurations();
                if (startedActivities == 0 && !changingConfigs) {
                    CapCutAudioController.onAppBackgrounded(app);
                    CapCutDraftManager.maybeAutoTrimCacheInBackground(app);
                    CapCutWaveVEngine.maybeEnforceThumbnailBudgetOnBg(app);
                    CapCutAppLock.lockNow();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

            @Override
            public void onActivityDestroyed(Activity activity) {
                AuroraComponents.dismissAllForActivity(activity);
                CapCutWindowController.onActivityDestroyed(activity);
            }
        });
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        handleIncomingDeepLink(activity, intent);
    }

    private static void handleIncomingDeepLink(Activity activity, Intent intent) {
        if (activity == null || intent == null) return;
        Uri data = intent.getData();
        if (data != null && DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())
                && DEEP_LINK_HOST.equalsIgnoreCase(data.getHost())) {
            intent.setData(null);
            android.view.Window win = activity.getWindow();
            android.view.View decor = win != null ? win.getDecorView() : null;
            if (decor != null) {
                decor.post(() -> openSettings(activity));
            } else {
                activity.runOnUiThread(() -> openSettings(activity));
            }
        }
    }

    public static void openSettings(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Runnable showHub = () -> {
            try {
                new CapCutSettingsDialog(activity).show();
            } catch (Throwable ignored) { }
        };
        if (CapCutAppLock.isLockEnabled() && !CapCutAppLock.isSessionUnlocked()) {
            CapCutAppLock.confirmSensitiveChange(activity, showHub);
        } else {
            showHub.run();
        }
    }

    public static void refreshActiveWindow() {
        Activity top = topActivityRef.get();
        if (top != null && !top.isFinishing() && !top.isDestroyed()) {
            top.runOnUiThread(() -> CapCutWindowController.applyToActivity(top));
        }
    }

    private static void publishLauncherShortcut(Application app) {
        if (Build.VERSION.SDK_INT < 25) return;
        Api25Shortcuts.publish(app);
    }

    private static final class Api25Shortcuts {
        static void publish(Application app) {
            try {
                ShortcutManager sm = app.getSystemService(ShortcutManager.class);
                if (sm == null) return;
                Intent intent = new Intent(app, CapCutSettingsActivity.class);
                intent.setAction(Intent.ACTION_VIEW);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ShortcutInfo info = new ShortcutInfo.Builder(app, SHORTCUT_ID)
                        .setShortLabel("CapCut X0R")
                        .setLongLabel("CapCut X0R Settings")
                        .setIcon(Icon.createWithResource(app, android.R.drawable.ic_menu_preferences))
                        .setIntent(intent)
                        .build();
                sm.setDynamicShortcuts(Collections.singletonList(info));
            } catch (Throwable ignored) { }
        }
    }
}
