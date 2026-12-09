// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketVersionSpoof.java
// Java / Android API 26+ / In-app genuine versionCode spoofing when manifest versionCode is raised to Int.MAX_VALUE

package io.github.ryuuseiakira.locket.extension;

import android.content.pm.PackageInfo;
import android.os.Build;

/**
 * Companion runtime for {@code Disable Play Store auto-updates}: when the manifest
 * {@code android:versionCode} is bumped to {@link Integer#MAX_VALUE} to prevent Google Play
 * overwrites, redirects in-app reads of {@link PackageInfo#versionCode} and
 * {@link PackageInfo#getLongVersionCode()} for {@code com.locket.Locket} back to the original
 * stock version code baked in at patch time.
 */
@SuppressWarnings("unused")
public final class LocketVersionSpoof {

    private static final String LOCKET_PACKAGE = "com.locket.Locket";

    private LocketVersionSpoof() {
    }

    /** Replaced at patch time via {@code returnEarly(originalVersionCode)}. */
    public static int originalVersionCode() {
        return 0;
    }

    @SuppressWarnings("deprecation")
    public static int getVersionCode(PackageInfo info) {
        if (info == null) {
            return 0;
        }
        int spoofed = originalVersionCode();
        if (spoofed > 0 && LOCKET_PACKAGE.equals(info.packageName)) {
            return spoofed;
        }
        return info.versionCode;
    }

    @SuppressWarnings("deprecation")
    public static long getVersionCodeLong(PackageInfo info) {
        if (info == null) {
            return 0L;
        }
        int spoofed = originalVersionCode();
        if (spoofed > 0 && LOCKET_PACKAGE.equals(info.packageName)) {
            return (long) spoofed;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return info.getLongVersionCode();
        }
        return (long) info.versionCode;
    }
}
