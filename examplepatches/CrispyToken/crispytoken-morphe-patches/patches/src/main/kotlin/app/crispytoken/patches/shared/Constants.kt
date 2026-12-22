package app.crispytoken.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * REDCON (net.hexage.redcon) by HEXAGE.
     *
     * Distributed on APKMirror as an APKM bundle (base.apk + per-ABI/config splits). The game is
     * stable and rarely updated, so the patches are pinned to the exact tested build.
     */
    val COMPATIBILITY_REDCON = Compatibility(
        name = "REDCON",
        packageName = "net.hexage.redcon",
        apkFileType = ApkFileType.APKM,
        // 0xRRGGBB accent red of the REDCON icon. Kept below Int.MAX_VALUE so the literal is an Int.
        appIconColor = 0xBC2024,
        targets = listOf(
            AppTarget(
                version = "2.2.0",
            ),
        ),
    )
}
