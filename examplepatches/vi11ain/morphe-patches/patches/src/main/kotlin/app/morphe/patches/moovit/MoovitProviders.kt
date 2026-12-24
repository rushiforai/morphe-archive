package app.morphe.patches.moovit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.morphe.patches.shared.Constants.COMPATIBILITY_MOOVIT

val androidMoovitLocation = bytecodePatch(
    name = "Use Android location provider",
    description = "Use Moovit's built-in Android LocationManager for navigation and background updates. Leave off for automatic provider selection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    execute {
        val factory = Fingerprint(
            parameters = listOf("Landroid/content/Context;"),
            strings = listOf(string("Unable to create Google Play Services location source")),
        ).method
        val instructions = factory.implementation!!.instructions
        val android = instructions.single {
            it.opcode == Opcode.NEW_INSTANCE &&
                (it as ReferenceInstruction).reference.toString() == "Lcom/moovit/location/AndroidLocationSources;"
        }
        // Reuse Moovit's fallback, including its last-known location initialization.
        factory.addInstructionsWithLabels(0, "goto :android", ExternalLabel("android", android))
    }
}
