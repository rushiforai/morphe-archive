package app.patches.crex

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private fun unlockPremium() {
    AdsEligible.match().method.returnEarly(false)

    val homeCheck = HomeExpiryCheck.match()
    val flag = homeCheck.method
        .getInstruction<ReferenceInstruction>(homeCheck.instructionMatches.last().index)
        .reference as FieldReference
    if (flag.definingClass != Constants.HOME_ACTIVITY || flag.type != "Z") {
        throw PatchException("CREX: HomeActivity expiry check stores an unexpected field: $flag")
    }

    homeCheck.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            sput-boolean v0, ${flag.definingClass}->${flag.name}:${flag.type}
            return-void
        """.trimIndent(),
    )

    val classInitializer = homeCheck.classDef.methods
        .singleOrNull { it.name == "<clinit>" }
        ?: throw PatchException("CREX: HomeActivity has no <clinit>.")

    val defaultStores = classInitializer.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.SPUT_BOOLEAN &&
            ((instruction as ReferenceInstruction).reference as FieldReference).let {
                it.definingClass == flag.definingClass && it.name == flag.name
            }
    }.map { it.index }
    if (defaultStores.isEmpty()) {
        throw PatchException("CREX: HomeActivity.<clinit> never sets ${flag.name}.")
    }

    defaultStores.sortedDescending().forEach { index ->
        val register = classInitializer.getInstruction<OneRegisterInstruction>(index).registerA
        classInitializer.addInstructions(index, "const/16 v$register, 0x0")
    }
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Premium and removes ads. FanCode streams stay locked.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    execute { unlockPremium() }
}
