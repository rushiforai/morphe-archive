package semicoloncolonel.mobilestream.patches.primevideo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget


object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Prime Video",
        packageName = "com.amazon.avod.thirdpartyclient",
        description = "The phone app, not the Android TV app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1399FF,
        // One build per minor version is kept, plus the newest. The patches are
        // version-agnostic, so the dropped interim builds were redundant.
        targets = listOf(
            devTarget("3.0.484.2547", versionCode = 484002547),
            devTarget("3.0.484.2747", versionCode = 484002747),
            devTarget("3.0.485.2547", versionCode = 485002547),
            devTarget("3.0.485.3047", versionCode = 485003047),
            devTarget("3.0.485.4147", versionCode = 485004147),
            AppTarget("3.0.483.2247", versionCode = 483002247),
            AppTarget("3.0.482.2447", versionCode = 482002447),
            AppTarget("3.0.481.2847", versionCode = 481002847),
            AppTarget("3.0.480.847", versionCode = 480000847),
            // No version code: predates the version code rule.
            AppTarget("3.0.479.847"),
            AppTarget("3.0.477.1447", versionCode = 477001447),
        )
    )
}
