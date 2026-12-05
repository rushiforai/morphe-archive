/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object Constants {
    const val PACKAGE_NAME = "fr.doctolib.www"
    const val VERSION = "5.19.0"
    const val VERSION_CODE = 323696

    val COMPATIBILITY_DOCTOLIB = Compatibility(
        name = "Doctolib",
        packageName = PACKAGE_NAME,
        // The Play Store build is a split APK (base + abi, language and density splits).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x107ACA,
        signatures = setOf(
            // SHA-256 of Doctolib's signing certificate.
            "199ac4b1f681746506fe907826fb4294c71f7daef5372dd03ba67ce01c4cd083",
        ),
        targets = listOf(
            AppTarget(
                version = VERSION,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to VERSION_CODE),
                description = "APKM bundle from apkmirror.com.",
            ),
            // The patched classes are third-party SDKs kept by name (React Native modules).
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Untested version.",
            ),
        ),
    )
}
