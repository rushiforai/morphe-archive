/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVersionSpoof.java
// Java / Android API 26+ / Preserves Locket's genuine versionCode in-app while Manifest uses Int.MAX_VALUE to block Play Store updates
// Clean-room implementation inspired by MorpheApp/morphe-patches (GPL-3.0).

package app.zaxor.extension.locket;

import android.content.pm.PackageInfo;
import android.os.Build;

/**
 * Companion runtime for {@code DisablePlayStoreUpdatesPatch}. While {@code AndroidManifest.xml}
 * advertises {@code android:versionCode="2147483647"} so Google Play never overwrites the patched
 * APK, every in-app {@code PackageInfo.versionCode} and {@code PackageInfo.getLongVersionCode()}
 * read for {@code com.locket.Locket} returns the original untouched version code.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class LocketVersionSpoof {

    private static final String LOCKET_PACKAGE = "com.locket.Locket";

    private LocketVersionSpoof() {
    }

    /** Overwritten at patch time by {@code DisablePlayStoreUpdatesPatch} to return the stock versionCode. */
    public static int originalVersionCode() {
        return 0;
    }

    public static int getVersionCode(PackageInfo info) {
        if (info == null) {
            return 0;
        }
        int orig = originalVersionCode();
        if (orig > 0 && LOCKET_PACKAGE.equals(info.packageName)) {
            return orig;
        }
        return info.versionCode;
    }

    public static long getVersionCodeLong(PackageInfo info) {
        if (info == null) {
            return 0L;
        }
        int orig = originalVersionCode();
        if (orig > 0 && LOCKET_PACKAGE.equals(info.packageName)) {
            return orig;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            return info.getLongVersionCode();
        }
        return info.versionCode;
    }
}
