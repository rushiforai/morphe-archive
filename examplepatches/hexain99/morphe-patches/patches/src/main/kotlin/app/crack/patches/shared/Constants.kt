package app.crack.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CRACK = Compatibility(
        name = "Crack",
        packageName = "com.wrtn.character",
        // Crack ships as split APKs (base, ABI, density and language splits).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111,
        targets = listOf(
            // The patch finds React Native's own classes, which R8 keeps unobfuscated,
            // so it should keep working on later versions.
            AppTarget(version = null, isExperimental = true),
            AppTarget(version = "2.2.13"),
        ),
    )
}
