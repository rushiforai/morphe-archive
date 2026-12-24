package semicoloncolonel.mobilestream.patches.disney.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.disney.shared.Constants

// Disney+ closes the player when the app leaves the foreground. A lifecycle
// observer on the player exits it in onStop, or on a headset pauses it and
// exits after a grace period. The class is R8-renamed, so it is found by the
// name of the state it saves, APP_PRESENCE_EXIT_ON_BACKGROUND. onStop is made
// to do nothing. onStart then finds no grace period and also does nothing.
//
// The app declares no media playback service, so Android may still stop it
// after a while in the background.

private const val MARKER = "APP_PRESENCE_EXIT_ON_BACKGROUND"

private fun ClassDef.savesExitState() = methods.any { method ->
    method.implementation?.instructions?.any {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == MARKER
    } == true
}

@Suppress("unused")
val backgroundPlaybackPatch = bytecodePatch(
    name = "Keep playing in the background (experimental)",
    description = "Keeps Disney+ from closing the player when you leave the app or turn off the screen. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val observers = mutableListOf<String>()
        // Other classes name the same state, but only the observer has onStop.
        classDefForEach { classDef ->
            if (classDef.methods.any { it.name == "onStop" } && classDef.savesExitState()) observers += classDef.type
        }
        val observer = observers.singleOrNull()
            ?: throw PatchException("Expected one exit-on-background observer, found $observers")
        val onStop = mutableClassDefBy(observer).methods.singleOrNull {
            it.name == "onStop" && it.returnType == "V" && it.parameterTypes.size == 1
        } ?: throw PatchException("No onStop in $observer")
        onStop.addInstruction(0, "return-void")
    }
}
