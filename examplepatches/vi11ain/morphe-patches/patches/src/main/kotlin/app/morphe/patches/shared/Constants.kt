// Adapted from kveld9 Extra Patches for vi11ain Patches, 2026-12-20.
package app.morphe.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val MOOVIT_PACKAGE_NAME = "com.tranzmate"
    const val MOOVIT_TARGET_VERSION = "5.207.1.1819"
    const val MOOVIT_INPUT_SHA256 = "5a5dbf1c3020ec684530f7557d577bc7035a2a70854426ea0a55f45816941bc8"

    val COMPATIBILITY_MOOVIT = Compatibility(
        name = "Moovit",
        packageName = MOOVIT_PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1864E4,
        targets = listOf(
            AppTarget(
                version = MOOVIT_TARGET_VERSION,
                description = "Download $MOOVIT_PACKAGE_NAME v$MOOVIT_TARGET_VERSION (APKM) arm64-v8a 160-640dpi versionCode 1819 (BUNDLE) from APKMirror",
            )
        )
    )

}
