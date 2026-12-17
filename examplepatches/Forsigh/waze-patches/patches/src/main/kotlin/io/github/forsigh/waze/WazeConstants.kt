package io.github.forsigh.waze

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * App compatibility declarations for Waze (com.waze).
 *
 * One bundle, two Waze builds, neither one hidden. 5.29.0.0 is the newest and the version the Manager
 * offers first; 5.28.4.900 stays listed so the people still on it do not lose the rows. Nothing here is
 * flagged experimental any more - that flag existed while 5.29 was untested, and it made the version
 * invisible unless the source had *Pre-release patches* then *Experimental app versions* switched on.
 *
 * Every row declared against [COMPATIBILITY_WAZE] is proven on both APKs. A row that only exists on one
 * build declares its own single-version compatibility instead ([COMPATIBILITY_WAZE_528],
 * [COMPATIBILITY_WAZE_529]) so Morphe reports it `incompatible` on the other build and skips it.
 */
object WazeConstants {
    val COMPATIBILITY_WAZE = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        // Waze is distributed on APKMirror as an APKM bundle. Kept in sync so Morphe Manager
        // redirects the user to the correct download page.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        // Newest first, then the previous build. Both unflagged on purpose: a user on either version
        // gets the whole row list without touching a setting.
        targets = listOf(
            AppTarget(version = "5.29.5.0", minSdk = 29),
            AppTarget(version = "5.29.0.0", minSdk = 29),
            AppTarget(version = "5.28.4.900"),
        ),
    )

    /** The 5.29 family on its own, for rows that only exist there. */
    val COMPATIBILITY_WAZE_529 = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        targets = listOf(
            AppTarget(version = "5.29.5.0", minSdk = 29),
            AppTarget(version = "5.29.0.0", minSdk = 29),
        ),
    )

    /**
     * The 5.28.4.900 target on its own, for rows that have not been re-anchored on 5.29 yet.
     *
     * Those rows stay declared against the build they were verified on, so Morphe reports them as
     * incompatible with 5.29 and skips them, instead of applying half a change or failing the whole
     * build.
     */
    val COMPATIBILITY_WAZE_528 = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        targets = listOf(
            AppTarget(version = "5.28.4.900"),
        ),
    )
}
