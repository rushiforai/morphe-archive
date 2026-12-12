package semicoloncolonel.mobilestream.patches.drawnames.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "DrawNames",
        packageName = "com.meetrixonline.drawnames",
        description = "The DrawNames Secret Santa and gift exchange organizer.",
        // A Flutter app whose Dart code and engine live in the per-ABI split, so
        // a single base APK is refused. Patch the full bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xED1C24,
        targets = listOf(
            AppTarget("1.81.24", versionCode = 2000, isExperimental = true),
            AppTarget("1.81.27", versionCode = 2007, isExperimental = true),
            devTarget("1.81.28", versionCode = 2010),
        ),
    )
}
