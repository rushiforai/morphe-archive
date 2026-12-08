// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookAppLock.java
// Java / Android API 26+ / Wave-G hardened BIOMETRIC_STRONG + PBKDF2-100k PIN Lock with Tamper-Proof BOOT_COUNT Lockout

package app.zaxor.extension.facebook;

import android.app.Activity;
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
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraTokens;

public final class FacebookAppLock {

    private static final String LOCK_TAG = "zaxor_fb_lock_overlay";
    private static final int PBKDF2_ITERS = 100_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final int HASH_BITS = HASH_BYTES * 8;
    private static final int MAX_FAILS = 5;
    private static final long BASE_LOCKOUT_MS = 30_000L;
    private static final long MAX_LOCKOUT_MS = 1_800_000L;

    private static final ExecutorService CRYPTO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FacebookX0R-LockCrypto");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean PROMPT_OPEN = new AtomicBoolean(false);
    private static final Object PIN_LOCK = new Object();

    private static volatile CancellationSignal activeCancelSignal;
    private static volatile Context appContextForBootCount;
    private static volatile boolean unlocked = false;
    private static volatile long backgroundedElapsedMs = 0L;

    private FacebookAppLock() {}

    public static boolean isLockRequired() {
        return FacebookSettings.isFeatureActive(FacebookPatchFeature.BIOMETRIC_APP_LOCK);
    }

    public static boolean isRecentsShieldRequired() {
        return FacebookSettings.isFeatureActive(FacebookPatchFeature.BIOMETRIC_APP_LOCK)
                && FacebookSettings.isRecentsShieldEnabled();
    }

    public static void secureDialog(android.app.Dialog dialog) {
        if (dialog == null || dialog.getWindow() == null) return;
        if (isRecentsShieldRequired()) {
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            dialog.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    /** True only when the device has a configured PIN or API 30+ BIOMETRIC_STRONG/DEVICE_CREDENTIAL enrolled. */
    public static boolean canEnableAppLock(Context ctx) {
        if (hasPinConfigured()) return true;
        if (ctx == null || Build.VERSION.SDK_INT < 30) return false;
        try {
            BiometricManager bm = ctx.getSystemService(BiometricManager.class);
            if (bm == null) return false;
            int authTypes = BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            return bm.canAuthenticate(authTypes) == BiometricManager.BIOMETRIC_SUCCESS;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isCurrentlyLocked() {
        if (!isLockRequired()) return false;
        if (unlocked && backgroundedElapsedMs > 0L) {
            long elapsedSec = (SystemClock.elapsedRealtime() - backgroundedElapsedMs) / 1000L;
            if (elapsedSec >= FacebookSettings.getLockTimeoutSec()) {
                unlocked = false;
            }
        }
        return !unlocked;
    }

    public static void onActivityPaused(Activity activity) {
        cancelActivePrompt();
    }

    public static void onAppBackgrounded(Activity topActivity) {
        cancelActivePrompt();
        if (!isLockRequired()) return;
        backgroundedElapsedMs = SystemClock.elapsedRealtime();
        if (FacebookSettings.getLockTimeoutSec() == 0) unlocked = false;
        if (topActivity != null) {
            FacebookWindowController.removeFloatingPill(topActivity);
            AuroraComponents.dismissAllForActivity(topActivity);
        }
    }

    public static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        appContextForBootCount = activity.getApplicationContext();
        if (!isLockRequired()) return;
        if (unlocked && backgroundedElapsedMs > 0L) {
            long elapsedSec = (SystemClock.elapsedRealtime() - backgroundedElapsedMs) / 1000L;
            if (elapsedSec >= FacebookSettings.getLockTimeoutSec()) unlocked = false;
        }
        backgroundedElapsedMs = 0L;
        if (!unlocked) {
            FacebookWindowController.removeFloatingPill(activity);
            AuroraComponents.dismissAllForActivity(activity);
            showLockOverlay(activity, false);
        }
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        appContextForBootCount = activity.getApplicationContext();
        if (!isLockRequired()) {
            removeOverlay(activity);
            return;
        }
        if (isCurrentlyLocked()) {
            FacebookWindowController.removeFloatingPill(activity);
            showLockOverlay(activity, true);
        } else {
            removeOverlay(activity);
        }
    }

    private static void cancelActivePrompt() {
        CancellationSignal sig = activeCancelSignal;
        activeCancelSignal = null;
        if (sig != null) {
            try { sig.cancel(); } catch (Throwable ignored) {}
        }
        PROMPT_OPEN.set(false);
    }

    public static boolean hasPinConfigured() {
        SharedPreferences sp = FacebookSettings.getPrefsForSecurity();
        if (sp == null) return false;
        String stored = sp.getString(FacebookSettings.KEY_PIN_HASH, null);
        return stored != null && stored.startsWith("pbkdf2_v1$");
    }

    public interface PinSaveCallback {
        void onResult(boolean ok);
    }

    public static void saveNewPinAsync(String pin, PinSaveCallback cb) {
        CRYPTO_EXEC.execute(() -> {
            boolean ok = saveNewPinSync(pin);
            if (cb != null) MAIN.post(() -> cb.onResult(ok));
        });
    }

    public static void clearPinAsync(PinSaveCallback cb) {
        CRYPTO_EXEC.execute(() -> {
            boolean ok = clearPinSync();
            if (cb != null) MAIN.post(() -> cb.onResult(ok));
        });
    }

    public static boolean saveNewPinSync(String pin) {
        if (pin == null || pin.length() < 4 || pin.length() > 16) return false;
        synchronized (PIN_LOCK) {
            SharedPreferences sp = FacebookSettings.getPrefsForSecurity();
            if (sp == null) return false;
            String encoded = hashPin(pin);
            if (encoded == null) return false;
            return sp.edit()
                    .putString(FacebookSettings.KEY_PIN_HASH, encoded)
                    .putInt(FacebookSettings.KEY_PIN_FAIL_COUNT, 0)
                    .putLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                    .putInt(FacebookSettings.KEY_PIN_LOCKOUT_BOOT_COUNT, -1)
                    .putLong(FacebookSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                    .commit();
        }
    }

    public static boolean clearPinSync() {
        synchronized (PIN_LOCK) {
            SharedPreferences sp = FacebookSettings.getPrefsForSecurity();
            if (sp == null) return false;
            return sp.edit()
                    .remove(FacebookSettings.KEY_PIN_HASH)
                    .putInt(FacebookSettings.KEY_PIN_FAIL_COUNT, 0)
                    .putLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                    .putInt(FacebookSettings.KEY_PIN_LOCKOUT_BOOT_COUNT, -1)
                    .putLong(FacebookSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                    .commit();
        }
    }

    private static int readBootCount() {
        Context ctx = appContextForBootCount;
        if (ctx == null) return -1;
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /**
     * Tamper-proof monotonic lockout:
     * - Same boot (matched via Settings.Global.BOOT_COUNT): strictly uses elapsedRealtime(), immune to Date/Time jumps.
     * - Across reboot (BOOT_COUNT changed): re-anchors remaining duration monotonically on the new boot so neither
     *   rebooting nor advancing the wall clock can bypass exponential PIN lockout.
     */
    public static long getRemainingLockoutMs() {
        synchronized (PIN_LOCK) {
            SharedPreferences sp = FacebookSettings.getPrefsForSecurity();
            if (sp == null) return 0L;
            long dur = sp.getLong(FacebookSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L);
            if (dur <= 0L) return 0L;
            long nowMono = SystemClock.elapsedRealtime();
            long monoUntil = sp.getLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, 0L);
            int savedBootCount = sp.getInt(FacebookSettings.KEY_PIN_LOCKOUT_BOOT_COUNT, -1);
            int curBootCount = readBootCount();

            boolean sameBoot = (savedBootCount >= 0 && curBootCount == savedBootCount)
                    || (savedBootCount < 0 && monoUntil > 0L && monoUntil - nowMono <= dur + 5_000L);
            if (sameBoot) {
                long rem = monoUntil - nowMono;
                if (rem <= 0L) {
                    // Clear duration only; keep KEY_PIN_FAIL_COUNT intact so next wrong attempt escalates immediately!
                    sp.edit().putLong(FacebookSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                            .putLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, 0L).commit();
                    return 0L;
                }
                return rem;
            }

            // Reboot occurred while locked out -> re-anchor dur monotonically on the new boot!
            long newUntil = nowMono + dur;
            sp.edit().putLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, newUntil)
                    .putInt(FacebookSettings.KEY_PIN_LOCKOUT_BOOT_COUNT, curBootCount)
                    .commit();
            return dur;
        }
    }

    public static boolean verifyPinSync(String candidate) {
        if (candidate == null || candidate.isEmpty()) return false;
        synchronized (PIN_LOCK) {
            if (getRemainingLockoutMs() > 0L) return false;
            SharedPreferences sp = FacebookSettings.getPrefsForSecurity();
            if (sp == null) return false;
            String stored = sp.getString(FacebookSettings.KEY_PIN_HASH, null);
            boolean ok = verifyStoredHash(stored, candidate);
            if (ok) {
                sp.edit()
                        .putInt(FacebookSettings.KEY_PIN_FAIL_COUNT, 0)
                        .putLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, 0L)
                        .putInt(FacebookSettings.KEY_PIN_LOCKOUT_BOOT_COUNT, -1)
                        .putLong(FacebookSettings.KEY_PIN_LOCKOUT_DUR_MS, 0L)
                        .commit();
                return true;
            }
            int fails = sp.getInt(FacebookSettings.KEY_PIN_FAIL_COUNT, 0) + 1;
            SharedPreferences.Editor ed = sp.edit().putInt(FacebookSettings.KEY_PIN_FAIL_COUNT, fails);
            if (fails >= MAX_FAILS) {
                int exp = Math.min(6, fails - MAX_FAILS);
                long dur = Math.min(MAX_LOCKOUT_MS, BASE_LOCKOUT_MS << exp);
                long nowMono = SystemClock.elapsedRealtime();
                ed.putLong(FacebookSettings.KEY_PIN_LOCKOUT_UNTIL, nowMono + dur)
                        .putInt(FacebookSettings.KEY_PIN_LOCKOUT_BOOT_COUNT, readBootCount())
                        .putLong(FacebookSettings.KEY_PIN_LOCKOUT_DUR_MS, dur);
            }
            ed.commit();
            return false;
        }
    }

    public static String hashPin(String pin) {
        if (pin == null) return null;
        char[] chars = pin.toCharArray();
        PBEKeySpec spec = null;
        try {
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            spec = new PBEKeySpec(chars, salt, PBKDF2_ITERS, HASH_BITS);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return "pbkdf2_v1$" + PBKDF2_ITERS + "$"
                    + java.util.Base64.getEncoder().encodeToString(salt) + "$"
                    + java.util.Base64.getEncoder().encodeToString(hash);
        } catch (Throwable t) {
            return null;
        } finally {
            Arrays.fill(chars, '\0');
            if (spec != null) spec.clearPassword();
        }
    }

    public static boolean verifyStoredHash(String stored, String candidate) {
        if (stored == null || candidate == null || !stored.startsWith("pbkdf2_v1$")) return false;
        char[] chars = candidate.toCharArray();
        PBEKeySpec spec = null;
        try {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) return false;
            int iters = Integer.parseInt(parts[1]);
            if (iters < 10_000 || iters > 500_000) return false;
            byte[] salt = java.util.Base64.getDecoder().decode(parts[2]);
            byte[] expected = java.util.Base64.getDecoder().decode(parts[3]);
            if (salt.length < SALT_BYTES || expected.length != HASH_BYTES) return false;
            spec = new PBEKeySpec(chars, salt, iters, HASH_BITS);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(expected, actual);
        } catch (Throwable t) {
            return false;
        } finally {
            Arrays.fill(chars, '\0');
            if (spec != null) spec.clearPassword();
        }
    }

    private static void setSiblingsAccessible(ViewGroup parent, View cover, boolean accessible) {
        int mode = accessible ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO : View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child != cover) child.setImportantForAccessibility(mode);
        }
    }

    private static void showLockOverlay(Activity activity, boolean triggerBiometric) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        View existing = content.findViewWithTag(LOCK_TAG);
        if (existing != null) {
            existing.bringToFront();
            existing.requestFocus();
            setSiblingsAccessible(content, existing, false);
            if (triggerBiometric) launchBiometricIfAvailable(activity, existing);
            return;
        }

        boolean vi = FacebookI18n.isVietnamese();
        float d = activity.getResources().getDisplayMetrics().density;
        int pad = Math.round(24 * d);

        FrameLayout cover = new FrameLayout(activity);
        cover.setTag(LOCK_TAG);
        cover.setBackgroundColor(0xFF090B10);
        cover.setElevation(1000f * d);
        cover.setTranslationZ(1000f * d);
        cover.setClickable(true);
        cover.setFocusable(true);
        cover.setFocusableInTouchMode(true);
        cover.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                activity.moveTaskToBack(true);
                return true;
            }
            return keyCode == KeyEvent.KEYCODE_BACK;
        });

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(pad, pad, pad, pad);
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette pal = AuroraTokens.resolve(activity, cfg, FacebookSettingsDialog.facebookBrandSpec(activity));
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));

        TextView title = new TextView(activity);
        title.setText(vi ? "Facebook X0R Đã Khóa" : "Facebook X0R Locked");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(vi ? "Xác thực sinh trắc học hoặc nhập mã PIN." : "Authenticate with biometrics or enter PIN.");
        sub.setTextColor(0xFFB8C4D4);
        sub.setTextSize(13f);
        sub.setPadding(0, Math.round(8 * d), 0, Math.round(16 * d));
        card.addView(sub);

        TextView status = new TextView(activity);
        status.setTextColor(0xFFFF6B6B);
        status.setTextSize(12.5f);
        status.setGravity(Gravity.CENTER);
        card.addView(status);

        if (hasPinConfigured()) {
            EditText pinInput = new EditText(activity);
            pinInput.setHint(vi ? "Nhập mã PIN..." : "Enter PIN...");
            pinInput.setHintTextColor(0xFF8892A4);
            pinInput.setTextColor(Color.WHITE);
            pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinInput.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING | EditorInfo.IME_ACTION_DONE);
            pinInput.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            pinInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
            pinInput.setGravity(Gravity.CENTER);
            card.addView(pinInput, new LinearLayout.LayoutParams(Math.round(220 * d), ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView unlockBtn = new TextView(activity);
            unlockBtn.setText(vi ? "Mở khóa bằng PIN" : "Unlock with PIN");
            unlockBtn.setTextColor(Color.WHITE);
            unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
            unlockBtn.setGravity(Gravity.CENTER);
            unlockBtn.setPadding(Math.round(20 * d), Math.round(12 * d), Math.round(20 * d), Math.round(12 * d));
            unlockBtn.setBackground(AuroraGraphics.makeGlassCard(activity, pal, true, true, 0));
            unlockBtn.setOnClickListener(v -> {
                long rem = getRemainingLockoutMs();
                if (rem > 0L) {
                    status.setText(vi ? ("Tạm khóa thêm " + ((rem + 999) / 1000) + "s")
                            : ("Locked out for " + ((rem + 999) / 1000) + "s"));
                    return;
                }
                String cand = pinInput.getText().toString();
                pinInput.setText("");
                unlockBtn.setEnabled(false);
                CRYPTO_EXEC.execute(() -> {
                    boolean ok = verifyPinSync(cand);
                    MAIN.post(() -> {
                        unlockBtn.setEnabled(true);
                        if (ok) {
                            unlocked = true;
                            removeOverlay(activity);
                            FacebookWindowController.applyFloatingPill(activity);
                        } else {
                            long newRem = getRemainingLockoutMs();
                            status.setText(newRem > 0L
                                    ? (vi ? ("Sai quá nhiều lần. Đợi " + ((newRem + 999) / 1000) + "s")
                                    : ("Too many failures. Wait " + ((newRem + 999) / 1000) + "s"))
                                    : (vi ? "Mã PIN không đúng." : "Incorrect PIN."));
                        }
                    });
                });
            });
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.topMargin = Math.round(14 * d);
            card.addView(unlockBtn, bp);
        }

        if (Build.VERSION.SDK_INT >= 30) {
            TextView bioBtn = new TextView(activity);
            bioBtn.setText(vi ? "Dùng Vân tay / Khuôn mặt (Class 3)" : "Use Strong Biometrics");
            bioBtn.setTextColor(pal.accent);
            bioBtn.setTypeface(Typeface.DEFAULT_BOLD);
            bioBtn.setPadding(Math.round(16 * d), Math.round(12 * d), Math.round(16 * d), Math.round(12 * d));
            bioBtn.setOnClickListener(v -> launchBiometricIfAvailable(activity, cover));
            card.addView(bioBtn);
        }

        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(Math.round(310 * d), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        cover.addView(card, cp);
        content.addView(cover, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cover.bringToFront();
        cover.requestFocus();
        setSiblingsAccessible(content, cover, false);

        if (triggerBiometric) launchBiometricIfAvailable(activity, cover);
    }

    private static void launchBiometricIfAvailable(Activity activity, View overlay) {
        // Strictly API 30+ for BIOMETRIC_STRONG (Class 3) so weak 2D face unlock on API 28-29 is never accepted
        if (Build.VERSION.SDK_INT < 30 || activity.isFinishing() || activity.isDestroyed()) return;
        if (!PROMPT_OPEN.compareAndSet(false, true)) return;
        try {
            boolean hasPin = hasPinConfigured();
            boolean vi = FacebookI18n.isVietnamese();
            BiometricManager bm = activity.getSystemService(BiometricManager.class);
            int authTypes = hasPin
                    ? BiometricManager.Authenticators.BIOMETRIC_STRONG
                    : (BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            if (bm != null && bm.canAuthenticate(authTypes) != BiometricManager.BIOMETRIC_SUCCESS) {
                PROMPT_OPEN.set(false);
                return;
            }
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(vi ? "Mở khóa Facebook X0R" : "Unlock Facebook X0R")
                    .setAllowedAuthenticators(authTypes)
                    .setConfirmationRequired(true);
            if (hasPin) {
                builder.setNegativeButton(vi ? "Dùng mã PIN" : "Use PIN", activity.getMainExecutor(), (d, w) -> PROMPT_OPEN.set(false));
            }
            CancellationSignal sig = new CancellationSignal();
            activeCancelSignal = sig;
            builder.build().authenticate(sig, activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            activeCancelSignal = null;
                            PROMPT_OPEN.set(false);
                            unlocked = true;
                            removeOverlay(activity);
                            FacebookWindowController.applyFloatingPill(activity);
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            activeCancelSignal = null;
                            PROMPT_OPEN.set(false);
                        }
                    });
        } catch (Throwable ignored) {
            activeCancelSignal = null;
            PROMPT_OPEN.set(false);
        }
    }

    private static void removeOverlay(Activity activity) {
        try {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            View v = content.findViewWithTag(LOCK_TAG);
            if (v != null) {
                content.removeView(v);
                setSiblingsAccessible(content, null, true);
            }
        } catch (Throwable ignored) {}
    }
}
