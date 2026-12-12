package tools.sunbird.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DISCORD = Compatibility(
        name = "Discord",
        packageName = "com.discord",
        // Discord ships as split APKs, so the loader's host library arrives only in a bundle.
        // APKMirror serves these as .apkm.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5865F2,
        targets = listOf(
            // Stable boots the React Native client, so only alphas run Phoenix. Sunbird's locators
            // trail new alphas by a few days, so this tracks Sunbird's Android pin in web/discord.json.
            AppTarget(version = "359.1 - Alpha"),
        ),
    )
}
