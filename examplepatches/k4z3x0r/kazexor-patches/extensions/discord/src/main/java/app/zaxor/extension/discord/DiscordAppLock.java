// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordAppLock.java
// Java / Android API 26+ / Hardened Wave G PBKDF2-100k PIN, Reboot-Persistent Lockout, BIOMETRIC_STRONG & Owned FLAG_SECURE

package app.zaxor.extension.discord;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.provider.Settings;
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
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@SuppressWarnings("unused")
public final class DiscordAppLock {

    private static final String COVER_TAG = "zaxor_discord_lock_cover";
    private static final String PBKDF2_PREFIX = "pbkdf2_sha256_100k$";
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final int MAX_FREE_ATTEMPTS = 5;
    private static final long BASE_LOCKOUT_MS = 30_000L;
    private static final long MAX_LOCKOUT_MS = 15 * 60_000L;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Set<Window> OWNED_RECENTS_GUARD = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Dialog> OWNED_DIALOGS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Activity, Object> API33_BACK_CALLBACKS = new WeakHashMap<>();

    private static volatile Context appContext;
    private static volatile boolean unlocked;
    private static volatile long lastBackgroundElapsedMs;
    private static volatile boolean promptShowing;
    private static volatile CancellationSignal activeCancellation;
    private static volatile WeakReference<Activity> promptedActivity = new WeakReference<>(null);
    private static volatile Runnable pendingUnlockAction;

    private DiscordAppLock() {
    }

    public static void init(Context ctx) {
        if (ctx != null) appContext = ctx.getApplicationContext();
    }

    private static long monotonicElapsedMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.nanoTime() / 1_000_000L;
        }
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

    public static boolean isLockEnabled() {
        return DiscordSettings.isApplied(DiscordPatchFeature.BIOMETRIC_APP_LOCK)
                && DiscordSettings.isFeatureToggledOn(DiscordPatchFeature.BIOMETRIC_APP_LOCK);
    }

    public static boolean isCurrentlyLocked() {
        if (!isLockEnabled()) return false;
        if (unlocked && lastBackgroundElapsedMs > 0L) {
            int graceSec = DiscordSettings.getLockTimeoutSeconds();
            if (graceSec <= 0) {
                unlocked = false;
            } else {
                long elapsed = monotonicElapsedMs() - lastBackgroundElapsedMs;
                if (elapsed < 0L || elapsed >= graceSec * 1000L) unlocked = false;
            }
        }
        return !unlocked;
    }

    public static boolean isRecentsShieldRequired() {
        if (isLockEnabled() && (!unlocked || DiscordSettings.isRecentsShieldWithLockEnabled())) return true;
        return DiscordSettings.isApplied(DiscordPatchFeature.PRIVACY_RECENTS_SHIELD)
                && DiscordSettings.isFeatureToggledOn(DiscordPatchFeature.PRIVACY_RECENTS_SHIELD);
    }

    public static void markSessionUnlocked() {
        unlocked = true;
        lastBackgroundElapsedMs = 0L;
    }

    public static void onAppBackgrounded() {
        lastBackgroundElapsedMs = monotonicElapsedMs();
        if (DiscordSettings.getLockTimeoutSeconds() <= 0) unlocked = false;
        pendingUnlockAction = null;
        dismissActivePrompt();
        if (isLockEnabled()) {
            Activity top = DiscordRuntime.getTopActivity();
            if (top != null) app.zaxor.aurora.AuroraComponents.dismissAllForActivity(top);
            dismissAllOwnedDialogs();
        }
    }

    public static void onAppForegrounded() {
        if (!isLockEnabled()) return;
        int graceSec = DiscordSettings.getLockTimeoutSeconds();
        if (graceSec <= 0) {
            unlocked = false;
        } else if (lastBackgroundElapsedMs > 0L) {
            long elapsed = monotonicElapsedMs() - lastBackgroundElapsedMs;
            if (elapsed < 0L || elapsed >= graceSec * 1000L) unlocked = false;
        }
        lastBackgroundElapsedMs = 0L;
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        if (promptedActivity.get() == activity) dismissActivePrompt();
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
                if (owned) w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void secureDialog(Dialog dialog) {
        if (dialog == null) return;
        Window w = dialog.getWindow();
        if (w == null) return;
        try {
            if (isRecentsShieldRequired()) w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            else w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } catch (Throwable ignored) {
        }
    }

    public static void trackOwnedDialog(Dialog dialog) {
        if (dialog == null) return;
        synchronized (OWNED_DIALOGS) {
            OWNED_DIALOGS.add(dialog);
        }
    }

    public static void dismissAllOwnedDialogs() {
        List<Dialog> snap;
        synchronized (OWNED_DIALOGS) {
            snap = new ArrayList<>(OWNED_DIALOGS);
            OWNED_DIALOGS.clear();
        }
        for (Dialog d : snap) {
            try {
                if (d != null && d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- Hardened PBKDF2-100k PIN & Cross-Reboot Lockout ----

    public static boolean hasCustomPin() {
        SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return false;
        String h = sp.getString(DiscordSettings.KEY_PIN_HASH, "");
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
            DiscordLogger.error("PBKDF2 hash failed", e);
            return null;
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }

    public static boolean verifyPinHash(String candidatePin, String storedHash) {
        if (candidatePin == null || storedHash == null || !storedHash.startsWith(PBKDF2_PREFIX)) return false;
        String[] parts = storedHash.split("\\$");
        if (parts.length != 3) return false;
        PBEKeySpec spec = null;
        try {
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            if (salt.length < SALT_BYTES || expected.length != (PBKDF2_KEY_BITS / 8)) return false;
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
        SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return false;
        String hashed = hashPinPbkdf2(pin);
        if (hashed == null) return false;
        sp.edit()
                .putString(DiscordSettings.KEY_PIN_HASH, hashed)
                .putInt(DiscordSettings.KEY_PIN_FAIL_COUNT, 0)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                .commit();
        return true;
    }

    public static void clearCustomPin() {
        SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return;
        sp.edit()
                .remove(DiscordSettings.KEY_PIN_HASH)
                .putInt(DiscordSettings.KEY_PIN_FAIL_COUNT, 0)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                .commit();
    }

    public static long getRemainingLockoutMs() {
        SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return 0L;
        long until = sp.getLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, 0L);
        long savedDur = Math.min(MAX_LOCKOUT_MS, Math.max(0L, sp.getLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)));
        if (until <= 0L && savedDur <= 0L) return 0L;

        int savedBoot = sp.getInt(DiscordSettings.KEY_PIN_LOCKOUT_BOOT, -1);
        int curBoot = currentBootCount();
        long nowMono = monotonicElapsedMs();
        boolean rebooted = (savedBoot >= 0 && curBoot >= 0 && savedBoot != curBoot)
                || (until - nowMono > MAX_LOCKOUT_MS);
        if (rebooted) {
            // Never shorten lockout via mutable wall clock or reset fail count on reboot/expiry.
            long rem = savedDur > 0L ? savedDur : BASE_LOCKOUT_MS;
            sp.edit()
                    .putLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, nowMono + rem)
                    .putInt(DiscordSettings.KEY_PIN_LOCKOUT_BOOT, curBoot)
                    .putLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, rem)
                    .commit();
            return rem;
        }
        long remMono = Math.max(0L, Math.min(MAX_LOCKOUT_MS, until - nowMono));
        if (remMono <= 0L && savedDur > 0L) {
            // Clear expired lockout duration only; keep KEY_PIN_FAIL_COUNT intact until valid PIN auth!
            sp.edit()
                    .putLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                    .putLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                    .commit();
        }
        return remMono;
    }

    private static void recordPinFailure() {
        SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return;
        int fails = sp.getInt(DiscordSettings.KEY_PIN_FAIL_COUNT, 0) + 1;
        SharedPreferences.Editor ed = sp.edit().putInt(DiscordSettings.KEY_PIN_FAIL_COUNT, fails);
        if (fails >= MAX_FREE_ATTEMPTS) {
            int shift = Math.min(fails - MAX_FREE_ATTEMPTS, 6);
            long dur = Math.min(MAX_LOCKOUT_MS, BASE_LOCKOUT_MS << shift);
            ed.putLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, monotonicElapsedMs() + dur);
            ed.putLong(DiscordSettings.KEY_PIN_LOCKOUT_WALL_MS, System.currentTimeMillis() + dur);
            ed.putLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, dur);
            ed.putInt(DiscordSettings.KEY_PIN_LOCKOUT_BOOT, currentBootCount());
        }
        ed.commit();
    }

    private static void resetPinFailures() {
        SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return;
        sp.edit()
                .putInt(DiscordSettings.KEY_PIN_FAIL_COUNT, 0)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_WALL_MS, 0L)
                .putLong(DiscordSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                .commit();
    }

    public static boolean isSystemAuthenticatorAvailable(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                return bm != null && bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS;
            } catch (Throwable ignored) {
                return false;
            }
        }
        if (Build.VERSION.SDK_INT == 29) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                if (bm != null && bm.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS) return true;
                KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
                return km != null && km.isDeviceSecure();
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    public static boolean isDeviceAuthAvailable(Context ctx) {
        return ctx != null && (hasCustomPin() || isSystemAuthenticatorAvailable(ctx));
    }

    private static boolean canUseBiometricStrong(Context ctx) {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                BiometricManager bm = ctx.getSystemService(BiometricManager.class);
                return bm != null && bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        == BiometricManager.BIOMETRIC_SUCCESS;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public static void checkAndPromptIfLocked(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isCurrentlyLocked()) {
            removeLockCover(activity);
            return;
        }
        showLockCover(activity);
        startAuthFlow(activity, false, null, null);
    }

    public static void runWhenUnlocked(Activity activity, Runnable onUnlocked) {
        if (activity == null || onUnlocked == null) return;
        if (!isCurrentlyLocked()) {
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
            Toast.makeText(activity,
                    DiscordI18n.t("Hãy thiết lập mã PIN hoặc khóa sinh trắc học trước",
                            "Set a PIN or system biometric lock first"),
                    Toast.LENGTH_LONG).show();
            if (onCancel != null) onCancel.run();
        }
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
                    .setTitle(DiscordI18n.t("Khóa bảo mật Discord X0R", "Discord X0R Security Lock"))
                    .setSubtitle(isConfirmOnly
                            ? DiscordI18n.t("Xác thực để đổi cài đặt bảo mật", "Authenticate to change security settings")
                            : DiscordI18n.t("Xác thực để mở khóa Discord", "Authenticate to unlock Discord"));

            if (hasCustomPin()) {
                if (Build.VERSION.SDK_INT >= 30) {
                    builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG);
                    builder.setConfirmationRequired(true);
                }
                builder.setNegativeButton(
                        DiscordI18n.t("Dùng mã PIN", "Use PIN"),
                        activity.getMainExecutor(),
                        (d, w) -> {
                            if (activeCancellation != signal) return;
                            promptShowing = false;
                            showPinDialog(activity, isConfirmOnly, onSuccess, onCancel);
                        });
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
                        lastBackgroundElapsedMs = 0L;
                        removeLockCover(activity);
                        DiscordWindowController.applyToActivity(activity);
                        Runnable pending = pendingUnlockAction;
                        pendingUnlockAction = null;
                        if (onSuccess != null) onSuccess.run();
                        else if (pending != null) pending.run();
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
            if (hasCustomPin()) showPinDialog(activity, isConfirmOnly, onSuccess, onCancel);
            else if (onCancel != null) onCancel.run();
        }
    }

    private static void showPinDialog(Activity activity, boolean isConfirmOnly, Runnable onSuccess, Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || promptShowing) return;
        long rem = getRemainingLockoutMs();
        if (rem > 0L) {
            long sec = (rem + 999L) / 1000L;
            Toast.makeText(activity.getApplicationContext(),
                    DiscordI18n.t("Tạm khóa mã PIN còn " + sec + " giây", "PIN locked for " + sec + "s"),
                    Toast.LENGTH_LONG).show();
            if (isConfirmOnly && onCancel != null) onCancel.run();
            return;
        }
        promptShowing = true;
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(DiscordI18n.t("Nhập mã PIN...", "Enter PIN..."));
        int pad = (int) (18 * activity.getResources().getDisplayMetrics().density);
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setPadding(pad, pad / 2, pad, 0);
        wrap.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(DiscordI18n.t("Mã PIN Discord X0R", "Discord X0R PIN"))
                .setView(wrap)
                .setCancelable(isConfirmOnly)
                .setPositiveButton(DiscordI18n.t("Mở khóa", "Unlock"), null)
                .setNegativeButton(DiscordI18n.t("Hủy", "Cancel"), (d, w) -> {
                    if (isConfirmOnly) {
                        if (onCancel != null) onCancel.run();
                    } else {
                        activity.moveTaskToBack(true);
                    }
                })
                .create();
        secureDialog(dlg);
        trackOwnedDialog(dlg);
        dlg.setOnShowListener(di -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            long lockRem = getRemainingLockoutMs();
            if (lockRem > 0L) {
                Toast.makeText(activity,
                        DiscordI18n.t("Đang tạm khóa " + ((lockRem + 999L) / 1000L) + "s",
                                "Locked for " + ((lockRem + 999L) / 1000L) + "s"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            String entered = input.getText() != null ? input.getText().toString() : "";
            SharedPreferences sp = DiscordSettings.rawPrefs();
            String stored = sp != null ? sp.getString(DiscordSettings.KEY_PIN_HASH, "") : "";
            v.setEnabled(false);
            new Thread(() -> {
                final boolean ok = verifyPinHash(entered, stored);
                activity.runOnUiThread(() -> {
                    v.setEnabled(true);
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (ok) {
                        resetPinFailures();
                        dlg.dismiss();
                        if (!isConfirmOnly) {
                            unlocked = true;
                            lastBackgroundElapsedMs = 0L;
                            removeLockCover(activity);
                            DiscordWindowController.applyToActivity(activity);
                            Runnable pending = pendingUnlockAction;
                            pendingUnlockAction = null;
                            if (onSuccess != null) onSuccess.run();
                            else if (pending != null) pending.run();
                        } else if (onSuccess != null) {
                            onSuccess.run();
                        }
                    } else {
                        recordPinFailure();
                        input.setText("");
                        Toast.makeText(activity, DiscordI18n.t("Sai mã PIN", "Incorrect PIN"), Toast.LENGTH_SHORT).show();
                    }
                });
            }, "DiscordX0R-PinVerify").start();
        }));
        dlg.setOnDismissListener(di -> promptShowing = false);
        dlg.show();
    }

    public static void showLockCover(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(COVER_TAG) != null) return;

        FrameLayout cover = new FrameLayout(activity);
        cover.setTag(COVER_TAG);
        cover.setBackgroundColor(Color.parseColor("#FF0B0E17"));
        cover.setClickable(true);
        cover.setFocusable(true);
        cover.setFocusableInTouchMode(true);
        cover.setElevation(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 32f, activity.getResources().getDisplayMetrics()));
        cover.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                activity.moveTaskToBack(true);
                return true;
            }
            return false;
        });

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        TextView title = new TextView(activity);
        title.setText("Discord X0R");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setGravity(Gravity.CENTER);
        col.addView(title);

        TextView btn = new TextView(activity);
        btn.setText(DiscordI18n.t("Chạm để mở khóa", "Tap to Unlock"));
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(15f);
        float d = activity.getResources().getDisplayMetrics().density;
        btn.setPadding((int) (24 * d), (int) (12 * d), (int) (24 * d), (int) (12 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FF5865F2"));
        bg.setCornerRadius(24 * d);
        btn.setBackground(bg);
        btn.setOnClickListener(v -> startAuthFlow(activity, false, pendingUnlockAction, null));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (18 * d);
        col.addView(btn, lp);

        cover.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        root.addView(cover, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cover.bringToFront();
        cover.requestFocus();
        registerApi33LockBack(activity);
    }

    public static void removeLockCover(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (decor instanceof ViewGroup) {
            View existing = ((ViewGroup) decor).findViewWithTag(COVER_TAG);
            if (existing != null) ((ViewGroup) decor).removeView(existing);
        }
        unregisterApi33LockBack(activity);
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
    }

    private static void registerApi33LockBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        synchronized (API33_BACK_CALLBACKS) {
            if (API33_BACK_CALLBACKS.containsKey(activity)) return;
            try {
                Class<?> cbCls = Class.forName("android.window.OnBackInvokedCallback");
                Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                        cbCls.getClassLoader(), new Class<?>[]{cbCls},
                        (p, m, a) -> {
                            if ("onBackInvoked".equals(m.getName()) && isCurrentlyLocked()) {
                                activity.moveTaskToBack(true);
                            }
                            return null;
                        });
                Object dispatcher = activity.getClass().getMethod("getOnBackInvokedDispatcher").invoke(activity);
                if (dispatcher != null) {
                    dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbCls)
                            .invoke(dispatcher, 1000000, proxy);
                    API33_BACK_CALLBACKS.put(activity, proxy);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void unregisterApi33LockBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object proxy;
        synchronized (API33_BACK_CALLBACKS) {
            proxy = API33_BACK_CALLBACKS.remove(activity);
        }
        if (proxy == null) return;
        try {
            Class<?> cbCls = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = activity.getClass().getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher != null) {
                dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbCls).invoke(dispatcher, proxy);
            }
        } catch (Throwable ignored) {
        }
    }
}
