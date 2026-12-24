package semicoloncolonel.mobilestream.patches.amc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // 3.10.0 is a React Native rewrite on DICE's Doris player. Skip ads has a
    // separate hook for it; the generic patches apply to both builds.
    val COMPATIBILITY = Compatibility(
        name = "AMC+",
        packageName = "com.amcplus.amcfullepisodes",
        description = "The AMC+ phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x081424,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("1.8.62.1"),
            AppTarget("3.10.0", versionCode = 200000306),
        )
    )

    // Skip launch video targets the native com.amcn.microapp build. 3.10.0 has
    // no native launch video, so the patch stays pinned to the last native build.
    val LEGACY_COMPATIBILITY = Compatibility(
        name = "AMC+",
        packageName = "com.amcplus.amcfullepisodes",
        description = "The AMC+ phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x081424,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("1.8.62.1"),
        )
    )

    // Auto-skip hooks the Doris player, so it targets 3.10.0, where it was
    // built and checked.
    val PLAYER_FEATURES_COMPATIBILITY = Compatibility(
        name = "AMC+",
        packageName = "com.amcplus.amcfullepisodes",
        description = "The AMC+ phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x081424,
        targets = listOf(AppTarget("3.10.0", versionCode = 200000306))
    )
}
