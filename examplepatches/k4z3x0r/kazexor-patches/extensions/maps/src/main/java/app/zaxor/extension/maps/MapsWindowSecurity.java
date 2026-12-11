/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import app.zaxor.aurora.AuroraComponents;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Process-wide lifecycle coordinator and single-source-of-truth FLAG_SECURE arbitrator
 * shared between MapsAppLock and MapsPrivacyShield.
 *
 * Eliminates FLAG_SECURE ownership races (per-Window bitmask) and ensures secondary
 * sensitive Activities (CustomizationActivity, YouActivity, TimelineActivity, ProxyActivity,
 * ElevenLabsActivity) are protected identically to MapsActivity without false in-app re-locks.
 */
public final class MapsWindowSecurity {
    public static final int OWNER_PRIVACY_SHIELD = 1;
    public static final int OWNER_APP_LOCK = 2;

    private static final Object MASK_LOCK = new Object();
    private static final Map<Window, Integer> SECURE_MASKS = new WeakHashMap<>();
    private static final Map<Window, Boolean> HOST_HAD_SECURE = new WeakHashMap<>();
    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);

    private static final Object LIFECYCLE_LOCK = new Object();
    private static int startedCount = 0;

    private MapsWindowSecurity() {}

    public static boolean isMainMapsActivity(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        return name.endsWith(".MapsActivity") || "com.google.android.maps.MapsActivity".equals(name);
    }

    /** Updates one owner bit on [window], adding or clearing FLAG_SECURE atomically on 0 <-> non-0 transitions. */
    public static void setFlagSecureOwner(Window window, int ownerBit, boolean active) {
        if (window == null) return;
        boolean applyAdd = false;
        boolean applyClear = false;
        boolean hostHadSecureNow = false;
        if (active) {
            try {
                WindowManager.LayoutParams attrs = window.getAttributes();
                hostHadSecureNow = attrs != null && (attrs.flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
            } catch (Throwable ignored) {}
        }
        synchronized (MASK_LOCK) {
            Integer prevObj = SECURE_MASKS.get(window);
            int prev = prevObj != null ? prevObj : 0;
            int next = active ? (prev | ownerBit) : (prev & ~ownerBit);
            if (next != 0) {
                if (prev == 0) {
                    HOST_HAD_SECURE.put(window, hostHadSecureNow);
                }
                SECURE_MASKS.put(window, next);
                applyAdd = true;
            } else {
                SECURE_MASKS.remove(window);
                Boolean hadHostSecure = HOST_HAD_SECURE.remove(window);
                if (prev != 0 && !Boolean.TRUE.equals(hadHostSecure)) {
                    applyClear = true;
                }
            }
        }
        try {
            if (applyAdd) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else if (applyClear) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {}
    }

    /** Returns true if any security owner currently requires FLAG_SECURE on [window] (or globally). */
    public static boolean isWindowSecure(Window window) {
        if (MapsAppLock.isLocked()) return true;
        if (ZaxorMapsPrefs.privacyShieldPatched()
                && ZaxorMapsPrefs.PRIVACY_SHIELD_MODE == MapsPrivacyShield.MODE_FULL_SHIELD) {
            return true;
        }
        if (window == null) return false;
        synchronized (MASK_LOCK) {
            Integer v = SECURE_MASKS.get(window);
            return v != null && v != 0;
        }
    }

    /** Applies FLAG_SECURE to a dialog window whenever the host window / App Lock / Privacy Shield requires it. */
    public static void secureDialog(Activity host, android.app.Dialog dialog) {
        if (dialog == null) return;
        try {
            Window dw = dialog.getWindow();
            if (dw == null) return;
            Window hw = host != null ? host.getWindow() : null;
            if (isWindowSecure(hw) || (host != null && MapsAppLock.isLockedOrUnauthenticated(host))) {
                dw.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {}
    }

    /** Dismisses sensitive floating AlertDialogs so they can never remain visible above MapsAppLock shield. */
    public static void dismissAllSensitiveDialogs() {
        MapsSosCard.dismissDialog();
        MapsQuickNotes.dismissDialogs();
        MapsLiveHud.dismissDialog();
        MapsCompassRadar.dismissDialog();
        MapsGpxImporter.dismissDialog();
        MapsWaveVController.dismissDialog();
    }

    /** Registers process-wide ActivityLifecycleCallbacks once during Application.attachBaseContext(). */
    public static void installLifecycle(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        Application app = appCtx instanceof Application
                ? (Application) appCtx
                : (ctx instanceof Application ? (Application) ctx : null);
        if (app == null || !INSTALLED.compareAndSet(false, true)) return;

        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override public void onActivityStarted(Activity activity) {
                synchronized (LIFECYCLE_LOCK) {
                    startedCount++;
                }
                MapsAppLock.onStart(activity);
            }

            @Override public void onActivityResumed(Activity activity) {
                MapsPrivacyShield.onResume(activity);
                MapsAppLock.onResume(activity);
                MapsWaveVController.onActivityResume(activity);
            }

            @Override public void onActivityPaused(Activity activity) {
                MapsPrivacyShield.onPause(activity);
                MapsAppLock.onPause(activity);
                if (MapsAppLock.isFeatureEnabled(activity) || isWindowSecure(activity != null ? activity.getWindow() : null)) {
                    dismissAllSensitiveDialogs();
                    AuroraComponents.dismissAllForActivity(activity);
                }
            }

            @Override public void onActivityStopped(Activity activity) {
                boolean becameBackground;
                synchronized (LIFECYCLE_LOCK) {
                    if (startedCount > 0) startedCount--;
                    becameBackground = (startedCount == 0);
                }
                if (becameBackground && !activity.isChangingConfigurations()) {
                    dismissAllSensitiveDialogs();
                    AuroraComponents.dismissAllForActivity(activity);
                    MapsAppLock.onProcessBackgrounded(activity);
                }
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override public void onActivityDestroyed(Activity activity) {
                MapsWaveVController.onActivityDestroyed(activity);
                MapsAppLock.onActivityDestroyed(activity);
            }
        });
    }

    static int getMaskForTest(Window window) {
        synchronized (MASK_LOCK) {
            Integer v = SECURE_MASKS.get(window);
            return v != null ? v : 0;
        }
    }

    static void resetMasksForTest() {
        synchronized (MASK_LOCK) {
            SECURE_MASKS.clear();
            HOST_HAD_SECURE.clear();
        }
    }
}
