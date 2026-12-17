/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosRuntime.java
// Java / Android API 26+ / Application & Activity lifecycle coordinator, Dynamic Shortcut, Deep-Link & Sensitive Clipboard

package app.zaxor.extension.photos;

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
public final class PhotosRuntime {

    public static final String SHORTCUT_ID = "zaxor_photos_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-photos";
    public static final String DEEP_LINK_HOST = "settings";
    public static final String EXTRA_OPEN_HUB = "zaxor_open_photos_x0r_hub";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean PENDING_HUB_OPEN = new AtomicBoolean(false);
    private static final AtomicInteger STARTED_ACTIVITIES = new AtomicInteger(0);
    private static volatile WeakReference<Activity> topActivity = new WeakReference<>(null);
    private static volatile WeakReference<Activity> lastHostActivity = new WeakReference<>(null);

    private PhotosRuntime() {
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INITIALIZED.compareAndSet(false, true)) return;
        PhotosSettings.ensureBuildMetadataRegistered();
        PhotosSettings.init(app);
        PhotosAppLock.init(app);
        PhotosLogger.init(app);

        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.CRASH_HANDLER_LOGS)) {
            PhotosLogger.installCrashHandler(app);
        }

        String exoBridge = PhotosSettings.getBuildDefault("photos_exo_bridge");
        if (exoBridge != null && !exoBridge.isEmpty()) {
            String[] parts = exoBridge.split("\\|", -1);
            if (parts.length >= 4) {
                String pwrMethod = parts.length >= 5 && !parts[4].isEmpty() ? parts[4] : "setPlayWhenReady";
                PhotosVideoPlaybackController.configureExoBridge(parts[0], parts[1], parts[2], parts[3], pwrMethod);
            }
        }
        registerActivityLifecycleCallbacks(app);
        PhotosWaveVController.registerMemoryCallbacks(app);
        // Defer non-critical filesystem I/O (.nomedia) and ShortcutManager Binder IPC off cold startup
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try { PhotosWindowController.ensureNoMediaCacheShield(app); } catch (Throwable ignored) {}
            try { registerDynamicShortcut(app); } catch (Throwable ignored) {}
        }, 1500L);
        scheduleMicroGPhenotypeBootstrap(app);

        PhotosLogger.info("Photos Aurora initialized (version=" + BuildConfig.BUNDLE_VERSION
                + ", applied=" + PhotosSettings.getAppliedCount()
                + ", safeMode=" + PhotosLogger.isSafeModeActive()
                + ", pkg=" + app.getPackageName() + ")");
    }

    private static final String PREF_LAST_PHENOTYPE_SYNC_MS = "photos_last_phenotype_sync_ms";
    static final long PHENOTYPE_REFRESH_INTERVAL_MS = 24L * 60L * 60L * 1000L;

    /**
     * Pure helper for JVM unit tests & startup sync: returns {@code true} when Phenotype prefs
     * are empty OR more than 24 hours have elapsed since our last MicroG-RE sync nudge.
     */
    static boolean shouldTriggerPhenotypeBootstrap(boolean prefsEmpty, long lastSyncMs, long nowMs) {
        return shouldTriggerPhenotypeBootstrap(prefsEmpty, false, lastSyncMs, nowMs);
    }

    static boolean shouldTriggerPhenotypeBootstrap(
            boolean prefsEmpty,
            boolean mddGroupsEmpty,
            long lastSyncMs,
            long nowMs
    ) {
        if (prefsEmpty || mddGroupsEmpty) return true;
        if (lastSyncMs <= 0L) return true;
        long elapsed = nowMs - lastSyncMs;
        return elapsed < 0L || elapsed >= PHENOTYPE_REFRESH_INTERVAL_MS;
    }

    /**
     * When running under MicroG-RE (especially side-by-side Clone installs where MicroG-RE targets
     * broadcasts at the spoofed package name), nudge Photos' own PhenotypeUpdateBroadcastReceiver
     * shortly after cold start whenever the Phenotype store or MDD file-group store is empty or
     * stale (>= 24h) so Heterodyne flags and MDD configs stay populated automatically.
     */
    private static void scheduleMicroGPhenotypeBootstrap(Application app) {
        if (!PhotosSettings.isApplied(PhotosPatchFeature.GMSCORE_SUPPORT)) {
            return;
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                boolean empty = app.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE)
                        .getAll().isEmpty();
                boolean mddEmpty = app.getSharedPreferences("gms_icing_mdd_groups", Context.MODE_PRIVATE)
                        .getAll().isEmpty();
                android.content.SharedPreferences syncPrefs = app.getSharedPreferences(
                        "zaxor_photos_runtime_sync", Context.MODE_PRIVATE);
                long lastSync = syncPrefs.getLong(PREF_LAST_PHENOTYPE_SYNC_MS, 0L);
                long now = System.currentTimeMillis();
                if (shouldTriggerPhenotypeBootstrap(empty, mddEmpty, lastSync, now)) {
                    Intent update = new Intent("com.google.android.gms.phenotype.UPDATE");
                    update.setPackage(app.getPackageName());
                    update.putExtra("com.google.android.gms.phenotype.PACKAGE_NAME", "com.google.android.apps.photos");
                    app.sendBroadcast(update);
                    syncPrefs.edit().putLong(PREF_LAST_PHENOTYPE_SYNC_MS, now).apply();
                    PhotosLogger.info("Triggered MicroG-RE Phenotype flag sync bootstrap (empty=" + empty
                            + ", mddEmpty=" + mddEmpty + ")");
                }
            } catch (Throwable e) {
                PhotosLogger.warn("MicroG-RE Phenotype bootstrap broadcast failed", e);
            }
        }, 2500L);
    }

    public static void triggerPhenotypeAndMddSyncNow(Context ctx) {
        if (ctx == null) return;
        try {
            Context appCtx = ctx.getApplicationContext();
            if (appCtx == null) appCtx = ctx;
            Intent update = new Intent("com.google.android.gms.phenotype.UPDATE");
            update.setPackage(appCtx.getPackageName());
            update.putExtra("com.google.android.gms.phenotype.PACKAGE_NAME", "com.google.android.apps.photos");
            appCtx.sendBroadcast(update);
            PhotosHooks.recordHit("proactive_ai_prefetch");
            PhotosLogger.info("Triggered immediate Phenotype & MDD model sync broadcast");
        } catch (Throwable e) {
            PhotosLogger.warn("Immediate Phenotype/MDD sync broadcast failed", e);
        }
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        handleHubLaunchIntentIfPresent(activity, intent);
    }

    private static void handleHubLaunchIntentIfPresent(Activity activity, Intent intent) {
        if (intent == null || activity instanceof PhotosSettingsActivity) return;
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
                if (target == null || target.isFinishing() || target.isDestroyed() || target instanceof PhotosSettingsActivity) {
                    target = activity;
                }
                if (target != null && !target.isFinishing() && !target.isDestroyed()
                        && !(target instanceof PhotosSettingsActivity)
                        && PENDING_HUB_OPEN.compareAndSet(true, false)) {
                    Activity finalTarget = target;
                    PhotosAppLock.runWhenUnlocked(finalTarget, () -> openSettingsHub(finalTarget));
                }
            });
        }
    }

    public static void openSettingsHub(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, PhotosSettingsActivity.class);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable e) {
            // Root-mount installs (Magisk/KernelSU) may run against a cached stock AndroidManifest
            // that does not declare PhotosSettingsActivity (#206) — fall back directly to an inline dialog.
            PhotosLogger.warn("PhotosSettingsActivity unavailable (root-mount manifest cache) -> opening inline dialog", e);
            Activity host = (context instanceof Activity) ? (Activity) context : topActivity.get();
            if (host == null || host.isFinishing() || host.isDestroyed()) {
                host = lastHostActivity.get();
            }
            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                final Activity finalHost = host;
                finalHost.runOnUiThread(() -> {
                    try {
                        if (finalHost.isFinishing() || finalHost.isDestroyed()) return;
                        PhotosSettingsDialog dlg = new PhotosSettingsDialog(finalHost);
                        PhotosAppLock.secureDialog(dlg);
                        PhotosWindowController.applyNightDimmerToDialog(finalHost, dlg);
                        dlg.show();
                    } catch (Throwable inner) {
                        PhotosLogger.warn("Inline PhotosSettingsDialog fallback failed", inner);
                    }
                });
            }
        }
    }

    public static Activity getTopActivity() {
        return topActivity.get();
    }

    /** Returns true when HomeActivity main grid is foregrounded (and NOT viewing a photo/video in the embedded pager). */
    public static boolean isHomeGridForeground() {
        Activity top = topActivity.get();
        if (top == null || top.isFinishing() || top.isDestroyed()) return false;
        String name = top.getClass().getName();
        return (name.endsWith(".HomeActivity") || name.endsWith("HomeActivity"))
                && !PhotosWindowController.isEmbeddedPhotoViewerOpen();
    }

    public static void refreshActiveWindow() {
        Activity host = lastHostActivity.get();
        if (host != null && !host.isFinishing() && !host.isDestroyed()) {
            host.runOnUiThread(() -> PhotosWindowController.applyToActivity(host));
        }
        Activity top = topActivity.get();
        if (top != null && top != host && !top.isFinishing() && !top.isDestroyed()) {
            top.runOnUiThread(() -> PhotosWindowController.applyToActivity(top));
        }
    }

    public static boolean copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label != null ? label : "Photos Aurora", text);
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            if (Build.VERSION.SDK_INT >= 33) {
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            }
            clip.getDescription().setExtras(extras);
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("Clipboard write failed", e);
            return false;
        }
    }

    private static void registerActivityLifecycleCallbacks(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                PhotosSettings.init(activity);
                PhotosAppLock.applyRecentsShield(activity);
                handleHubLaunchIntentIfPresent(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                if (STARTED_ACTIVITIES.getAndIncrement() == 0) {
                    PhotosAppLock.onAppForegrounded();
                }
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof PhotosSettingsActivity)) {
                    lastHostActivity = new WeakReference<>(activity);
                }
                PhotosAppLock.applyRecentsShield(activity);
                if (PhotosAppLock.isCurrentlyLocked()) {
                    PhotosAppLock.showLockCover(activity);
                }
                PhotosWindowController.applyToActivity(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                topActivity = new WeakReference<>(activity);
                if (!(activity instanceof PhotosSettingsActivity)) {
                    lastHostActivity = new WeakReference<>(activity);
                }
                PhotosWindowController.applyToActivity(activity);
                if (!(activity instanceof PhotosSettingsActivity)) {
                    PhotosGeoCaptureGuardian.onAppResumed(activity);
                    PhotosAppLock.checkAndPromptIfLocked(activity);
                    if (PENDING_HUB_OPEN.compareAndSet(true, false)) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                PhotosAppLock.runWhenUnlocked(activity, () -> openSettingsHub(activity));
                            }
                        });
                    }
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                PhotosWindowController.onActivityPaused(activity);
                PhotosAppLock.applyRecentsShield(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                int remaining = STARTED_ACTIVITIES.decrementAndGet();
                if (remaining < 0) {
                    STARTED_ACTIVITIES.set(0);
                    remaining = 0;
                }
                if (remaining == 0 && !activity.isChangingConfigurations()) {
                    PhotosAppLock.onAppBackgrounded();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                PhotosAppLock.onActivityDestroyed(activity);
                PhotosWindowController.onActivityDestroyed(activity);
                if (topActivity.get() == activity) {
                    topActivity = new WeakReference<>(null);
                }
                if (lastHostActivity.get() == activity) {
                    lastHostActivity = new WeakReference<>(null);
                }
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
                    .setShortLabel("Photos Aurora")
                    .setLongLabel("Photos Aurora · " + PhotosI18n.t("Control Hub", "Trung tâm điều khiển"))
                    .setIntent(launch);
            if (iconRes != 0) {
                b.setIcon(Icon.createWithResource(app, iconRes));
            }
            sm.addDynamicShortcuts(Collections.singletonList(b.build()));
        } catch (Throwable e) {
            PhotosLogger.warn("Dynamic shortcut registration skipped", e);
        }
    }
}
