/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailNeedsMicrogActivity.java
// Java / Android API 26+ / Graceful guidance Activity when MicroG-RE is missing for Gmail X0R
// Portions derived from https://github.com/bearinmindcat/morphe-patches (org.ungoogled.gmail.NeedsMicrog, GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;

@SuppressWarnings("unused")
public final class GmailNeedsMicrogActivity extends Activity {

    private static final String PACKAGE = "app.revanced.android.gms";
    private static final String DOWNLOAD = "https://github.com/MorpheApp/MicroG-RE/releases";

    private static volatile Application app;

    public static void app(Application application) {
        app = application;
    }

    /** Redirects Gmail screens to this guidance dialog when MicroG-RE is absent, leaving X0R Settings accessible. */
    public static String activity(String className) {
        Application a = app;
        if (a == null || className == null || className.startsWith("app.zaxor.") || installed(a)) {
            return className;
        }
        return GmailNeedsMicrogActivity.class.getName();
    }

    private static boolean installed(Context c) {
        try {
            ApplicationInfo info = c.getPackageManager().getApplicationInfo(PACKAGE, 0);
            return info != null && info.enabled;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        } else {
            setTheme(android.R.style.Theme_DeviceDefault);
        }
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        new AlertDialog.Builder(this)
                .setTitle(GmailI18n.t("microG-RE is not installed", "Chưa cài đặt microG-RE"))
                .setMessage(GmailI18n.t(
                        "Gmail X0R (MicroG-RE mode) requires MicroG-RE or ReVanced GmsCore to sign in and manage accounts. Install it, then reopen Gmail X0R.",
                        "Gmail X0R (chế độ MicroG-RE) cần MicroG-RE hoặc ReVanced GmsCore để đăng nhập và quản lý tài khoản. Hãy cài đặt rồi mở lại Gmail X0R."
                ))
                .setPositiveButton(GmailI18n.t("Get MicroG-RE", "Tải MicroG-RE"), (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(GmailI18n.t("Close", "Đóng"), null)
                .setOnDismissListener(d -> finish())
                .show();
    }
}
