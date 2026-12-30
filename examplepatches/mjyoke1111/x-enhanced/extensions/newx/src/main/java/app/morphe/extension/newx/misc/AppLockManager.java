/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.app.KeyguardManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.StringRef;

/**
 * Enforces biometric / device-credential app lock and optional {@code FLAG_SECURE} recents
 * blanking on {@code MainActivity} using Android's framework {@link BiometricPrompt} APIs
 * (minSdk 29, zero extra runtime dependencies).
 */
public final class AppLockManager {
    static final String ENABLED_SETTING = "newx.advanced.app_lock.enabled";
    static final String TIMEOUT_SETTING = "newx.advanced.app_lock.timeout";
    static final String BLANK_RECENTS_SETTING = "newx.advanced.app_lock.blank_recents";
    static final long DEFAULT_TIMEOUT_SECONDS = 60L;

    private static final String COVER_VIEW_TAG = "piko_newx_app_lock_cover";

    private static final LockState STATE = new LockState();
    @Nullable private static CancellationSignal activeCancellationSignal;

    private AppLockManager() {
    }

    /** Hook target invoked at the start of {@code MainActivity.onCreate}. */
    public static void onActivityCreate(@Nullable Activity activity) {
        if (activity == null) return;
        try {
            applyBlankRecents(activity);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to initialize NewX app lock onCreate", exception);
        }
    }

    /** Hook target invoked at the end of {@code MainActivity.onResume}. */
    public static void onActivityResume(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            applyBlankRecents(activity);
            boolean enabled = isAppLockEnabled();
            if (!enabled) {
                cancelActivePrompt();
                STATE.onDisabled();
                removeCoverOverlay(activity);
                return;
            }
            if (!isDeviceSecure(activity)) {
                NewXLogger.printInfo(() -> "App lock skipped: no device screen lock enrolled");
                cancelActivePrompt();
                STATE.onDeviceUnsecured();
                removeCoverOverlay(activity);
                return;
            }

            long timeoutSeconds = parseTimeoutSeconds(
                    SettingsRegistry.getStringOrDefault(TIMEOUT_SETTING, String.valueOf(DEFAULT_TIMEOUT_SECONDS))
            );
            long nowMs = SystemClock.elapsedRealtime();

            boolean shouldShowCover;
            boolean shouldPrompt;
            synchronized (STATE) {
                shouldPrompt = STATE.shouldStartAuthOnResume(true, timeoutSeconds, nowMs);
                shouldShowCover = !STATE.isUnlocked();
            }

            if (shouldShowCover) {
                showCoverOverlay(activity);
            } else {
                removeCoverOverlay(activity);
            }
            if (shouldPrompt) {
                startAuthentication(activity);
            }
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to enforce NewX app lock onResume", exception);
        }
    }

    /** Hook target invoked at the start of {@code MainActivity.onStop}. */
    public static void onActivityStop(@Nullable Activity activity) {
        if (activity == null) return;
        try {
            if (activity.isChangingConfigurations()) {
                cancelActivePrompt();
                synchronized (STATE) {
                    STATE.onConfigChange();
                }
                return;
            }
            synchronized (STATE) {
                STATE.onBackground(isAppLockEnabled(), false, SystemClock.elapsedRealtime());
            }
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to update NewX app lock onStop", exception);
        }
    }

    static boolean isAppLockEnabled() {
        return SettingsRegistry.getBooleanOrDefault(ENABLED_SETTING, false);
    }

    static boolean isBlankRecentsEnabled() {
        return SettingsRegistry.getBooleanOrDefault(BLANK_RECENTS_SETTING, false);
    }

    /** Parses timeout setting string in seconds, falling back to {@link #DEFAULT_TIMEOUT_SECONDS}. */
    static long parseTimeoutSeconds(@Nullable String raw) {
        if (raw == null) return DEFAULT_TIMEOUT_SECONDS;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return DEFAULT_TIMEOUT_SECONDS;
        try {
            long parsed = Long.parseLong(trimmed);
            return parsed < 0L ? DEFAULT_TIMEOUT_SECONDS : parsed;
        } catch (NumberFormatException ignored) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
    }

    private static void applyBlankRecents(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        if (isBlankRecentsEnabled()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private static boolean isDeviceSecure(Activity activity) {
        KeyguardManager keyguardManager = activity.getSystemService(KeyguardManager.class);
        if (keyguardManager == null || !keyguardManager.isDeviceSecure()) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return canAuthenticateApi30(activity);
        }
        return true;
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private static boolean canAuthenticateApi30(Activity activity) {
        BiometricManager biometricManager = activity.getSystemService(BiometricManager.class);
        if (biometricManager == null) return true;
        int status = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL
        );
        return status == BiometricManager.BIOMETRIC_SUCCESS;
    }

    private static void startAuthentication(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (!isDeviceSecure(activity)) {
            STATE.onDeviceUnsecured();
            removeCoverOverlay(activity);
            return;
        }

        cancelActivePrompt();
        final CancellationSignal signal = new CancellationSignal();
        activeCancellationSignal = signal;
        synchronized (STATE) {
            STATE.onAuthStarted();
        }

        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(StringRef.str("piko_newx_app_lock_prompt_title"))
                    .setSubtitle(StringRef.str("piko_newx_app_lock_prompt_subtitle"));

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                configureAllowedAuthenticatorsApi30(builder);
            } else {
                configureLegacyDeviceCredential(builder);
            }

            BiometricPrompt prompt = builder.build();
            prompt.authenticate(
                    signal,
                    activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            if (activeCancellationSignal != signal) return;
                            activeCancellationSignal = null;
                            synchronized (STATE) {
                                STATE.onAuthSucceeded(SystemClock.elapsedRealtime());
                            }
                            Activity host = activityRef.get();
                            if (host != null && !host.isDestroyed()) {
                                removeCoverOverlay(host);
                            }
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            if (activeCancellationSignal != signal) return;
                            activeCancellationSignal = null;
                            Activity host = activityRef.get();
                            if (isNoCredentialError(errorCode)
                                    && (host == null || !isDeviceSecure(host))) {
                                synchronized (STATE) {
                                    STATE.onDeviceUnsecured();
                                }
                                if (host != null && !host.isDestroyed()) {
                                    removeCoverOverlay(host);
                                }
                                return;
                            }
                            synchronized (STATE) {
                                STATE.onAuthFailedOrCancelled();
                            }
                            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                                host.moveTaskToBack(true);
                            }
                        }

                        @Override
                        public void onAuthenticationFailed() {
                            // Keep cover visible while BiometricPrompt allows retry.
                        }
                    }
            );
        } catch (Throwable throwable) {
            if (activeCancellationSignal == signal) {
                activeCancellationSignal = null;
            }
            NewXLogger.printException(() -> "BiometricPrompt failed; unlocking to avoid lockout", throwable);
            synchronized (STATE) {
                STATE.onDeviceUnsecured();
            }
            removeCoverOverlay(activity);
        }
    }

    private static boolean isNoCredentialError(int errorCode) {
        return errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_DEVICE_CREDENTIAL
                || errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT;
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private static void configureAllowedAuthenticatorsApi30(BiometricPrompt.Builder builder) {
        builder.setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL
        );
    }

    @SuppressWarnings("deprecation")
    private static void configureLegacyDeviceCredential(BiometricPrompt.Builder builder) {
        builder.setDeviceCredentialAllowed(true);
    }

    private static void cancelActivePrompt() {
        CancellationSignal signal = activeCancellationSignal;
        activeCancellationSignal = null;
        if (signal != null && !signal.isCanceled()) {
            try {
                signal.cancel();
            } catch (Throwable ignored) {
                // Best-effort cancellation of stale prompt.
            }
        }
    }

    @Nullable
    private static ViewGroup findOverlayHost(Activity activity) {
        View content = activity.findViewById(android.R.id.content);
        if (content instanceof ViewGroup group) return group;
        Window window = activity.getWindow();
        if (window != null && window.getDecorView() instanceof ViewGroup decor) {
            return decor;
        }
        return null;
    }

    private static void showCoverOverlay(Activity activity) {
        ViewGroup host = findOverlayHost(activity);
        if (host == null) return;

        View existing = host.findViewWithTag(COVER_VIEW_TAG);
        if (existing != null) {
            existing.setVisibility(View.VISIBLE);
            existing.bringToFront();
            return;
        }

        FrameLayout cover = new FrameLayout(activity);
        cover.setTag(COVER_VIEW_TAG);
        cover.setBackgroundColor(Color.BLACK);
        cover.setClickable(true);
        cover.setFocusable(true);
        cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dp(activity, 32);
        container.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(activity);
        title.setText(StringRef.str("piko_newx_app_lock_prompt_title"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setGravity(Gravity.CENTER);
        container.addView(title);

        TextView hint = new TextView(activity);
        hint.setText(StringRef.str("piko_newx_app_lock_cover_hint"));
        hint.setTextColor(0xFFB0B8C1);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hintLp.topMargin = dp(activity, 8);
        container.addView(hint, hintLp);

        Button unlockButton = new Button(activity);
        unlockButton.setText(StringRef.str("piko_newx_app_lock_unlock_button"));
        unlockButton.setTextColor(Color.BLACK);
        unlockButton.setAllCaps(false);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.WHITE);
        pill.setCornerRadius(dp(activity, 24));
        unlockButton.setBackground(pill);
        int hPad = dp(activity, 28);
        int vPad = dp(activity, 12);
        unlockButton.setPadding(hPad, vPad, hPad, vPad);
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        unlockButton.setOnClickListener(view -> {
            Activity current = activityRef.get();
            if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                boolean canStart;
                synchronized (STATE) {
                    canStart = !STATE.isUnlocked() && !STATE.isAuthenticating();
                }
                if (canStart) {
                    startAuthentication(current);
                }
            }
        });
        LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        buttonLp.topMargin = dp(activity, 24);
        container.addView(unlockButton, buttonLp);

        FrameLayout.LayoutParams containerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        );
        cover.addView(container, containerLp);

        host.addView(
                cover,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );
        cover.bringToFront();
    }

    private static void removeCoverOverlay(Activity activity) {
        ViewGroup host = findOverlayHost(activity);
        if (host == null) return;
        View existing = host.findViewWithTag(COVER_VIEW_TAG);
        if (existing != null) {
            host.removeView(existing);
        }
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                activity.getResources().getDisplayMetrics()
        ));
    }

    /**
     * Pure-JVM lock state machine isolated for deterministic unit testing of timeout math,
     * configuration-change handling, cancel recovery, and re-entrancy guards.
     */
    static final class LockState {
        private boolean unlocked;
        private boolean authenticating;
        private long backgroundedAtMs = -1L;

        boolean isUnlocked() {
            return unlocked;
        }

        boolean isAuthenticating() {
            return authenticating;
        }

        long getBackgroundedAtMs() {
            return backgroundedAtMs;
        }

        void onDisabled() {
            authenticating = false;
            backgroundedAtMs = -1L;
            unlocked = false;
        }

        void onDeviceUnsecured() {
            authenticating = false;
            backgroundedAtMs = -1L;
            unlocked = true;
        }

        void onConfigChange() {
            // Preserve unlocked state across rotation/config changes, but clear authenticating so
            // a recreated locked Activity cleanly re-presents BiometricPrompt.
            authenticating = false;
        }

        void onBackground(boolean lockEnabled, boolean changingConfigurations, long nowMs) {
            if (changingConfigurations || authenticating) return;
            if (!lockEnabled) {
                backgroundedAtMs = -1L;
                return;
            }
            if (unlocked && backgroundedAtMs < 0L) {
                backgroundedAtMs = nowMs;
            }
        }

        boolean shouldStartAuthOnResume(boolean lockEnabled, long timeoutSeconds, long nowMs) {
            if (!lockEnabled) {
                onDisabled();
                return false;
            }
            if (authenticating) {
                return false;
            }
            if (!unlocked) {
                return true;
            }
            if (backgroundedAtMs >= 0L) {
                long elapsedMs = Math.max(0L, nowMs - backgroundedAtMs);
                long timeoutMs = Math.max(0L, timeoutSeconds) * 1000L;
                backgroundedAtMs = -1L;
                if (timeoutMs == 0L || elapsedMs >= timeoutMs) {
                    unlocked = false;
                    return true;
                }
            }
            return false;
        }

        void onAuthStarted() {
            authenticating = true;
        }

        void onAuthSucceeded(long nowMs) {
            authenticating = false;
            unlocked = true;
            backgroundedAtMs = -1L;
        }

        void onAuthFailedOrCancelled() {
            authenticating = false;
            unlocked = false;
        }
    }
}
