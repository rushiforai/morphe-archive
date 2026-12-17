/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 100% non-root Biometric & Device-Credential App Lock for Messenger X0R.
 *
 * <p>Uses Android API 29+ {@link BiometricPrompt} with {@code BIOMETRIC_STRONG |
 * DEVICE_CREDENTIAL} directly on any resumed Activity (zero extra Activity hops) and fails closed
 * behind an elevated, accessibility-isolated, key-intercepting {@code FLAG_SECURE} DecorView shield.
 * Immune to Master Pause and excluded from portable JSON backups.
 */
@SuppressWarnings("unused")
public final class MessengerAppLock {
    private static final String TAG_LOCK_SHIELD = "zaxor_messenger_app_lock_shield";
    private static final long DEFAULT_TIMEOUT_MS = 60_000L;
    private static final long PROMPT_STALE_MS = 30_000L;

    private static final Map<View, Integer> SAVED_A11Y = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Window, Boolean> APPLOCK_SECURE_WINDOWS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Object> BACK_INVOKED_CALLBACKS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Boolean> OWNED_RECENTS_GUARD = Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean locked = true;
    private static volatile boolean promptInFlight = false;
    private static volatile long promptStartedElapsedMs = 0L;
    private static volatile CancellationSignal activeCancellation;
    private static volatile WeakReference<Activity> promptHost = new WeakReference<>(null);
    private static volatile long backgroundSinceElapsedMs = 0L;
    private static int startedActivities = 0;

    private MessengerAppLock() {}

    /** Immune to Master Pause so pausing tweaks can never silently bypass biometric security. */
    public static boolean isLockEnabled() {
        return Build.VERSION.SDK_INT >= 29
                && MessengerSettings.isApplied(MessengerPatchFeature.MESSENGER_APP_LOCK)
                && MessengerSettings.getFeatureEnabled(MessengerPatchFeature.MESSENGER_APP_LOCK);
    }

    /** True whenever App Lock is actively holding a fail-closed lock state. */
    public static boolean isLocked() {
        return isLockEnabled() && locked;
    }

    /** True whenever App Lock requires FLAG_SECURE on this window (locked or Recents protection). */
    public static boolean requiresWindowSecure(Window window) {
        if (isLocked()) return true;
        return window != null && Boolean.TRUE.equals(APPLOCK_SECURE_WINDOWS.get(window));
    }

    /** Pure-JVM lock-state decision helper (unit-tested without Android runtime). */
    public static boolean shouldRequireUnlock(
            boolean enabled,
            boolean currentlyLocked,
            long backgroundSinceMs,
            long nowMs,
            long timeoutMs
    ) {
        if (!enabled) return false;
        if (currentlyLocked) return true;
        if (backgroundSinceMs <= 0L) return false;
        long elapsed = nowMs - backgroundSinceMs;
        if (elapsed < 0L) return true;
        return elapsed >= Math.max(0L, timeoutMs);
    }

    /** Fail-closed lock check evaluating any pending background timeout before onActivityStarted() runs. */
    public static synchronized boolean isLockedOrTimedOut() {
        if (!isLockEnabled()) return false;
        if (!locked && startedActivities == 0 && backgroundSinceElapsedMs > 0L) {
            if (shouldRequireUnlock(true, false, backgroundSinceElapsedMs,
                    SystemClock.elapsedRealtime(), DEFAULT_TIMEOUT_MS)) {
                locked = true;
                backgroundSinceElapsedMs = 0L;
            }
        }
        return locked;
    }

    /**
     * Applies pre-mount window protection for MessengerSettingsActivity while tracking AppLock
     * ownership in APPLOCK_SECURE_WINDOWS so FLAG_SECURE is cleanly released after unlock when
     * SECURE_CHAT is not active.
     */
    public static void applyPreMountSecurity(Activity activity) {
        if (activity == null) return;
        boolean lockNeeded = isLockedOrTimedOut() || isLockEnabled();
        boolean secureChat = MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT);
        if (!lockNeeded && !secureChat) return;
        try {
            Window w = activity.getWindow();
            if (w != null) {
                if (!secureChat && (w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                    APPLOCK_SECURE_WINDOWS.put(w, Boolean.TRUE);
                }
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if (Build.VERSION.SDK_INT >= 33) {
                activity.setRecentsScreenshotEnabled(false);
                OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityStarted(Activity activity) {
        boolean shouldAttach;
        synchronized (MessengerAppLock.class) {
            if (startedActivities == 0 && backgroundSinceElapsedMs > 0L) {
                if (shouldRequireUnlock(isLockEnabled(), locked, backgroundSinceElapsedMs,
                        SystemClock.elapsedRealtime(), DEFAULT_TIMEOUT_MS)) {
                    locked = true;
                }
                backgroundSinceElapsedMs = 0L;
            }
            startedActivities++;
            shouldAttach = isLocked();
        }
        if (shouldAttach && activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            attachShield(activity);
        }
    }

    /** Protects Recents thumbnail snapshots BEFORE onActivityStopped fires. */
    public static void onActivityPaused(Activity activity) {
        if (activity == null || !isLockEnabled()) return;
        try {
            Window w = activity.getWindow();
            if (w != null) {
                if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                    APPLOCK_SECURE_WINDOWS.put(w, Boolean.TRUE);
                }
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if (Build.VERSION.SDK_INT >= 33) {
                activity.setRecentsScreenshotEnabled(false);
                OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
            }
        } catch (Throwable ignored) {}
    }

    public static synchronized void onActivityStopped(Activity activity) {
        startedActivities = Math.max(0, startedActivities - 1);
        if (activity != null && activity.isChangingConfigurations()) {
            return;
        }
        if (startedActivities == 0) {
            backgroundSinceElapsedMs = SystemClock.elapsedRealtime();
            cancelPendingPrompt();
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity != null) {
            unregisterPredictiveBackGuard(activity);
            OWNED_RECENTS_GUARD.remove(activity);
            synchronized (MessengerAppLock.class) {
                if (activity == promptHost.get()) {
                    cancelPendingPrompt();
                }
            }
        }
    }

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled()) {
            removeShield(activity);
            return;
        }
        if (isLockedOrTimedOut()) {
            MessengerSettingsDialog.dismissForActivity(activity);
            if (activity instanceof MessengerSettingsActivity) {
                ((MessengerSettingsActivity) activity).onDismissedWhileLocked();
            }
            attachShield(activity);
            boolean stale = promptInFlight && (SystemClock.elapsedRealtime() - promptStartedElapsedMs) > PROMPT_STALE_MS;
            boolean wrongHost = promptInFlight && promptHost.get() != activity;
            if (!promptInFlight || stale || wrongHost) {
                if (stale || wrongHost) cancelPendingPrompt();
                triggerBiometricPrompt(activity);
            }
        } else {
            removeShield(activity);
            MessengerRuntime.applyActivityPolicies(activity);
        }
    }

    /**
     * Requires live biometric / device-PIN confirmation before disabling App Lock or resetting defaults.
     */
    public static void confirmSensitiveChange(
            final Activity activity,
            final Runnable onConfirmed,
            final Runnable onCancelled
    ) {
        if (!isLockEnabled()) {
            if (onConfirmed != null) onConfirmed.run();
            return;
        }
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onCancelled != null) onCancelled.run();
            return;
        }
        if (!app.zaxor.aurora.AuroraDeviceAuth.deviceSecure(activity)) {
            if (onCancelled != null) onCancelled.run();
            return;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            if (BiometricApi29.confirmSensitiveChange(activity, onConfirmed, onCancelled)) {
                return;
            }
        }
        if (onCancelled != null) onCancelled.run();
    }

    /**
     * Isolated API 29+ {@link BiometricPrompt} bridge so API 26–28 ART never resolves
     * {@code android.hardware.biometrics.*} during class verification of {@link MessengerAppLock}.
     */
    private static final class BiometricApi29 {
        private BiometricApi29() {}

        @SuppressWarnings("deprecation")
        private static void configureAuthenticators(BiometricPrompt.Builder builder) {
            if (Build.VERSION.SDK_INT >= 30) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                builder.setDeviceCredentialAllowed(true);
            }
        }

        static boolean confirmSensitiveChange(
                final Activity activity,
                final Runnable onConfirmed,
                final Runnable onCancelled
        ) {
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle(MessengerI18n.t("Xác nhận thay đổi bảo mật", "Confirm security change"))
                        .setSubtitle(MessengerI18n.t(
                                "Xác thực vân tay, khuôn mặt hoặc mã PIN để tiếp tục",
                                "Authenticate with biometrics or device PIN to continue"));
                configureAuthenticators(builder);
                CancellationSignal cs = new CancellationSignal();
                builder.build().authenticate(cs, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        if (result != null && !activity.isFinishing() && !activity.isDestroyed()
                                && app.zaxor.aurora.AuroraDeviceAuth.deviceSecure(activity)) {
                            if (onConfirmed != null) onConfirmed.run();
                        } else if (onCancelled != null) onCancelled.run();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        if (onCancelled != null) onCancelled.run();
                    }
                });
                return true;
            } catch (Throwable t) {
                MessengerLogger.w("confirmSensitiveChange failed: " + t.getMessage());
                return false;
            }
        }

        static void authenticateUnlock(final Activity activity, final CancellationSignal cs) {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(MessengerI18n.t("Mở khóa Messenger Aurora", "Unlock Messenger Aurora"))
                    .setSubtitle(MessengerI18n.t("Xác thực sinh trắc học hoặc mã PIN", "Use biometrics or device PIN"));
            configureAuthenticators(builder);
            builder.build().authenticate(cs, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    synchronized (MessengerAppLock.class) {
                        if (activeCancellation != cs) return;
                        promptInFlight = false;
                        promptStartedElapsedMs = 0L;
                        activeCancellation = null;
                        promptHost = new WeakReference<>(null);
                    }
                    if (result == null || activity.isFinishing() || activity.isDestroyed()
                            || !app.zaxor.aurora.AuroraDeviceAuth.deviceSecure(activity)) return;
                    locked = false;
                    removeShield(activity);
                    MessengerRuntime.applyActivityPolicies(activity);
                    MessengerSettingsActivity.onAppLockUnlocked(activity);
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    synchronized (MessengerAppLock.class) {
                        if (activeCancellation != cs) return;
                        promptInFlight = false;
                        promptStartedElapsedMs = 0L;
                        activeCancellation = null;
                        promptHost = new WeakReference<>(null);
                    }
                }

                @Override
                public void onAuthenticationFailed() {
                    // Keep shield locked until valid credential succeeds.
                }
            });
        }
    }

    private static synchronized void cancelPendingPrompt() {
        promptInFlight = false;
        promptStartedElapsedMs = 0L;
        CancellationSignal cs = activeCancellation;
        activeCancellation = null;
        promptHost = new WeakReference<>(null);
        if (cs != null) {
            try { cs.cancel(); } catch (Throwable ignored) {}
        }
    }

    private static void attachShield(final Activity activity) {
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                APPLOCK_SECURE_WINDOWS.put(w, Boolean.TRUE);
            }
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;

            // Hide all underlying sibling views from Accessibility Services & TalkBack while locked
            for (int i = 0; i < root.getChildCount(); i++) {
                View child = root.getChildAt(i);
                if (child == null || TAG_LOCK_SHIELD.equals(child.getTag())) continue;
                if (!SAVED_A11Y.containsKey(child)) {
                    SAVED_A11Y.put(child, child.getImportantForAccessibility());
                }
                child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            }

            View existing = root.findViewWithTag(TAG_LOCK_SHIELD);
            if (existing != null) {
                existing.bringToFront();
                existing.requestFocus();
                registerPredictiveBackGuard(activity);
                return;
            }

            float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout shield = new LinearLayout(activity) {
                @Override
                public boolean dispatchKeyEvent(KeyEvent event) {
                    if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                        if (event.getAction() == KeyEvent.ACTION_UP && !activity.isFinishing() && !activity.isDestroyed()) {
                            activity.moveTaskToBack(true);
                        }
                        return true;
                    }
                    return super.dispatchKeyEvent(event);
                }
            };
            shield.setTag(TAG_LOCK_SHIELD);
            shield.setOrientation(LinearLayout.VERTICAL);
            shield.setGravity(Gravity.CENTER);
            shield.setBackgroundColor(0xFF0A0A0C);
            shield.setElevation(32f * d);
            shield.setClickable(true);
            shield.setFocusable(true);
            shield.setFocusableInTouchMode(true);
            shield.setPadding(Math.round(28 * d), Math.round(28 * d), Math.round(28 * d), Math.round(28 * d));
            shield.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK && event != null && event.getAction() == KeyEvent.ACTION_UP) {
                    activity.moveTaskToBack(true);
                    return true;
                }
                return keyCode == KeyEvent.KEYCODE_BACK;
            });

            TextView badge = new TextView(activity);
            badge.setText(MessengerI18n.t("ĐÃ KHÓA", "LOCKED"));
            badge.setTextColor(0xFF60A5FA);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setGravity(Gravity.CENTER);
            shield.addView(badge);

            TextView title = new TextView(activity);
            title.setText(MessengerI18n.t("Messenger Aurora đang khóa", "Messenger Aurora Locked"));
            title.setTextColor(0xFFFFFFFF);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(-2, -2);
            tLp.topMargin = Math.round(8 * d);
            shield.addView(title, tLp);

            TextView sub = new TextView(activity);
            sub.setText(MessengerI18n.t(
                    "Xác thực vân tay, khuôn mặt hoặc mã PIN để tiếp tục.",
                    "Authenticate with biometrics or device PIN to continue."));
            sub.setTextColor(0xFF9CA3AF);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            sub.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(-2, -2);
            sLp.topMargin = Math.round(8 * d);
            shield.addView(sub, sLp);

            Button unlockBtn = new Button(activity);
            unlockBtn.setText(MessengerI18n.t("Mở khóa ngay", "Unlock now"));
            unlockBtn.setAllCaps(false);
            unlockBtn.setTextColor(0xFFFFFFFF);
            unlockBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
            unlockBtn.setPadding(Math.round(28 * d), Math.round(12 * d), Math.round(28 * d), Math.round(12 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF0A66FF);
            bg.setCornerRadius(24 * d);
            unlockBtn.setBackground(bg);
            unlockBtn.setOnClickListener(v -> triggerBiometricPrompt(activity));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-2, -2);
            bLp.topMargin = Math.round(22 * d);
            shield.addView(unlockBtn, bLp);

            root.addView(shield, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            shield.bringToFront();
            shield.requestFocus();
            registerPredictiveBackGuard(activity);
        } catch (Throwable t) {
            MessengerLogger.w("attachShield error: " + t.getMessage());
        }
    }

    static java.lang.reflect.InvocationHandler createBackGuardHandler(final WeakReference<Activity> hostRef) {
        return (proxy, method, args) -> {
            String name = method.getName();
            if ("onBackInvoked".equals(name)) {
                Activity a = hostRef != null ? hostRef.get() : null;
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    try { a.moveTaskToBack(true); } catch (Throwable ignored) {}
                }
                return null;
            }
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
            if ("toString".equals(name)) return "MessengerPredictiveBackGuard";
            return null;
        };
    }

    private static void registerPredictiveBackGuard(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        if (BACK_INVOKED_CALLBACKS.containsKey(activity)) return;
        try {
            Class<?> cbClass = app.zaxor.aurora.AuroraReflectCache.findClass("android.window.OnBackInvokedCallback");
            if (cbClass == null) return;
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) return;
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbClass.getClassLoader(),
                    new Class<?>[]{cbClass},
                    createBackGuardHandler(new WeakReference<>(activity)));
            dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                    .invoke(dispatcher, 1000000, cb);
            BACK_INVOKED_CALLBACKS.put(activity, cb);
        } catch (Throwable ignored) {}
    }

    private static void unregisterPredictiveBackGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        Object cb = BACK_INVOKED_CALLBACKS.remove(activity);
        if (cb == null) return;
        try {
            Class<?> cbClass = app.zaxor.aurora.AuroraReflectCache.findClass("android.window.OnBackInvokedCallback");
            if (cbClass == null) return;
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher != null) {
                dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbClass).invoke(dispatcher, cb);
            }
        } catch (Throwable ignored) {}
    }

    private static void removeShield(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            boolean hadLockFlag = Boolean.TRUE.equals(APPLOCK_SECURE_WINDOWS.remove(w));
            if (hadLockFlag && !MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if (Build.VERSION.SDK_INT >= 33 && !isLockEnabled() && !MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)
                    && Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))) {
                activity.setRecentsScreenshotEnabled(true);
            }
            View decor = w.getDecorView();
            if (decor instanceof ViewGroup) {
                ViewGroup root = (ViewGroup) decor;
                View v = root.findViewWithTag(TAG_LOCK_SHIELD);
                if (v != null) root.removeView(v);
                for (int i = 0; i < root.getChildCount(); i++) {
                    View child = root.getChildAt(i);
                    if (child == null) continue;
                    Integer orig = SAVED_A11Y.remove(child);
                    if (orig != null) {
                        child.setImportantForAccessibility(orig);
                    }
                }
            }
            if (activity instanceof MessengerSettingsActivity) {
                ((MessengerSettingsActivity) activity).ensureMounted();
            }
        } catch (Throwable ignored) {}
    }

    private static void triggerBiometricPrompt(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!app.zaxor.aurora.AuroraDeviceAuth.deviceSecure(activity)) {
            Toast.makeText(activity, MessengerI18n.t(
                    "Hãy đặt khóa màn hình trong Cài đặt Android rồi thử lại.",
                    "Set a screen lock in Android Settings and retry."), Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                final CancellationSignal cs = new CancellationSignal();
                synchronized (MessengerAppLock.class) {
                    promptInFlight = true;
                    promptStartedElapsedMs = SystemClock.elapsedRealtime();
                    activeCancellation = cs;
                    promptHost = new WeakReference<>(activity);
                }
                BiometricApi29.authenticateUnlock(activity, cs);
            } catch (Throwable t) {
                cancelPendingPrompt();
                MessengerLogger.w("BiometricPrompt unavailable: " + t.getMessage());
            }
        }
    }

    static void clearTestState() {
        locked = true;
        promptInFlight = false;
        promptStartedElapsedMs = 0L;
        activeCancellation = null;
        promptHost = new WeakReference<>(null);
        backgroundSinceElapsedMs = 0L;
        startedActivities = 0;
        SAVED_A11Y.clear();
        APPLOCK_SECURE_WINDOWS.clear();
        BACK_INVOKED_CALLBACKS.clear();
        OWNED_RECENTS_GUARD.clear();
    }
}
