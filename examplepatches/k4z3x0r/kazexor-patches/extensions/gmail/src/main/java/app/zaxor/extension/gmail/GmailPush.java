/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailPush.java
// Java / Android API 26+ / MicroG-RE 7.4.0+ FCM/GNP push token re-registration & routing
// Portions derived from https://github.com/bearinmindcat/morphe-patches (org.ungoogled.gmail.Push, GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.gmail;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;

@SuppressWarnings("unused")
public final class GmailPush {

    private static final String MICROG = "app.morphe.android.gms";
    /** MicroG-RE 7.4.0+: registers renamed Google apps under their stock package and routes back. */
    private static final long ROUTES_SINCE = 255070319L;
    private static final String GMAIL = "com.google.android.gm";
    private static final String FIREBASE_TOKENS = "com.google.android.gms.appid";
    private static final String GNP_TOKEN = "com.google.android.libraries.notifications.GCM";
    private static final String MARK_FILE = "zaxor_gmail_push";
    private static final String MARK_KEY = "microg";

    private static volatile boolean routes;

    private GmailPush() {
    }

    @SuppressWarnings("deprecation")
    public static void prepare(Context base) {
        if (base == null) return;
        try {
            PackageInfo microg = base.getPackageManager().getPackageInfo(MICROG, 0);
            long version = Build.VERSION.SDK_INT >= 28 ? microg.getLongVersionCode() : microg.versionCode;
            routes = version >= ROUTES_SINCE;
            String mark = version + ":" + microg.firstInstallTime;
            SharedPreferences marks = base.getSharedPreferences(MARK_FILE, Context.MODE_PRIVATE);
            if (mark.equals(marks.getString(MARK_KEY, null))) return;
            base.getSharedPreferences(FIREBASE_TOKENS, Context.MODE_PRIVATE).edit().clear().commit();
            base.getSharedPreferences(GNP_TOKEN, Context.MODE_PRIVATE).edit().remove("reg_id").commit();
            marks.edit().putString(MARK_KEY, mark).commit();
            GmailLogger.info("Gmail push: refreshed registration state for Morphe MicroG " + mark);
        } catch (Throwable ignored) {
        }
    }

    public static String targetPackage(String own) {
        return routes ? GMAIL : own;
    }
}
