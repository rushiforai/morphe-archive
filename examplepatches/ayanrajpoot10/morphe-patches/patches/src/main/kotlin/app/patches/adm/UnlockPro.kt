package app.patches.adm

import app.patches.adm.Constants.COMPATIBILITY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private fun unlockPro() {
    val flag = DisableAdsCallback.match().instructionMatches[1].fieldReference
    val fieldReference = "${flag.definingClass}->${flag.name}:${flag.type}"

    val writers = Fingerprint(
        filters = listOf(
            fieldAccess(
                definingClass = flag.definingClass,
                name = flag.name,
                type = flag.type,
                opcode = Opcode.SPUT_BOOLEAN,
            ),
        ),
    )

    var patchedStores = 0
    writers.matchAllMethodIndicesForEach { index ->
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        addInstructions(index, "const/16 v$register, 0x0")
        patchedStores++
    }

    // ADM 14.0.43 has five stores; the count guards against version drift.
    if (patchedStores != 5) {
        throw PatchException("ADM: expected 5 writes to $fieldReference, found $patchedStores.")
    }

    // Override the value restored from the dex static values.
    val classInitializer = DisableAdsCallback.classDef.methods
        .singleOrNull { it.name == "<clinit>" }
        ?: throw PatchException("ADM: <clinit> was not found.")
    if (classInitializer.instructions.lastOrNull()?.opcode != Opcode.RETURN_VOID) {
        throw PatchException("ADM: <clinit> does not end with return-void.")
    }
    classInitializer.addInstructions(
        classInitializer.instructions.lastIndex,
        """
            const/4 v0, 0x0
            sput-boolean v0, $fieldReference
        """.trimIndent(),
    )
}

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro, removing ads and purchase prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    execute { unlockPro() }
}
