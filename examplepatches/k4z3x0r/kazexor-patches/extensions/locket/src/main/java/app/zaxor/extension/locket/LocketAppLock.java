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
import android.widget.EditText;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

public final class LocketAppLock {

    private static volatile boolean unlockedInSession = false;

    private static final WeakHashMap<Activity, WeakReference<AlertDialog>> prompts = new WeakHashMap<>();

    private LocketAppLock() {}

    public static void onBackground() {
        unlockedInSession = false;
    }

    public static void onActivityResumed(final Activity activity) {
        requireUnlock(activity, null);
    }

    static void requireUnlock(Activity activity, Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final String pin = LocketSettings.getLockPin();
        if (!LocketSettings.isActive(LocketPatchFeature.APP_LOCK) || pin.isEmpty() || unlockedInSession) {
            if (onUnlocked != null) onUnlocked.run();
            return;
        }
        WeakReference<AlertDialog> reference = prompts.get(activity);
        AlertDialog pending = reference == null ? null : reference.get();
        if (pending != null && pending.isShowing()) return;

        final boolean vi = LocketSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(vi ? "Nhập mã PIN Locket" : "Enter Locket PIN");

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Khóa bảo mật Locket" : "Locket Vault Lock")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(vi ? "Mở khóa" : "Unlock", (d, which) -> {
                    if (pin.equals(input.getText().toString().trim())) {
                        unlockedInSession = true;
                        d.dismiss();
                        if (onUnlocked != null) onUnlocked.run();
                    } else {
                        Toast.makeText(activity,
                                vi ? "Sai mã PIN!" : "Incorrect PIN!",
                                Toast.LENGTH_SHORT).show();
                        activity.finishAffinity();
                    }
                })
                .setNegativeButton(vi ? "Thoát" : "Exit", (d, which) -> activity.finishAffinity())
                .create();
        try {
            dialog.show();
            prompts.put(activity, new WeakReference<>(dialog));
        } catch (RuntimeException unavailable) {
            activity.finish();
        }
    }

    public static void promptSetPin(final Activity activity, Runnable onSaved) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(vi ? "Nhập PIN mới (để trống để tắt)" : "Enter new PIN (blank to clear)");
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Cài đặt mã PIN khóa Locket" : "Configure Locket Lock PIN")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    String next = input.getText().toString().trim();
                    LocketSettings.setLockPin(next);
                    LocketSettings.setEnabled(LocketPatchFeature.APP_LOCK, !next.isEmpty());
                    onSaved.run();
                    unlockedInSession = true;
                    Toast.makeText(activity,
                            next.isEmpty()
                                    ? (vi ? "Đã xóa mã PIN khóa." : "Lock PIN cleared.")
                                    : (vi ? "Đã lưu mã PIN khóa." : "Lock PIN saved."),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }
}
