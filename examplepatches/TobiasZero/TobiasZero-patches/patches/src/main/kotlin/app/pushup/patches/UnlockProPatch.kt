package app.pushup.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.pushup.patches.shared.Constants.COMPATIBILITY_PUSHUP
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// The following class names are obfuscated and specific to version 2.18.1.
// The compatibility declaration restricts the patch to that version.
private const val PRO_STATE_CLASS = "Lfh9;"
private const val PRO_STATE_HOLDER = "Lnv9;"
private const val PRO_STATE_UPDATER = "Lgv9;"

/**
 * Replaces every write of fh9.UNKNOWN or fh9.NON_PRO inside the given class with fh9.PRO.
 *
 * @return The number of replaced instructions.
 */
private fun replaceNonProStateWrites(className: String): Int {
    var replacements = 0

    mutableClassDefBy(className).methods.forEach { method ->
        val implementation = method.implementation ?: return@forEach

        for (index in implementation.instructions.indices.reversed()) {
            val instruction = implementation.instructions[index]
            if (instruction.opcode != Opcode.SGET_OBJECT) continue

            val reference = (instruction as ReferenceInstruction).reference as? FieldReference ?: continue
            if (reference.definingClass != PRO_STATE_CLASS) continue
            if (reference.name != "UNKNOWN" && reference.name != "NON_PRO") continue

            val register = (instruction as OneRegisterInstruction).registerA
            method.replaceInstruction(
                index,
                "sget-object v$register, $PRO_STATE_CLASS->PRO:Lfh9;"
            )
            replacements++
        }
    }

    return replacements
}

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock PRO features",
    description = "Unlocks all PRO features by forcing the app's PRO status to PRO.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PUSHUP)

    execute {
        // The app represents the PRO status with the enum fh9 and checks it through fh9.a().
        // Make that check always return true.
        mutableClassDefBy(PRO_STATE_CLASS).methods
            .single { it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            .returnEarly(true)

        // The PRO status is kept in a StateFlow (nv9.g) of fh9 values. It starts as UNKNOWN
        // and is set to NON_PRO whenever RevenueCat does not report an active PRO entitlement.
        // Replace all such writes so the state is PRO at all times.
        val replacements = replaceNonProStateWrites(PRO_STATE_HOLDER) +
            replaceNonProStateWrites(PRO_STATE_UPDATER)
        if (replacements != 4) {
            throw PatchException("Expected to replace 4 PRO status writes, but replaced $replacements.")
        }
    }
}
