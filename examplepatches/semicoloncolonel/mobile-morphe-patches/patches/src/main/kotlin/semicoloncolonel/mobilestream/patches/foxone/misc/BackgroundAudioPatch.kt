package semicoloncolonel.mobilestream.patches.foxone.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.foxone.shared.Constants

// Fox One's player SDK (FoxPlayer) can keep a stream's audio going after you
// leave the app: when its background-audio flag is set, FoxPlayer.onPause
// starts and binds FoxPlayerAudioForegroundService, a Media3 session service
// with a playback notification, and onStop keeps the player instead of
// releasing it. The app passes PlayerParameters.shouldBackgroundAudio() to
// FoxPlayer.setShouldBackgroundAudio, which is false, and the service is not
// declared in the manifest.
//
// setShouldBackgroundAudio now always stores true, and the service is
// declared as a media-playback foreground service with the permission Android
// 14 and later require for one. FoxPlayer keeps its name in Fox One builds.

private const val FOX_PLAYER = "Lcom/fox/android/video/player/FoxPlayer;"
private const val AUDIO_SERVICE = "com.fox.android.video.player.FoxPlayerAudioForegroundService"
private const val MEDIA_PLAYBACK_PERMISSION = "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"
private const val MEDIA_SESSION_SERVICE = "androidx.media3.session.MediaSessionService"

internal object SetShouldBackgroundAudioFingerprint : Fingerprint(
    definingClass = FOX_PLAYER,
    name = "setShouldBackgroundAudio",
    returnType = "V",
    parameters = listOf("Z"),
)

private val declareAudioServicePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element

            val permissions = document.getElementsByTagName("uses-permission")
            val hasPermission = (0 until permissions.length).any {
                (permissions.item(it) as Element).getAttribute("android:name") == MEDIA_PLAYBACK_PERMISSION
            }
            if (!hasPermission) {
                manifest.insertBefore(
                    document.createElement("uses-permission").apply {
                        setAttribute("android:name", MEDIA_PLAYBACK_PERMISSION)
                    },
                    application,
                )
            }

            val services = application.getElementsByTagName("service")
            if ((0 until services.length).any { (services.item(it) as Element).getAttribute("android:name") == AUDIO_SERVICE }) {
                throw PatchException("FoxPlayerAudioForegroundService is already declared")
            }
            application.appendChild(
                document.createElement("service").apply {
                    setAttribute("android:name", AUDIO_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "mediaPlayback")
                    appendChild(
                        document.createElement("intent-filter").apply {
                            appendChild(
                                document.createElement("action").apply {
                                    setAttribute("android:name", MEDIA_SESSION_SERVICE)
                                },
                            )
                        },
                    )
                },
            )
        }
    }
}

@Suppress("unused")
val backgroundAudioPatch = bytecodePatch(
    name = "Background audio (experimental)",
    description = "Keeps a stream's audio playing, with a playback notification, after you leave the app. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(declareAudioServicePatch)

    execute {
        SetShouldBackgroundAudioFingerprint.method.addInstruction(0, "const/4 p1, 0x1")
    }
}
