package app.spotifybyd.patches

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Resume playback after restart, after an idea of BYD Multi Patcher (AR-D-R, MIT, see NOTICE), with our own code.
// - BYD's Media Auto Play (com.byd.media.autoplay) remembers which app had the sound last. When the head unit is awake
//   again it starts that app's service for byd.intent.action.RESTORE_PLAYBACK, if the app has one: ResumeService. It
//   takes a service with any <meta-data> of another kind for something else, so ours has none.
// - Only the system may start it: it asks for MEDIA_CONTENT_CONTROL, which Media Auto Play holds.
// - Every MediaSession.setPlaybackState call of Spotify goes through WasPlaying, which remembers whether a song was
//   playing: Media Auto Play starts the service whether or not it was.
// - The service presses play on Spotify's own player, which it connects to as the widgets do (SpotifyPlayerAccess.kt).

private const val NAME = "Resume playback after restart"
private const val SERVICE = "Lapp/spotifybyd/extension/resume/ResumeService;"
private const val WAS_PLAYING = "Lapp/spotifybyd/extension/resume/WasPlaying;"
private const val SESSION = "Landroid/media/session/MediaSession;"
private const val STATE = "Landroid/media/session/PlaybackState;"

@Suppress("unused")
val resumePlaybackPatch = patch(
    name = NAME,
    description = "Plays on in Spotify when the car is started again, if a song was playing when it was switched off. " +
        "Uses the head unit's own setting for resuming music.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    extendWith(EXTENSION)

    execute {
        allowSpotifyCaller(OnGetRootFingerprint.method, SERVICE, NAME)
        renameSpotifyCommandCaller(NAME)
        rememberPlaying()

        resourceXml("AndroidManifest.xml").use { manifest ->
            for (permission in listOf("FOREGROUND_SERVICE", "FOREGROUND_SERVICE_MEDIA_PLAYBACK", "ACCESS_NETWORK_STATE")) {
                val name = "android.permission.$permission"
                if (manifest.elements("uses-permission").none { it.attribute("android:name") == name }) {
                    manifest.root.appendChild("uses-permission") { setAttribute("android:name", name) }
                }
            }
            manifest.elements("application").first().appendChild("service") {
                setAttribute("android:name", SERVICE.removeSurrounding("L", ";").replace('/', '.'))
                setAttribute("android:exported", "true")
                setAttribute("android:permission", "android.permission.MEDIA_CONTENT_CONTROL")
                setAttribute("android:foregroundServiceType", "mediaPlayback")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "byd.intent.action.RESTORE_PLAYBACK") }
                }
            }
        }
    }
}

/** Spotify's MediaSession.setPlaybackState calls go through WasPlaying. */
private fun rememberPlaying() {
    fun Instruction.setsState() = opcode == Opcode.INVOKE_VIRTUAL &&
        ((this as ReferenceInstruction).reference as? MethodReference)
            ?.let { it.definingClass == SESSION && it.name == "setPlaybackState" } == true
    fun Method.setsState() = implementation?.instructions?.any { it.setsState() } == true

    val players = mutableListOf<String>()
    classDefForEach { c ->
        if (!c.type.startsWith("Lapp/spotifybyd/") && c.methods.any { it.setsState() }) players += c.type
    }
    if (players.isEmpty()) throw PatchException("$NAME: Spotify never tells its playback state")
    for (type in players) {
        for (method in mutableClassDefBy(type).methods.filter { it.setsState() }) {
            method.instructions.toList().forEachIndexed { i, ins ->
                if (!ins.setsState()) return@forEachIndexed
                val call = ins as FiveRegisterInstruction
                method.replaceInstruction(
                    i,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, $WAS_PLAYING->setPlaybackState($SESSION$STATE)V",
                )
            }
        }
    }
}
