package com.akshaykadam.pixelboard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import com.akshaykadam.pixelboard.patches.gboard.shared.generated.GboardTargetAdmission

internal object Constants {
    const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val GBOARD_PATCHED_PACKAGE_NAME = "dev.mozkey.panta.gboard"
    const val GBOARD_PATCH_AUTHOR = "Panta / Akshay Kadam"
    const val GBOARD_PATCH_AUTHOR_URL = "https://github.com/nanbeimerco/Panta-Morphe"
    const val GBOARD_PATCH_REPOSITORY_URL = "https://github.com/nanbeimerco/Panta-Morphe"
    const val GBOARD_18610_RELEASE = "18.6.10.1002251336-release-arm64-v8a"
    const val GBOARD_APKMIRROR_1863_URL =
        "https://www.apkmirror.com/apk/google-inc/gboard/gboard-the-google-keyboard-18-6-3-1002251336-release/"
    val GBOARD_PATCH_VERSION = PatchBuildInfo.VERSION

    val COMPATIBILITY_GBOARD = gboardCompatibility(GboardTargetAdmission.versionNames)
    val COMPATIBILITY_GBOARD_SIGNATURE_BYPASS = gboardCompatibility(
        GboardTargetAdmission.versionNames.filterNot { it == GBOARD_18610_RELEASE },
    )

    private fun gboardCompatibility(versions: List<String>) = Compatibility(
        name = "Gboard",
        packageName = GboardTargetAdmission.packageName,
        description = "Download the standalone arm64-v8a .apk (NOT .apkm bundle) of Gboard " +
            "18.6.3.1002251336-release from APKMirror: $GBOARD_APKMIRROR_1863_URL",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0x1A73E8,
        signatures = GboardTargetAdmission.signatures,
        targets = versions.map { versionName ->
            AppTarget(
                version = versionName,
                isExperimental = versionName == GBOARD_18610_RELEASE,
            )
        },
    )
}
