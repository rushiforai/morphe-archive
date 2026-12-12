/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ProtectedChatFreedom.java
// Java / Android API 26+ / Clean-room opt-in capture, screenshot, copy & forward freedom in protected chats

package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Clean-room opt-in ({@code default = false}) runtime controller for unlocking screenshots, screen
 * recording ({@code FLAG_SECURE} clearance on non-vault/non-passcode screens), copying, forwarding,
 * and media saving in protected chats. Strictly preserves {@code FLAG_SECURE} on passcode, PIN,
 * payment, and KazeXor Biometric Lock screens.
 */
public final class ProtectedChatFreedom {
    private static final String TAG = "ProtectedChatFreedom";
    private static volatile boolean installed;

    private ProtectedChatFreedom() { }

    /** Opt-in default-OFF toggle (honors Master Pause). */
    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.PROTECTED_CHAT_FREEDOM, false);
    }

    /** Hooked at entry of Zalo's chat-protection enforcement feature checks. */
    public static boolean shouldRelaxProtection() {
        Context context = ZaloEnv.appContext(Patch.PROTECTED_CHAT_FREEDOM);
        boolean active = isEnabled(context);
        if (active) Hits.protectedChatFreedom();
        return active;
    }

    /** Pure-JVM screen allowlist guard: never strips FLAG_SECURE from passcode/PIN/payment/auth screens. */
    public static boolean isSensitiveAuthActivityName(String className) {
        if (className == null || className.isEmpty()) return false;
        String lower = className.toLowerCase(Locale.ROOT);
        return lower.contains("passcode")
            || lower.contains("pincode")
            || lower.contains("lockscreen")
            || lower.contains("biometric")
            || lower.contains("zalopay")
            || lower.contains("payment")
            || lower.contains("bank")
            || lower.contains("verify")
            || lower.contains("auth");
    }

    /** Installed once from {@code MainApplication.attachBaseContext(Context)}. */
    public static void install(Context context) {
        if (installed || context == null) return;
        Application app = context instanceof Application
            ? (Application) context
            : (context.getApplicationContext() instanceof Application
                ? (Application) context.getApplicationContext() : null);
        if (app == null) return;
        synchronized (ProtectedChatFreedom.class) {
            if (installed) return;
            installed = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { relaxWindowSecureFlag(a); }
                @Override public void onActivityStarted(Activity a) { relaxWindowSecureFlag(a); }
                @Override public void onActivityResumed(Activity a) { relaxWindowSecureFlag(a); }
                @Override public void onActivityPaused(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        }
    }

    public static void relaxWindowSecureFlag(Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            if (!isEnabled(activity)) return;
            if (BiometricLock.isLockOverlayShowing()) return;
            if (isSensitiveAuthActivityName(activity.getClass().getName())) return;
            Window window = activity.getWindow();
            if (window == null) return;
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null && (lp.flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                Hits.protectedChatFreedom();
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.PROTECTED_CHAT_FREEDOM, TAG, "clear FLAG_SECURE failed", failure);
        }
    }
}
