package semicoloncolonel.mobilestream.patches.primevideotv.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.primevideotv.nativehook.bundleNativeHookPatch
import semicoloncolonel.mobilestream.patches.primevideotv.nativehook.loadHook
import semicoloncolonel.mobilestream.patches.primevideotv.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// The Skip Intro and Skip Recap buttons are drawn by an interface that the app
// downloads at runtime, so there is no button in the dex to press. The times
// behind them are reachable: the player reports them in a message that
// libpvhook.so keeps as it passes through libignite. The app also publishes its
// position through an Android media session, which accepts a seek. AutoSkipper
// gets the session at MediaSession.setPlaybackState, follows the position, and seeks to
// the end of a chosen part when the position enters it.

private const val SKIPPER = "Lsemicoloncolonel/mobilestream/extension/primevideotv/AutoSkipper;"
private const val SESSION = "Landroid/media/session/MediaSession;"
private const val STATE = "Landroid/media/session/PlaybackState;"

private fun switchFingerprint(name: String) = Fingerprint(
    definingClass = SKIPPER,
    name = name,
    returnType = "Z",
)

private fun MethodReference.isSetPlaybackState() =
    definingClass == SESSION && name == "setPlaybackState"

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = "Auto-skip",
    description = "Skips recaps and intros for you. Choose which in its options.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(bundleNativeHookPatch)

    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Skips a show's opening titles.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Skips the recap of earlier episodes.",
        required = true,
    )

    execute {
        val callers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { method ->
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isSetPlaybackState() == true
                    } == true
                }
            ) {
                callers += classDef.type
            }
        }

        var hooked = 0
        callers.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                // Backwards, so an insertion does not move the calls still to do.
                instructions.withIndex().reversed().forEach { (index, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (reference?.isSetPlaybackState() != true) return@forEach
                    val call = instruction as FiveRegisterInstruction
                    method.addInstructions(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$SKIPPER->onPlaybackState($SESSION$STATE)V",
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("The app does not publish its playback position")

        mapOf("skipIntros" to intros, "skipRecaps" to recaps).forEach { (name, on) ->
            switchFingerprint(name).method.returnEarly("const/4 v0, ${if (on == true) "0x1" else "0x0"}\nreturn v0")
        }

        loadHook("loadAutoSkip")
    }
}
