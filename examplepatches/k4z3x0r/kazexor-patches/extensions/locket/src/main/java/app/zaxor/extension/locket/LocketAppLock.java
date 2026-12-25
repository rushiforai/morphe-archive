/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAppLock.java
// Java / Android API 26+ / local PIN lock & panic privacy blur for Locket 2.6.0

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.view.WindowManager;
import app.zaxor.aurora.AuroraI18n;
import android.widget.EditText;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

public final class LocketAppLock {

    private static volatile boolean unlockedInSession = false;
    private static volatile long session;
    private static final java.util.concurrent.ExecutorService PIN_WORKER =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    private static final WeakHashMap<Activity, WeakReference<AlertDialog>> prompts = new WeakHashMap<>();

    private LocketAppLock() {}

    public static void onBackground() {
        session++;
        unlockedInSession = false;
    }

    public static void onActivityResumed(final Activity activity) {
        requireUnlock(activity, null);
    }

    static void requireUnlock(Activity activity, Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        requireUnlock(activity, onUnlocked, false);
    }

    private static void requireUnlock(Activity activity, Runnable onUnlocked, boolean changingPin) {
        boolean required = changingPin ? LocketSettings.hasLockPin()
                : LocketSettings.isActive(LocketPatchFeature.APP_LOCK);
        if (!required || (!changingPin && unlockedInSession)) {
            if (onUnlocked != null) onUnlocked.run();
            return;
        }
        WeakReference<AlertDialog> reference = prompts.get(activity);
        AlertDialog pending = reference == null ? null : reference.get();
        if (pending != null && pending.isShowing()) return;

        final EditText input = pinField(activity);
        input.setHint(AuroraI18n.localize("Enter Locket PIN", "Nhập mã PIN Locket"));
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(AuroraI18n.localize("Locket Vault Lock", "Khóa bảo mật Locket"))
                .setView(input).setCancelable(false)
                .setPositiveButton(AuroraI18n.localize("Unlock", "Mở khóa"), null)
                .setNegativeButton(AuroraI18n.localize("Exit", "Thoát"), (d, which) -> activity.finishAffinity())
                .create();
        try {
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            dialog.show();
            prompts.put(activity, new WeakReference<>(dialog));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
                String entered = input.getText().toString().trim();
                input.setText("");
                button.setEnabled(false);
                long attempt = session;
                PIN_WORKER.execute(() -> {
                    LocketSettings.PinResult result = LocketSettings.verifyLockPin(entered);
                    activity.runOnUiThread(() -> {
                        if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                        button.setEnabled(true);
                        if (attempt != session) return;
                        if (result == LocketSettings.PinResult.UNAVAILABLE) {
                            input.setError(AuroraI18n.localize("Secure storage unavailable. Try again.",
                                    "Không thể truy cập bộ nhớ bảo mật. Hãy thử lại."));
                            return;
                        }
                        if (result == LocketSettings.PinResult.WRONG) {
                            Toast.makeText(activity, AuroraI18n.localize("Incorrect PIN", "Sai mã PIN"),
                                    Toast.LENGTH_SHORT).show();
                            activity.finishAffinity();
                            return;
                        }
                        if (result == LocketSettings.PinResult.MIGRATION_PENDING) {
                            Toast.makeText(activity, AuroraI18n.localize("PIN protection upgrade pending",
                                    "Chưa thể nâng cấp bảo vệ PIN"), Toast.LENGTH_LONG).show();
                        }
                        unlockedInSession = true;
                        dialog.dismiss();
                        if (onUnlocked != null) onUnlocked.run();
                    });
                });
            });
        } catch (RuntimeException unavailable) {
            activity.finish();
        }
    }

    private static EditText pinField(Activity activity) {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setSaveEnabled(false);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            input.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO);
        }
        return input;
    }

    public static void promptSetPin(Activity activity, Runnable onSaved) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || !LocketSettings.isApplied(LocketPatchFeature.APP_LOCK)) return;
        requireUnlock(activity, () -> editPin(activity, onSaved), true);
    }

    private static void editPin(Activity activity, Runnable onSaved) {
        long attempt = session;
        EditText input = pinField(activity);
        input.setHint(AuroraI18n.localize("New PIN (4–12 digits)", "PIN mới (4–12 chữ số)"));
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(AuroraI18n.localize("Configure Locket Lock PIN", "Cài đặt mã PIN khóa Locket"))
                .setView(input).setPositiveButton(AuroraI18n.localize("Save", "Lưu"), null)
                .setNegativeButton(android.R.string.cancel, null).create();
        if (LocketSettings.hasLockPin()) {
            dialog.setButton(AlertDialog.BUTTON_NEUTRAL, AuroraI18n.localize("Remove PIN", "Xóa PIN"),
                    (android.content.DialogInterface.OnClickListener) null);
        }
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        android.view.View.OnClickListener save = button -> {
            if (attempt != session) {
                dialog.dismiss();
                return;
            }
            boolean remove = button == dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            String next = remove ? "" : input.getText().toString().trim();
            if (!remove && !next.matches("[0-9]{4,12}")) {
                input.setError(AuroraI18n.localize("Use 4–12 digits", "Nhập từ 4 đến 12 chữ số"));
                return;
            }
            input.setText("");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(false);
            dialog.setCancelable(false);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
            PIN_WORKER.execute(() -> {
                boolean saved = attempt == session && LocketSettings.saveLockPin(next);
                activity.runOnUiThread(() -> {
                    if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                    if (!saved) {
                        dialog.setCancelable(true);
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(true);
                        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(true);
                        input.setError(AuroraI18n.localize("PIN not saved. Try again.", "Chưa lưu được PIN. Hãy thử lại."));
                        return;
                    }
                    dialog.dismiss();
                    if (attempt != session) return;
                    unlockedInSession = true;
                    if (onSaved != null) onSaved.run();
                });
            });
        };
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(save);
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(save);
    }
}
