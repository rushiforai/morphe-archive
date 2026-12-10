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
        PhotosSettings.registerBuildMetadata();
        PhotosSettings.init(app);
        PhotosAppLock.init(app);
        PhotosLogger.init(app);
        PhotosProxyRouter.applyIfConfigured();

        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.CRASH_HANDLER_LOGS)) {
            PhotosLogger.installCrashHandler(app);
        }

        registerActivityLifecycleCallbacks(app);
        registerNoisyAudioReceiver(app);
        PhotosWaveVController.registerMemoryCallbacks(app);
        PhotosWindowController.ensureNoMediaCacheShield(app);
        registerDynamicShortcut(app);

        PhotosLogger.info("Photos X0R initialized (version=" + BuildConfig.BUNDLE_VERSION
                + ", applied=" + PhotosSettings.getAppliedCount()
                + ", safeMode=" + PhotosLogger.isSafeModeActive()
                + ", pkg=" + app.getPackageName() + ")");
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
            PhotosLogger.warn("Failed to open PhotosSettingsActivity", e);
        }
    }

    public static Activity getTopActivity() {
        return topActivity.get();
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
            ClipData clip = ClipData.newPlainText(label != null ? label : "Photos X0R", text);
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
                    PhotosSessionGuard.onForegrounded(activity);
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
                    PhotosSessionGuard.onBackgrounded();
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

    private static void registerNoisyAudioReceiver(Application app) {
        try {
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || !AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
                        return;
                    }
                    if (STARTED_ACTIVITIES.get() <= 0) return;
                    if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HEADPHONE_AUTOPAUSE)) return;
                    try {
                        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                        if (am != null && am.isMusicActive()) {
                            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
                            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
                            PhotosHooks.recordHit("headphone_autopause");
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
            PhotosLogger.warn("Headphone noisy receiver registration skipped", e);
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
                    .setShortLabel("Photos X0R")
                    .setLongLabel("Photos X0R · " + PhotosI18n.t("Control Hub", "Trung tâm điều khiển"))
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
