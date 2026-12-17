package dev.custom.gboardpatches.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object GboardCompatibility {
    const val PACKAGE_NAME = "com.google.android.inputmethod.latin"

    val GBOARD = Compatibility(
        name = "Gboard",
        packageName = PACKAGE_NAME,
        targets = listOf(
            AppTarget(version = "18.8.3.1022711984-release-arm64-v8a", minSdk = 32),
            AppTarget(version = "18.8.3", minSdk = 32),
            AppTarget(version = "18.0.3.954559732-release-arm64-v8a", minSdk = 26),
            AppTarget(version = "18.0.3", minSdk = 26),
            AppTarget(version = null, isExperimental = true)
        )
    )
}
