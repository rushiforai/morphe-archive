package app.southstar21.patches.pinterest.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PINTEREST = Compatibility(
        name = "Pinterest",
        packageName = "com.pinterest",
        // APKMirror only ships Pinterest as split bundles.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE60023,
        // SHA-256 of Pinterest's signing certificate, read from the 14.47.0 file.
        signatures = setOf("341d6881b1ecf38361fbf8c8fbae0aa516b45375c39ef5e78b161869acc1bcfa"),
        targets = listOf(
            AppTarget(
                version = "14.47.0",
            ),
        ),
    )
}
