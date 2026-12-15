package app.zdrgon.patches.divtracker.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.divtracker.shared.Constants.COMPATIBILITY_DIVTRACKER
import app.zdrgon.patches.divtracker.shared.Strings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21s
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

private object PaywallOwnedPlanFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
    definingClass = "LC5/b;",
    name = "emit",
    strings = listOf("REMOVING INITIAL VERSION"),
)

@Suppress("unused")
val showOwnedPremiumPlanPatch = bytecodePatch(
    name = Strings.SHOW_OWNED_PREMIUM_PLAN_NAME,
    description = Strings.SHOW_OWNED_PREMIUM_PLAN_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIVTRACKER)
    dependsOn(showManagedSubscriptionPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = PaywallOwnedPlanFingerprint.method
        val instructions = method.instructions
        fun fieldReference(index: Int): FieldReference? =
            (instructions.getOrNull(index) as? ReferenceInstruction)?.reference as? FieldReference
        val anchors = instructions.indices.filter { index ->
            val expiringReset = instructions[index] as? Instruction21s
            val monthlyLoad = fieldReference(index + 1)
            val yearlyLoad = fieldReference(index + 2)
            instructions[index].opcode == Opcode.CONST_16 &&
                expiringReset?.registerA == 27 &&
                expiringReset.narrowLiteral == 0 &&
                instructions.getOrNull(index + 1)?.opcode == Opcode.SGET_OBJECT &&
                monthlyLoad?.definingClass == "LF4/b;" && monthlyLoad.name == "b" &&
                instructions.getOrNull(index + 2)?.opcode == Opcode.SGET_OBJECT &&
                yearlyLoad?.definingClass == "LF4/b;" && yearlyLoad.name == "c"
        }
        if (anchors.size != 1) {
            throw PatchException(Strings.paywallOwnedPlanAnchorError(anchors.size))
        }
        val insertAt = anchors[0] + 1
        val tierDerivation = instructions.subList(0, insertAt).any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? Instruction21c)?.registerA == 12 &&
                reference?.definingClass == "LF4/B;" && reference.name == "d"
        }
        val periodDerivation = instructions.subList(0, insertAt).any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as? Instruction21c)?.registerA == 6 &&
                reference?.definingClass == "LF4/b;" && reference.name == "c"
        }
        if (!tierDerivation || !periodDerivation) {
            throw PatchException(Strings.PAYWALL_OWNED_PLAN_DERIVATION_NOT_FOUND)
        }
        method.addInstructions(
            insertAt,
            """
                if-nez v12, :owned_plan_already_set
                sget-object v12, LF4/B;->d:LF4/B;
                sget-object v6, LF4/b;->c:LF4/b;
                :owned_plan_already_set
                nop
            """.trimIndent(),
        )
        logger.info(Strings.SHOW_OWNED_PREMIUM_PLAN_LOG_FORCED)
    }
}
