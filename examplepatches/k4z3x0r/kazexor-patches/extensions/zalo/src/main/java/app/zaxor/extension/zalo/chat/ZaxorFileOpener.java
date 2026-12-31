/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Controls whether tapping an {@code .apk} attachment in chat bypasses Zalo's
 * "save file first" dialog and routes directly to Android's package installer.
 */
public final class ZaxorFileOpener {
    private ZaxorFileOpener() { }

    public static boolean isInstallApkEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.INSTALL_APK_FROM_CHAT, true);
    }

    /**
     * Filter applied to Zalo's {@code ext.equals("apk")} check inside {@code openFile()}.
     * When enabled, returns {@code false} so Zalo takes the standard {@code ACTION_VIEW}
     * path and invokes Android's installer; when disabled, preserves [originalIsApk].
     */
    public static boolean filterApkCheck(boolean originalIsApk) {
        if (!originalIsApk) return false;
        Context context = ZaloEnv.appContext(Patch.INSTALL_APK_FILES_FROM_CHATS);
        return !isInstallApkEnabled(context);
    }
}
