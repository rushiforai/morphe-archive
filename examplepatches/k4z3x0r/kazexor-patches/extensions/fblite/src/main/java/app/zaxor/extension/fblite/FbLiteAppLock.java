/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteAppLock.java
// Java / Android API 26+ / Local PIN App Lock gate for Facebook Lite

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

public final class FbLiteAppLock {

    private static volatile boolean unlocked = false;
    private static volatile boolean showing = false;

    private FbLiteAppLock() {}

    public static void lockSession() {
        unlocked = false;
    }

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity instanceof FbLiteSettingsActivity) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.BIOMETRIC_APP_LOCK)) return;
        final String pin = FbLiteSettings.getLockPin();
        if (pin == null || pin.isEmpty()) return;
        if (unlocked || showing) return;

        showing = true;
        final boolean vi = FbLiteSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(vi ? "Nhập mã PIN" : "Enter PIN");

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Khóa Facebook Lite X0R" : "Facebook Lite X0R Lock")
                .setMessage(vi ? "Nhập mã PIN để tiếp tục sử dụng." : "Enter your local PIN to unlock.")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(vi ? "Mở khóa" : "Unlock", (d, w) -> {
                    String entered = input.getText() != null ? input.getText().toString().trim() : "";
                    if (pin.equals(entered)) {
                        unlocked = true;
                        showing = false;
                    } else {
                        showing = false;
                        Toast.makeText(activity, vi ? "Sai mã PIN!" : "Incorrect PIN!", Toast.LENGTH_SHORT).show();
                        onActivityResumed(activity);
                    }
                })
                .setNegativeButton(vi ? "Thoát" : "Exit", (d, w) -> {
                    showing = false;
                    activity.finishAffinity();
                })
                .create();
        dialog.show();
    }
}
