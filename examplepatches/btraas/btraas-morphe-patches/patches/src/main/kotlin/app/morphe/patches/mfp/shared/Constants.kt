package app.morphe.patches.mfp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patches.all.misc.resources.AppLocale

internal object Constants {
    val COMPATIBILITY_MFP = Compatibility(
        name = "MyFitnessPal",
        packageName = "com.myfitnesspal.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0066EE,
        signatures = setOf(
            "e2f39185315095611b23f9602cef6332a89db8960ee76a45fb41eeef4975d95d"
        ),
        targets = listOf(
            AppTarget(
                version = "26.46.0",
                minSdk = 33
            )
        )
    )

    /** The app's bottom tab bar view, which the extension finds by this name. */
    const val TAB_BAR_VIEW = "Lcom/myfitnesspal/feature/main/ui/bottomNav/BottomNavWithAddButtonView;"

    val LOCALES_MFP = listOf(
        AppLocale("", ""), // Default English locale. Must be first.
    )
}
