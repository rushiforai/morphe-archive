package io.github.slyakotdev.patches.tunein.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TUNEIN = Compatibility(
        name = "TuneIn Radio: Music & Sports",
        packageName = "tunein.player",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x84BD00,
        targets = listOf(
            AppTarget(
                version = "43.0.1",
            ),
            // Last pre-PairIP release line (PairIP first appears in 41.0).
            AppTarget(
                version = "40.0",
            ),
        ),
    )
}
