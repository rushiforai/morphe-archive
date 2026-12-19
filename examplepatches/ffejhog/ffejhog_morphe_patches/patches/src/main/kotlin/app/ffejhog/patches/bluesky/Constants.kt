package app.ffejhog.patches.bluesky

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    /**
     * Bluesky is distributed as a split APK bundle (`.apkm`) with a single base APK and
     * architecture/locale/density splits. The Hermes bytecode bundle lives in the base APK, so
     * Morphe can merge the splits and patch the merged APK like any other app. The APKM format is
     * preferred, but a plain/merged APK is accepted too.
     *
     * The Hermes bytecode bundle changes with every release, so other versions are only expected
     * to work when their bytecode happens to match the patch's byte pattern.
     */
    val COMPATIBILITY_BLUESKY = Compatibility(
        name = "Bluesky",
        description = "Decentralized social network built on the AT Protocol.",
        packageName = "xyz.blueskyweb.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            // The versions the patch was developed and verified against.
            AppTarget(
                version = "1.139.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1746),
            ),
            AppTarget(
                version = "1.137.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1690),
            ),
            // Any other version is accepted experimentally. The patch aborts with a clear error
            // if the bytecode pattern does not match exactly once.
            AppTarget(
                version = null,
                isExperimental = true,
            ),
        ),
    )
}
