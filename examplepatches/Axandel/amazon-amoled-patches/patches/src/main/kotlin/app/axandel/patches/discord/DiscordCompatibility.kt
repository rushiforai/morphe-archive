package app.axandel.patches.discord

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// The GIF picker patch hooks two methods of Discord's native image view manager, whose names
// are not obfuscated, and does not touch the JavaScript bundle, so it can be applied together
// with Venus Patches. 351.11 - Stable is the build Venus Patches currently targets.
internal val DISCORD_COMPATIBILITY = Compatibility(
    name = "Discord",
    packageName = "com.discord",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x5865F2,
    targets = listOf(
        AppTarget(version = "351.11 - Stable"),
        AppTarget(version = null),
    ),
)
