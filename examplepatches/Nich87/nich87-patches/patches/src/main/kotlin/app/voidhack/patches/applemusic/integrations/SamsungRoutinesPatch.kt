package app.voidhack.patches.applemusic.integrations

import app.morphe.patcher.patch.resourcePatch
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicPlaybackExtension

private const val RECEIVER = "app.voidhack.extension.applemusic.routines.MediaButtonReceiver"
private const val MEDIA_BUTTON = "android.intent.action.MEDIA_BUTTON"

private val mediaButtonManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = checkNotNull(
                manifest.documentElement.getElementsByTagName("application").item(0),
            )
            val receiver = manifest.createElement("receiver").apply {
                setAttribute("android:name", RECEIVER)
                setAttribute("android:exported", "true")
                appendChild(manifest.createElement("intent-filter").apply {
                    appendChild(manifest.createElement("action").apply {
                        setAttribute("android:name", MEDIA_BUTTON)
                    })
                })
            }
            application.appendChild(receiver)
        }
    }
}

@Suppress("unused")
val samsungRoutinesPatch = appleMusicBytecodePatch(
    name = "Samsung Modes and Routines support",
    description = "Adds Apple Music to Samsung Modes and Routines' Play music action so a routine can resume the current playback queue.",
    default = false,
) {
    category("Integrations & System")
    dependsOn(appleMusicPlaybackExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(mediaButtonManifestPatch)
}
