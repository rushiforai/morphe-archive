package app.adish.patches.shared

import app.adish.patches.shared.Constants.COMPATIBILITY_ASTROSAGE
import app.adish.patches.shared.Constants.COMPATIBILITY_BANDISH
import app.adish.patches.shared.Constants.COMPATIBILITY_BLINKIST
import app.adish.patches.shared.Constants.COMPATIBILITY_HEADWAY
import app.adish.patches.shared.Constants.COMPATIBILITY_JAINPANCHANG
import app.adish.patches.shared.Constants.COMPATIBILITY_LEHRA_PRO
import app.adish.patches.shared.Constants.COMPATIBILITY_LEHRA_SARANGI
import app.adish.patches.shared.Constants.COMPATIBILITY_LEHRA_ULTIMATE
import app.adish.patches.shared.Constants.COMPATIBILITY_LINGQ
import app.adish.patches.shared.Constants.COMPATIBILITY_MUSIC_STUDIO
import app.adish.patches.shared.Constants.COMPATIBILITY_PIANO_PERFECT
import app.adish.patches.shared.Constants.COMPATIBILITY_RHYTHM
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.one4wall.patches.shared.Constants.ONE4WALL

@Suppress("unused")
val disableUpdatesPatch = patch(
    name = "Disable update check",
    description = "Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE.",
    default = true,
) {
    compatibleWith(
        ONE4WALL,
        COMPATIBILITY_LINGQ,
        COMPATIBILITY_JAINPANCHANG,
        COMPATIBILITY_ASTROSAGE,
        COMPATIBILITY_BLINKIST,
        COMPATIBILITY_HEADWAY,
        COMPATIBILITY_LEHRA_PRO,
        COMPATIBILITY_LEHRA_SARANGI,
        COMPATIBILITY_LEHRA_ULTIMATE,
        COMPATIBILITY_RHYTHM,
        COMPATIBILITY_PIANO_PERFECT,
        COMPATIBILITY_MUSIC_STUDIO,
        COMPATIBILITY_BANDISH,
    )

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}
