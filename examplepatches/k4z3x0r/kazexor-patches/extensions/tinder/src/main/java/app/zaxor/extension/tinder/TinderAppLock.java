// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderAppLock.java
// Java / Android API 26+ / Wave F Hardened BiometricPrompt (BIOMETRIC_STRONG) + Salted PBKDF2-HMAC-SHA256 (100k) PIN App Lock

package app.zaxor.extension.tinder;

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

import java.lang.ref.WeakReference;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@SuppressWarnings("unused")
public final class TinderAppLock {

    private static final String LOCK_COVER_TAG = "zaxor_tinder_lock_cover";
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
    private static volatile boolean unlocked;
    private static volatile long lastBackgroundElapsedMs;
    private static volatile boolean promptShowing;
    private static volatile CancellationSignal activeCancellation;
    private static volatile WeakReference<Activity> promptedActivity = new WeakReference<>(null);
    private static volatile WeakReference<Dialog> activePinDialog = new WeakReference<>(null);
    private static volatile Runnable pendingUnlockAction;
    private static volatile Context appContext;

    private TinderAppLock() {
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
        java.util.List<Dialog> snapshot;
        synchronized (TRACKED_DIALOGS) {
            snapshot = new java.util.ArrayList<>(TRACKED_DIALOGS);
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

    /** Immune to Master Pause & CrashGuard Safe Mode. */
    public static boolean isLockEnabled() {
        return TinderSettings.isApplied(TinderPatchFeature.BIOMETRIC_APP_LOCK)
                && TinderSettings.isFeatureToggledOn(TinderPatchFeature.BIOMETRIC_APP_LOCK);
    }

    public static boolean isCurrentlyLocked() {
        return isLockEnabled() && !unlocked;
    }

    public static boolean isRecentsShieldRequired() {
        if (isLockEnabled() && (!unlocked || TinderSettings.isRecentsShieldWithLockEnabled())) {
            return true;
        }
        return TinderSettings.isApplied(TinderPatchFeature.PRIVACY_RECENTS_SHIELD)
                && TinderSettings.isFeatureToggledOn(TinderPatchFeature.PRIVACY_RECENTS_SHIELD);
    }

    public static void markSessionUnlocked() {
        unlocked = true;
    }

    public static void onAppBackgrounded() {
        lastBackgroundElapsedMs = monotonicElapsedMs();
        int graceSec = TinderSettings.getLockTimeoutSeconds();
        if (graceSec <= 0) {
            unlocked = false;
        }
        pendingUnlockAction = null;
        dismissActivePrompt();
        if (isLockEnabled()) {
            dismissAllOwnedDialogs();
        }
    }

    public static void onAppForegrounded() {
        if (!isLockEnabled()) return;
        int graceSec = TinderSettings.getLockTimeoutSeconds();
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

    /**
     * Per-window tracked FLAG_SECURE application: clears FLAG_SECURE only if we previously added it.
     */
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
        try {
            Window w = dialog.getWindow();
            if (w != null && isRecentsShieldRequired()) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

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

    // ---- Authentication Capabilities ----

    public static boolean hasDeviceLockAuth(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                if (bm != null) {
                    int r = bm.canAuthenticate(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                    return r == BiometricManager.BIOMETRIC_SUCCESS;
                }
            } catch (Throwable ignored) {
            }
        }
        if (Build.VERSION.SDK_INT == 29) {
            try {
                KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
                return km != null && km.isDeviceSecure();
            } catch (Throwable ignored) {
            }
        }
        if (Build.VERSION.SDK_INT == 28) {
            try {
                KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
                if (km == null || !km.isDeviceSecure()) return false;
                return hasEnrolledFingerprintApi28(ctx);
            } catch (Throwable ignored) {
            }
        }
        return false;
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

    public static boolean canAuthenticate(Context ctx) {
        return hasPinConfigured() || hasDeviceLockAuth(ctx);
    }

    // ---- Salted PBKDF2-HMAC-SHA256 PIN Storage & Exponential Lockout ----

    public static boolean hasPinConfigured() {
        SharedPreferences p = TinderSettings.getPrefs();
        if (p == null) return false;
        String hash = p.getString(TinderSettings.KEY_PIN_HASH, "");
        String salt = p.getString(TinderSettings.KEY_PIN_SALT, "");
        return hash != null && hash.startsWith(PBKDF2_PREFIX) && salt != null && !salt.isEmpty();
    }

    public static boolean isValidPinFormat(String pin) {
        if (pin == null || pin.length() < 4 || pin.length() > 8) return false;
        for (int i = 0; i < pin.length(); i++) {
            char c = pin.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    public static synchronized boolean setPin(String pin) {
        if (!isValidPinFormat(pin)) return false;
        SharedPreferences p = TinderSettings.getPrefs();
        if (p == null) return false;
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        String saltB64 = Base64.getEncoder().encodeToString(salt);
        String hash = hashPinPbkdf2(pin, salt);
        if (hash == null) return false;
        return p.edit()
                .putString(TinderSettings.KEY_PIN_SALT, saltB64)
                .putString(TinderSettings.KEY_PIN_HASH, hash)
                .putInt(TinderSettings.KEY_PIN_ATTEMPTS, 0)
                .putLong(TinderSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(TinderSettings.KEY_PIN_LOCKOUT_ELAPSED, 0L)
                .putInt(TinderSettings.KEY_PIN_LOCKOUT_BOOT, -1)
                .commit();
    }

    public static synchronized void clearPin() {
        SharedPreferences p = TinderSettings.getPrefs();
        if (p == null) return;
        p.edit()
                .remove(TinderSettings.KEY_PIN_HASH)
                .remove(TinderSettings.KEY_PIN_SALT)
                .putInt(TinderSettings.KEY_PIN_ATTEMPTS, 0)
                .putLong(TinderSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(TinderSettings.KEY_PIN_LOCKOUT_ELAPSED, 0L)
                .putInt(TinderSettings.KEY_PIN_LOCKOUT_BOOT, -1)
                .commit();
    }

    public static long getRemainingLockoutMs() {
        SharedPreferences p = TinderSettings.getPrefs();
        if (p == null) return 0L;
        long savedElapsed = p.getLong(TinderSettings.KEY_PIN_LOCKOUT_ELAPSED, 0L);
        int savedBoot = p.getInt(TinderSettings.KEY_PIN_LOCKOUT_BOOT, -1);
        int curBoot = currentBootCount();
        if (savedElapsed > 0L && (savedBoot == curBoot || curBoot < 0)) {
            long rem = savedElapsed - monotonicElapsedMs();
            if (rem > 0L) {
                return Math.min(MAX_LOCKOUT_MS, rem);
            }
            return 0L;
        }
        // Fallback across reboot: use persisted wall-clock deadline clamped strictly to [0, MAX_LOCKOUT_MS].
        long until = p.getLong(TinderSettings.KEY_PIN_LOCKOUT_UNTIL, 0L);
        long rem = until - System.currentTimeMillis();
        if (rem <= 0L) return 0L;
        return Math.min(MAX_LOCKOUT_MS, rem);
    }

    public static synchronized boolean verifyPin(String candidate) {
        if (!isValidPinFormat(candidate) || getRemainingLockoutMs() > 0L) return false;
        SharedPreferences p = TinderSettings.getPrefs();
        if (p == null) return false;
        String storedHash = p.getString(TinderSettings.KEY_PIN_HASH, "");
        String saltB64 = p.getString(TinderSettings.KEY_PIN_SALT, "");
        if (storedHash == null || !storedHash.startsWith(PBKDF2_PREFIX) || saltB64 == null || saltB64.isEmpty()) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(saltB64);
            String computed = hashPinPbkdf2(candidate, salt);
            boolean match = computed != null && MessageDigest.isEqual(
                    storedHash.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    computed.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if (match) {
                p.edit()
                        .putInt(TinderSettings.KEY_PIN_ATTEMPTS, 0)
                        .putLong(TinderSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                        .putLong(TinderSettings.KEY_PIN_LOCKOUT_ELAPSED, 0L)
                        .putInt(TinderSettings.KEY_PIN_LOCKOUT_BOOT, -1)
                        .commit();
                return true;
            }
            int attempts = p.getInt(TinderSettings.KEY_PIN_ATTEMPTS, 0) + 1;
            long lockoutUntil = 0L;
            long lockoutElapsed = 0L;
            int boot = -1;
            if (attempts >= MAX_FREE_ATTEMPTS) {
                int exp = Math.min(attempts - MAX_FREE_ATTEMPTS, 6);
                long delay = Math.min(MAX_LOCKOUT_MS, BASE_LOCKOUT_MS << exp);
                lockoutUntil = System.currentTimeMillis() + delay;
                lockoutElapsed = monotonicElapsedMs() + delay;
                boot = currentBootCount();
            }
            p.edit()
                    .putInt(TinderSettings.KEY_PIN_ATTEMPTS, attempts)
                    .putLong(TinderSettings.KEY_PIN_LOCKOUT_UNTIL, lockoutUntil)
                    .putLong(TinderSettings.KEY_PIN_LOCKOUT_ELAPSED, lockoutElapsed)
                    .putInt(TinderSettings.KEY_PIN_LOCKOUT_BOOT, boot)
                    .commit();
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String hashPinPbkdf2(String pin, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] key = skf.generateSecret(spec).getEncoded();
            return PBKDF2_PREFIX + Base64.getEncoder().encodeToString(key);
        } catch (Throwable e) {
            TinderLogger.warn("PBKDF2 hash failed", e);
            return null;
        } finally {
            spec.clearPassword();
        }
    }

    // ---- Unlock Gate & Opaque Veil ----

    public static void runWhenUnlocked(Activity activity, Runnable action) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled() || unlocked) {
            removeLockCover(activity);
            if (action != null) action.run();
            return;
        }
        final Runnable prev = pendingUnlockAction;
        if (prev == null || prev == action) {
            pendingUnlockAction = action;
        } else if (action != null) {
            pendingUnlockAction = () -> {
                prev.run();
                action.run();
            };
        }
        checkAndPromptIfLocked(activity);
    }

    public static void checkAndPromptIfLocked(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyRecentsShield(activity);
        if (!isLockEnabled() || unlocked) {
            removeLockCover(activity);
            return;
        }
        showLockCover(activity);
        if (activity.getClass().getName().endsWith("LaunchActivity")) {
            // Keep opaque lock veil over trampoline LaunchActivity without starting a colliding BiometricPrompt.
            return;
        }
        if (promptShowing && promptedActivity.get() == activity) return;
        promptShowing = true;
        promptedActivity = new WeakReference<>(activity);
        launchAuthPrompt(activity, false, () -> {
            unlocked = true;
            promptShowing = false;
            removeLockCover(activity);
            applyRecentsShield(activity);
            Runnable next = pendingUnlockAction;
            pendingUnlockAction = null;
            if (next != null) {
                MAIN.post(next);
            }
        });
    }

    /**
     * Explicit re-authentication required before mutating security settings (disable lock, change/clear PIN,
     * toggle Master Pause, import backup, reset defaults).
     */
    public static void confirmSensitiveChange(Activity activity, Runnable onConfirmed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isLockEnabled() && !hasPinConfigured()) {
            if (onConfirmed != null) onConfirmed.run();
            return;
        }
        launchAuthPrompt(activity, true, onConfirmed);
    }

    private static void launchAuthPrompt(Activity activity, boolean isConfirmFlow, Runnable onSuccess) {
        if (!isConfirmFlow && !canAuthenticate(activity)) {
            promptShowing = false;
            TinderLogger.warn("AppLock fail-closed: neither PIN nor device auth configured");
            Toast.makeText(activity,
                    TinderI18n.t("Set a screen lock or backup PIN to unlock Tinder X0R",
                            "Vui lòng thiết lập khóa màn hình hoặc mã PIN để mở khóa"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (hasDeviceLockAuth(activity) && Build.VERSION.SDK_INT >= 28) {
            showBiometricPrompt(activity, isConfirmFlow, onSuccess);
        } else if (hasPinConfigured()) {
            showPinDialog(activity, isConfirmFlow, onSuccess);
        } else {
            promptShowing = false;
            if (isConfirmFlow) {
                Toast.makeText(activity,
                        TinderI18n.t("Authentication unavailable", "Không thể xác thực lúc này"),
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static void showBiometricPrompt(Activity activity, boolean isConfirmFlow, Runnable onSuccess) {
        if (Build.VERSION.SDK_INT < 28) {
            showPinDialog(activity, isConfirmFlow, onSuccess);
            return;
        }
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(isConfirmFlow
                            ? TinderI18n.t("Confirm identity", "Xác nhận danh tính")
                            : TinderI18n.t("Unlock Tinder X0R", "Mở khóa Tinder X0R"))
                    .setSubtitle(TinderI18n.t("Biometric or device credential required",
                            "Yêu cầu vân tay, khuôn mặt hoặc mật khẩu máy"));

            if (Build.VERSION.SDK_INT >= 30) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else if (Build.VERSION.SDK_INT == 29) {
                builder.setDeviceCredentialAllowed(true);
            } else {
                String negLabel = hasPinConfigured()
                        ? TinderI18n.t("Use PIN", "Dùng mã PIN")
                        : TinderI18n.t("Cancel", "Hủy");
                builder.setNegativeButton(negLabel, activity.getMainExecutor(), (d, w) -> {
                    if (hasPinConfigured()) {
                        showPinDialog(activity, isConfirmFlow, onSuccess);
                    } else {
                        promptShowing = false;
                    }
                });
            }

            CancellationSignal prior = activeCancellation;
            activeCancellation = null;
            if (prior != null) {
                try {
                    prior.cancel();
                } catch (Throwable ignored) {
                }
            }
            final CancellationSignal signal = new CancellationSignal();
            activeCancellation = signal;
            builder.build().authenticate(signal, activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            if (activeCancellation != signal) return;
                            activeCancellation = null;
                            if (onSuccess != null) onSuccess.run();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            if (activeCancellation != signal) return;
                            activeCancellation = null;
                            if (hasPinConfigured() && !activity.isFinishing() && !activity.isDestroyed()) {
                                showPinDialog(activity, isConfirmFlow, onSuccess);
                            } else {
                                promptShowing = false;
                            }
                        }
                    });
        } catch (Throwable e) {
            TinderLogger.warn("BiometricPrompt failed; falling back to PIN", e);
            if (hasPinConfigured()) {
                showPinDialog(activity, isConfirmFlow, onSuccess);
            } else {
                promptShowing = false;
            }
        }
    }

    private static void showPinDialog(Activity activity, boolean isConfirmFlow, Runnable onSuccess) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            promptShowing = false;
            return;
        }
        long remMs = getRemainingLockoutMs();
        if (remMs > 0L) {
            long sec = (remMs + 999L) / 1000L;
            Toast.makeText(activity,
                    TinderI18n.t("Too many failed attempts. Wait " + sec + "s.",
                            "Nhập sai quá nhiều lần. Thử lại sau " + sec + " giây."),
                    Toast.LENGTH_LONG).show();
            promptShowing = false;
            return;
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        root.setPadding(pad, dp(activity, 12), pad, dp(activity, 8));

        EditText input = new EditText(activity);
        input.setHint(TinderI18n.t("Enter 4-8 digit PIN", "Nhập mã PIN 4-8 chữ số"));
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});
        root.addView(input);

        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(isConfirmFlow
                        ? TinderI18n.t("Confirm PIN", "Xác nhận mã PIN")
                        : TinderI18n.t("Enter Tinder X0R PIN", "Nhập mã PIN Tinder X0R"))
                .setView(root)
                .setCancelable(isConfirmFlow)
                .setPositiveButton(TinderI18n.t("Unlock", "Mở khóa"), null);

        if (isConfirmFlow) {
            b.setNegativeButton(TinderI18n.t("Cancel", "Hủy"), (d, w) -> promptShowing = false);
        } else {
            b.setNegativeButton(TinderI18n.t("Exit", "Thoát"), (d, w) -> {
                promptShowing = false;
                activity.moveTaskToBack(true);
            });
        }

        AlertDialog dialog = b.create();
        secureSensitiveDialog(dialog);
        if (isConfirmFlow) {
            dialog.setOnCancelListener(d -> {
                activePinDialog = new WeakReference<>(null);
                promptShowing = false;
            });
        } else {
            dialog.setOnKeyListener((d, keyCode, event) -> keyCode == KeyEvent.KEYCODE_BACK);
        }
        dialog.setOnShowListener(d -> {
            android.widget.Button posBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            posBtn.setOnClickListener(v -> {
                String pin = input.getText() != null ? input.getText().toString().trim() : "";
                posBtn.setEnabled(false);
                new Thread(() -> {
                    boolean ok = verifyPin(pin);
                    long lockRem = ok ? 0L : getRemainingLockoutMs();
                    MAIN.post(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()
                                || activePinDialog.get() != dialog || !dialog.isShowing()) {
                            return;
                        }
                        posBtn.setEnabled(true);
                        if (ok) {
                            activePinDialog = new WeakReference<>(null);
                            try {
                                dialog.dismiss();
                            } catch (Throwable ignored) {
                            }
                            if (onSuccess != null) onSuccess.run();
                        } else {
                            if (lockRem > 0L) {
                                long sec = (lockRem + 999L) / 1000L;
                                input.setError(TinderI18n.t("Locked for " + sec + "s", "Bị khóa " + sec + " giây"));
                            } else {
                                input.setError(TinderI18n.t("Incorrect PIN", "Sai mã PIN"));
                            }
                            input.setText("");
                        }
                    });
                }, "TinderX0R-PinVerify").start();
            });
        });
        activePinDialog = new WeakReference<>(dialog);
        dialog.show();
    }

    private static void showLockCover(Activity activity) {
        try {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            if (decor == null || decor.findViewWithTag(LOCK_COVER_TAG) != null) return;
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
            cover.setBackgroundColor(Color.parseColor("#0A0A0E"));
            cover.setClickable(true);
            cover.setFocusable(true);
            cover.setFocusableInTouchMode(true);
            cover.setElevation(dp(activity, 96));

            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);

            TextView badge = new TextView(activity);
            badge.setText("TINDER X0R");
            badge.setTextColor(Color.parseColor("#FE3C72"));
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setGravity(Gravity.CENTER);
            box.addView(badge);

            TextView hint = new TextView(activity);
            hint.setText(TinderI18n.t("Locked — tap anywhere to unlock", "Đã khóa — chạm để mở khóa"));
            hint.setTextColor(Color.parseColor("#A8A8B3"));
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            hint.setPadding(0, dp(activity, 12), 0, 0);
            hint.setGravity(Gravity.CENTER);
            box.addView(hint);

            cover.addView(box, lp);
            cover.setOnClickListener(v -> {
                promptShowing = false;
                checkAndPromptIfLocked(activity);
            });
            decor.addView(cover, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            cover.requestFocus();
            registerApi33LockBack(activity);
        } catch (Throwable ignored) {
        }
    }

    private static void removeLockCover(Activity activity) {
        try {
            unregisterApi33LockBack(activity);
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            if (decor == null) return;
            View v = decor.findViewWithTag(LOCK_COVER_TAG);
            if (v != null) {
                decor.removeView(v);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void registerApi33LockBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        synchronized (API33_LOCK_BACK_CALLBACKS) {
            if (API33_LOCK_BACK_CALLBACKS.containsKey(activity)) return;
            try {
                Object cb = Api33LockBackHelper.register(activity);
                if (cb != null) {
                    API33_LOCK_BACK_CALLBACKS.put(activity, cb);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void unregisterApi33LockBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object cb;
        synchronized (API33_LOCK_BACK_CALLBACKS) {
            cb = API33_LOCK_BACK_CALLBACKS.remove(activity);
        }
        if (cb != null) {
            try {
                Api33LockBackHelper.unregister(activity, cb);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Outlined helper so Android <33 verifier never touches OnBackInvokedCallback. */
    private static final class Api33LockBackHelper {
        static Object register(Activity activity) {
            if (Build.VERSION.SDK_INT < 33) return null;
            android.window.OnBackInvokedCallback cb = () -> activity.moveTaskToBack(true);
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY, cb);
            return cb;
        }

        static void unregister(Activity activity, Object cb) {
            if (Build.VERSION.SDK_INT < 33 || !(cb instanceof android.window.OnBackInvokedCallback)) return;
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                    (android.window.OnBackInvokedCallback) cb);
        }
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
        Dialog d = activePinDialog.get();
        activePinDialog = new WeakReference<>(null);
        if (d != null) {
            try {
                if (d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
