package app.morphe.extension.shared.patches.privacy;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Fail-closed Biometric App Lock and FLAG_SECURE Recents Privacy Shield for Google Photos.
 */
public final class PrivacyShieldHelper {
    private static final String PREFS_NAME = "morphe_privacy_prefs";
    private static final String KEY_RECENTS_SHIELD = "recents_shield_enabled";
    private static final String KEY_APP_LOCK = "app_lock_enabled";
    private static final long LOCK_GRACE_MS = 30_000L;

    private static volatile long lastUnlockedElapsedMs = 0L;
    private static volatile long lastBackgroundedElapsedMs = 0L;
    private static final AtomicBoolean AUTH_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicBoolean CALLBACKS_REGISTERED = new AtomicBoolean(false);

    private PrivacyShieldHelper() {}

    public static void ensureLifecycleRegistered(Activity activity) {
        if (activity == null) return;
        syncWindowShield(activity);
        if (!CALLBACKS_REGISTERED.compareAndSet(false, true)) return;
        Application app = activity.getApplication();
        if (app == null) return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private int startedCount = 1; // HomeActivity is starting now

            @Override
            public void onActivityCreated(Activity a, Bundle savedInstanceState) {
                syncWindowShield(a);
            }

            @Override
            public void onActivityStarted(Activity a) {
                startedCount++;
            }

            @Override
            public void onActivityResumed(Activity a) {
                PrivacyShieldHelper.onHomeResumed(a);
            }

            @Override
            public void onActivityPaused(Activity a) {}

            @Override
            public void onActivityStopped(Activity a) {
                startedCount = Math.max(0, startedCount - 1);
                if (startedCount == 0 && !a.isChangingConfigurations()) {
                    PrivacyShieldHelper.onHomePaused();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity a) {}
        });
    }

    public static boolean isRecentsShieldEnabled(Context context) {
        if (!SharePrivacyHook.isPatchIncluded()) return false;
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return false;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_RECENTS_SHIELD, false);
    }

    public static void setRecentsShieldEnabled(Context context, boolean enabled) {
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_RECENTS_SHIELD, enabled)
                .apply();
    }

    public static boolean isAppLockEnabled(Context context) {
        if (!SharePrivacyHook.isPatchIncluded()) return false;
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return false;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_APP_LOCK, false);
    }

    public static void setAppLockEnabled(Context context, boolean enabled) {
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_APP_LOCK, enabled)
                .apply();
        if (enabled) {
            lastUnlockedElapsedMs = SystemClock.elapsedRealtime();
            lastBackgroundedElapsedMs = 0L;
        }
    }

    public static void syncWindowShield(Activity activity) {
        if (activity == null) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            if (isRecentsShieldEnabled(activity)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {}
    }

    public static void onHomeCreated(Activity activity) {
        syncWindowShield(activity);
    }

    public static void onHomePaused() {
        lastBackgroundedElapsedMs = SystemClock.elapsedRealtime();
    }

    public static void onHomeResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        syncWindowShield(activity);
        if (!isAppLockEnabled(activity)) return;

        long now = SystemClock.elapsedRealtime();
        boolean needsUnlock = lastUnlockedElapsedMs == 0L
                || (lastBackgroundedElapsedMs > 0L && (now - lastBackgroundedElapsedMs) >= LOCK_GRACE_MS);
        if (!needsUnlock) {
            lastBackgroundedElapsedMs = 0L;
            return;
        }
        if (!AUTH_IN_FLIGHT.compareAndSet(false, true)) return;
        promptUnlockFailClosed(activity);
    }

    private static void onUnlocked() {
        lastUnlockedElapsedMs = SystemClock.elapsedRealtime();
        lastBackgroundedElapsedMs = 0L;
        AUTH_IN_FLIGHT.set(false);
    }

    private static void onAuthRejected(Activity activity) {
        lastUnlockedElapsedMs = 0L;
        AUTH_IN_FLIGHT.set(false);
        try {
            if (activity != null && !activity.isFinishing()) {
                activity.moveTaskToBack(true);
            }
        } catch (Throwable ignored) {}
    }

    @SuppressLint("MissingPermission")
    private static void promptUnlockFailClosed(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && activity.checkSelfPermission("android.permission.USE_BIOMETRIC") == PackageManager.PERMISSION_GRANTED) {
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle("Unlock Google Photos")
                        .setSubtitle("Verify your identity to continue");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    builder.setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                } else {
                    builder.setNegativeButton("Cancel", activity.getMainExecutor(),
                            (dialog, which) -> onAuthRejected(activity));
                }
                BiometricPrompt prompt = builder.build();
                prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                onUnlocked();
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, CharSequence errString) {
                                onAuthRejected(activity);
                            }

                            @Override
                            public void onAuthenticationFailed() {
                                // Keep prompt open for retry; fail closed if user cancels/errors out.
                            }
                        });
                return;
            } catch (Throwable t) {
                Logger.printException(() -> "BiometricPrompt app lock unavailable; falling back to Keyguard", t);
            }
        }

        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && km.isKeyguardSecure()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    Intent credIntent = km.createConfirmDeviceCredentialIntent(
                            "Unlock Google Photos", "Verify screen lock to continue");
                    if (credIntent != null) {
                        onUnlocked(); // Granted once OS keyguard intent launches modal.
                        activity.startActivity(credIntent);
                        return;
                    }
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "KeyguardManager app lock check failed", t);
        }

        // Fail-closed: if neither strong biometric nor keyguard verification could be presented, block entry.
        Toast.makeText(activity, "Authentication unavailable on this device", Toast.LENGTH_SHORT).show();
        onAuthRejected(activity);
    }
}
