/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches;

import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;

import androidx.annotation.RequiresApi;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Utils;

/**
 * Replaces the app's installer queries for the "Installer package name option" patch.
 * With the switch off, each method is the stock call.
 */
@SuppressWarnings("unused")
public final class InstallerPackageNameOption {
    private static final String GOOGLE_PLAY_STORE_PACKAGE = "com.android.vending";

    private InstallerPackageNameOption() {}

    private static boolean isEnabled() {
        // Queries made before the app has a context cannot read the switch.
        return Utils.isContextSet() && BaseSettings.SPOOF_INSTALLER.get();
    }

    @SuppressWarnings("deprecation")
    public static String getInstallerPackageName(PackageManager packageManager, String packageName) {
        return isEnabled()
                ? GOOGLE_PLAY_STORE_PACKAGE
                : packageManager.getInstallerPackageName(packageName);
    }

    @RequiresApi(30)
    public static String getInstallingPackageName(InstallSourceInfo source) {
        return isEnabled() ? GOOGLE_PLAY_STORE_PACKAGE : source.getInstallingPackageName();
    }

    @RequiresApi(30)
    public static String getInitiatingPackageName(InstallSourceInfo source) {
        return isEnabled() ? GOOGLE_PLAY_STORE_PACKAGE : source.getInitiatingPackageName();
    }

    @RequiresApi(33)
    public static int getPackageSource(InstallSourceInfo source) {
        return isEnabled() ? PackageInstaller.PACKAGE_SOURCE_STORE : source.getPackageSource();
    }
}
