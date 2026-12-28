package io.github.michalzembron.patches.googlenews

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import java.util.logging.Logger

internal const val GOOGLE_NEWS_PACKAGE = "com.google.android.apps.magazines"

internal val GOOGLE_NEWS = Compatibility(
    name = "Google News",
    packageName = GOOGLE_NEWS_PACKAGE,
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    signatures = setOf(
        // Google's original and rotated (API 33+) signing certificates.
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
    ),
    // Versions the patches were applied to without errors.
    targets = listOf(
        AppTarget(version = "5.172.0.1046319940", minSdk = 24),
        AppTarget(version = "5.172.0.1036439826", minSdk = 24),
        AppTarget(version = "5.171.0.1009119516", minSdk = 24),
        AppTarget(version = "5.170.0.999208975", minSdk = 24),
    ),
)

internal val logger: Logger = Logger.getLogger("Morphe.GoogleNews")
