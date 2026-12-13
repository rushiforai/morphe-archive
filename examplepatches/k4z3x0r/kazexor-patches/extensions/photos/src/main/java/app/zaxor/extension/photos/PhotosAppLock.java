/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosAppLock.java
// Java / Android API 26+ / Wave G Hardened BiometricPrompt (BIOMETRIC_STRONG) + PBKDF2-HMAC-SHA256 (100k) PIN App Lock

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraBackGuard;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@SuppressWarnings("unused")
public final class PhotosAppLock {

    private static final String LOCK_COVER_TAG = "zaxor_photos_lock_cover";
    private static final String PBKDF2_PREFIX = "pbkdf2$";
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final int MAX_FREE_ATTEMPTS = 5;
    private static final long BASE_LOCKOUT_MS = 30_000L;
    private static final long MAX_LOCKOUT_MS = 15 * 60_000L;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Window> OWNED_RECENTS_GUARD = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Dialog> TRACKED_DIALOGS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Activity, Object> API33_LOCK_BACK_CALLBACKS = new WeakHashMap<>();

    private static final long MONO_ORIGIN_NS = System.nanoTime();
    public static final int PIN_MATCH_NONE = 0;
    public static final int PIN_MATCH_REAL = 1;
    public static final int PIN_MATCH_DECOY = 2;
    private static final int MAX_AUDIT_ENTRIES = 10;

    private static volatile boolean unlocked;
    private static volatile boolean decoySessionActive;
    private static volatile long lastBackgroundElapsedMs;
    private static volatile boolean promptShowing;
    private static volatile CancellationSignal activeCancellation;
    private static volatile WeakReference<Activity> promptedActivity = new WeakReference<>(null);
    private static volatile WeakReference<Dialog> activePinDialog = new WeakReference<>(null);
    private static volatile Runnable pendingUnlockAction;
    private static volatile Context appContext;

    private PhotosAppLock() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    private static long monotonicElapsedMs() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) return v;
        } catch (Throwable ignored) {
        }
        return 1_000L + Math.max(0L, (System.nanoTime() - MONO_ORIGIN_NS) / 1_000_000L);
    }

    private static int currentBootCount() {
        Context ctx = appContext;
        if (ctx == null) return -1;
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static void trackOwnedDialog(Dialog dialog) {
        if (dialog == null) return;
        synchronized (TRACKED_DIALOGS) {
            TRACKED_DIALOGS.add(dialog);
        }
    }

    public static void dismissAllOwnedDialogs() {
        List<Dialog> snapshot;
        synchronized (TRACKED_DIALOGS) {
            snapshot = new ArrayList<>(TRACKED_DIALOGS);
            TRACKED_DIALOGS.clear();
        }
        for (Dialog d : snapshot) {
            if (d == null) continue;
            try {
                if (d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isLockEnabled() {
        return PhotosSettings.isApplied(PhotosPatchFeature.BIOMETRIC_APP_LOCK)
                && PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK);
    }

    public static boolean isCurrentlyLocked() {
        if (!isLockEnabled()) return false;
        if (unlocked && lastBackgroundElapsedMs > 0L) {
            int graceSec = PhotosSettings.getLockTimeoutSeconds();
            if (graceSec <= 0) {
                unlocked = false;
            } else {
                long elapsed = monotonicElapsedMs() - lastBackgroundElapsedMs;
                if (elapsed < 0L || elapsed >= graceSec * 1000L) {
                    unlocked = false;
                }
            }
        }
        return !unlocked;
    }

    public static boolean isRecentsShieldRequired() {
        if (isLockEnabled() && (!unlocked || PhotosSettings.isRecentsShieldWithLockEnabled())) {
            return true;
        }
        return PhotosSettings.isApplied(PhotosPatchFeature.PRIVACY_RECENTS_SHIELD)
                && PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.PRIVACY_RECENTS_SHIELD);
    }

    public static void markSessionUnlocked() {
        unlocked = true;
        decoySessionActive = false;
    }

    public static boolean isDecoySessionActive() {
        return decoySessionActive;
    }

    public static void setDecoySessionActive(boolean decoy) {
        decoySessionActive = decoy;
    }

    public static boolean hasDecoyPin() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        String h = sp.getString(PhotosSettings.KEY_DECOY_PIN_HASH, "");
        return h != null && h.startsWith(PBKDF2_PREFIX);
    }

    public static boolean setDecoyPin(String pin) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null || pin == null || pin.length() < 4) return false;
        String realHash = sp.getString(PhotosSettings.KEY_PIN_HASH, "");
        if (realHash != null && !realHash.isEmpty() && verifyPinHash(pin, realHash)) {
            return false; // Decoy PIN must differ from primary PIN
        }
        String hashed = hashPinPbkdf2(pin);
        if (hashed == null) return false;
        sp.edit().putString(PhotosSettings.KEY_DECOY_PIN_HASH, hashed).apply();
        PhotosHooks.recordHit("decoy_pin_configured");
        return true;
    }

    public static void clearDecoyPin() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().remove(PhotosSettings.KEY_DECOY_PIN_HASH).apply();
        }
        decoySessionActive = false;
    }

    /**
     * Evaluates a candidate PIN against both the primary PIN and optional Decoy/Panic PIN.
     */
    public static int verifyPinMode(String candidatePin) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null || candidatePin == null || candidatePin.length() < 4) return PIN_MATCH_NONE;
        String realHash = sp.getString(PhotosSettings.KEY_PIN_HASH, "");
        if (verifyPinHash(candidatePin, realHash)) return PIN_MATCH_REAL;
        String decoyHash = sp.getString(PhotosSettings.KEY_DECOY_PIN_HASH, "");
        if (verifyPinHash(candidatePin, decoyHash)) return PIN_MATCH_DECOY;
        return PIN_MATCH_NONE;
    }

    public static void recordOfflineFailedAttempt(String reasonTag) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US);
        String entry = fmt.format(new java.util.Date()) + " · " + (reasonTag != null ? reasonTag : "WRONG_PIN");
        String existing = sp.getString(PhotosSettings.KEY_PIN_AUDIT_LOG, "");
        List<String> lines = new ArrayList<>();
        lines.add(entry);
        if (existing != null && !existing.trim().isEmpty()) {
            for (String line : existing.split("\n")) {
                if (!line.trim().isEmpty() && lines.size() < MAX_AUDIT_ENTRIES) {
                    lines.add(line.trim());
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(lines.get(i));
        }
        sp.edit().putString(PhotosSettings.KEY_PIN_AUDIT_LOG, sb.toString()).apply();
    }

    public static String getOfflineFailedAttemptLog() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return "";
        return sp.getString(PhotosSettings.KEY_PIN_AUDIT_LOG, "");
    }

    public static void clearOfflineFailedAttemptLog() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().remove(PhotosSettings.KEY_PIN_AUDIT_LOG).apply();
        }
    }

    public static void onAppBackgrounded() {
        lastBackgroundElapsedMs = monotonicElapsedMs();
        int graceSec = PhotosSettings.getLockTimeoutSeconds();
        if (graceSec <= 0) {
            unlocked = false;
        }
        pendingUnlockAction = null;
        dismissActivePrompt();
        if (isLockEnabled()) {
            Activity top = PhotosRuntime.getTopActivity();
            if (top != null) {
                app.zaxor.aurora.AuroraComponents.dismissAllForActivity(top);
            }
            dismissAllOwnedDialogs();
        }
    }

    public static void onAppForegrounded() {
        if (!isLockEnabled()) return;
        int graceSec = PhotosSettings.getLockTimeoutSeconds();
        if (graceSec <= 0) {
            unlocked = false;
        } else if (lastBackgroundElapsedMs > 0L) {
            long elapsed = monotonicElapsedMs() - lastBackgroundElapsedMs;
            if (elapsed < 0L || elapsed >= graceSec * 1000L) {
                unlocked = false;
            }
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        if (promptedActivity.get() == activity) {
            dismissActivePrompt();
        }
        unregisterApi33LockBack(activity);
        Window w = activity.getWindow();
        if (w != null) {
            synchronized (OWNED_RECENTS_GUARD) {
                OWNED_RECENTS_GUARD.remove(w);
            }
        }
    }

    public static void applyRecentsShield(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (isRecentsShieldRequired()) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                    synchronized (OWNED_RECENTS_GUARD) {
                        OWNED_RECENTS_GUARD.add(w);
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } else {
                boolean owned;
                synchronized (OWNED_RECENTS_GUARD) {
                    owned = OWNED_RECENTS_GUARD.remove(w);
                }
                if (owned) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void secureDialog(Dialog dialog) {
        if (dialog == null) return;
        Window w = dialog.getWindow();
        if (w == null) return;
        try {
            if (isRecentsShieldRequired()) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Salted PBKDF2-HMAC-SHA256 PIN Storage & Exponential Lockout ----

    public static boolean hasCustomPin() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        String h = sp.getString(PhotosSettings.KEY_PIN_HASH, "");
        return h != null && h.startsWith(PBKDF2_PREFIX);
    }

    public static String hashPinPbkdf2(String pin) {
        if (pin == null || pin.length() < 4) return null;
        PBEKeySpec spec = null;
        try {
            byte[] salt = new byte[SALT_BYTES];
            SECURE_RANDOM.nextBytes(salt);
            spec = new PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
            byte[] derived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return PBKDF2_PREFIX
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(derived);
        } catch (Throwable e) {
            PhotosLogger.warn("PBKDF2 PIN hash failed", e);
            return null;
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }

    public static boolean verifyPinHash(String candidatePin, String storedHash) {
        if (candidatePin == null || storedHash == null || !storedHash.startsWith(PBKDF2_PREFIX)) {
            return false;
        }
        String[] parts = storedHash.split("\\$");
        if (parts.length != 3) return false;
        PBEKeySpec spec = null;
        try {
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            if (salt.length < SALT_BYTES || expected.length != (PBKDF2_KEY_BITS / 8)) {
                return false;
            }
            spec = new PBEKeySpec(candidatePin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(expected, actual);
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }

    public static boolean setCustomPin(String pin) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        String hashed = hashPinPbkdf2(pin);
        if (hashed == null) return false;
        sp.edit()
                .putString(PhotosSettings.KEY_PIN_HASH, hashed)
                .putInt(PhotosSettings.KEY_PIN_FAIL_COUNT, 0)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                .apply();
        return true;
    }

    public static void clearCustomPin() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        sp.edit()
                .remove(PhotosSettings.KEY_PIN_HASH)
                .putInt(PhotosSettings.KEY_PIN_FAIL_COUNT, 0)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                .apply();
    }

    public static long getRemainingLockoutMs() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return 0L;
        long until = sp.getLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, 0L);
        long wallUntil = sp.getLong(PhotosSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L);
        long savedDur = Math.min(MAX_LOCKOUT_MS, Math.max(0L, sp.getLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)));
        if (until <= 0L && wallUntil <= 0L) return 0L;

        int savedBoot = sp.getInt(PhotosSettings.KEY_PIN_LOCKOUT_BOOT, -1);
        int curBoot = currentBootCount();
        long nowMono = monotonicElapsedMs();
        long nowWall = System.currentTimeMillis();
        boolean rebooted = (savedBoot >= 0 && curBoot >= 0 && savedBoot != curBoot)
                || (until - nowMono > MAX_LOCKOUT_MS);

        if (rebooted) {
            long remWall;
            if (wallUntil > 0L) {
                long delta = wallUntil - nowWall;
                if (delta <= 0L) {
                    remWall = 0L;
                } else {
                    long cap = savedDur > 0L ? savedDur : MAX_LOCKOUT_MS;
                    remWall = Math.min(delta, cap);
                }
            } else {
                remWall = savedDur;
            }
            if (remWall <= 0L) {
                sp.edit()
                        .putLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                        .putLong(PhotosSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                        .putLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                        .apply();
                return 0L;
            }
            sp.edit()
                    .putLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, nowMono + remWall)
                    .putInt(PhotosSettings.KEY_PIN_LOCKOUT_BOOT, curBoot)
                    .putLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, remWall)
                    .apply();
            return remWall;
        }

        long rem = Math.min(MAX_LOCKOUT_MS, until - nowMono);
        return Math.max(0L, rem);
    }

    private static void recordPinFailure() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        int fails = sp.getInt(PhotosSettings.KEY_PIN_FAIL_COUNT, 0) + 1;
        SharedPreferences.Editor ed = sp.edit().putInt(PhotosSettings.KEY_PIN_FAIL_COUNT, fails);
        if (fails >= MAX_FREE_ATTEMPTS) {
            int shift = Math.min(fails - MAX_FREE_ATTEMPTS, 6);
            long dur = Math.min(MAX_LOCKOUT_MS, BASE_LOCKOUT_MS << shift);
            ed.putLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, monotonicElapsedMs() + dur);
            ed.putLong(PhotosSettings.KEY_PIN_LOCKOUT_WALL_MS, System.currentTimeMillis() + dur);
            ed.putLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, dur);
            ed.putInt(PhotosSettings.KEY_PIN_LOCKOUT_BOOT, currentBootCount());
        }
        ed.commit();
    }

    private static void resetPinFailures() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        sp.edit()
                .putInt(PhotosSettings.KEY_PIN_FAIL_COUNT, 0)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                .putLong(PhotosSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                .commit();
    }

    // ---- Biometric Capability Check & Fail-Closed Prompt ----

    public static boolean isSystemAuthenticatorAvailable(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                if (bm != null) {
                    int r = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                    if (r == BiometricManager.BIOMETRIC_SUCCESS) return true;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }
        if (Build.VERSION.SDK_INT == 29) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                if (bm != null && bm.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS) {
                    return true;
                }
                KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
                return km != null && km.isDeviceSecure();
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    public static boolean isDeviceAuthAvailable(Context ctx) {
        if (ctx == null) return false;
        return hasCustomPin() || isSystemAuthenticatorAvailable(ctx);
    }

    public static void checkAndPromptIfLocked(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled()) {
            removeLockCover(activity);
            return;
        }
        if (unlocked) {
            removeLockCover(activity);
            return;
        }
        showLockCover(activity);
        startAuthFlow(activity, false, null, null);
    }

    public static void runWhenUnlocked(Activity activity, Runnable onUnlocked) {
        if (activity == null || onUnlocked == null) return;
        if (!isLockEnabled() || unlocked) {
            removeLockCover(activity);
            onUnlocked.run();
            return;
        }
        pendingUnlockAction = onUnlocked;
        showLockCover(activity);
        startAuthFlow(activity, false, onUnlocked, null);
    }

    public static void confirmSensitiveChange(Activity activity, Runnable onConfirmed, Runnable onCancelled) {
        if (activity == null) return;
        if (!isLockEnabled()) {
            if (onConfirmed != null) onConfirmed.run();
            return;
        }
        startAuthFlow(activity, true, onConfirmed, onCancelled);
    }

    private static void startAuthFlow(Activity activity, boolean isConfirmOnly, Runnable onSuccess, Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (promptShowing && promptedActivity.get() == activity && !isConfirmOnly) return;

        if (!isConfirmOnly) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
            dismissAllOwnedDialogs();
        }

        if (hasCustomPin()) {
            if (Build.VERSION.SDK_INT >= 30 && canUseBiometricStrong(activity)) {
                showBiometricPrompt(activity, isConfirmOnly, onSuccess, onCancel);
            } else {
                showPinDialog(activity, isConfirmOnly, onSuccess, onCancel);
            }
            return;
        }

        if (Build.VERSION.SDK_INT >= 29 && isSystemAuthenticatorAvailable(activity)) {
            showBiometricPrompt(activity, isConfirmOnly, onSuccess, onCancel);
        } else {
            // Fail-closed if lock enabled but no auth method available.
            Toast.makeText(activity,
                    PhotosI18n.t("Set a PIN or system biometric lock first", "Hãy thiết lập mã PIN hoặc khóa sinh trắc học trước"),
                    Toast.LENGTH_LONG).show();
            if (onCancel != null) onCancel.run();
        }
    }

    private static boolean canUseBiometricStrong(Context ctx) {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                return bm != null && bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        == BiometricManager.BIOMETRIC_SUCCESS;
            } catch (Throwable ignored) {
                return false;
            }
        }
        if (Build.VERSION.SDK_INT == 29) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                return bm != null && bm.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    private static void showBiometricPrompt(Activity activity, boolean isConfirmOnly, Runnable onSuccess, Runnable onCancel) {
        if (Build.VERSION.SDK_INT < 29) {
            showPinDialog(activity, isConfirmOnly, onSuccess, onCancel);
            return;
        }
        try {
            dismissActivePrompt();
            final CancellationSignal signal = new CancellationSignal();
            activeCancellation = signal;
            promptShowing = true;
            promptedActivity = new WeakReference<>(activity);

            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(PhotosI18n.t("Photos Aurora Security Lock", "Khóa bảo mật Photos Aurora"))
                    .setSubtitle(isConfirmOnly
                            ? PhotosI18n.t("Authenticate to modify security settings", "Xác thực để thay đổi cài đặt bảo mật")
                            : PhotosI18n.t("Authenticate to unlock Google Photos", "Xác thực để mở khóa Google Photos"));

            if (hasCustomPin()) {
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG);
                    builder.setConfirmationRequired(true);
                }
                builder.setNegativeButton(
                        PhotosI18n.t("Use PIN", "Dùng mã PIN"),
                        activity.getMainExecutor(),
                        (d, w) -> {
                            if (activeCancellation != signal) return;
                            promptShowing = false;
                            showPinDialog(activity, isConfirmOnly, onSuccess, onCancel);
                        }
                );
            } else if (Build.VERSION.SDK_INT >= 30) {
                builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                builder.setDeviceCredentialAllowed(true);
            }

            builder.build().authenticate(signal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (activeCancellation != signal) return;
                    promptShowing = false;
                    activeCancellation = null;
                    if (!isConfirmOnly) {
                        unlocked = true;
                        removeLockCover(activity);
                        Runnable pending = pendingUnlockAction;
                        pendingUnlockAction = null;
                        if (onSuccess != null) onSuccess.run();
                        if (pending != null && pending != onSuccess) pending.run();
                    } else if (onSuccess != null) {
                        onSuccess.run();
                    }
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (activeCancellation != signal) return;
                    promptShowing = false;
                    activeCancellation = null;
                    if (isConfirmOnly) {
                        if (onCancel != null) onCancel.run();
                    } else if (hasCustomPin()) {
                        showPinDialog(activity, false, onSuccess, onCancel);
                    } else {
                        activity.moveTaskToBack(true);
                    }
                }
            });
        } catch (Throwable e) {
            promptShowing = false;
            PhotosLogger.warn("BiometricPrompt launch failed", e);
            if (hasCustomPin()) {
                showPinDialog(activity, isConfirmOnly, onSuccess, onCancel);
            } else if (onCancel != null) {
                onCancel.run();
            }
        }
    }

    private static void showPinDialog(Activity activity, boolean isConfirmOnly, Runnable onSuccess, Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        dismissActivePrompt();

        long remMs = getRemainingLockoutMs();
        if (remMs > 0L) {
            long sec = (remMs + 999L) / 1000L;
            Toast.makeText(activity,
                    PhotosI18n.t("Locked out for " + sec + "s", "Tạm khóa trong " + sec + " giây"),
                    Toast.LENGTH_LONG).show();
            if (isConfirmOnly) {
                if (onCancel != null) onCancel.run();
            } else {
                activity.moveTaskToBack(true);
            }
            return;
        }

        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        input.setHint(PhotosI18n.t("Enter Photos Aurora PIN", "Nhập mã PIN Photos Aurora"));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(PhotosI18n.t("Photos Aurora PIN Lock", "Khóa PIN Photos Aurora"))
                .setView(input)
                .setCancelable(isConfirmOnly)
                .setPositiveButton(PhotosI18n.t("Unlock", "Mở khóa"), null)
                .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), (d, w) -> {
                    promptShowing = false;
                    if (isConfirmOnly) {
                        if (onCancel != null) onCancel.run();
                    } else {
                        activity.moveTaskToBack(true);
                    }
                })
                .create();

        dialog.setOnCancelListener(d -> {
            promptShowing = false;
            if (isConfirmOnly && onCancel != null) {
                onCancel.run();
            }
        });

        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (!isConfirmOnly && keyCode == KeyEvent.KEYCODE_BACK) {
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    activity.moveTaskToBack(true);
                }
                return true;
            }
            return false;
        });

        secureDialog(dialog);
        promptShowing = true;
        promptedActivity = new WeakReference<>(activity);
        activePinDialog = new WeakReference<>(dialog);
        dialog.show();

        final View unlockBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        unlockBtn.setOnClickListener(v -> {
            long lockMs = getRemainingLockoutMs();
            if (lockMs > 0L) {
                Toast.makeText(activity,
                        PhotosI18n.t("Wait " + ((lockMs + 999L) / 1000L) + "s", "Đợi " + ((lockMs + 999L) / 1000L) + " giây"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            final String entered = input.getText() != null ? input.getText().toString() : "";
            unlockBtn.setEnabled(false);
            new Thread(() -> {
                final int mode = verifyPinMode(entered);
                final boolean matched = (mode == PIN_MATCH_REAL) || (!isConfirmOnly && mode == PIN_MATCH_DECOY);
                activity.runOnUiThread(() -> {
                    unlockBtn.setEnabled(true);
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (matched) {
                        resetPinFailures();
                        decoySessionActive = (mode == PIN_MATCH_DECOY);
                        if (decoySessionActive) {
                            PhotosHooks.recordHit("decoy_vault_session_unlocked");
                        }
                        promptShowing = false;
                        dialog.dismiss();
                        if (!isConfirmOnly) {
                            unlocked = true;
                            removeLockCover(activity);
                            Runnable pending = pendingUnlockAction;
                            pendingUnlockAction = null;
                            if (onSuccess != null) onSuccess.run();
                            if (pending != null && pending != onSuccess) pending.run();
                        } else if (onSuccess != null) {
                            onSuccess.run();
                        }
                    } else {
                        recordPinFailure();
                        recordOfflineFailedAttempt(isConfirmOnly ? "SETTINGS_WRONG_PIN" : "UNLOCK_WRONG_PIN");
                        input.setText("");
                        Toast.makeText(activity,
                                PhotosI18n.t("Incorrect PIN", "Sai mã PIN"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }, "PhotosX0R-PinVerify").start();
        });
    }

    private static void dismissActivePrompt() {
        promptShowing = false;
        CancellationSignal sig = activeCancellation;
        activeCancellation = null;
        if (sig != null) {
            try {
                sig.cancel();
            } catch (Throwable ignored) {
            }
        }
        Dialog pin = activePinDialog.get();
        activePinDialog = new WeakReference<>(null);
        if (pin != null) {
            try {
                if (pin.isShowing()) pin.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- Opaque Veil + Android 13+ Predictive Back Trap (Wave G Proxy Pattern) ----

    public static void showLockCover(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        if (vg.findViewWithTag(LOCK_COVER_TAG) != null) return;

        app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
        dismissAllOwnedDialogs();

        FrameLayout cover = new FrameLayout(activity) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        activity.moveTaskToBack(true);
                    }
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        cover.setTag(LOCK_COVER_TAG);
        cover.setBackgroundColor(Color.parseColor("#FF090D16"));
        cover.setClickable(true);
        cover.setFocusable(true);
        cover.setFocusableInTouchMode(true);
        cover.setElevation(9999f);

        LinearLayout center = new LinearLayout(activity);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        TextView title = new TextView(activity);
        title.setText("Photos Aurora");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        center.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(PhotosI18n.t("Tap anywhere to authenticate", "Chạm bất kỳ đâu để xác thực"));
        sub.setTextColor(Color.parseColor("#CCFFFFFF"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        center.addView(sub);

        cover.addView(center, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        cover.setOnClickListener(v -> startAuthFlow(activity, false, null, null));

        vg.addView(cover, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cover.requestFocus();
        registerApi33LockBack(activity);
    }

    public static void removeLockCover(Activity activity) {
        if (activity == null) return;
        unregisterApi33LockBack(activity);
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(LOCK_COVER_TAG);
        if (existing != null) {
            vg.removeView(existing);
        }
    }

    private static void registerApi33LockBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        synchronized (API33_LOCK_BACK_CALLBACKS) {
            if (API33_LOCK_BACK_CALLBACKS.containsKey(activity)) return;
            final WeakReference<Activity> weakAct = new WeakReference<>(activity);
            Object proxy = AuroraBackGuard.registerPredictiveBack(
                    activity,
                    AuroraBackGuard.PRIORITY_OVERLAY,
                    "PhotosX0RLockBackProxy",
                    () -> {
                        Activity a = weakAct.get();
                        if (a != null && !a.isFinishing()) {
                            a.moveTaskToBack(true);
                        }
                    });
            if (proxy != null) {
                API33_LOCK_BACK_CALLBACKS.put(activity, proxy);
            }
        }
    }

    private static void unregisterApi33LockBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object proxy;
        synchronized (API33_LOCK_BACK_CALLBACKS) {
            proxy = API33_LOCK_BACK_CALLBACKS.remove(activity);
        }
        AuroraBackGuard.unregisterPredictiveBack(activity, proxy);
    }
}
