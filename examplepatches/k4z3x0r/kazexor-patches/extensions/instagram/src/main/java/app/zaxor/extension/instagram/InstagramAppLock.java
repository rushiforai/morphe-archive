/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramAppLock.java
// Java / Android API 26+ / PBKDF2-HMAC-SHA256 PIN App Lock & FLAG_SECURE Recents Shield

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.util.Base64;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;

import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class InstagramAppLock {

    private static final String PREFS = "kazexor_ig_applock";
    private static final String KEY_HASH = "pin_hash";
    private static final String KEY_SALT = "pin_salt";
    private static final int PBKDF2_ITERS = 65_536;
    private static final int KEY_BITS = 256;

    private static volatile boolean sessionUnlocked;
    private static volatile boolean dialogShowing;

    private InstagramAppLock() {}

    public static void applyRecentsShield(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.ALLOW_SCREENSHOTS_UNLOCK)) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            return;
        }
        boolean shield = InstagramSettings.isFeatureActive(InstagramPatchFeature.RECENTS_PRIVACY_SHIELD);
        if (shield) {
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    /** Bytecode hook bridge for {@code Window.addFlags(int)} — strips FLAG_SECURE when Screenshot Unlocker is active (#205). */
    public static void guardedAddFlags(Window w, int flags) {
        if (w == null) return;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.ALLOW_SCREENSHOTS_UNLOCK)) {
            flags &= ~WindowManager.LayoutParams.FLAG_SECURE;
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            if (flags == 0) return;
        }
        w.addFlags(flags);
    }

    /** Bytecode hook bridge for {@code Window.setFlags(int, int)} — strips FLAG_SECURE when Screenshot Unlocker is active (#205). */
    public static void guardedSetFlags(Window w, int flags, int mask) {
        if (w == null) return;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.ALLOW_SCREENSHOTS_UNLOCK)) {
            flags &= ~WindowManager.LayoutParams.FLAG_SECURE;
        }
        w.setFlags(flags, mask);
    }

    /** Bytecode hook bridge for {@code SurfaceView.setSecure(boolean)} — prevents secure surfaces from blacking out screenshots (#205). */
    public static void guardedSetSecure(SurfaceView sv, boolean isSecure) {
        if (sv == null) return;
        if (isSecure && InstagramSettings.isFeatureActive(InstagramPatchFeature.ALLOW_SCREENSHOTS_UNLOCK)) {
            sv.setSecure(false);
            return;
        }
        sv.setSecure(isSecure);
    }

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        applyRecentsShield(activity);
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.BIOMETRIC_PIN_LOCK)) return;
        if (sessionUnlocked || dialogShowing || !hasPinConfigured(activity)) return;
        showUnlockPrompt(activity);
    }

    public static void lockSession() {
        sessionUnlocked = false;
    }

    public static boolean hasPinConfigured(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.contains(KEY_HASH) && sp.contains(KEY_SALT);
    }

    public static boolean setPin(Context ctx, String pin) {
        if (ctx == null || pin == null || pin.length() < 4) return false;
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = derive(pin, salt);
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                    .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
                    .apply();
            sessionUnlocked = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean verifyPin(Context ctx, String candidate) {
        if (ctx == null || candidate == null) return false;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String sB64 = sp.getString(KEY_SALT, null);
            String hB64 = sp.getString(KEY_HASH, null);
            if (sB64 == null || hB64 == null) return false;
            byte[] salt = Base64.decode(sB64, Base64.NO_WRAP);
            byte[] expected = Base64.decode(hB64, Base64.NO_WRAP);
            byte[] actual = derive(candidate, salt);
            return constantTimeEquals(expected, actual);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static byte[] derive(String pin, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= (a[i] ^ b[i]);
        }
        Arrays.fill(b, (byte) 0);
        return diff == 0;
    }

    private static void showUnlockPrompt(final Activity activity) {
        dialogShowing = true;
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(InstagramSettings.isVietnamese() ? "Nhập mã PIN KazeXor" : "Enter KazeXor PIN");
        new AlertDialog.Builder(activity)
                .setTitle("Instagram X0R Lock")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(InstagramSettings.isVietnamese() ? "Mở khóa" : "Unlock", (d, w) -> {
                    dialogShowing = false;
                    if (verifyPin(activity, input.getText().toString())) {
                        sessionUnlocked = true;
                    } else {
                        activity.finishAffinity();
                    }
                })
                .setNegativeButton(InstagramSettings.isVietnamese() ? "Thoát" : "Exit", (d, w) -> {
                    dialogShowing = false;
                    activity.finishAffinity();
                })
                .show();
    }
}
