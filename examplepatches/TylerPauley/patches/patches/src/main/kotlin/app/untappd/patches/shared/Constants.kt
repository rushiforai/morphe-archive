package app.untappd.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Untappd 5.0.3 is a split bundle (APKM). The React Native JavaScript bundle and
     * all DEX code live in base.apk; native libraries live in the per-ABI splits.
     */
    val COMPATIBILITY_UNTAPPD = Compatibility(
        name = "Untappd",
        packageName = "com.untappdllc.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xA84020,
        targets = listOf(
            AppTarget(version = "5.0.3"),
        ),
    )

    const val BUNDLE_ENTRY = "assets/index.android.bundle"
    const val BUNDLE_SIZE = 14_274_256
}
