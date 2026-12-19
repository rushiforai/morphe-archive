package app.morphed.patches.twitcasting.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TWITCASTING = Compatibility(
        name = "ツイキャス",
        packageName = "com.sidefeed.TCViewer",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00EA7A,
        targets = listOf(
            // The hooks are on classes whose names TwitCasting keeps unobfuscated
            // (the pubsub comment model and the live viewing fragment), so newer
            // versions are expected to keep working.
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "6.433"
            )
        )
    )
}
