package app.template.extension.zalo.lock;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Device authentication for locked chats: the system {@link BiometricPrompt} (biometrics, with the
 * screen lock PIN / pattern / password as fallback). Zalo's minimum is Android 10, where
 * {@code setDeviceCredentialAllowed} makes the prompt accept the screen lock. Requests made while a prompt is
 * already showing wait for its result instead of opening a second prompt.
 */
public final class LockAuth {
    private LockAuth() { }

    private static final String TAG = "LockAuth";

    private static final class Waiter {
        final Runnable onSuccess;
        final Runnable onCancel;

        Waiter(Runnable onSuccess, Runnable onCancel) {
            this.onSuccess = onSuccess;
            this.onCancel = onCancel;
        }
    }

    /** Main thread only. */
    private static final List<Waiter> WAITING = new ArrayList<>();
    private static CancellationSignal signal;

    /** True when the device has a PIN, pattern, password or biometric lock; a lock cannot be enabled without one. */
    public static boolean isDeviceSecure(Context context) {
        try {
            KeyguardManager keyguard = context == null ? null : context.getSystemService(KeyguardManager.class);
            return keyguard != null && keyguard.isDeviceSecure();
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "device security state unavailable", failure);
            return false;
        }
    }

    /**
     * Asks the user to authenticate. Exactly one of the callbacks runs, on the main thread: {@code onSuccess}
     * after a successful authentication, {@code onCancel} on cancel, lockout, no secure lock or any failure.
     */
    public static void authenticate(Activity activity, String title, Runnable onSuccess, Runnable onCancel) {
        Waiter waiter = new Waiter(onSuccess, onCancel);
        try {
            if (activity == null || activity.isFinishing() || !isDeviceSecure(activity)
                    || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                NezumiLog.w(Patch.LOCK_CHATS, TAG, "authentication unavailable (no activity, no secure lock screen or Android < 10)");
                run(waiter.onCancel);
                return;
            }
            WAITING.add(waiter);
            if (WAITING.size() > 1) return;
            show(activity, title);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.LOCK_CHATS, TAG, "authentication prompt failed", failure);
            finish(false);
        }
    }

    // The only caller returns early below Android 10.
    @TargetApi(Build.VERSION_CODES.Q)
    private static void show(Activity activity, String title) {
        BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity).setTitle(title);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK
                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
        } else {
            builder.setDeviceCredentialAllowed(true);
        }
        signal = new CancellationSignal();
        builder.build().authenticate(signal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                finish(true);
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                finish(false);
            }
        });
    }

    private static void finish(boolean success) {
        signal = null;
        List<Waiter> waiters = new ArrayList<>(WAITING);
        WAITING.clear();
        for (Waiter waiter : waiters) run(success ? waiter.onSuccess : waiter.onCancel);
    }

    private static void run(Runnable callback) {
        if (callback == null) return;
        try {
            callback.run();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.LOCK_CHATS, TAG, "authentication callback failed", failure);
        }
    }
}
