package app.warunglife.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // No signature constraint (like the other apps in this repo): repacked builds such as APKPure's
    // carry a different certificate than the Play original, and the patch hooks verify the app's
    // internals directly, so a mismatched build fails loudly during patching instead of at install.
    val COMPATIBILITY_WARUNGLIFE = Compatibility(
        name = "Warung Life Simulator",
        packageName = "com.neopawstudio.warunglife",
        appIconColor = 0x795548,
        targets = listOf(
            AppTarget(version = "2.0", versionCode = 68),
        )
    )
}
