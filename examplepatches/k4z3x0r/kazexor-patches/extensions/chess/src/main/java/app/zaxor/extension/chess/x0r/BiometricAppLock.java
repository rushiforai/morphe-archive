package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.settings.ChessX0RSettingsActivity;

/**
 * Process-wide Biometric / PBKDF2-SHA256 PIN App Lock & FLAG_SECURE Recents Privacy Shield.
 * 100% non-root, uses standard Android BiometricPrompt (API 28+) with 100k-iter PBKDF2 PIN fallback.
 */
public final class BiometricAppLock {
    public static final String PREF_PIN_HASH = "x0r_lock_pin_hash";
    public static final String PREF_PIN_SALT = "x0r_lock_pin_salt";
    public static final String PREF_RECENTS_SHIELD = "x0r_recents_shield";
    public static final String PREF_GRACE_SEC = "x0r_lock_grace_sec";
    private static final String PREF_FAILED_ATTEMPTS = "x0r_lock_failed_attempts";
    private static final String PREF_LOCKOUT_UNTIL_WALL = "x0r_lock_lockout_until_wall_ms";

    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_MS = 30_000L;
    private static final String TAG_LOCK_VEIL = "zaxor_chess_lock_veil";

    private static volatile boolean unlocked = false;
    private static volatile boolean promptShowing = false;
    private static volatile long backgroundedAtElapsedMs = 0L;
    private static volatile int failedAttempts = 0;
    private static volatile long lockoutUntilElapsedMs = 0L;
    private static WeakReference<Activity> promptActivity = new WeakReference<>(null);
    private static WeakReference<AlertDialog> activeDialog = new WeakReference<>(null);
    private static volatile CancellationSignal activeBiometricCancel = null;
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
        java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final java.util.Map<Activity, Boolean> OWNED_RECENTS_GUARD =
        java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final WeakHashMap<Activity, Boolean> OUR_SECURE_WINDOWS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> VEILED_ACTIVITIES = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> SAVED_A11Y = new WeakHashMap<>();

    private BiometricAppLock() {}

    /** App Lock stays strictly immune to Master Pause. */
    public static boolean enabled() {
        return Features.biometricLockPatched() && Features.isRawEnabled(Features.BIOMETRIC_LOCK);
    }

    /** Fail-closed lock check that also evaluates expired background grace windows before onResume(). */
    public static boolean isLocked() {
        if (!enabled()) return false;
        if (unlocked && backgroundedAtElapsedMs > 0L) {
            long elapsed = SystemClock.elapsedRealtime() - backgroundedAtElapsedMs;
            int grace = graceSeconds();
            if (grace == 0 || elapsed < 0L || elapsed >= grace * 1000L) {
                unlocked = false;
                backgroundedAtElapsedMs = 0L;
            }
        }
        return !unlocked;
    }

    /** Protects any PIN / credential dialog's separate Window against screenshot & MediaProjection capture. */
    public static void secureSensitiveDialog(Dialog dialog) {
        if (dialog == null) return;
        try {
            Window w = dialog.getWindow();
            if (w != null) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {}
    }

    /** Recents Privacy Shield stays strictly immune to Master Pause. */
    public static boolean recentsShieldEnabled() {
        SharedPreferences p = Features.preferences();
        return Features.biometricLockPatched()
            && p != null
            && p.getBoolean(PREF_RECENTS_SHIELD, false);
    }

    public static void setRecentsShieldEnabled(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_RECENTS_SHIELD, on).apply();
        applyRecentsShield(Utils.topActivity());
    }

    public static int graceSeconds() {
        SharedPreferences p = Features.preferences();
        return p == null ? 30 : Math.max(0, p.getInt(PREF_GRACE_SEC, 30));
    }

    public static void setGraceSeconds(int sec) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_GRACE_SEC, Math.max(0, sec)).apply();
    }

    public static boolean hasPin() {
        SharedPreferences p = Features.preferences();
        return p != null && !p.getString(PREF_PIN_HASH, "").isEmpty();
    }

    public static void setPin(String rawPin) {
        SharedPreferences p = Features.preferences();
        if (p == null) return;
        if (rawPin == null || rawPin.trim().isEmpty()) {
            p.edit().remove(PREF_PIN_HASH).remove(PREF_PIN_SALT).apply();
            return;
        }
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = hex(saltBytes);
        String hash = hashPin(rawPin.trim(), salt);
        p.edit().putString(PREF_PIN_SALT, salt).putString(PREF_PIN_HASH, hash).apply();
    }

    private static long nowElapsedMs() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) return v;
        } catch (Throwable ignored) {}
        return System.currentTimeMillis();
    }

    public static long getPinLockoutRemainingSeconds() {
        long now = nowElapsedMs();
        long rem = lockoutUntilElapsedMs - now;
        SharedPreferences p = Features.preferences();
        if (p != null) {
            long wallUntil = p.getLong(PREF_LOCKOUT_UNTIL_WALL, 0L);
            long wallRem = wallUntil - System.currentTimeMillis();
            if (wallRem > LOCKOUT_MS) wallRem = LOCKOUT_MS;
            if (wallRem > rem) rem = wallRem;
        }
        return rem > 0L ? Math.max(1L, (rem + 999L) / 1000L) : 0L;
    }

    public static synchronized boolean verifyPin(String candidate) {
        if (getPinLockoutRemainingSeconds() > 0L) return false;
        long now = nowElapsedMs();
        SharedPreferences p = Features.preferences();
        if (p == null || candidate == null) return false;
        String salt = p.getString(PREF_PIN_SALT, "");
        String expected = p.getString(PREF_PIN_HASH, "");
        if (salt.isEmpty() || expected.isEmpty()) return false;
        boolean ok = constantTimeEquals(expected, hashPin(candidate.trim(), salt));
        if (ok) {
            failedAttempts = 0;
            lockoutUntilElapsedMs = 0L;
            p.edit().remove(PREF_FAILED_ATTEMPTS).remove(PREF_LOCKOUT_UNTIL_WALL).apply();
        } else {
            int persistedFails = Math.max(failedAttempts, p.getInt(PREF_FAILED_ATTEMPTS, 0)) + 1;
            if (persistedFails >= MAX_FAILED_ATTEMPTS) {
                lockoutUntilElapsedMs = now + LOCKOUT_MS;
                failedAttempts = 0;
                p.edit()
                    .putInt(PREF_FAILED_ATTEMPTS, 0)
                    .putLong(PREF_LOCKOUT_UNTIL_WALL, System.currentTimeMillis() + LOCKOUT_MS)
                    .commit();
            } else {
                failedAttempts = persistedFails;
                p.edit().putInt(PREF_FAILED_ATTEMPTS, persistedFails).commit();
            }
        }
        return ok;
    }

    private static boolean isDeviceSecure(Context ctx) {
        if (ctx == null) return false;
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Pure-JVM helper: Android 9 (API 28) and below lack BiometricPrompt.setDeviceCredentialAllowed,
     * so enabling App Lock on API <= 28 requires configuring a local PBKDF2 backup PIN first to
     * guarantee unlockability on PIN-only devices without ever failing open at runtime.
     */
    public static boolean requiresBackupPinOnApi(int sdkInt) {
        return sdkInt > 0 && sdkInt <= 28;
    }

    /**
     * Requires PIN or BiometricPrompt/device-credential verification before disabling App Lock or
     * changing sensitive lock settings. Fails closed on error or cancellation.
     */
    public static void confirmSensitiveChange(Activity activity, Runnable onVerified, Runnable onDenied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDenied != null) onDenied.run();
            return;
        }
        if (hasPin()) {
            EditText pinCheck = new EditText(activity);
            pinCheck.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinCheck.setHint(ChessI18n.t("Nhập mã PIN hiện tại", "Enter current PIN"));
            AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(ChessI18n.t("Xác nhận thay đổi bảo mật", "Confirm Security Change"))
                .setView(pinCheck)
                .setCancelable(false)
                .setPositiveButton(ChessI18n.t("Xác nhận", "Confirm"), (d, w) -> {
                    long rem = getPinLockoutRemainingSeconds();
                    if (rem > 0L) {
                        Utils.toast(ChessI18n.t("Thử lại sau " + rem + "s", "Try again in " + rem + "s"));
                        if (onDenied != null) onDenied.run();
                        return;
                    }
                    if (verifyPin(pinCheck.getText().toString())) {
                        if (onVerified != null) onVerified.run();
                    } else {
                        long newRem = getPinLockoutRemainingSeconds();
                        Utils.toast(newRem > 0L
                            ? ChessI18n.t("Sai quá nhiều lần, tạm khóa " + newRem + "s", "Too many attempts, locked " + newRem + "s")
                            : ChessI18n.t("Sai mã PIN", "Incorrect PIN"));
                        if (onDenied != null) onDenied.run();
                    }
                })
                .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), (d, w) -> {
                    if (onDenied != null) onDenied.run();
                })
                .create();
            secureSensitiveDialog(dialog);
            dialog.show();
            return;
        }
        if (!isDeviceSecure(activity)) {
            if (onVerified != null) onVerified.run();
            return;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(ChessI18n.t("Xác nhận tắt Khóa ứng dụng", "Confirm disabling App Lock"))
                    .setSubtitle(ChessI18n.t("Xác thực sinh trắc học hoặc mã PIN thiết bị", "Authenticate with biometrics or device PIN"));
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(
                        android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT >= 29) {
                    //noinspection deprecation
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton(
                        ChessI18n.t("Hủy", "Cancel"),
                        activity.getMainExecutor(),
                        (d, w) -> {
                            if (onDenied != null) onDenied.run();
                        }
                    );
                }
                CancellationSignal sig = new CancellationSignal();
                builder.build().authenticate(sig, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        if (onVerified != null) onVerified.run();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        if (onDenied != null) onDenied.run();
                    }
                });
                return;
            } catch (Throwable ignored) {}
        }
        if (onDenied != null) onDenied.run();
    }

    public static String hashPin(String pin, String salt) {
        if (pin == null || salt == null) return "";
        try {
            PBEKeySpec spec = new PBEKeySpec(
                pin.toCharArray(),
                salt.getBytes(StandardCharsets.UTF_8),
                PBKDF2_ITERATIONS,
                PBKDF2_KEY_BITS
            );
            try {
                SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
                return hex(skf.generateSecret(spec).getEncoded());
            } finally {
                spec.clearPassword();
            }
        } catch (Throwable fallback) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] out = md.digest((salt + ":" + pin).getBytes(StandardCharsets.UTF_8));
                return hex(out);
            } catch (Throwable t) {
                return "";
            }
        }
    }

    public static void applyRecentsShield(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        boolean shield = recentsShieldEnabled() || isLocked();
        if (shield) {
            if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                synchronized (OUR_SECURE_WINDOWS) {
                    OUR_SECURE_WINDOWS.put(activity, Boolean.TRUE);
                }
            }
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    activity.setRecentsScreenshotEnabled(false);
                    OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
                } catch (Throwable ignored) {}
            }
        } else {
            boolean wasOurs;
            synchronized (OUR_SECURE_WINDOWS) {
                wasOurs = Boolean.TRUE.equals(OUR_SECURE_WINDOWS.remove(activity));
            }
            if (wasOurs) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if (Build.VERSION.SDK_INT >= 33 && !enabled() && !recentsShieldEnabled()
                    && Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))) {
                try {
                    activity.setRecentsScreenshotEnabled(true);
                } catch (Throwable ignored) {}
            }
        }
    }

    /** Protects Recents snapshots BEFORE onActivityStopped whenever App Lock or Recents Shield is enabled. */
    public static void onActivityPaused(Activity activity) {
        if (activity == null) return;
        if (!enabled() && !recentsShieldEnabled()) return;
        if (enabled() || isLocked()) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
        }
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                activity.setRecentsScreenshotEnabled(false);
                OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
            } else {
                Window w = activity.getWindow();
                if (w != null) {
                    if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                        synchronized (OUR_SECURE_WINDOWS) {
                            OUR_SECURE_WINDOWS.put(activity, Boolean.TRUE);
                        }
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void onAppBackgrounded() {
        backgroundedAtElapsedMs = SystemClock.elapsedRealtime();
    }

    private static void cancelActivePrompt() {
        CancellationSignal sig = activeBiometricCancel;
        activeBiometricCancel = null;
        if (sig != null && !sig.isCanceled()) {
            try { sig.cancel(); } catch (Throwable ignored) {}
        }
        AlertDialog dlg = activeDialog.get();
        if (dlg != null) {
            try { dlg.dismiss(); } catch (Throwable ignored) {}
        }
        activeDialog = new WeakReference<>(null);
        promptActivity = new WeakReference<>(null);
        promptShowing = false;
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity != null) {
            unregisterPredictiveBackGuard(activity);
            OWNED_RECENTS_GUARD.remove(activity);
            synchronized (OUR_SECURE_WINDOWS) {
                OUR_SECURE_WINDOWS.remove(activity);
            }
            synchronized (VEILED_ACTIVITIES) {
                VEILED_ACTIVITIES.remove(activity);
            }
            if (promptActivity.get() == activity) {
                cancelActivePrompt();
            }
        }
    }

    private static void attachVeil(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            app.zaxor.extension.chess.settings.QuickMenuDialog.dismissActive();
            Window w = activity.getWindow();
            if (w == null) return;
            View rawDecor = w.getDecorView();
            if (!(rawDecor instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) rawDecor;
            synchronized (VEILED_ACTIVITIES) {
                VEILED_ACTIVITIES.put(activity, Boolean.TRUE);
            }
            // Isolate underlying views from Accessibility Services & TalkBack while locked.
            View content = w.findViewById(android.R.id.content);
            if (content != null) {
                content.setVisibility(View.INVISIBLE);
                content.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            }
            synchronized (SAVED_A11Y) {
                for (int i = 0; i < decor.getChildCount(); i++) {
                    View child = decor.getChildAt(i);
                    if (child == null || TAG_LOCK_VEIL.equals(child.getTag())) continue;
                    if (!SAVED_A11Y.containsKey(child)) {
                        SAVED_A11Y.put(child, child.getImportantForAccessibility());
                    }
                    child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                }
            }
            View existing = decor.findViewWithTag(TAG_LOCK_VEIL);
            if (existing != null) {
                existing.bringToFront();
                registerPredictiveBackGuard(activity);
                return;
            }
            float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout veil = new LinearLayout(activity) {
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
            veil.setTag(TAG_LOCK_VEIL);
            veil.setOrientation(LinearLayout.VERTICAL);
            veil.setGravity(Gravity.CENTER);
            veil.setBackgroundColor(0xFF0A0D10);
            veil.setClickable(true);
            veil.setFocusable(true);
            veil.setFocusableInTouchMode(true);
            veil.setElevation(32f * d);

            TextView title = new TextView(activity);
            title.setText(ChessI18n.t("Chess X0R đang khóa", "Chess X0R Locked"));
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            veil.addView(title);

            Button retry = new Button(activity);
            retry.setText(ChessI18n.t("Mở khóa", "Unlock"));
            retry.setAllCaps(false);
            retry.setTextColor(Color.WHITE);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF81B64C);
            bg.setCornerRadius(14f * d);
            retry.setBackground(bg);
            retry.setPadding(Math.round(28 * d), Math.round(10 * d), Math.round(28 * d), Math.round(10 * d));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Math.round(18 * d);
            retry.setOnClickListener(v -> {
                if (!promptShowing) showUnlockPrompt(activity);
            });
            veil.addView(retry, lp);

            decor.addView(veil, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            veil.bringToFront();
            veil.requestFocus();
            registerPredictiveBackGuard(activity);
        } catch (Throwable ignored) {}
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
                new Class<?>[] { cbClass },
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("onBackInvoked".equals(name)) {
                        Activity a = hostRef.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            try { a.moveTaskToBack(true); } catch (Throwable ignored) {}
                        }
                        return null;
                    }
                    if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                    if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                    if ("toString".equals(name)) return "ChessAppLockBackGuard";
                    return null;
                });
            dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                .invoke(dispatcher, 1000000, cb);
            BACK_INVOKED_CALLBACKS.put(activity, cb);
        } catch (Throwable ignored) {}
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
        } catch (Throwable ignored) {}
    }

    private static void removeVeil(Activity activity) {
        unregisterPredictiveBackGuard(activity);
        if (activity == null) return;
        synchronized (VEILED_ACTIVITIES) {
            VEILED_ACTIVITIES.remove(activity);
        }
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View content = w.findViewById(android.R.id.content);
            if (content != null) {
                content.setVisibility(View.VISIBLE);
                content.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            }
            View rawDecor = w.getDecorView();
            if (rawDecor instanceof ViewGroup) {
                ViewGroup decor = (ViewGroup) rawDecor;
                View existing = decor.findViewWithTag(TAG_LOCK_VEIL);
                if (existing != null) decor.removeView(existing);
                synchronized (SAVED_A11Y) {
                    for (int i = 0; i < decor.getChildCount(); i++) {
                        View child = decor.getChildAt(i);
                        if (child == null) continue;
                        Integer orig = SAVED_A11Y.remove(child);
                        if (orig != null) {
                            child.setImportantForAccessibility(orig);
                        }
                    }
                }
            }
            if (activity instanceof ChessX0RSettingsActivity && !isLocked()) {
                ((ChessX0RSettingsActivity) activity).ensureMounted();
            }
        } catch (Throwable ignored) {}
    }

    private static void removeAllVeils() {
        List<Activity> copy;
        synchronized (VEILED_ACTIVITIES) {
            copy = new ArrayList<>(VEILED_ACTIVITIES.keySet());
            VEILED_ACTIVITIES.clear();
        }
        for (Activity a : copy) {
            removeVeil(a);
            applyRecentsShield(a);
        }
    }

    /** Split-screen guard: attaches opaque lock veil before onActivityResumed runs. */
    public static void onActivityStarted(Activity activity) {
        if (activity == null || !enabled()) return;
        String cls = activity.getClass().getName();
        if (cls.endsWith("CrashActivity") || cls.endsWith("DiscordCallbackActivity")) return;
        if (unlocked && backgroundedAtElapsedMs > 0L) {
            long elapsed = SystemClock.elapsedRealtime() - backgroundedAtElapsedMs;
            int grace = graceSeconds();
            if (grace == 0 || elapsed < 0L || elapsed >= grace * 1000L) {
                unlocked = false;
            }
        }
        if (!unlocked) {
            applyRecentsShield(activity);
            attachVeil(activity);
        }
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !enabled()) {
            removeVeil(activity);
            return;
        }
        String cls = activity.getClass().getName();
        if (cls.endsWith("CrashActivity") || cls.endsWith("DiscordCallbackActivity")) return;
        if (unlocked && backgroundedAtElapsedMs > 0L) {
            long elapsed = SystemClock.elapsedRealtime() - backgroundedAtElapsedMs;
            backgroundedAtElapsedMs = 0L;
            int grace = graceSeconds();
            if (grace == 0 || elapsed < 0L || elapsed >= grace * 1000L) {
                unlocked = false;
            }
        }
        // Fail-closed: if a different activity (e.g. exported zaxor-chess://settings) resumed while
        // locked, cancel the stale prompt on the backgrounded host and re-prompt on the foreground activity!
        if (promptShowing) {
            Activity host = promptActivity.get();
            if (host == null || host.isFinishing() || host.isDestroyed() || host != activity) {
                cancelActivePrompt();
            }
        }
        if (unlocked) {
            removeVeil(activity);
            applyRecentsShield(activity);
            return;
        }
        applyRecentsShield(activity);
        attachVeil(activity);
        if (promptShowing) return;
        showUnlockPrompt(activity);
    }

    private static void showUnlockPrompt(Activity activity) {
        promptShowing = true;
        promptActivity = new WeakReference<>(activity);
        attachVeil(activity);
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(ChessI18n.t("Mở khóa Chess X0R", "Unlock Chess X0R"))
                    .setSubtitle(ChessI18n.t("Xác thực để tiếp tục vào ứng dụng", "Authenticate to access Chess.com"));
                if (Build.VERSION.SDK_INT >= 30 && !hasPin()) {
                    builder.setAllowedAuthenticators(
                        android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT == 29 && !hasPin()) {
                    //noinspection deprecation
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton(
                        hasPin() ? ChessI18n.t("Dùng mã PIN", "Use PIN") : ChessI18n.t("Thoát", "Exit"),
                        activity.getMainExecutor(),
                        (d, w) -> {
                            activeBiometricCancel = null;
                            promptShowing = false;
                            if (hasPin()) {
                                showPinDialog(activity);
                            } else {
                                activity.finishAffinity();
                            }
                        }
                    );
                }
                final CancellationSignal sig = new CancellationSignal();
                activeBiometricCancel = sig;
                builder.build().authenticate(
                    sig,
                    activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            if (activeBiometricCancel != sig) return;
                            activeBiometricCancel = null;
                            unlocked = true;
                            backgroundedAtElapsedMs = 0L;
                            failedAttempts = 0;
                            lockoutUntilElapsedMs = 0L;
                            promptShowing = false;
                            promptActivity = new WeakReference<>(null);
                            removeAllVeils();
                            applyRecentsShield(activity);
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            if (activeBiometricCancel != sig) return;
                            activeBiometricCancel = null;
                            promptShowing = false;
                            if (hasPin()) {
                                showPinDialog(activity);
                            }
                            // Fail closed: keep opaque lock veil with Unlock button on screen
                        }
                    }
                );
                return;
            } catch (Throwable ignored) {
                activeBiometricCancel = null;
                promptShowing = false;
            }
        }
        if (hasPin()) {
            showPinDialog(activity);
        } else if (!isDeviceSecure(activity)) {
            // Only pass through when neither a local PIN nor an OS screen lock is configured.
            unlocked = true;
            promptShowing = false;
            promptActivity = new WeakReference<>(null);
            removeAllVeils();
            applyRecentsShield(activity);
        } else {
            // Fail closed: keep opaque lock veil visible when device IS secured.
            promptShowing = false;
        }
    }

    private static void showPinDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            promptShowing = false;
            return;
        }
        promptShowing = true;
        promptActivity = new WeakReference<>(activity);
        attachVeil(activity);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Utils.dp(20);
        box.setPadding(pad, Utils.dp(12), pad, Utils.dp(8));

        TextView msg = new TextView(activity);
        msg.setText(ChessI18n.t("Nhập mã PIN Chess X0R để mở khóa:", "Enter your Chess X0R PIN to unlock:"));
        box.addView(msg);

        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint("PIN");
        box.addView(input);

        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setTitle(ChessI18n.t("Khóa Chess X0R", "Chess X0R Lock"))
            .setView(box)
            .setCancelable(false)
            .setPositiveButton(ChessI18n.t("Mở khóa", "Unlock"), null)
            .setNegativeButton(ChessI18n.t("Thoát", "Exit"), (d, w) -> {
                promptShowing = false;
                activity.finishAffinity();
            })
            .create();

        dialog.setOnDismissListener(di -> {
            if (activeDialog.get() == dialog) {
                promptShowing = false;
                activeDialog = new WeakReference<>(null);
                promptActivity = new WeakReference<>(null);
            }
        });

        dialog.setOnShowListener(di -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            long secs = getPinLockoutRemainingSeconds();
            if (secs > 0L) {
                input.setError(ChessI18n.t("Thử lại sau " + secs + "s", "Try again in " + secs + "s"));
                return;
            }
            if (verifyPin(input.getText().toString())) {
                unlocked = true;
                backgroundedAtElapsedMs = 0L;
                promptShowing = false;
                dialog.dismiss();
                removeAllVeils();
                applyRecentsShield(activity);
            } else {
                input.setText("");
                long newSecs = getPinLockoutRemainingSeconds();
                if (newSecs > 0L) {
                    input.setError(ChessI18n.t("Sai quá nhiều lần, tạm khóa " + newSecs + "s", "Too many attempts, locked for " + newSecs + "s"));
                } else {
                    input.setError(ChessI18n.t("Sai mã PIN", "Incorrect PIN"));
                }
            }
        }));
        activeDialog = new WeakReference<>(dialog);
        secureSensitiveDialog(dialog);
        dialog.show();
    }

    private static String hex(byte[] data) {
        char[] chars = new char[data.length * 2];
        final char[] digits = "0123456789abcdef".toCharArray();
        for (int i = 0; i < data.length; i++) {
            int v = data[i] & 0xFF;
            chars[i * 2] = digits[v >>> 4];
            chars[i * 2 + 1] = digits[v & 0x0F];
        }
        return new String(chars);
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int diff = 0;
        for (int i = 0; i < a.length(); i++) {
            diff |= a.charAt(i) ^ b.charAt(i);
        }
        return diff == 0;
    }
}
