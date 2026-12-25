package io.github.forsigh.waze

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * App compatibility declarations for Waze (com.waze).
 *
 * One bundle, two Waze builds: 5.29.5.0 is the stable target, and 5.30.0.0 is experimental.
 * Morphe only offers the experimental target after the user turns on *Experimental app versions*
 * for this source (which needs *Pre-release patches* on first for a remote source). 5.29.5.0 is
 * listed first in the picker because it is the one most users can run without a toggle.
 *
 * Every row declared against [COMPATIBILITY_WAZE] is proven on both APKs. A row that only exists
 * on one build declares its own single-version compatibility ([COMPATIBILITY_WAZE_529]) so
 * Morphe reports it `incompatible` on the other build and skips it.
 */
object WazeConstants {
    val COMPATIBILITY_WAZE = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        // Waze is distributed on APKMirror as an APKM bundle. Kept in sync so Morphe Manager
        // redirects the user to the correct download page.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        // Stable target first, then the experimental build. 5.30 stays experimental until it
        // has been exercised in the field; 5.29.5.0 needs no toggle.
        targets = listOf(
            AppTarget(version = "5.29.5.0", minSdk = 29),
            AppTarget(version = "5.30.0.0", minSdk = 29, isExperimental = true),
            AppTarget(version = "5.30.4.900", minSdk = 29, isExperimental = true),
        ),
    )

    /** The 5.29.5/5.30 family, for rows that need the newer hooks. */
    val COMPATIBILITY_WAZE_529 = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        targets = listOf(
            AppTarget(version = "5.29.5.0", minSdk = 29),
            AppTarget(version = "5.30.0.0", minSdk = 29, isExperimental = true),
            AppTarget(version = "5.30.4.900", minSdk = 29, isExperimental = true),
        ),
    )
}
