/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.coinche.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object Constants {
    const val PACKAGE_NAME = "com.eryodsoft.android.cards.coinche.lite"
    const val VERSION = "3.3.3"
    const val VERSION_CODE = 50000032

    val COMPATIBILITY_COINCHE = Compatibility(
        name = "French Coinche",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B5E20,
        signatures = setOf(
            // SHA-256 of Eryod Soft's signing certificate.
            "36d9f9b1c1043305643e5964c006270693d6a5afe92e26ce0621f7df437d23e2",
        ),
        targets = listOf(
            AppTarget(
                version = VERSION,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to VERSION_CODE),
                description = "Single APK, available on apkpure.com.",
            ),
            // The patches match code by its content, not by obfuscated names.
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Untested version.",
            ),
        ),
    )
}
