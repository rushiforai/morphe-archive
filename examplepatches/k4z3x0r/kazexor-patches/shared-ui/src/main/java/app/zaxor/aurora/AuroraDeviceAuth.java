/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.widget.Toast;

/** Một yêu cầu đang hoạt động cho mỗi khóa ứng dụng. Chỉ gọi từ luồng giao diện. */
public final class AuroraDeviceAuth {
    private CancellationSignal current;

    public void cancel() {
        CancellationSignal previous = current;
        current = null;
        if (previous != null) previous.cancel();
    }

    public static boolean deviceSecure(Context context) {
        try {
            KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static boolean canEnable(Context context, boolean vi) {
        if (Build.VERSION.SDK_INT >= 29 && deviceSecure(context)) return true;
        Toast.makeText(context, vi ? "Cần Android 10 trở lên và khóa màn hình đã thiết lập."
                : "Requires Android 10 or later and a device screen lock.", Toast.LENGTH_LONG).show();
        return false;
    }

    public void request(Activity activity, String title, boolean vi, Runnable success) {
        if (current != null || Build.VERSION.SDK_INT < 29 || activity.isFinishing() || activity.isDestroyed()) return;
        if (!deviceSecure(activity)) {
            Toast.makeText(activity, vi ? "Hãy đặt khóa màn hình trong Cài đặt Android rồi thử lại."
                    : "Set a screen lock in Android Settings and retry.", Toast.LENGTH_LONG).show();
            return;
        }
        CancellationSignal signal = new CancellationSignal();
        current = signal;
        try {
            Api29.start(activity, title, signal, () -> {
                if (current != signal) return;
                current = null;
                if (!activity.isFinishing() && !activity.isDestroyed() && deviceSecure(activity)) success.run();
            }, () -> {
                if (current == signal) current = null;
            });
        } catch (RuntimeException unavailable) {
            if (current == signal) current = null;
        }
    }

    @TargetApi(29)
    private static final class Api29 {
        @SuppressWarnings("deprecation")
        static void start(Activity activity, String title, CancellationSignal signal, Runnable success, Runnable error) {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity).setTitle(title);
            if (Build.VERSION.SDK_INT >= 30) Api30.configure(builder);
            else builder.setDeviceCredentialAllowed(true);
            builder.build().authenticate(signal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (result != null) success.run();
                    else error.run();
                }

                @Override public void onAuthenticationError(int code, CharSequence message) {
                    error.run();
                }
            });
        }
    }

    @TargetApi(30)
    private static final class Api30 {
        static void configure(BiometricPrompt.Builder builder) {
            builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
        }
    }
}
