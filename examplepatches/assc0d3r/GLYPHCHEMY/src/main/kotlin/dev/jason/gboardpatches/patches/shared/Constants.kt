package dev.jason.gboardpatches.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import dev.jason.gboardpatches.patches.gboard.shared.GBOARD_18_8_1_TARGET
import dev.jason.gboardpatches.patches.gboard.shared.GBOARD_18_8_3_RELEASE_TARGET
import dev.jason.gboardpatches.patches.gboard.shared.GBOARD_18_8_3_TARGET
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission

internal object Constants {
    const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val GBOARD_PATCHED_PACKAGE_NAME = "dev.jason.com.google.android.inputmethod.latin"
    const val GBOARD_PATCH_AUTHOR = "assc0d3r"
    const val GBOARD_PATCH_AUTHOR_URL = "https://github.com/assc0d3r"
    const val GBOARD_PATCH_REPOSITORY_URL = "https://github.com/assc0d3r/GLYPHCHEMY"
    val GBOARD_PATCH_VERSION = PatchBuildInfo.VERSION

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = GboardTargetAdmission.packageName,
        apkFileType = GboardTargetAdmission.apkFileType,
        appIconColor = 0x1A73E8,
        signatures = GboardTargetAdmission.signatures,
        // Only 18.8.1 and newer. The suite no longer carries audited tables for the 18.5/18.6
        // builds, so advertising them would offer patches that cannot resolve their targets.
        targets = listOf(
            AppTarget(
                version = GBOARD_18_8_1_TARGET,
                isExperimental = false,
            ),
            AppTarget(
                version = GBOARD_18_8_3_TARGET,
                isExperimental = false,
            ),
            AppTarget(
                version = GBOARD_18_8_3_RELEASE_TARGET,
                isExperimental = false,
            ),
        ),
    )

    val COMPATIBILITY_GBOARD_RELEASE = Compatibility(
        name = "Gboard Release",
        packageName = GboardTargetAdmission.packageName,
        apkFileType = GboardTargetAdmission.apkFileType,
        appIconColor = 0x1A73E8,
        signatures = GboardTargetAdmission.signatures,
        // Release-only targets (beta features like clipboard, dictation, etc. don't work on release)
        targets = listOf(
            AppTarget(
                version = GBOARD_18_8_3_RELEASE_TARGET,
                isExperimental = false,
            ),
        ),
    )

    val COMPATIBILITY_GBOARD_BETA = Compatibility(
        name = "Gboard Beta",
        packageName = GboardTargetAdmission.packageName,
        apkFileType = GboardTargetAdmission.apkFileType,
        appIconColor = 0x1A73E8,
        signatures = GboardTargetAdmission.signatures,
        // Beta/upload targets only - for patches that only work on beta/upload variants
        // (clipboard, dictation, etc. have different class structures on release)
        targets = listOf(
            AppTarget(
                version = GBOARD_18_8_1_TARGET,
                isExperimental = false,
            ),
            AppTarget(
                version = GBOARD_18_8_3_TARGET,
                isExperimental = false,
            ),
            AppTarget(
                version = GBOARD_18_8_3_RELEASE_TARGET,
                isExperimental = false,
            ),
        ),
    )
}
