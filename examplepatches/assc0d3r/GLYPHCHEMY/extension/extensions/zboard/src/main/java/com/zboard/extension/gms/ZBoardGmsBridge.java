package com.zboard.extension.gms;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;

/**
 * Pure-Android helper that checks whether the optional Z-Board MicroG RE Support patch
 * is enabled, verifies that Morphe GmsCore / microG RE is installed and has a Google account
 * signed in, and builds an Intent to open its sign-in screen.
 */
public final class ZBoardGmsBridge {
    public static final String META_GMS_CORE_PACKAGE = "com.zboard.extension.GMS_CORE_PACKAGE";
    private static final String GOOGLE_ACCOUNT_TYPE = "com.google";

    public enum Status {
        PATCH_DISABLED,
        GMS_NOT_INSTALLED,
        NEEDS_SIGN_IN,
        INSTALLED_UNVERIFIED,
        CONNECTED
    }

    private ZBoardGmsBridge() {
    }

    public static String getGmsCorePackage(Context context) {
        if (context == null) return "";
        try {
            ApplicationInfo ai = context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            Bundle meta = ai != null ? ai.metaData : null;
            if (meta == null) return "";
            String pkg = meta.getString(META_GMS_CORE_PACKAGE, "");
            return pkg != null ? pkg.trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean isPatchEnabled(Context context) {
        return !getGmsCorePackage(context).isEmpty();
    }

    public static Status getStatus(Context context) {
        String gmsPkg = getGmsCorePackage(context);
        if (gmsPkg.isEmpty()) {
            return Status.PATCH_DISABLED;
        }
        if (!isPackageInstalled(context, gmsPkg)) {
            return Status.GMS_NOT_INSTALLED;
        }
        try {
            AccountManager am = AccountManager.get(context);
            if (am != null) {
                String[] types = {gmsPkg, GOOGLE_ACCOUNT_TYPE, "app.revanced.android.gms", "app.morphe.android.gms"};
                for (String type : types) {
                    if (type == null || type.isEmpty()) continue;
                    Account[] accounts = am.getAccountsByType(type);
                    if (accounts != null && accounts.length > 0) {
                        return Status.CONNECTED;
                    }
                }
            }
        } catch (Throwable ignored) {
            return Status.INSTALLED_UNVERIFIED;
        }
        // On Android 8+ non-root devices, AccountManager hides other apps' accounts unless
        // signature-matched or explicitly granted. Since GmsCore is installed, avoid false sign-in nags.
        return Status.INSTALLED_UNVERIFIED;
    }

    public static Intent buildOpenGmsIntent(Context context) {
        String gmsPkg = getGmsCorePackage(context);
        if (!gmsPkg.isEmpty()) {
            try {
                Intent launch = context.getPackageManager().getLaunchIntentForPackage(gmsPkg);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    return launch;
                }
            } catch (Throwable ignored) {
            }
        }
        Intent fallback = new Intent(Settings.ACTION_ADD_ACCOUNT);
        fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return fallback;
    }

    public static boolean launchGemini(Context context) {
        if (context == null) return false;

        String gmsPkg = getGmsCorePackage(context);
        if (gmsPkg.isEmpty()) {
            gmsPkg = "app.revanced.android.gms";
        }

        // 1. Try targeting GmsCore / microG RE specific Assistant / Gemini entry points & activities
        String[] microgActivities = {
                "org.microg.gms.ui.SettingsActivity",
                "org.microg.gms.ui.PlacePickerActivity",
                "com.google.android.gms.assistant.AssistActivity",
                "com.google.android.gms.assistant.VoiceInteractionActivity"
        };
        for (String act : microgActivities) {
            try {
                Intent intent = new Intent();
                intent.setClassName(gmsPkg, act);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return true;
            } catch (Throwable ignored) {}
        }

        // 2. Try explicit Intent actions routed directly to GmsCore / microG RE package
        String[] actions = {
                Intent.ACTION_ASSIST,
                Intent.ACTION_VOICE_COMMAND,
                "android.intent.action.GLOBAL_BUTTON"
        };
        for (String action : actions) {
            try {
                Intent intent = new Intent(action);
                intent.setPackage(gmsPkg);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return true;
            } catch (Throwable ignored) {}
        }

        // 3. Fall back to launching target GmsCore package main entry point
        try {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(gmsPkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launch);
                return true;
            }
        } catch (Throwable ignored) {}

        // 4. Fall back to alternative microG RE / Morphe package names (app.morphe.android.gms, org.microg.gms.pro)
        String[] altPackages = {"app.revanced.android.gms", "app.morphe.android.gms", "org.microg.gms.pro", "com.morphe.gms"};
        for (String altPkg : altPackages) {
            try {
                Intent launch = context.getPackageManager().getLaunchIntentForPackage(altPkg);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(launch);
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // 5. General system assist fallback
        try {
            Intent intent = new Intent(Intent.ACTION_ASSIST);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {}

        return false;
    }

    private static boolean isPackageInstalled(Context context, String pkg) {
        try {
            context.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
