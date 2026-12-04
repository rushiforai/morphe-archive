package app.fyfix.patches.vneditor.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VN = Compatibility(
        name = "VN",
        packageName = "com.frontrow.vlog",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x42484B,
        targets = listOf(
            // Version the patches were originally developed and confirmed against.
            AppTarget(
                version = "2.12.0"
            ),
            // Newer versions are expected to work because the patched methods are
            // stable, non-obfuscated API, but are not yet confirmed.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
