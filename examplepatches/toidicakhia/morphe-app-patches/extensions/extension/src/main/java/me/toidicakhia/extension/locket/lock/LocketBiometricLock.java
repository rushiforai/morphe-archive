/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles biometric lock for Locket.

package me.toidicakhia.extension.locket.lock;

import android.app.Activity;
import android.app.Application;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

public final class LocketBiometricLock {

    private static final Object TAG = new Object();
    private static final Object HINT_TAG = new Object();
    private static final String KEY_ALIAS = "LocketBiometricLockKey";
    private static final byte[] UNLOCK_PROOF_PLAINTEXT =
            "LocketBiometricLock.unlock".getBytes(StandardCharsets.UTF_8);
    private static final int ERROR_NO_BIOMETRICS = 11;
    private static final int ERROR_HW_NOT_PRESENT = 12;
    private static final int ERROR_NO_DEVICE_CREDENTIAL = 14;
    private static final LockState lockState = new LockState();
    private static boolean callbacksRegistered;
    private static volatile WeakReference<Activity> lockedActivity;

    private LocketBiometricLock() {
    }

    static final class LockState {
        private int startedCount;
        private boolean unlocked;
        private boolean locked;
        private long lastBackgroundAtMs;

        synchronized void onActivityStarted() {
            startedCount++;
        }

        synchronized void onActivityStopped(long nowElapsedMs) {
            if (startedCount > 0) {
                startedCount--;
            }
            if (startedCount == 0 && unlocked && !locked) {
                lastBackgroundAtMs = nowElapsedMs;
            }
        }

        synchronized void onLockShown() {
            locked = true;
        }

        synchronized void onUnlocked(long nowElapsedMs) {
            unlocked = true;
            locked = false;
            lastBackgroundAtMs = 0L;
        }

        synchronized boolean shouldLockOnResume(long nowElapsedMs, long timeoutMs) {
            if (locked || !unlocked) {
                return true;
            }
            if (lastBackgroundAtMs != 0L && nowElapsedMs - lastBackgroundAtMs > timeoutMs) {
                return true;
            }
            lastBackgroundAtMs = 0L;
            return false;
        }
    }

    static boolean shouldDisableLockOnError(int errorCode, int sdkInt) {
        if (errorCode == ERROR_HW_NOT_PRESENT) {
            return true;
        }
        if (sdkInt >= 30) {
            return errorCode == ERROR_NO_DEVICE_CREDENTIAL;
        }
        return errorCode == ERROR_NO_BIOMETRICS;
    }

    public static void apply(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 28) {
            return;
        }
        synchronized (LocketBiometricLock.class) {
            if (!callbacksRegistered) {
                Application application = activity.getApplication();
                if (application != null) {
                    callbacksRegistered = true;
                    application.registerActivityLifecycleCallbacks(
                            new Application.ActivityLifecycleCallbacks() {
                                @Override
                                public void onActivityResumed(Activity resumed) {
                                    lockIfTimedOut(resumed);
                                }

                                @Override
                                public void onActivityCreated(Activity a, Bundle b) {
                                }

                                @Override
                                public void onActivityStarted(Activity a) {
                                    lockState.onActivityStarted();
                                }

                                @Override
                                public void onActivityPaused(Activity a) {
                                }

                                @Override
                                public void onActivityStopped(Activity a) {
                                    lockState.onActivityStopped(SystemClock.elapsedRealtime());
                                }

                                @Override
                                public void onActivitySaveInstanceState(Activity a, Bundle b) {
                                }

                                @Override
                                public void onActivityDestroyed(Activity a) {
                                }
                            });
                }
            }
        }
        lockIfTimedOut(activity);
    }

    private static void lockIfTimedOut(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || !LocketSettings.isBiometricLockActive()) {
            return;
        }
        long timeoutMs = Math.max(0, LocketSettings.getBiometricTimeoutSec()) * 1000L;
        long now = SystemClock.elapsedRealtime();
        if (!lockState.shouldLockOnResume(now, timeoutMs)) {
            return;
        }
        if (lockedActivity != null && lockedActivity.get() == activity
                && findOverlay(activity) != null) {
            return;
        }
        showLock(activity);
    }

    private static View findOverlay(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return null;
        }
        View decor = activity.getWindow().getDecorView();
        return decor instanceof ViewGroup ? decor.findViewWithTag(TAG) : null;
    }

    private static void showLock(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        lockedActivity = new WeakReference<>(activity);
        lockState.onLockShown();
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()
                    || findOverlay(activity) != null
                    || !LocketSettings.isBiometricLockActive()) {
                return;
            }
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER);
            column.setBackgroundColor(0xFF000000);
            column.setClickable(true);
            float density = activity.getResources().getDisplayMetrics().density;
            column.setPadding((int) (32 * density), 0, (int) (32 * density), 0);

            TextView title = new TextView(activity);
            title.setText("Locket is locked");
            title.setTextColor(0xFFFFFFFF);
            title.setTextSize(22);
            title.setGravity(Gravity.CENTER);
            column.addView(title);

            TextView hint = new TextView(activity);
            hint.setTag(HINT_TAG);
            hint.setText("Unlock with fingerprint, face, or your device PIN.");
            hint.setTextColor(0xFFAAAAAA);
            hint.setTextSize(14);
            hint.setGravity(Gravity.CENTER);
            column.addView(hint);

            Button unlock = new Button(activity);
            unlock.setText("Unlock");
            unlock.setOnClickListener(view -> prompt(activity));
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            buttonParams.topMargin = (int) (24 * density);
            column.addView(unlock, buttonParams);

            FrameLayout overlay = new FrameLayout(activity);
            overlay.setTag(TAG);
            overlay.setClickable(true);
            overlay.setFocusable(true);
            overlay.setFocusableInTouchMode(true);
            overlay.addView(column, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            decor.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            overlay.requestFocus();
            LocketLogger.d("LocketBiometricLock", "Lock screen shown");
            prompt(activity);
        });
    }

    private static void updateHint(Activity activity, String message) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            View overlay = findOverlay(activity);
            if (overlay != null) {
                View hintView = overlay.findViewWithTag(HINT_TAG);
                if (hintView instanceof TextView) {
                    ((TextView) hintView).setText(message);
                }
            }
        });
    }

    private static void unlock(Activity activity) {
        lockState.onUnlocked(SystemClock.elapsedRealtime());
        lockedActivity = null;
        View overlay = findOverlay(activity);
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
        LocketLogger.d("LocketBiometricLock", "Unlocked");
    }

    private static void prompt(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 28
                || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                .setTitle("Unlock Locket")
                .setSubtitle("Use fingerprint, face, or device PIN");
        boolean hasStrongBiometric = true;
        if (Build.VERSION.SDK_INT >= 30) {
            BiometricManager biometricManager =
                    activity.getSystemService(BiometricManager.class);
            if (biometricManager != null) {
                int canAuth = biometricManager.canAuthenticate(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                    if (canAuth == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE
                            || canAuth == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                        LocketLogger.w("LocketBiometricLock",
                                "No strong biometric or device credential available (status "
                                        + canAuth + "); disabling biometric lock");
                        LocketSettings.setBiometricLockEnabled(activity, false);
                        activity.runOnUiThread(() -> unlock(activity));
                    } else {
                        LocketLogger.w("LocketBiometricLock",
                                "Authenticator temporarily unavailable (status "
                                        + canAuth + "); keeping lock screen active");
                        updateHint(activity,
                                "Authentication temporarily unavailable. Tap Unlock to retry.");
                    }
                    return;
                }
                hasStrongBiometric = biometricManager.canAuthenticate(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        == BiometricManager.BIOMETRIC_SUCCESS;
            } else {
                hasStrongBiometric = false;
            }
            int allowedAuthenticators = hasStrongBiometric
                    ? (BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    : BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            builder.setAllowedAuthenticators(allowedAuthenticators);
        } else {
            builder.setNegativeButton("Cancel", activity.getMainExecutor(),
                    (executor, click) -> {
                    });
        }

        if (Build.VERSION.SDK_INT >= 30 && !hasStrongBiometric) {
            try {
                builder.build().authenticate(
                        new CancellationSignal(),
                        activity.getMainExecutor(),
                        createAuthCallback(activity, false));
            } catch (Throwable error) {
                LocketLogger.e("LocketBiometricLock", "Device credential prompt failed to start", error);
                updateHint(activity, "Could not start authentication. Tap Unlock to retry.");
            }
            return;
        }

        Cipher cipher;
        try {
            cipher = createAuthCipher(hasStrongBiometric);
        } catch (Exception e) {
            LocketLogger.w("LocketBiometricLock", "Cipher setup failed: " + e);
            updateHint(activity, "Authentication setup failed. Tap Unlock to retry.");
            return;
        }

        try {
            builder.build().authenticate(new BiometricPrompt.CryptoObject(cipher),
                    new CancellationSignal(),
                    activity.getMainExecutor(),
                    createAuthCallback(activity, true));
        } catch (Throwable error) {
            LocketLogger.e("LocketBiometricLock", "Biometric prompt failed to start", error);
            updateHint(activity, "Could not start authentication. Tap Unlock to retry.");
        }
    }

    private static BiometricPrompt.AuthenticationCallback createAuthCallback(
            Activity activity, boolean requireCryptoProof) {
        return new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(
                    BiometricPrompt.AuthenticationResult result) {
                if (!requireCryptoProof) {
                    activity.runOnUiThread(() -> unlock(activity));
                    return;
                }
                try {
                    if (result == null || result.getCryptoObject() == null
                            || result.getCryptoObject().getCipher() == null) {
                        LocketLogger.w("LocketBiometricLock",
                                "Auth succeeded without a crypto object; not unlocking");
                        updateHint(activity, "Verification failed. Tap Unlock to retry.");
                        return;
                    }

                    byte[] proof = result.getCryptoObject().getCipher()
                            .doFinal(UNLOCK_PROOF_PLAINTEXT);
                    if (proof != null && proof.length > 0) {
                        activity.runOnUiThread(() -> unlock(activity));
                    } else {
                        LocketLogger.w("LocketBiometricLock",
                                "Empty cipher proof; not unlocking");
                        updateHint(activity, "Verification failed. Tap Unlock to retry.");
                    }
                } catch (Exception e) {
                    if (e instanceof KeyPermanentlyInvalidatedException) {
                        LocketLogger.w("LocketBiometricLock", "Auth key invalidated: " + e);
                        deleteKeyQuietly();
                        activity.runOnUiThread(() -> prompt(activity));
                    } else {
                        LocketLogger.w("LocketBiometricLock", "Cipher proof failed: " + e);
                        updateHint(activity, "Verification failed. Tap Unlock to retry.");
                    }
                }
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                LocketLogger.w("LocketBiometricLock",
                        "Auth error " + errorCode + ": " + errString);
                if (shouldDisableLockOnError(errorCode, Build.VERSION.SDK_INT)) {
                    LocketSettings.setBiometricLockEnabled(activity, false);
                    activity.runOnUiThread(() -> unlock(activity));
                } else {
                    String message = (errString != null && errString.length() > 0)
                            ? errString + " Tap Unlock to retry."
                            : "Authentication failed. Tap Unlock to retry.";
                    updateHint(activity, message);
                }
            }
        };
    }

    private static Cipher createAuthCipher(boolean hasStrongBiometric) throws Exception {
        Cipher cipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                + KeyProperties.BLOCK_MODE_GCM + "/"
                + KeyProperties.ENCRYPTION_PADDING_NONE);
        try {
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey(hasStrongBiometric));
        } catch (KeyPermanentlyInvalidatedException e) {
            deleteKeyQuietly();
            cipher.init(Cipher.ENCRYPT_MODE, generateKey(hasStrongBiometric));
        }
        return cipher;
    }

    private static SecretKey getOrCreateKey(boolean hasStrongBiometric) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        SecretKey key = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        return key != null ? key : generateKey(hasStrongBiometric);
    }

    private static SecretKey generateKey(boolean hasStrongBiometric) throws Exception {
        KeyGenParameterSpec.Builder spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true);
        if (hasStrongBiometric) {
            spec.setInvalidatedByBiometricEnrollment(true);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            int authType = hasStrongBiometric
                    ? (KeyProperties.AUTH_BIOMETRIC_STRONG
                            | KeyProperties.AUTH_DEVICE_CREDENTIAL)
                    : KeyProperties.AUTH_DEVICE_CREDENTIAL;
            spec.setUserAuthenticationParameters(0, authType);
        }
        KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(spec.build());
        return (SecretKey) generator.generateKey();
    }

    private static void deleteKeyQuietly() {
        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS);
            }
        } catch (Exception e) {
            LocketLogger.w("LocketBiometricLock", "Failed to delete auth key: " + e);
        }
    }
}
