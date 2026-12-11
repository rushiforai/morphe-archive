/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import java.lang.reflect.Constructor;

/**
 * Shims PackageManager.getInstallerPackageName(String) so sideloaded/re-signed Maps
 * reports "com.android.vending" (Google Play Store) for its own package when enabled.
 */
public final class MapsInstallerSpoof {
    public static final String PLAY_STORE_PACKAGE = "com.android.vending";

    private MapsInstallerSpoof() {}

    public static String getInstallerPackageName(PackageManager pm, String packageName) {
        if (shouldSpoof(packageName)) {
            ZaxorMapsPrefs.recordHit("installer.spoofed");
            return PLAY_STORE_PACKAGE;
        }
        if (pm == null || packageName == null) return null;
        try {
            return pm.getInstallerPackageName(packageName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** API 30+ shim for PackageManager.getInstallSourceInfo(String) returning com.android.vending for Maps' own package. */
    public static InstallSourceInfo getInstallSourceInfo(PackageManager pm, String packageName)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && shouldSpoof(packageName)) {
            InstallSourceInfo spoofed = buildSpoofedInstallSourceInfo();
            if (spoofed != null) {
                ZaxorMapsPrefs.recordHit("installer.spoofed_api30");
                return spoofed;
            }
        }
        if (pm == null) throw new PackageManager.NameNotFoundException(String.valueOf(packageName));
        return pm.getInstallSourceInfo(packageName);
    }

    private static InstallSourceInfo buildSpoofedInstallSourceInfo() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        try {
            for (Constructor<?> ctor : InstallSourceInfo.class.getDeclaredConstructors()) {
                Class<?>[] p = ctor.getParameterTypes();
                ctor.setAccessible(true);
                if (p.length >= 4 && p[0] == String.class) {
                    Object[] args = new Object[p.length];
                    int strCount = 0;
                    for (int i = 0; i < p.length; i++) {
                        if (p[i] == String.class) {
                            args[i] = PLAY_STORE_PACKAGE;
                            strCount++;
                        } else if (p[i] == int.class) {
                            args[i] = 2; // PACKAGE_SOURCE_STORE
                        } else if (p[i] == boolean.class) {
                            args[i] = false;
                        } else {
                            args[i] = null;
                        }
                    }
                    if (strCount >= 2) {
                        return (InstallSourceInfo) ctor.newInstance(args);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static boolean shouldSpoof(String packageName) {
        if (!ZaxorMapsPrefs.installerSpoofPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.SPOOF_INSTALLER) {
            return false;
        }
        if (packageName == null || packageName.isEmpty()) return false;
        Context app = ZaxorMapsPrefs.getAppContext();
        String ownPkg = app != null ? app.getPackageName() : null;
        return shouldSpoofForPackage(packageName, ownPkg);
    }

    /** Pure-Java helper for unit tests: only spoof Maps' own package, never arbitrary third-party packages. */
    static boolean shouldSpoofForPackage(String requestedPkg, String ownPkg) {
        if (requestedPkg == null || requestedPkg.isEmpty()) return false;
        if (ownPkg != null && !ownPkg.isEmpty()) {
            return ownPkg.equals(requestedPkg) || "com.google.android.apps.maps".equals(requestedPkg);
        }
        return requestedPkg.startsWith("app.zaxor.android.apps.maps")
                || requestedPkg.startsWith("com.google.android.apps.maps.")
                || "com.google.android.apps.maps".equals(requestedPkg);
    }
}
