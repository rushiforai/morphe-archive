package app.notknownn.patches.batteryguru

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val consentPatch = patch(
    name = "Skip consent prompt",
    description = "Skips UMP consent gathering on startup.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        val matches = ConsentFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru gatherConsent scheduler.")
        if (matches.size != 1) {
            throw PatchException("Expected exactly one gatherConsent scheduler, found ${matches.size}.")
        }
        val consent = matches.single().method
        val instructions = consent.implementation?.instructions?.toList()
            ?: throw PatchException("The gatherConsent scheduler has no body.")

        if (consent.implementation?.registerCount != 12) {
            throw PatchException(
                "Unexpected gatherConsent register count ${consent.implementation?.registerCount}; expected 12 (.locals 9)."
            )
        }

        // Kotlin Unit is a self-typed singleton (`sget-object vN, Lt;->a:Lt;`). The coroutine
        // COROUTINE_SUSPENDED sentinel is self-typed too (Lgv1 in this build), so resolve the
        // completion object instead of guessing: the sentinel is only ever compared with
        // if-eq/if-ne, while Unit is loaded and returned as the normal completion value.
        // Tuple layout: type, field name, destination register.
        val singletons = instructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@mapNotNull null
            val register = (instruction as? OneRegisterInstruction)?.registerA
                ?: return@mapNotNull null
            if (reference.type == reference.definingClass && reference.type.startsWith("L")) {
                Triple(reference.type, reference.name, register)
            } else {
                null
            }
        }

        val comparedRegisters = instructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.IF_EQ && instruction.opcode != Opcode.IF_NE) {
                return@mapNotNull null
            }
            val two = instruction as? TwoRegisterInstruction ?: return@mapNotNull null
            listOf(two.registerA, two.registerB)
        }.flatten().toSet()

        val returnedRegisters = instructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.RETURN_OBJECT) return@mapNotNull null
            (instruction as? OneRegisterInstruction)?.registerA
        }.toSet()

        val unitCandidates = singletons
            .filter { it.third !in comparedRegisters && it.third in returnedRegisters }
            .distinctBy { it.first }

        if (unitCandidates.size != 1) {
            throw PatchException(
                "Could not uniquely resolve the Kotlin Unit singleton in the gatherConsent method " +
                    "(self-typed singletons: ${singletons.map { it.first }.distinct()}, " +
                    "Unit candidates: ${unitCandidates.map { it.first }})."
            )
        }
        val (unitType, unitField, _) = unitCandidates.single()

        // Return Unit (not COROUTINE_SUSPENDED) so the caller takes its non-suspended path.
        consent.addInstructions(
            0,
            """
                sget-object v0, $unitType->$unitField:$unitType
                return-object v0
            """
        )
    }
}
