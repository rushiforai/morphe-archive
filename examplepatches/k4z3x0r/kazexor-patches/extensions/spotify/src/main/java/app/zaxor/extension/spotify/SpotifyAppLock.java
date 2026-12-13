/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyAppLock.java
// Java 8 / Android API 26+ / PBKDF2-HMAC-SHA256 PIN App Lock & FLAG_SECURE Recents Privacy Shield

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import java.security.SecureRandom;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@SuppressWarnings("unused")
public final class SpotifyAppLock {

    private static final int PBKDF2_ITERS = 31000;
    private static final int KEY_BITS = 256;
    private static volatile long unlockedUntilElapsedMs = 0L;
    private static volatile boolean promptShowing = false;

    private SpotifyAppLock() {
    }

    public static boolean isRecentsShieldRequired() {
        return SpotifySettings.isFeatureActive(SpotifyPatchFeature.RECENTS_PRIVACY_SHIELD)
                || SpotifySettings.isFeatureActive(SpotifyPatchFeature.BIOMETRIC_PIN_APP_LOCK);
    }

    public static void applyWindowSecurity(Window w) {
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

    public static void secureDialog(Dialog d) {
        if (d != null) applyWindowSecurity(d.getWindow());
    }

    public static boolean hasPinConfigured() {
        String h = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN_HASH, "");
        String s = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN_SALT, "");
        return h != null && !h.isEmpty() && s != null && !s.isEmpty();
    }

    public static void setPin(String pin) {
        if (pin == null || pin.length() < 4) return;
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltHex = toHex(salt);
        String hashHex = pbkdf2Hex(pin, salt);
        SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_PIN_SALT, saltHex);
        SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_PIN_HASH, hashHex);
        markUnlockedNow();
    }

    public static void clearPin() {
        SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_PIN_SALT, null);
        SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_PIN_HASH, null);
        unlockedUntilElapsedMs = 0L;
    }

    public static boolean verifyPin(String candidate) {
        if (candidate == null || !hasPinConfigured()) return false;
        String saltHex = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN_SALT, "");
        String storedHex = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN_HASH, "");
        byte[] salt = fromHex(saltHex);
        if (salt == null) return false;
        String computed = pbkdf2Hex(candidate, salt);
        return constantTimeEquals(storedHex, computed);
    }

    public static void markUnlockedNow() {
        long graceMs = SpotifySettings.getAppLockTimeoutSeconds() * 1000L;
        unlockedUntilElapsedMs = SystemClock.elapsedRealtime() + Math.max(5_000L, graceMs);
    }

    public static void onAppBackgrounded() {
        if (SpotifySettings.getAppLockTimeoutSeconds() == 0) {
            unlockedUntilElapsedMs = 0L;
        }
    }

    public static boolean isCurrentlyLocked() {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.BIOMETRIC_PIN_APP_LOCK)) return false;
        if (!hasPinConfigured()) return false;
        return SystemClock.elapsedRealtime() > unlockedUntilElapsedMs;
    }

    public static void ensureUnlocked(final Activity activity, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isCurrentlyLocked()) {
            if (onUnlocked != null) onUnlocked.run();
            return;
        }
        if (promptShowing) return;
        promptShowing = true;
        final boolean vi = SpotifySettings.isVietnameseUi();
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(vi ? "Nhập mã PIN Spotify Aurora" : "Enter Spotify Aurora PIN");

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Khóa ứng dụng Spotify Aurora" : "Spotify Aurora App Lock")
                .setMessage(vi ? "Nhập mã PIN để tiếp tục sử dụng." : "Enter your PIN to unlock Spotify.")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(vi ? "Mở khóa" : "Unlock", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        promptShowing = false;
                        String entered = input.getText() != null ? input.getText().toString() : "";
                        if (verifyPin(entered)) {
                            markUnlockedNow();
                            if (onUnlocked != null) onUnlocked.run();
                        } else {
                            Toast.makeText(activity, vi ? "Sai mã PIN!" : "Incorrect PIN!", Toast.LENGTH_SHORT).show();
                            ensureUnlocked(activity, onUnlocked);
                        }
                    }
                })
                .setNegativeButton(vi ? "Thoát" : "Exit", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        promptShowing = false;
                        activity.moveTaskToBack(true);
                    }
                })
                .create();
        secureDialog(dialog);
        dialog.show();
    }

    static String pbkdf2Hex(String pin, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERS, KEY_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return toHex(skf.generateSecret(spec).getEncoded());
        } catch (Throwable t) {
            return "";
        }
    }

    static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int diff = 0;
        for (int i = 0; i < a.length(); i++) diff |= (a.charAt(i) ^ b.charAt(i));
        return diff == 0;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format(Locale.US, "%02x", b & 0xFF));
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        if (hex == null || (hex.length() % 2) != 0) return null;
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }
}
