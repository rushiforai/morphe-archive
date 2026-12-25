/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.pm.PackageInfo;
import android.os.Build;

/**
 * "Disable Play Store updates" raises the app's versionCode in the manifest to the highest value Android allows, so
 * the Play Store never sees a newer build to offer. The app's own code still reads its versionCode (build checks,
 * request headers, "update required" screens); every such read is routed here and gets the real number back.
 *
 * Only the raised value is replaced: a versionCode read from any other package (Play services, MicroG-RE) passes
 * through unchanged.
 */
@SuppressWarnings("unused")
public final class VersionCodeGuard {

    private static final long LOWER = 0xFFFFFFFFL;

    private VersionCodeGuard() {
    }

    /** The versionCode the app shipped with. The patch replaces this body with the real number. */
    public static int originalVersionCode() {
        return 0;
    }

    /** Replaces {@code info.versionCode}. */
    @SuppressWarnings("deprecation")
    public static int versionCode(PackageInfo info) {
        int code = info.versionCode;
        return code == Integer.MAX_VALUE ? originalVersionCode() : code;
    }

    /** Replaces {@code info.getLongVersionCode()}; only the lower 32 bits (versionCode) are swapped back. */
    public static long longVersionCode(PackageInfo info) {
        long code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? info.getLongVersionCode() : versionCode(info);
        if ((code & LOWER) != Integer.MAX_VALUE) return code;
        return (code & ~LOWER) | (originalVersionCode() & LOWER);
    }
}
