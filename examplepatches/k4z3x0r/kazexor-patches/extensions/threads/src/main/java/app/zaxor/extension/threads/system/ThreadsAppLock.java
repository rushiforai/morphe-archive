/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.text.InputFilter;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.SettingsEntry;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.theme.AccentColors;

/**
 * Process-wide Biometric + PBKDF2-HMAC-SHA256 PIN App Lock for Threads X0R (100% Non-Root, API 28+).
 *
 * <p>Security properties:
 * <ul>
 *   <li>Immune to Master Pause, CrashGuard Safe Mode, and external marker files (reads {@code savedValue()}).</li>
 *   <li>Uses PBKDF2-HMAC-SHA256 (100,000 iterations, 16-byte salt, 256-bit derived key) with transparent
 *       upgrade from legacy salted SHA-256 hashes and constant-time byte comparison.</li>
 *   <li>Enforces persisted exponential brute-force cooldown after 5 consecutive wrong PINs.</li>
 *   <li>Binds each lock overlay to the exact foreground Activity (preventing secondary-Activity bypass),
 *       hides the underlying Activity content &amp; accessibility tree while locked, and fails closed.</li>
 *   <li>Preserves unlocked session across configuration changes (rotation / theme change).</li>
 * </ul>
 */
public final class ThreadsAppLock {
    private static final String PBKDF2_PREFIX = "pbkdf2:";
    private static final String PBKDF2_ALG = "PBKDF2WithHmacSHA256";
    static final int PBKDF2_ITERATIONS = 100_000;
    private static final int PBKDF2_KEY_BITS = 256;
    static final int MAX_FREE_ATTEMPTS = 5;

    private static volatile int startedActivities;
    private static volatile long backgroundedAtMs = -1L;
    private static volatile long lockoutUntilElapsedMs = 0L;
    private static volatile boolean unlockedInSession;
    private static volatile WeakReference<AlertDialog> activeDialog;
    private static volatile CancellationSignal biometricCancel;
    private static volatile Runnable pendingUnlockAction;
    private static final Set<Activity> HIDDEN_ACTIVITIES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private ThreadsAppLock() {
    }

    /** True while App Lock is enabled, has a PIN configured, and the current session is locked. */
    public static boolean isLocked() {
        if (!SettingsStatus.appLock() || !Utils.settingsReady()) return false;
        if (!Settings.APP_LOCK.savedValue() || !hasPinConfigured()) return false;
        return !unlockedInSession;
    }

    /** Registers a one-shot action to run on the main thread once the user unlocks the session. */
    public static void runAfterUnlock(Runnable action) {
        pendingUnlockAction = action;
    }

    public static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        int before = startedActivities;
        startedActivities = before + 1;
        if (before == 0 && backgroundedAtMs > 0L) {
            long awayMs = SystemClock.elapsedRealtime() - backgroundedAtMs;
            long graceMs = graceSeconds() * 1000L;
            if (awayMs >= graceMs) {
                unlockedInSession = false;
            }
            backgroundedAtMs = -1L;
        }
        // Hide content already at onStart so unfocused split-screen windows never expose data.
        if (isLocked()) {
            hideActivityContent(activity);
        } else {
            restoreActivityContent(activity);
        }
    }

    public static void onActivityStopped(Activity activity) {
        if (activity == null) return;
        // Dismiss any lock overlay owned by a stopping Activity so a secondary Activity gets its own.
        AlertDialog dialog = activeDialog == null ? null : activeDialog.get();
        if (dialog != null && dialog.getOwnerActivity() == activity) {
            dismissQuietly();
        }
        int next = Math.max(0, startedActivities - 1);
        startedActivities = next;
        // Do not stamp backgroundedAtMs across rotation / dark-mode configuration changes.
        if (next == 0 && !activity.isChangingConfigurations()) {
            backgroundedAtMs = SystemClock.elapsedRealtime();
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        HIDDEN_ACTIVITIES.remove(activity);
        AlertDialog dialog = activeDialog == null ? null : activeDialog.get();
        if (dialog != null && dialog.getOwnerActivity() == activity) {
            dismissQuietly();
        }
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!SettingsStatus.appLock() || !Utils.settingsReady()) return;
        HookStatus.invoked(FamilyNames.APP_LOCK);
        if (!Settings.APP_LOCK.savedValue()) {
            unlockedInSession = true;
            restoreActivityContent(activity);
            dismissQuietly();
            return;
        }
        if (!hasPinConfigured()) {
            restoreActivityContent(activity);
            return;
        }
        if (unlockedInSession) {
            restoreActivityContent(activity);
            return;
        }
        hideActivityContent(activity);
        showLockOverlay(activity);
    }

    public static boolean hasPinConfigured() {
        String stored = ThreadsX0rSettings.APP_LOCK_PIN_HASH.savedValue();
        return stored != null && stored.indexOf(':') > 0;
    }

    public static void markUnlockedNow() {
        unlockedInSession = true;
        backgroundedAtMs = -1L;
        resetBruteForceState();
    }

    public static void lockNow(Activity activity) {
        unlockedInSession = false;
        if (activity != null && hasPinConfigured() && Settings.APP_LOCK.savedValue()) {
            hideActivityContent(activity);
            showLockOverlay(activity);
        }
    }

    public static long graceSeconds() {
        String raw = ThreadsX0rSettings.APP_LOCK_GRACE_SECONDS.savedValue();
        if (raw == null || raw.isEmpty()) return 30L;
        try {
            long val = Long.parseLong(raw.trim());
            return Math.max(0L, Math.min(3600L, val));
        } catch (NumberFormatException ignored) {
            return 30L;
        }
    }

    public static boolean saveNewPin(String pin) {
        if (!isValidPin(pin)) return false;
        String hashed = hashPin(pin);
        if (hashed == null) return false;
        ThreadsX0rSettings.APP_LOCK_PIN_HASH.save(hashed);
        markUnlockedNow();
        return true;
    }

    public static boolean verifyPin(String candidate) {
        if (candidate == null || candidate.isEmpty()) return false;
        String stored = ThreadsX0rSettings.APP_LOCK_PIN_HASH.savedValue();
        if (stored == null || stored.isEmpty()) return false;
        if (stored.startsWith(PBKDF2_PREFIX)) {
            return verifyPbkdf2(stored, candidate);
        }
        // Backward-compatible legacy salt:sha256 verification with automatic PBKDF2 upgrade.
        int sep = stored.indexOf(':');
        if (sep <= 0 || sep >= stored.length() - 1) return false;
        String saltHex = stored.substring(0, sep);
        String expected = stored.substring(sep + 1);
        String actual = sha256Hex(saltHex + ":" + candidate);
        if (actual == null) return false;
        boolean ok = MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.US_ASCII),
                actual.getBytes(StandardCharsets.US_ASCII));
        if (ok) {
            // Transparently re-hash to PBKDF2-HMAC-SHA256 on first successful verify.
            String upgraded = hashPin(candidate);
            if (upgraded != null) {
                try {
                    ThreadsX0rSettings.APP_LOCK_PIN_HASH.save(upgraded);
                } catch (Throwable ignored) {
                }
            }
        }
        return ok;
    }

    public static boolean isValidPin(String pin) {
        if (pin == null) return false;
        int len = pin.length();
        if (len < 4 || len > 8) return false;
        for (int i = 0; i < len; i++) {
            char c = pin.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    /** Remaining lockout cooldown in milliseconds (0 when PIN entry is allowed). */
    public static long lockoutRemainingMs() {
        long monoRem = 0L;
        if (lockoutUntilElapsedMs > 0L) {
            try {
                long monoNow = android.os.SystemClock.elapsedRealtime();
                if (monoNow > 0L) {
                    long r = lockoutUntilElapsedMs - monoNow;
                    if (r > 0L && r <= 600_000L) monoRem = r;
                    else if (r <= 0L) lockoutUntilElapsedMs = 0L;
                }
            } catch (Throwable ignored) {
            }
        }
        long until = ThreadsX0rSettings.APP_LOCK_LOCKOUT_UNTIL_MS.savedValue();
        long wallRem = 0L;
        if (until > 0L) {
            long now = System.currentTimeMillis();
            long rem = until - now;
            if (rem > 600_000L) {
                ThreadsX0rSettings.APP_LOCK_LOCKOUT_UNTIL_MS.save(now + 300_000L);
                wallRem = 300_000L;
            } else if (rem > 0L) {
                wallRem = rem;
            }
        }
        return Math.max(monoRem, wallRem);
    }

    static long recordFailedAttempt() {
        long attempts = ThreadsX0rSettings.APP_LOCK_FAILED_ATTEMPTS.savedValue() + 1L;
        ThreadsX0rSettings.APP_LOCK_FAILED_ATTEMPTS.save(attempts);
        if (attempts < MAX_FREE_ATTEMPTS) return 0L;
        long step = attempts - MAX_FREE_ATTEMPTS; // 0 -> 30s, 1 -> 60s, 2 -> 120s, 3+ -> 300s
        long cooldownMs;
        if (step == 0L) cooldownMs = 30_000L;
        else if (step == 1L) cooldownMs = 60_000L;
        else if (step == 2L) cooldownMs = 120_000L;
        else cooldownMs = 300_000L;
        lockoutUntilElapsedMs = SystemClock.elapsedRealtime() + cooldownMs;
        ThreadsX0rSettings.APP_LOCK_LOCKOUT_UNTIL_MS.save(System.currentTimeMillis() + cooldownMs);
        try {
            long monoNow = android.os.SystemClock.elapsedRealtime();
            if (monoNow > 0L) {
                lockoutUntilElapsedMs = monoNow + cooldownMs;
            }
        } catch (Throwable ignored) {
        }
        return cooldownMs;
    }

    static void resetBruteForceState() {
        lockoutUntilElapsedMs = 0L;
        try {
            if (ThreadsX0rSettings.APP_LOCK_FAILED_ATTEMPTS.savedValue() != 0L) {
                ThreadsX0rSettings.APP_LOCK_FAILED_ATTEMPTS.save(0L);
            }
            if (ThreadsX0rSettings.APP_LOCK_LOCKOUT_UNTIL_MS.savedValue() != 0L) {
                ThreadsX0rSettings.APP_LOCK_LOCKOUT_UNTIL_MS.save(0L);
            }
        } catch (Throwable ignored) {
        }
    }

    static String hashPin(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] derived = pbkdf2(pin, salt, PBKDF2_ITERATIONS);
        if (derived == null) return null;
        return PBKDF2_PREFIX + PBKDF2_ITERATIONS + ":" + toHex(salt) + ":" + toHex(derived);
    }

    private static boolean verifyPbkdf2(String stored, String candidate) {
        // Format: pbkdf2:<iterations>:<saltHex>:<hashHex>
        String[] parts = stored.split(":", -1);
        if (parts.length != 4 || !"pbkdf2".equals(parts[0])) return false;
        int iterations;
        try {
            iterations = Integer.parseInt(parts[1]);
        } catch (NumberFormatException ignored) {
            return false;
        }
        if (iterations < 10_000 || iterations > 1_000_000) return false;
        byte[] salt = fromHex(parts[2]);
        byte[] expected = fromHex(parts[3]);
        if (salt == null || expected == null || salt.length < 8 || expected.length != PBKDF2_KEY_BITS / 8) {
            return false;
        }
        byte[] actual = pbkdf2(candidate, salt, iterations);
        return actual != null && MessageDigest.isEqual(expected, actual);
    }

    private static byte[] pbkdf2(String pin, byte[] salt, int iterations) {
        char[] chars = pin.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, PBKDF2_KEY_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(PBKDF2_ALG);
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            Logger.printException(() -> "App Lock: PBKDF2 derivation failed", e);
            return null;
        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(chars, '\0');
        }
    }

    static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return null;
        }
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }

    private static byte[] fromHex(String hex) {
        if (hex == null || (hex.length() & 1) != 0) return null;
        int len = hex.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    private static void hideActivityContent(Activity activity) {
        if (activity == null) return;
        try {
            SettingsEntry.dismissForLock(activity);
            View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                content.setVisibility(View.INVISIBLE);
                content.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                HIDDEN_ACTIVITIES.add(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreActivityContent(Activity activity) {
        if (activity == null) return;
        try {
            if (HIDDEN_ACTIVITIES.remove(activity)) {
                View content = activity.findViewById(android.R.id.content);
                if (content != null) {
                    content.setVisibility(View.VISIBLE);
                    content.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void completeUnlock(Activity activity, String metricLabel) {
        unlockedInSession = true;
        backgroundedAtMs = -1L;
        resetBruteForceState();
        restoreActivityContent(activity);
        HookStatus.counted(FamilyNames.APP_LOCK, metricLabel);
        dismissQuietly();
        Runnable next = pendingUnlockAction;
        pendingUnlockAction = null;
        if (next != null) {
            Utils.runOnMainThread(next);
        }
    }

    private static void showLockOverlay(Activity activity) {
        AlertDialog existing = activeDialog == null ? null : activeDialog.get();
        if (existing != null && existing.isShowing()) {
            if (existing.getOwnerActivity() == activity) return;
            dismissQuietly();
        }
        try {
            float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setGravity(Gravity.CENTER);
            root.setBackgroundColor(0xFF0A0A0D);
            int pad = Math.round(28 * d);
            root.setPadding(pad, pad, pad, pad);

            TextView title = new TextView(activity);
            title.setText(L10n.t(activity, "Threads X0R Locked"));
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            title.setGravity(Gravity.CENTER);
            root.addView(title);

            TextView sub = new TextView(activity);
            sub.setText(L10n.t(activity, "Enter your PIN or use biometrics to unlock"));
            sub.setTextColor(0xFFA8A8B3);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            sub.setGravity(Gravity.CENTER);
            sub.setPadding(0, Math.round(8 * d), 0, Math.round(20 * d));
            root.addView(sub);

            EditText pinInput = buildPinField(activity, L10n.t(activity, "PIN (4-8 digits)"), true);
            LinearLayout.LayoutParams inParams = new LinearLayout.LayoutParams(
                    Math.round(220 * d), ViewGroup.LayoutParams.WRAP_CONTENT);
            inParams.bottomMargin = Math.round(16 * d);
            root.addView(pinInput, inParams);

            TextView errorText = new TextView(activity);
            errorText.setTextColor(0xFFFF5449);
            errorText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            errorText.setGravity(Gravity.CENTER);
            errorText.setPadding(0, 0, 0, Math.round(12 * d));
            long initialLockout = lockoutRemainingMs();
            if (initialLockout > 0L) {
                errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                        Math.max(1L, (initialLockout + 999L) / 1000L)));
            }
            root.addView(errorText);

            Button unlockBtn = new Button(activity);
            unlockBtn.setText(L10n.t(activity, "Unlock"));
            unlockBtn.setTextColor(Color.WHITE);
            unlockBtn.setBackgroundColor(AccentColors.primaryArgb());
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    Math.round(220 * d), ViewGroup.LayoutParams.WRAP_CONTENT);
            btnParams.bottomMargin = Math.round(12 * d);
            root.addView(unlockBtn, btnParams);

            Button bioBtn = new Button(activity);
            bioBtn.setText(L10n.t(activity, "Use Biometrics"));
            bioBtn.setTextColor(AccentColors.headingArgb());
            bioBtn.setBackgroundColor(0xFF1C1C22);
            root.addView(bioBtn, new LinearLayout.LayoutParams(
                    Math.round(220 * d), ViewGroup.LayoutParams.WRAP_CONTENT));

            AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                    .setView(root)
                    .setCancelable(false)
                    .create();
            dialog.setOwnerActivity(activity);
            dialog.setOnKeyListener((d1, keyCode, event) -> {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK) {
                    if (event != null && event.getAction() == android.view.KeyEvent.ACTION_UP
                            && !activity.isFinishing() && !activity.isDestroyed()) {
                        try {
                            activity.moveTaskToBack(true);
                        } catch (Throwable ignored) {
                        }
                    }
                    return true;
                }
                return false;
            });
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
                    Object dispatcher = android.app.Dialog.class.getMethod("getOnBackInvokedDispatcher").invoke(dialog);
                    if (dispatcher != null) {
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
                                    if ("toString".equals(name)) return "ThreadsAppLockBackGuard";
                                    return null;
                                });
                        dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                                .invoke(dispatcher, 1000000, cb);
                    }
                } catch (Throwable ignored) {
                }
            }

            unlockBtn.setOnClickListener(v -> {
                long rem = lockoutRemainingMs();
                if (rem > 0L) {
                    errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                            Math.max(1L, (rem + 999L) / 1000L)));
                    pinInput.setText("");
                    return;
                }
                String entered = pinInput.getText() == null ? "" : pinInput.getText().toString().trim();
                if (verifyPin(entered)) {
                    completeUnlock(activity, "unlocked with PIN");
                } else {
                    pinInput.setText("");
                    long cooldown = recordFailedAttempt();
                    if (cooldown > 0L) {
                        errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                                Math.max(1L, (cooldown + 999L) / 1000L)));
                    } else {
                        errorText.setText(L10n.t(activity, "Incorrect PIN. Try again."));
                    }
                }
            });

            bioBtn.setOnClickListener(v -> triggerBiometric(activity, errorText,
                    () -> completeUnlock(activity, "unlocked with biometrics")));

            Window w = dialog.getWindow();
            if (w != null) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                w.setBackgroundDrawable(new ColorDrawable(0xFF0A0A0D));
            }
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY,
                            () -> {
                                try { activity.moveTaskToBack(true); } catch (Throwable ignored) {}
                            });
                } catch (Throwable ignored) {}
            }
            dialog.show();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
            activeDialog = new WeakReference<>(dialog);
            HookStatus.counted(FamilyNames.APP_LOCK, "lock screen shown");

            if (lockoutRemainingMs() == 0L) {
                triggerBiometric(activity, errorText,
                        () -> completeUnlock(activity, "unlocked with biometrics"));
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.APP_LOCK, "lock overlay", t);
            Logger.printException(() -> "App Lock: failed to display lock overlay — failing closed", t);
            // Fail closed: keep Activity content hidden and send task to background.
            hideActivityContent(activity);
            try {
                activity.moveTaskToBack(true);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void triggerBiometric(Activity activity, TextView errorText, Runnable onSucceeded) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        long rem = lockoutRemainingMs();
        if (rem > 0L) {
            if (errorText != null) {
                errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                        Math.max(1L, (rem + 999L) / 1000L)));
            }
            return;
        }
        try {
            cancelBiometric();
            CancellationSignal signal = new CancellationSignal();
            biometricCancel = signal;
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(L10n.t(activity, "Unlock Threads X0R"))
                    .setNegativeButton(L10n.t(activity, "Use PIN"), activity.getMainExecutor(),
                            (DialogInterface d, int w) -> { });
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG);
            }
            BiometricPrompt prompt = builder.build();
            prompt.authenticate(signal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (biometricCancel != signal) return;
                    biometricCancel = null;
                    if (lockoutRemainingMs() > 0L || activity.isFinishing() || activity.isDestroyed()) return;
                    if (onSucceeded != null) onSucceeded.run();
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (biometricCancel == signal) {
                        biometricCancel = null;
                    }
                    // User cancelled or no strong biometrics enrolled — PIN field remains ready.
                }

                @Override
                public void onAuthenticationFailed() {
                    if (errorText != null) {
                        errorText.setText(L10n.t(activity, "Biometric not recognized. Use PIN or retry."));
                    }
                }
            });
        } catch (Throwable ignored) {
            // Device/emulator lacks strong biometric hardware; PIN unlock works seamlessly.
        }
    }

    /**
     * Prompts the user to authenticate with their current PIN or strong biometrics before
     * disabling App Lock or performing sensitive security changes.
     */
    public static void verifyCurrentAuth(Activity activity, String titleText, Runnable onVerified) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!hasPinConfigured()) {
            if (onVerified != null) onVerified.run();
            return;
        }
        try {
            float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(20 * d);
            box.setPadding(pad, Math.round(12 * d), pad, Math.round(8 * d));

            EditText current = buildPinField(activity, L10n.t(activity, "Current PIN"), false);
            box.addView(current);

            TextView errorText = new TextView(activity);
            errorText.setTextColor(0xFFFF5449);
            errorText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            errorText.setPadding(0, Math.round(8 * d), 0, 0);
            box.addView(errorText);

            AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(titleText)
                    .setView(box)
                    .setPositiveButton(L10n.t(activity, "Unlock"), null)
                    .setNegativeButton(L10n.t(activity, "Cancel"), null)
                    .create();
            dialog.setOnDismissListener(dlg -> cancelBiometric());
            Window w = dialog.getWindow();
            if (w != null) w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            dialog.show();

            Button ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (ok != null) {
                ok.setOnClickListener(v -> {
                    long rem = lockoutRemainingMs();
                    if (rem > 0L) {
                        errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                                Math.max(1L, (rem + 999L) / 1000L)));
                        current.setText("");
                        return;
                    }
                    String entered = current.getText() == null ? "" : current.getText().toString().trim();
                    if (verifyPin(entered)) {
                        resetBruteForceState();
                        dialog.dismiss();
                        if (onVerified != null) onVerified.run();
                    } else {
                        current.setText("");
                        long cooldown = recordFailedAttempt();
                        if (cooldown > 0L) {
                            errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                                    Math.max(1L, (cooldown + 999L) / 1000L)));
                        } else {
                            errorText.setText(L10n.t(activity, "Incorrect PIN. Try again."));
                        }
                    }
                });
            }

            triggerBiometric(activity, errorText, () -> {
                resetBruteForceState();
                try {
                    if (dialog.isShowing()) dialog.dismiss();
                } catch (Throwable ignored) {
                }
                if (onVerified != null) onVerified.run();
            });
        } catch (Throwable t) {
            Logger.printException(() -> "App Lock: failed to open verification dialog", t);
        }
    }

    /** Interactive setup/change PIN dialog launched from Threads X0R Settings. */
    public static void showSetPinDialog(Context context, Runnable onSaved) {
        try {
            final boolean changing = hasPinConfigured();
            float d = context.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(20 * d);
            box.setPadding(pad, Math.round(12 * d), pad, Math.round(8 * d));

            final EditText currentField;
            if (changing) {
                currentField = buildPinField(context, L10n.t(context, "Current PIN"), false);
                box.addView(currentField);
            } else {
                currentField = null;
            }

            EditText first = buildPinField(context, L10n.t(context, "New PIN (4-8 digits)"), false);
            box.addView(first);

            EditText confirm = buildPinField(context, L10n.t(context, "Confirm PIN"), false);
            box.addView(confirm);

            TextView errorText = new TextView(context);
            errorText.setTextColor(0xFFFF5449);
            errorText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            errorText.setPadding(0, Math.round(8 * d), 0, 0);
            box.addView(errorText);

            AlertDialog dialog = new AlertDialog.Builder(context, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(L10n.t(context, changing ? "Change App Lock PIN" : "Set App Lock PIN"))
                    .setView(box)
                    .setPositiveButton(L10n.t(context, "Save"), null)
                    .setNegativeButton(L10n.t(context, "Cancel"), null)
                    .create();
            Window w = dialog.getWindow();
            if (w != null) w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            dialog.show();

            Button saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (saveBtn != null) {
                saveBtn.setOnClickListener(v -> {
                    if (changing) {
                        long rem = lockoutRemainingMs();
                        if (rem > 0L) {
                            errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                                    Math.max(1L, (rem + 999L) / 1000L)));
                            return;
                        }
                        String cur = currentField.getText() == null ? "" : currentField.getText().toString().trim();
                        if (!verifyPin(cur)) {
                            currentField.setText("");
                            long cooldown = recordFailedAttempt();
                            if (cooldown > 0L) {
                                errorText.setText(L10n.f("Too many attempts. Try again in %1$d seconds.",
                                        Math.max(1L, (cooldown + 999L) / 1000L)));
                            } else {
                                errorText.setText(L10n.t(context, "Incorrect PIN. Try again."));
                            }
                            return;
                        }
                    }
                    String p1 = first.getText() == null ? "" : first.getText().toString().trim();
                    String p2 = confirm.getText() == null ? "" : confirm.getText().toString().trim();
                    if (!isValidPin(p1)) {
                        errorText.setText(L10n.t(context, "PIN must be 4 to 8 digits."));
                        return;
                    }
                    if (!p1.equals(p2)) {
                        errorText.setText(L10n.t(context, "PINs do not match."));
                        return;
                    }
                    if (saveNewPin(p1)) {
                        dialog.dismiss();
                        Toast.makeText(context, L10n.t(context, "App Lock PIN saved."), Toast.LENGTH_SHORT).show();
                        if (onSaved != null) onSaved.run();
                    }
                });
            }
        } catch (Throwable t) {
            Logger.printException(() -> "App Lock: failed to open PIN setup dialog", t);
        }
    }

    private static EditText buildPinField(Context context, String hint, boolean centered) {
        EditText field = new EditText(context);
        field.setHint(hint);
        field.setHintTextColor(0xFF7A7A85);
        field.setTextColor(Color.WHITE);
        if (centered) {
            field.setGravity(Gravity.CENTER);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        }
        field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        field.setTransformationMethod(PasswordTransformationMethod.getInstance());
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});
        field.setImeOptions(field.getImeOptions() | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        return field;
    }

    private static void cancelBiometric() {
        CancellationSignal sig = biometricCancel;
        biometricCancel = null;
        if (sig != null && !sig.isCanceled()) {
            try {
                sig.cancel();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void dismissQuietly() {
        cancelBiometric();
        AlertDialog dialog = activeDialog == null ? null : activeDialog.get();
        activeDialog = null;
        if (dialog != null) {
            try {
                if (dialog.isShowing()) dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    static void resetForTests() {
        startedActivities = 0;
        backgroundedAtMs = -1L;
        unlockedInSession = false;
        pendingUnlockAction = null;
        activeDialog = null;
        biometricCancel = null;
        HIDDEN_ACTIVITIES.clear();
    }
}
