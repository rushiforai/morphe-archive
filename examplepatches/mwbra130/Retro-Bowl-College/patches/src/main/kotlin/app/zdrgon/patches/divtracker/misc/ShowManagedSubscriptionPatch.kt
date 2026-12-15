package app.zdrgon.patches.divtracker.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.divtracker.shared.Constants.COMPATIBILITY_DIVTRACKER
import app.zdrgon.patches.divtracker.shared.Strings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

private object PaywallCtaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
    definingClass = "LC5/b;",
    name = "emit",
    strings = listOf("REMOVING INITIAL VERSION"),
)

@Suppress("unused")
val showManagedSubscriptionPatch = bytecodePatch(
    name = Strings.SHOW_MANAGED_SUBSCRIPTION_NAME,
    description = Strings.SHOW_MANAGED_SUBSCRIPTION_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIVTRACKER)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = PaywallCtaFingerprint.method
        val instructions = method.instructions
        val ctaBranches = instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode != Opcode.IF_NEZ) {
                null
            } else {
                val newInstance = instructions.getOrNull(index + 1)
                val subscribeLoad = instructions.getOrNull(index + 2)
                val newInstanceType = (newInstance as? ReferenceInstruction)?.reference as? TypeReference
                if ((instruction as? OneRegisterInstruction)?.registerA == 25 &&
                    newInstance?.opcode == Opcode.NEW_INSTANCE &&
                    newInstanceType?.type == "LG4/h;" &&
                    subscribeLoad?.opcode == Opcode.CONST
                ) {
                    index
                } else {
                    null
                }
            }
        }
        if (ctaBranches.size != 1) {
            throw PatchException(Strings.paywallCtaAnchorError(ctaBranches.size))
        }
        val branchIndex = ctaBranches[0]
        val renewLoads = instructions.subList(0, branchIndex).mapIndexedNotNull { index, instruction ->
            if (instruction.opcode != Opcode.IGET_OBJECT) {
                null
            } else {
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (reference?.definingClass == "LG4/i;" && reference.name == "b") index else null
            }
        }
        if (renewLoads.isEmpty() || branchIndex - renewLoads.last() > 100) {
            throw PatchException(Strings.PAYWALL_CTA_LOAD_NOT_FOUND)
        }
        val insertAt = renewLoads.last() + 1
        if (instructions.getOrNull(insertAt)?.opcode != Opcode.MOVE_OBJECT) {
            throw PatchException(Strings.PAYWALL_CTA_INSERT_NOT_FOUND)
        }
        method.addInstructions(insertAt, "const/16 v25, 0x1")
        logger.info(Strings.SHOW_MANAGED_SUBSCRIPTION_LOG_FORCED)
    }
}
