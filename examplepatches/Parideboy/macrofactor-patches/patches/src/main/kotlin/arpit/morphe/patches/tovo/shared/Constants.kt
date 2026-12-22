package arpit.morphe.patches.tovo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Tovo (`com.worldexia.convoy`) — drive/ride tracking app with a "Tovo Pro" subscription.
 *
 * Play distributes it as splits (base + `split_config.arm64_v8a` + `split_config.xxhdpi`), so the
 * base APK alone is not installable: the bundle has to be patched as an APKS.
 */
val COMPATIBILITY_TOVO = Compatibility(
    name = "Tovo",
    packageName = "com.worldexia.convoy",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x0E1A16,
    targets = listOf(
        AppTarget(
            // versionName of the 2.0.3 install (versionCode 24, targetSdk 36).
            version = "2.0.3",
            // Listed for every 2.0.3 install: the version is pinned, and Manager hides
            // experimental targets behind a toggle that older builds do not have.
            isExperimental = false,
        ),
        AppTarget(
            // versionName of the 2.1.0 install (versionCode 27, targetSdk 36).
            version = "2.1.0",
            isExperimental = false,
        ),
    )
)
