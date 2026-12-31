/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailAppLock.java
// Java / Android API 26+ / Fail-closed Biometric / Device-Credential App Lock for Gmail X0R

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import app.zaxor.aurora.AuroraComponents;

@SuppressWarnings("unused")
public final class GmailAppLock {

    public static final int REQ_DEVICE_CREDENTIAL = 7811;
    public static final String EXTRA_LEGACY_UNLOCK_ONLY = "zaxor_gmail_legacy_unlock_only";
    private static final String TAG_LOCK_VEIL = "zaxor_gmail_lock_veil";

    private static volatile long lastUnlockedElapsedMs = -1L;
    private static volatile long lastBackgroundElapsedMs = -1L;
    private static final AtomicBoolean PROMPT_ACTIVE = new AtomicBoolean(false);
    private static final AtomicReference<CancellationSignal> ACTIVE_SIGNAL = new AtomicReference<>(null);
    private static volatile WeakReference<Activity> promptingActivityRef = new WeakReference<>(null);

    private GmailAppLock() {
    }

    /** Pure policy check: returns true if app lock is required based on elapsed background duration. */
    public static boolean shouldRequireUnlock(
            boolean featureActive,
            boolean deviceSecure,
            long lastUnlockedMs,
            long lastBackgroundMs,
            long nowMs,
            int graceSeconds
    ) {
        if (!featureActive || !deviceSecure) return false;
        if (lastUnlockedMs < 0L) return true;
        if (lastBackgroundMs < 0L) return false;
        long awayMs = Math.max(0L, nowMs - lastBackgroundMs);
        return awayMs >= Math.max(0L, graceSeconds * 1000L);
    }

    public static void onAppBackgrounded() {
        lastBackgroundElapsedMs = SystemClock.elapsedRealtime();
    }

    public static void markUnlockedNow() {
        lastUnlockedElapsedMs = SystemClock.elapsedRealtime();
        lastBackgroundElapsedMs = -1L;
        PROMPT_ACTIVE.set(false);
        ACTIVE_SIGNAL.set(null);
        Activity act = promptingActivityRef.get();
        promptingActivityRef = new WeakReference<>(null);
        if (act != null) removePrivacyVeil(act);
    }

    public static void resetForTests() {
        lastUnlockedElapsedMs = -1L;
        lastBackgroundElapsedMs = -1L;
        PROMPT_ACTIVE.set(false);
        ACTIVE_SIGNAL.set(null);
        promptingActivityRef = new WeakReference<>(null);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        removePrivacyVeil(activity);
        Activity prompting = promptingActivityRef.get();
        if (prompting == activity) {
            CancellationSignal sig = ACTIVE_SIGNAL.getAndSet(null);
            if (sig != null) {
                try {
                    sig.cancel();
                } catch (Throwable ignored) {
                }
            }
            promptingActivityRef = new WeakReference<>(null);
            PROMPT_ACTIVE.set(false);
        }
    }

    public static boolean isDeviceSecure(Context ctx) {
        if (ctx == null) return false;
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void enforceIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof GmailNeedsMicrogActivity) return;
        if (activity instanceof GmailSettingsActivity
                && activity.getIntent() != null
                && activity.getIntent().getBooleanExtra(EXTRA_LEGACY_UNLOCK_ONLY, false)) {
            return;
        }
        boolean active = GmailSettings.isFeatureActive(GmailPatchFeature.BIOMETRIC_APP_LOCK);
        boolean secure = isDeviceSecure(activity);
        long now = SystemClock.elapsedRealtime();
        if (!shouldRequireUnlock(
                active,
                secure,
                lastUnlockedElapsedMs,
                lastBackgroundElapsedMs,
                now,
                GmailSettings.getLockGraceSeconds())) {
            removePrivacyVeil(activity);
            return;
        }
        attachPrivacyVeil(activity);
        try {
            AuroraComponents.dismissAllForActivity(activity);
        } catch (Throwable ignored) {
        }
        if (!PROMPT_ACTIVE.compareAndSet(false, true)) return;
        promptingActivityRef = new WeakReference<>(activity);

        try {
            if (Build.VERSION.SDK_INT >= 30) {
                showBiometricPromptApi30(activity);
            } else {
                // Route API 26-29 confirm-device-credential through non-exported GmailSettingsActivity
                // so onActivityResult(REQ_DEVICE_CREDENTIAL) is ALWAYS owned (cannot bypass via Back).
                Intent lockHost = new Intent(activity, GmailSettingsActivity.class);
                lockHost.putExtra(EXTRA_LEGACY_UNLOCK_ONLY, true);
                lockHost.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                activity.startActivity(lockHost);
            }
        } catch (Throwable t) {
            PROMPT_ACTIVE.set(false);
            promptingActivityRef = new WeakReference<>(null);
            GmailLogger.warn("App lock prompt error", t);
            try {
                activity.moveTaskToBack(true);
            } catch (Throwable ignored) {
            }
        }
    }

    @SuppressWarnings("NewApi")
    private static void showBiometricPromptApi30(Activity activity) {
        int authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
                | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
        BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
                .setTitle(GmailI18n.t("Unlock Gmail X0R", "Mở khóa Gmail X0R"))
                .setSubtitle(GmailI18n.t("Authenticate to view your mail", "Xác thực để xem hộp thư của bạn"))
                .setAllowedAuthenticators(authenticators)
                .build();
        CancellationSignal signal = new CancellationSignal();
        ACTIVE_SIGNAL.set(signal);
        prompt.authenticate(signal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                markUnlockedNow();
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                ACTIVE_SIGNAL.set(null);
                PROMPT_ACTIVE.set(false);
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    activity.moveTaskToBack(true);
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    public static void launchKeyguardCredentialOnLockHost(Activity lockHost) {
        if (lockHost == null || lockHost.isFinishing() || lockHost.isDestroyed()) {
            PROMPT_ACTIVE.set(false);
            return;
        }
        attachPrivacyVeil(lockHost);
        KeyguardManager km = (KeyguardManager) lockHost.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null) {
            PROMPT_ACTIVE.set(false);
            lockHost.moveTaskToBack(true);
            lockHost.finish();
            return;
        }
        Intent intent = km.createConfirmDeviceCredentialIntent(
                GmailI18n.t("Unlock Gmail X0R", "Mở khóa Gmail X0R"),
                GmailI18n.t("Authenticate to view your mail", "Xác thực để xem hộp thư của bạn")
        );
        if (intent == null) {
            PROMPT_ACTIVE.set(false);
            lockHost.moveTaskToBack(true);
            lockHost.finish();
            return;
        }
        lockHost.startActivityForResult(intent, REQ_DEVICE_CREDENTIAL);
    }

    public static void handleLegacyActivityResult(Activity activity, int requestCode, int resultCode) {
        if (requestCode != REQ_DEVICE_CREDENTIAL) return;
        if (resultCode == Activity.RESULT_OK) {
            markUnlockedNow();
            if (activity != null && !activity.isFinishing()) {
                activity.finish();
            }
        } else {
            PROMPT_ACTIVE.set(false);
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.moveTaskToBack(true);
                activity.finish();
            }
        }
    }

    public static void onLegacyHostDestroyed(Activity lockHost) {
        removePrivacyVeil(lockHost);
        PROMPT_ACTIVE.set(false);
    }

    private static void attachPrivacyVeil(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup vg = (ViewGroup) decor;
            if (vg.findViewWithTag(TAG_LOCK_VEIL) != null) return;
            FrameLayout veil = new FrameLayout(activity);
            veil.setTag(TAG_LOCK_VEIL);
            veil.setBackgroundColor(Color.parseColor("#FF0A0D14"));
            veil.setClickable(true);
            veil.setFocusable(true);
            vg.addView(veil, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable ignored) {
        }
    }

    private static void removePrivacyVeil(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup vg = (ViewGroup) decor;
            View veil = vg.findViewWithTag(TAG_LOCK_VEIL);
            if (veil != null) vg.removeView(veil);
        } catch (Throwable ignored) {
        }
    }
}
