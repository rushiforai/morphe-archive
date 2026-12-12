package semicoloncolonel.mobilestream.patches.nfl.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.Method
import semicoloncolonel.mobilestream.patches.nfl.shared.Constants

// The NFL app plays games through react-native-theoplayer. The JavaScript
// player passes a backgroundAudioConfiguration to the native module, which
// builds BackgroundAudioConfig(enabled, stopOnBackground) and hands it to
// ReactTHEOplayerContext.setBackgroundAudioConfig. With enabled set, the
// context keeps playing through the declared MediaPlaybackService when the app
// goes to the background; the app sends enabled = false.
//
// The config's constructor now stores enabled = true and stopOnBackground =
// false, whatever the app passes. The config class is renamed by R8 (hr0 on
// 61.0.23), so it is found as the parameter of setBackgroundAudioConfig, whose
// class and name come from the library and stay.

internal object SetBackgroundAudioConfigFingerprint : Fingerprint(
    definingClass = "Lcom/theoplayer/ReactTHEOplayerContext;",
    name = "setBackgroundAudioConfig",
    returnType = "V",
)

@Suppress("unused")
val backgroundAudioPatch = bytecodePatch(
    name = "Background audio (experimental)",
    description = "Keeps a game's audio playing after you leave the app. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val configType = SetBackgroundAudioConfigFingerprint.method.parameterTypes.singleOrNull()?.toString()
            ?: throw PatchException("setBackgroundAudioConfig does not take one config")
        val constructor = mutableClassDefBy(configType).methods.singleOrNull { method: Method ->
            method.name == "<init>" && method.parameterTypes.map { it.toString() } == listOf("Z", "Z")
        } ?: throw PatchException("BackgroundAudioConfig(enabled, stopOnBackground) not found")

        constructor.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x0
            """,
        )
    }
}
