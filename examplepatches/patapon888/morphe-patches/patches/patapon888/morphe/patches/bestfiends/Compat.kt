package patapon888.morphe.patches.bestfiends

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// The patch overwrites functions of the IL2CPP game library, so only the exact build it was made for is supported.
internal val BEST_FIENDS = Compatibility(
    name = "Best Fiends",
    packageName = "com.Seriously.BestFiends",
    apkFileType = ApkFileType.APK,
    targets = listOf(AppTarget("12.0.1", versionCode = 2102100630)),
    appIconColor = 0x2E9BD6
)
