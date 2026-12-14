package app.paprika.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Paprika 4 ships as a split bundle (APKM). The managed code lives in the
     * basename APK and the assembly store plus AOT images live in the per-ABI splits,
     * which the patcher merges before patches run.
     */
    val COMPATIBILITY_PAPRIKA4 = Compatibility(
        name = "Paprika 4",
        packageName = "com.hindsightlabs.paprika.android.v3",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9C2014,
        targets = listOf(
            AppTarget(version = "4.0.19"),
        ),
    )

    /** Assembly that holds the app's own billing, analytics and UI code. */
    const val APP_ASSEMBLY = "Paprika.Android.dll"

    /** Assembly that holds the Sentry .NET SDK entry points. */
    const val SENTRY_ASSEMBLY = "Sentry.dll"

    const val STORE_ENTRY_NAME = "libassembly-store.so"
}
