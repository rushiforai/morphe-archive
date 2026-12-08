// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyAppLock.java
// Java / Android API 26+ / Hardened BiometricPrompt (BIOMETRIC_STRONG) / Salted PBKDF2 PIN App Lock & FLAG_SECURE Shield

package app.zaxor.extension.spotify.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;
import app.zaxor.extension.spotify.SpotifySettingsActivity;

@SuppressWarnings("unused")
public final class SpotifyAppLock {

    private static final String LOCK_COVER_TAG = "zaxor_spotify_lock_cover";
    private static final String PBKDF2_PREFIX = "pbkdf2$";
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final int MAX_FREE_ATTEMPTS = 5;
    private static final long BASE_LOCKOUT_MS = 30_000L;
    private static final long MAX_LOCKOUT_MS = 15 * 60_000L;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile boolean unlocked;
    private static volatile long backgroundedAtElapsedMs = -1L;
    private static volatile long lockoutUntilElapsedMs = 0L;
    private static volatile boolean promptShowing;
    private static volatile WeakReference<Activity> promptedActivity = new WeakReference<>(null);
    private static volatile WeakReference<Dialog> activePinDialog = new WeakReference<>(null);
    private static volatile CancellationSignal activeBiometricCancel;
    private static volatile Runnable pendingUnlockAction;
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Activity, Boolean> OWNED_RECENTS_GUARD =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.WeakHashMap<Window, Boolean> OUR_SECURE_WINDOWS = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, Integer> SAVED_A11Y = new java.util.WeakHashMap<>();

    private SpotifyAppLock() {
    }

    /** True when Biometric/PIN App Lock is enabled (immune to Master Pause). */
    public static boolean isLockEnabled() {
        return SpotifySettings.isApplied("biometric_app_lock")
                && SpotifySettings.isFeatureEnabled(app.zaxor.extension.spotify.SpotifyPatchFeature.BIOMETRIC_APP_LOCK);
    }

    public static boolean isRecentsShieldRequired() {
        return isCurrentlyLocked() || SpotifySettings.isRecentsShieldEnabled();
    }

    public static boolean isCurrentlyLocked() {
        if (!isLockEnabled()) return false;
        evaluateGraceTimeout();
        return !unlocked;
    }

    /** Marks the current foreground session unlocked (used when enabling App Lock inside Settings). */
    public static void markSessionUnlocked() {
        unlocked = true;
        backgroundedAtElapsedMs = -1L;
    }

    /** True when the device itself can authenticate without needing a backup PIN (API 29+ screen lock, or API 28 enrolled fingerprint). */
    public static boolean hasDeviceLockAuth(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 29) {
            return hasDeviceAuth(ctx);
        }
        if (Build.VERSION.SDK_INT == 28) {
            return hasDeviceAuth(ctx) && hasEnrolledFingerprintApi28(ctx);
        }
        return false;
    }

    /** True when at least one usable unlock factor (backup PIN or compatible device auth) is configured. */
    public static boolean canAuthenticate(Context ctx) {
        return hasPinConfigured() || hasDeviceLockAuth(ctx);
    }

    @SuppressWarnings("deprecation")
    private static boolean hasEnrolledFingerprintApi28(Context ctx) {
        try {
            android.hardware.fingerprint.FingerprintManager fm =
                    (android.hardware.fingerprint.FingerprintManager) ctx.getSystemService(Context.FINGERPRINT_SERVICE);
            return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Pure-JVM re-lock grace-period evaluation helper. */
    public static boolean shouldRequireUnlock(boolean currentlyUnlocked, long bgElapsedMs, long nowElapsedMs, int graceSec) {
        if (!currentlyUnlocked) return true;
        if (bgElapsedMs <= 0L) return false;
        if (graceSec <= 0) return true;
        long elapsed = nowElapsedMs - bgElapsedMs;
        return elapsed < 0L || elapsed >= (long) graceSec * 1000L;
    }

    /** Called by SpotifyRuntime when all Activities stop (app backgrounded) while not rotating. */
    public static void onAppBackgrounded() {
        long nowMono = 0L;
        try {
            nowMono = android.os.SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
        }
        backgroundedAtElapsedMs = nowMono > 0L ? nowMono : 1L;
        if (SpotifySettings.getAppLockGraceSec() <= 0) {
            unlocked = false;
        }
        pendingUnlockAction = null;
        dismissActivePrompt();
    }

    /** Split-screen guard: attaches lock cover as soon as Activity starts while locked. */
    public static void onActivityStarted(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled()) return;
        evaluateGraceTimeout();
        if (!unlocked) {
            applyRecentsShield(activity);
            attachLockCover(activity);
        }
    }

    /** Protects Recents snapshots before onActivityStopped whenever App Lock or Recents Shield is active. */
    public static void onActivityPaused(Activity activity) {
        if (activity == null) return;
        applyRecentsShield(activity, true);
    }

    private static void evaluateGraceTimeout() {
        long bg = backgroundedAtElapsedMs;
        if (bg > 0L) {
            backgroundedAtElapsedMs = -1L;
            long nowMono = 0L;
            try {
                nowMono = android.os.SystemClock.elapsedRealtime();
            } catch (Throwable ignored) {
            }
            if (shouldRequireUnlock(unlocked, bg, nowMono, SpotifySettings.getAppLockGraceSec())) {
                unlocked = false;
            }
        }
    }

    /** Clears prompt state cleanly if the prompted Activity is destroyed (e.g., rotation / split-screen). */
    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        unregisterPredictiveBackGuard(activity);
        OWNED_RECENTS_GUARD.remove(activity);
        if (promptedActivity.get() == activity) {
            cancelActiveBiometric();
            promptShowing = false;
            promptedActivity = new WeakReference<>(null);
            Dialog d = activePinDialog.get();
            if (d != null) {
                try {
                    if (d.isShowing()) d.dismiss();
                } catch (Throwable ignored) {
                }
                activePinDialog = new WeakReference<>(null);
            }
        }
    }

    public static void applyRecentsShield(Activity activity) {
        applyRecentsShield(activity, false);
    }

    private static void applyRecentsShield(Activity activity, boolean pausing) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            boolean lockOn = isLockEnabled();
            boolean reqFlagSecure = isRecentsShieldRequired() || (pausing && lockOn);
            if (reqFlagSecure) {
                synchronized (OUR_SECURE_WINDOWS) {
                    if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                        OUR_SECURE_WINDOWS.put(w, Boolean.TRUE);
                    }
                }
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                boolean wasOurs;
                synchronized (OUR_SECURE_WINDOWS) {
                    wasOurs = Boolean.TRUE.equals(OUR_SECURE_WINDOWS.remove(w));
                }
                if (wasOurs) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            }
            if (Build.VERSION.SDK_INT >= 33) {
                boolean disableRecents = lockOn || SpotifySettings.isRecentsShieldEnabled();
                if (disableRecents) {
                    activity.setRecentsScreenshotEnabled(false);
                    OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
                } else if (Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))) {
                    activity.setRecentsScreenshotEnabled(true);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Applies FLAG_SECURE to extension Dialog / AlertDialog windows whenever shield or lock is active. */
    public static void secureDialog(Dialog dialog) {
        if (dialog == null) return;
        try {
            Window w = dialog.getWindow();
            if (w != null && isRecentsShieldRequired()) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Unconditionally applies FLAG_SECURE to PIN-entry and authentication dialogs. */
    public static void secureSensitiveDialog(Dialog dialog) {
        if (dialog == null) return;
        try {
            Window w = dialog.getWindow();
            if (w != null) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Runs [action] immediately if unlocked / lock disabled, otherwise enforces authentication first.
     */
    public static void runWhenUnlocked(Activity activity, Runnable action) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isCurrentlyLocked()) {
            if (action != null) action.run();
            return;
        }
        pendingUnlockAction = action;
        checkAndPromptIfLocked(activity);
    }

    /**
     * Requires explicit re-authentication before sensitive security mutations (clearing PIN,
     * disabling App Lock, enabling Master Pause, JSON import, or Reset) whenever App Lock is enabled.
     */
    public static void requireAuthForSecurityChange(Activity activity, Runnable onConfirmed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled() && !hasPinConfigured()) {
            if (onConfirmed != null) onConfirmed.run();
            return;
        }
        authenticateExplicit(activity, onConfirmed, null);
    }

    public static void checkAndPromptIfLocked(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled()) {
            removeLockCover(activity);
            return;
        }
        evaluateGraceTimeout();
        applyRecentsShield(activity);
        if (unlocked) {
            removeLockCover(activity);
            return;
        }
        attachLockCover(activity);
        if (promptShowing && promptedActivity.get() == activity) {
            return;
        }
        authenticateExplicit(activity, () -> {
            unlocked = true;
            backgroundedAtElapsedMs = -1L;
            removeLockCover(activity);
            applyRecentsShield(activity);
            Runnable next = pendingUnlockAction;
            pendingUnlockAction = null;
            if (next != null && !activity.isFinishing() && !activity.isDestroyed()) {
                next.run();
            }
        }, () -> denyAccess(activity));
    }

    private static void authenticateExplicit(Activity activity, Runnable onSuccess, Runnable onDenied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String savedPinHash = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN, "");
        if (hasDeviceLockAuth(activity)) {
            promptShowing = true;
            promptedActivity = new WeakReference<>(activity);
            final CancellationSignal sig = new CancellationSignal();
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle(SpotifyI18n.t("Unlock Spotify X0R", "Mở khóa Spotify X0R"))
                        .setSubtitle(SpotifyI18n.t("Verify identity to continue", "Xác thực danh tính để tiếp tục"));
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                } else if (Build.VERSION.SDK_INT >= 29) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    String negLabel = !savedPinHash.isEmpty()
                            ? SpotifyI18n.t("Use PIN", "Dùng mã PIN")
                            : SpotifyI18n.t("Exit", "Thoát");
                    builder.setNegativeButton(negLabel, activity.getMainExecutor(), (d, w) -> {
                        synchronized (SpotifyAppLock.class) {
                            if (activeBiometricCancel != sig) return;
                            activeBiometricCancel = null;
                        }
                        clearPromptMarker();
                        if (!savedPinHash.isEmpty()) {
                            showPinPrompt(activity, savedPinHash, onSuccess, onDenied);
                        } else if (onDenied != null) {
                            onDenied.run();
                        }
                    });
                }
                CancellationSignal prior;
                synchronized (SpotifyAppLock.class) {
                    prior = activeBiometricCancel;
                    activeBiometricCancel = sig;
                }
                if (prior != null) {
                    try { prior.cancel(); } catch (Throwable ignored) {}
                }
                builder.build().authenticate(sig, activity.getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult res) {
                                synchronized (SpotifyAppLock.class) {
                                    if (activeBiometricCancel != sig) return;
                                    activeBiometricCancel = null;
                                }
                                clearPromptMarker();
                                resetFailedAttempts();
                                if (onSuccess != null) onSuccess.run();
                            }
                            @Override public void onAuthenticationError(int code, CharSequence err) {
                                synchronized (SpotifyAppLock.class) {
                                    if (activeBiometricCancel != sig) return;
                                    activeBiometricCancel = null;
                                }
                                clearPromptMarker();
                                if (!savedPinHash.isEmpty()) {
                                    showPinPrompt(activity, savedPinHash, onSuccess, onDenied);
                                } else if (onDenied != null) {
                                    onDenied.run();
                                }
                            }
                        });
                return;
            } catch (Throwable e) {
                synchronized (SpotifyAppLock.class) {
                    if (activeBiometricCancel == sig) {
                        activeBiometricCancel = null;
                    }
                }
                clearPromptMarker();
                SpotifyLogger.warn("BiometricPrompt authentication failed", e);
                if (!savedPinHash.isEmpty()) {
                    showPinPrompt(activity, savedPinHash, onSuccess, onDenied);
                } else if (onDenied != null) {
                    onDenied.run();
                }
                return;
            }
        }
        if (!savedPinHash.isEmpty()) {
            showPinPrompt(activity, savedPinHash, onSuccess, onDenied);
        } else {
            // Fail closed when neither device screen lock nor backup PIN is configured.
            Toast.makeText(activity.getApplicationContext(),
                    SpotifyI18n.t("Configure device screen lock or a backup PIN to use App Lock",
                            "Hãy thiết lập khóa màn hình thiết bị hoặc mã PIN dự phòng để dùng Khóa ứng dụng"),
                    Toast.LENGTH_LONG).show();
            if (onDenied != null) onDenied.run();
        }
    }

    private static void cancelActiveBiometric() {
        CancellationSignal sig;
        synchronized (SpotifyAppLock.class) {
            sig = activeBiometricCancel;
            activeBiometricCancel = null;
        }
        if (sig != null) {
            try {
                sig.cancel();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void clearPromptMarker() {
        promptShowing = false;
        promptedActivity = new WeakReference<>(null);
    }

    private static void dismissActivePrompt() {
        cancelActiveBiometric();
        clearPromptMarker();
        Dialog d = activePinDialog.get();
        if (d != null) {
            activePinDialog = new WeakReference<>(null);
            MAIN.post(() -> {
                try {
                    if (d.isShowing()) d.dismiss();
                } catch (Throwable ignored) {
                }
            });
        }
    }

    private static void attachLockCover(final Activity activity) {
        try {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
            Window w = activity.getWindow();
            if (w == null) return;
            View rawRoot = w.getDecorView();
            ViewGroup hostRoot = rawRoot instanceof ViewGroup
                    ? (ViewGroup) rawRoot
                    : (w.findViewById(android.R.id.content) instanceof ViewGroup
                        ? (ViewGroup) w.findViewById(android.R.id.content) : null);
            if (hostRoot == null) return;
            for (int i = 0; i < hostRoot.getChildCount(); i++) {
                View child = hostRoot.getChildAt(i);
                if (child == null || LOCK_COVER_TAG.equals(child.getTag())) continue;
                synchronized (SAVED_A11Y) {
                    if (!SAVED_A11Y.containsKey(child)) {
                        SAVED_A11Y.put(child, child.getImportantForAccessibility());
                    }
                }
                child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            }
            if (hostRoot.findViewWithTag(LOCK_COVER_TAG) != null) {
                registerPredictiveBackGuard(activity);
                return;
            }
            FrameLayout cover = new FrameLayout(activity) {
                @Override
                public boolean dispatchKeyEvent(android.view.KeyEvent event) {
                    if (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_BACK) {
                        if (event.getAction() == android.view.KeyEvent.ACTION_UP
                                && !activity.isFinishing() && !activity.isDestroyed()) {
                            try {
                                activity.moveTaskToBack(true);
                            } catch (Throwable ignored) {
                            }
                        }
                        return true;
                    }
                    return super.dispatchKeyEvent(event);
                }
            };
            cover.setTag(LOCK_COVER_TAG);
            cover.setBackgroundColor(0xFF0A0F0D);
            cover.setClickable(true);
            cover.setFocusable(true);
            cover.setFocusableInTouchMode(true);
            cover.setElevation(999f);
            TextView tv = new TextView(activity);
            tv.setText(SpotifyI18n.t("🔒 Spotify X0R Locked", "🔒 Spotify X0R đang khóa"));
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            cover.addView(tv, lp);
            hostRoot.addView(cover, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            cover.requestFocus();
            registerPredictiveBackGuard(activity);
        } catch (Throwable ignored) {
        }
    }

    private static void registerPredictiveBackGuard(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        if (BACK_INVOKED_CALLBACKS.containsKey(activity)) return;
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) return;
            final WeakReference<Activity> hostRef = new WeakReference<>(activity);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbClass.getClassLoader(),
                    new Class<?>[]{cbClass},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("onBackInvoked".equals(name)) {
                            Activity a = hostRef.get();
                            if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                                try {
                                    a.moveTaskToBack(true);
                                } catch (Throwable ignored) {
                                }
                            }
                            return null;
                        }
                        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                        if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                        if ("toString".equals(name)) return "SpotifyAppLockBackGuard";
                        return null;
                    });
            dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                    .invoke(dispatcher, 1000000, cb);
            BACK_INVOKED_CALLBACKS.put(activity, cb);
        } catch (Throwable ignored) {
        }
    }

    private static void unregisterPredictiveBackGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        Object cb = BACK_INVOKED_CALLBACKS.remove(activity);
        if (cb == null) return;
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher != null) {
                dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbClass).invoke(dispatcher, cb);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void removeLockCover(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View rawRoot = w.getDecorView();
            if (rawRoot instanceof ViewGroup) {
                ViewGroup decor = (ViewGroup) rawRoot;
                View cover = decor.findViewWithTag(LOCK_COVER_TAG);
                if (cover != null) decor.removeView(cover);
                for (int i = 0; i < decor.getChildCount(); i++) {
                    View child = decor.getChildAt(i);
                    if (child == null) continue;
                    Integer orig;
                    synchronized (SAVED_A11Y) {
                        orig = SAVED_A11Y.remove(child);
                    }
                    if (orig != null) {
                        child.setImportantForAccessibility(orig);
                    }
                }
            }
            View content = w.findViewById(android.R.id.content);
            if (content instanceof FrameLayout) {
                FrameLayout fl = (FrameLayout) content;
                View cover = fl.findViewWithTag(LOCK_COVER_TAG);
                if (cover != null) fl.removeView(cover);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void denyAccess(Activity activity) {
        pendingUnlockAction = null;
        if (activity == null || activity.isFinishing()) return;
        if (activity instanceof SpotifySettingsActivity) {
            activity.finish();
        } else {
            activity.moveTaskToBack(true);
        }
    }

    // ---- Salted PBKDF2-HMAC-SHA256 PIN Storage & Constant-Time Verification ----

    public static void setPin(String rawPin) {
        if (rawPin == null || rawPin.trim().isEmpty()) {
            SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_PIN, "");
            resetFailedAttempts();
            return;
        }
        String hashed = hashPin(rawPin.trim());
        if (hashed != null) {
            SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_PIN, hashed);
            resetFailedAttempts();
        }
    }

    public static boolean verifyPin(String candidate) {
        String stored = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN, "");
        if (stored.isEmpty()) return false;
        if (candidate == null) return false;
        return verifyAgainstStoredHash(candidate.trim(), stored);
    }

    public static boolean hasPinConfigured() {
        return !SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN, "").isEmpty();
    }

    public static String hashPin(String pin) {
        if (pin == null || pin.isEmpty()) return null;
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        try {
            byte[] dk = derivePbkdf2(pin, salt, PBKDF2_ITERATIONS);
            return PBKDF2_PREFIX + PBKDF2_ITERATIONS + "$" + toHex(salt) + "$" + toHex(dk);
        } catch (GeneralSecurityException e) {
            SpotifyLogger.warn("PBKDF2 unavailable; refusing insecure PIN hash fallback", e);
            return null;
        }
    }

    public static boolean verifyAgainstStoredHash(String candidate, String stored) {
        if (candidate == null || stored == null || stored.isEmpty()) return false;
        if (!stored.startsWith(PBKDF2_PREFIX)) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4) return false;
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 10_000 || iterations > 1_000_000) return false;
            byte[] salt = fromHex(parts[2]);
            byte[] expected = fromHex(parts[3]);
            if (salt == null || expected == null || salt.length < 8 || expected.length < 16) return false;
            byte[] actual = derivePbkdf2(candidate, salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (Throwable e) {
            return false;
        }
    }

    private static byte[] derivePbkdf2(String pin, byte[] salt, int iterations) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, iterations, PBKDF2_KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    // ---- Brute-Force Lockout Backoff ----

    public static long computeLockoutDurationMs(int failedAttempts) {
        if (failedAttempts < MAX_FREE_ATTEMPTS) return 0L;
        int exponent = Math.min(failedAttempts - MAX_FREE_ATTEMPTS, 6);
        long delay = BASE_LOCKOUT_MS << exponent;
        return Math.min(delay, MAX_LOCKOUT_MS);
    }

    public static long remainingLockoutMs(long nowMs) {
        long monoRem = 0L;
        if (lockoutUntilElapsedMs > 0L) {
            try {
                long monoNow = android.os.SystemClock.elapsedRealtime();
                if (monoNow > 0L) {
                    long r = lockoutUntilElapsedMs - monoNow;
                    if (r > 0L && r <= MAX_LOCKOUT_MS) monoRem = r;
                    else if (r <= 0L) lockoutUntilElapsedMs = 0L;
                }
            } catch (Throwable ignored) {
            }
        }
        long until = parseLongSafe(SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_LOCKOUT_UNTIL, "0"));
        long wallRem = Math.max(0L, until - nowMs);
        if (wallRem > MAX_LOCKOUT_MS) {
            SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_LOCKOUT_UNTIL, String.valueOf(nowMs + MAX_LOCKOUT_MS));
            wallRem = MAX_LOCKOUT_MS;
        }
        return Math.max(monoRem, wallRem);
    }

    public static long recordFailedAttempt(long nowMs) {
        int fails = SpotifySettings.getInt(SpotifySettings.KEY_APP_LOCK_FAILS, 0) + 1;
        SpotifySettings.putInt(SpotifySettings.KEY_APP_LOCK_FAILS, fails);
        long lockoutMs = computeLockoutDurationMs(fails);
        if (lockoutMs > 0L) {
            SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_LOCKOUT_UNTIL, String.valueOf(nowMs + lockoutMs));
            try {
                long monoNow = android.os.SystemClock.elapsedRealtime();
                if (monoNow > 0L) {
                    lockoutUntilElapsedMs = monoNow + lockoutMs;
                }
            } catch (Throwable ignored) {
            }
        }
        return lockoutMs;
    }

    public static void resetFailedAttempts() {
        lockoutUntilElapsedMs = 0L;
        SpotifySettings.putInt(SpotifySettings.KEY_APP_LOCK_FAILS, 0);
        SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_LOCKOUT_UNTIL, "0");
    }

    private static void showPinPrompt(Activity activity, String expectedHash, Runnable onSuccess, Runnable onDenied) {
        if (expectedHash == null || expectedHash.isEmpty() || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            clearPromptMarker();
            if (onDenied != null) onDenied.run();
            return;
        }
        promptShowing = true;
        promptedActivity = new WeakReference<>(activity);
        long remMs = remainingLockoutMs(System.currentTimeMillis());

        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(remMs > 0L
                ? SpotifyI18n.t("Locked for " + ((remMs + 999L) / 1000L) + "s", "Tạm khóa " + ((remMs + 999L) / 1000L) + " giây")
                : SpotifyI18n.t("Enter PIN", "Nhập mã PIN"));
        input.setEnabled(remMs <= 0L);
        input.setTextColor(0xFFF2F7F4);
        input.setHintTextColor(0xFF9CB0A5);
        final boolean[] handled = {false};
        try {
            AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(SpotifyI18n.t("Spotify X0R Locked", "Spotify X0R đã khóa"))
                    .setView(input)
                    .setCancelable(false)
                    .setPositiveButton(SpotifyI18n.t("Unlock", "Mở khóa"), (d, w) -> {
                        handled[0] = true;
                        clearPromptMarker();
                        long now = System.currentTimeMillis();
                        long lockedFor = remainingLockoutMs(now);
                        if (lockedFor > 0L) {
                            Toast.makeText(activity.getApplicationContext(),
                                    SpotifyI18n.t("Too many attempts. Try again in " + ((lockedFor + 999L) / 1000L) + "s",
                                            "Sai quá nhiều lần. Thử lại sau " + ((lockedFor + 999L) / 1000L) + " giây"),
                                    Toast.LENGTH_SHORT).show();
                            showPinPrompt(activity, expectedHash, onSuccess, onDenied);
                            return;
                        }
                        if (verifyAgainstStoredHash(input.getText().toString().trim(), expectedHash)) {
                            resetFailedAttempts();
                            if (onSuccess != null) onSuccess.run();
                        } else {
                            long waitMs = recordFailedAttempt(now);
                            String msg = waitMs > 0L
                                    ? SpotifyI18n.t("Wrong PIN · Locked for " + (waitMs / 1000L) + "s",
                                            "Sai mã PIN · Tạm khóa " + (waitMs / 1000L) + " giây")
                                    : SpotifyI18n.t("Wrong PIN", "Sai mã PIN");
                            Toast.makeText(activity.getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                            showPinPrompt(activity, expectedHash, onSuccess, onDenied);
                        }
                    })
                    .setNegativeButton(SpotifyI18n.t("Exit", "Thoát"), (d, w) -> {
                        handled[0] = true;
                        clearPromptMarker();
                        if (onDenied != null) onDenied.run();
                    })
                    .create();
            dialog.setOnDismissListener(d -> {
                activePinDialog = new WeakReference<>(null);
                if (!handled[0]) {
                    clearPromptMarker();
                }
            });
            dialog.setOnCancelListener(d -> {
                if (!handled[0]) {
                    clearPromptMarker();
                    if (onDenied != null) onDenied.run();
                }
            });
            secureSensitiveDialog(dialog);
            activePinDialog = new WeakReference<>(dialog);
            dialog.show();
        } catch (Throwable e) {
            clearPromptMarker();
            activePinDialog = new WeakReference<>(null);
            SpotifyLogger.warn("PIN dialog display failed", e);
            if (onDenied != null) onDenied.run();
        }
    }

    private static boolean hasDeviceAuth(Context ctx) {
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format(Locale.US, "%02x", b & 0xFF));
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        if (hex == null || (hex.length() & 1) != 0) return null;
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    /** Test-only reset for static App Lock session flags. */
    public static void resetStateForTests() {
        unlocked = false;
        promptShowing = false;
        promptedActivity = new WeakReference<>(null);
        activePinDialog = new WeakReference<>(null);
        pendingUnlockAction = null;
    }
}
