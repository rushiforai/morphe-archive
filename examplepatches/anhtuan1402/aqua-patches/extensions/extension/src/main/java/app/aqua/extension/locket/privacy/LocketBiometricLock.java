package app.aqua.extension.locket.privacy;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Simple non-root lock gate using Android's system Keyguard / Biometric credential prompt
 * when Biometric Lock is enabled in Aqua Settings.
 */
@SuppressWarnings("unused")
public final class LocketBiometricLock {

    private static final int REQUEST_CONFIRM_CREDENTIAL = 0xA901;
    private static volatile boolean unlockedForSession;
    private static volatile long lastPromptMs;

    private LocketBiometricLock() { }

    public static void onActivityResume(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!LocketSettings.isBiometricLockEnabled()) {
            unlockedForSession = true;
            return;
        }
        if (unlockedForSession) return;
        long now = System.currentTimeMillis();
        if (now - lastPromptMs < 1500L) return;
        lastPromptMs = now;

        KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null || !km.isDeviceSecure()) {
            unlockedForSession = true;
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            @SuppressWarnings("deprecation")
            Intent intent = km.createConfirmDeviceCredentialIntent("Mở khóa Locket", "Xác thực để tiếp tục");
            if (intent != null) {
                activity.startActivityForResult(intent, REQUEST_CONFIRM_CREDENTIAL);
                unlockedForSession = true;
            }
        }
    }

    public static void lockSession() {
        unlockedForSession = false;
    }
}
