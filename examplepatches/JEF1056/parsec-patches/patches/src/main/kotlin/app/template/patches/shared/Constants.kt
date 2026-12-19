package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PARSEC = Compatibility(
        name = "Parsec",
        packageName = "tv.parsec.client",
        // Parsec ships as a split bundle (XAPK) on APKMirror/UpToDown, which is also
        // what the freeze-fix pipeline consumes. The patch itself guards on the exact
        // libmain.so bytes, so a wrong file type or version fails cleanly.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x6C2BD9, // Parsec purple
        targets = listOf(
            // Only version the binary offsets were verified against.
            AppTarget(
                version = "3.150.097.05"
            )
        )
    )
}