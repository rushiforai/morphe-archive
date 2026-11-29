package io.github.arkert.patches.kicker

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Fingerprints below are verified against the APKPure 7.15.2 arm64 XAPK
// (version code 950). Other versions/builds must be analyzed separately.
internal val kickerCompatibility = Compatibility(
    name = "kicker",
    packageName = "com.netbiscuits.kicker",
    apkFileType = ApkFileType.XAPK,
    targets = listOf(
        AppTarget(
            version = "7.15.2",
            versionCode = 950,
            minSdk = 24
        )
    )
)
