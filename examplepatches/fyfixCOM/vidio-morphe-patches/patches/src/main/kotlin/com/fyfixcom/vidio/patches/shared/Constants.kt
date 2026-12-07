package com.fyfixcom.vidio.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Compatibility declaration for the Vidio Android app.
 *
 * Tested against the APKPure XAPK build of version 2611.2.14-defed03b03
 * (version code 3192008), merged into a single APK with APKEditor before patching.
 */
val COMPATIBILITY_VIDIO = Compatibility(
    name = "Vidio",
    packageName = "com.vidio.android",
    // Vidio is distributed as an XAPK (base + config splits) on APKPure.
    // See the README for how to merge it into a single APK before patching.
    apkFileType = ApkFileType.XAPK,
    // Vidio brand blue.
    appIconColor = 0x0064FF,
    targets = listOf(
        AppTarget(
            version = "2611.2.14-defed03b03",
            minSdk = 32,
        )
    )
)
