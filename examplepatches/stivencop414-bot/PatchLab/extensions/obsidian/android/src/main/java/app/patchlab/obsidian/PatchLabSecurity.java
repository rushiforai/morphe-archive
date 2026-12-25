package app.patchlab.obsidian;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;

/**
 * Native Android security controls:
 * 1. Biometric / device-credential vault UI lock with configurable inactivity timeout.
 * 2. Private Vault Mode (WindowManager.LayoutParams.FLAG_SECURE).
 * 3. Canonical path-traversal prevention for vault file operations.
 */
public final class PatchLabSecurity {
    public static final int REQ_DEVICE_CREDENTIAL = 41901;
    private static volatile boolean unlockedThisSession = false;
    private static volatile boolean authInProgress = false;
    private static volatile long lastPausedAtMs = 0L;
    private static volatile View lockOverlay = null;
    private static volatile WeakReference<Activity> overlayActivity = new WeakReference<>(null);

    private PatchLabSecurity() {}

    public static void applyPrivateVaultMode(Activity activity) {
        if (activity == null) return;
        boolean compiled = PatchLabPrefs.isPatchCompiled("private_vault_mode");
        boolean enabled = compiled && PatchLabPrefs.getBool("private_vault_mode", false);
        activity.runOnUiThread(() -> {
            try {
                if (enabled) {
                    activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                } else {
                    activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } catch (Throwable ignored) {}
        });
    }

    public static boolean isBiometricLockEnabled() {
        return PatchLabPrefs.isPatchCompiled("biometric_vault_lock")
                && PatchLabPrefs.getBool("biometric_lock_enabled", false);
    }

    public static void onPause() {
        if (!authInProgress) {
            lastPausedAtMs = System.currentTimeMillis();
        }
    }

    public static void onActivityDestroy(Activity activity) {
        if (activity != null && activity == overlayActivity.get()) {
            lockOverlay = null;
            overlayActivity.clear();
            authInProgress = false;
        }
    }

    public static void onResume(Activity activity) {
        applyPrivateVaultMode(activity);
        if (!isBiometricLockEnabled()) {
            authInProgress = false;
            removeOverlay(activity);
            return;
        }
        if (authInProgress) {
            ensureOverlay(activity);
            return;
        }
        long timeoutSec = Math.max(0L, PatchLabPrefs.getLong("biometric_timeout_sec", 60L));
        long elapsedMs = lastPausedAtMs > 0 ? (System.currentTimeMillis() - lastPausedAtMs) : Long.MAX_VALUE;
        if (!unlockedThisSession || elapsedMs >= timeoutSec * 1000L) {
            unlockedThisSession = false;
            showLockAndPrompt(activity);
        }
    }

    public static void lockNow(Activity activity) {
        unlockedThisSession = false;
        lastPausedAtMs = 0L;
        showLockAndPrompt(activity);
    }

    public static void onDeviceCredentialResult(Activity activity, int resultCode) {
        authInProgress = false;
        if (resultCode == Activity.RESULT_OK) {
            unlockedThisSession = true;
            lastPausedAtMs = 0L;
            removeOverlay(activity);
        }
    }

    private static void showLockAndPrompt(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            ensureOverlay(activity);
            triggerBiometricPrompt(activity);
        });
    }

    private static void ensureOverlay(Activity activity) {
        Activity existingAct = overlayActivity.get();
        if (lockOverlay != null && lockOverlay.getParent() != null && existingAct == activity) return;
        if (lockOverlay != null && existingAct != activity) {
            lockOverlay = null;
            overlayActivity.clear();
        }
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;

        FrameLayout overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(Color.BLACK);
        overlay.setClickable(true);
        overlay.setFocusable(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        int pad = (int) (32 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(activity);
        title.setText(PatchLabPrefs.t("Obsidian Vault Locked", "Bóveda de Obsidian bloqueada"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(activity);
        subtitle.setText(PatchLabPrefs.t(
                "Authenticate with biometrics or device credentials to access your notes.\n(UI Lock — enable Encrypted Local Vault for file-level encryption.)",
                "Autentícate con biometría o credenciales del dispositivo para acceder a tus notas.\n(Bloqueo de interfaz — activa Bóveda local cifrada para cifrado de archivos.)"));
        subtitle.setTextColor(Color.parseColor("#A0A0B0"));
        subtitle.setTextSize(14f);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, pad / 2, 0, pad);

        Button unlockBtn = new Button(activity);
        unlockBtn.setText(PatchLabPrefs.t("Unlock Vault", "Desbloquear bóveda"));
        unlockBtn.setOnClickListener(v -> triggerBiometricPrompt(activity));

        box.addView(title);
        box.addView(subtitle);
        box.addView(unlockBtn);
        overlay.addView(box, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        root.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        lockOverlay = overlay;
        overlayActivity = new WeakReference<>(activity);
    }

    private static void removeOverlay(Activity activity) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            View v = lockOverlay;
            if (v != null && v.getParent() instanceof ViewGroup) {
                ((ViewGroup) v.getParent()).removeView(v);
            }
            lockOverlay = null;
            overlayActivity.clear();
        });
    }

    private static void triggerBiometricPrompt(Activity activity) {
        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            boolean deviceSecure = km != null && km.isDeviceSecure();
            if (Build.VERSION.SDK_INT >= 30) {
                BiometricManager bm = (BiometricManager) activity.getSystemService(Context.BIOMETRIC_SERVICE);
                int allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
                int canAuth = bm != null ? bm.canAuthenticate(allowed) : BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE;
                if (!deviceSecure && canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                    // No device screen lock or biometrics configured: unlock rather than deadlocking the user
                    authInProgress = false;
                    unlockedThisSession = true;
                    lastPausedAtMs = 0L;
                    removeOverlay(activity);
                    return;
                }
                BiometricPrompt.Builder b = new BiometricPrompt.Builder(activity)
                        .setTitle(PatchLabPrefs.t("Unlock Obsidian", "Desbloquear Obsidian"))
                        .setSubtitle(PatchLabPrefs.t("PatchLab Biometric Vault Lock", "Bloqueo biométrico de bóveda PatchLab"))
                        .setAllowedAuthenticators(allowed);
                BiometricPrompt prompt = b.build();
                authInProgress = true;
                prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                authInProgress = false;
                                unlockedThisSession = true;
                                lastPausedAtMs = 0L;
                                removeOverlay(activity);
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, CharSequence errString) {
                                authInProgress = false;
                                // Release only if device genuinely has no lock/biometric hardware enrolled
                                if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_DEVICE_CREDENTIAL
                                        || errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                        || errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT) {
                                    unlockedThisSession = true;
                                    lastPausedAtMs = 0L;
                                    removeOverlay(activity);
                                }
                            }
                        });
                return;
            }
            if (km != null && km.isKeyguardSecure()) {
                Intent i = km.createConfirmDeviceCredentialIntent(
                        PatchLabPrefs.t("Unlock Obsidian", "Desbloquear Obsidian"),
                        PatchLabPrefs.t("Authenticate to open your vault", "Autentícate para abrir tu bóveda"));
                if (i != null) {
                    authInProgress = true;
                    activity.startActivityForResult(i, REQ_DEVICE_CREDENTIAL);
                    return;
                }
            }
            // No device screen lock configured: unlock rather than deadlock user
            authInProgress = false;
            unlockedThisSession = true;
            lastPausedAtMs = 0L;
            removeOverlay(activity);
        } catch (Throwable t) {
            authInProgress = false;
            // Fallback: unlock only if keyguard is not secure, otherwise keep overlay with Unlock button
            try {
                KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
                if (km == null || !km.isKeyguardSecure()) {
                    unlockedThisSession = true;
                    lastPausedAtMs = 0L;
                    removeOverlay(activity);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static boolean isSafeRelativePath(String relPath) {
        if (relPath == null || relPath.isEmpty()) return false;
        if (relPath.startsWith("/") || relPath.startsWith("\\") || relPath.contains("\0")) return false;
        String norm = relPath.replace('\\', '/');
        for (String seg : norm.split("/")) {
            if ("..".equals(seg)) return false;
        }
        return true;
    }

    public static File resolveWithinRoot(File root, String relPath) throws IOException {
        if (!isSafeRelativePath(relPath)) {
            throw new SecurityException("Path traversal blocked: " + relPath);
        }
        File rootCanon = root.getCanonicalFile();
        File target = new File(rootCanon, relPath).getCanonicalFile();
        String rootPrefix = rootCanon.getPath();
        if (!rootPrefix.endsWith(File.separator)) rootPrefix += File.separator;
        if (!target.getPath().equals(rootCanon.getPath()) && !target.getPath().startsWith(rootPrefix)) {
            throw new SecurityException("Resolved path escapes authorized vault root");
        }
        return target;
    }
}
