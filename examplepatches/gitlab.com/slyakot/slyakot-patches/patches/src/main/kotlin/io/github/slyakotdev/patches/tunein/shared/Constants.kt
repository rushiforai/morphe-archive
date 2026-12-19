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
            // Only 40.0 is supported: it is the last pre-PairIP release (PairIP first
            // appears in 41.0). Newer versions are not supported — their native PairIP
            // check in libpairipcore.so prevents re-signed builds from starting at all.
            AppTarget(
                version = "40.0",
            ),
        ),
    )
}
