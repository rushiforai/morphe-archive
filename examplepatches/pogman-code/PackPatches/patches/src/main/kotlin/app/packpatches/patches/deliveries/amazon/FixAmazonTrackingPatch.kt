package app.packpatches.patches.deliveries.amazon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/packpatches/extension/deliveries/AmazonTrackingPatch;"

@Suppress("unused")
val fixAmazonTrackingPatch = patch(
    name = "Fix Amazon tracking",
    description = "Fixes the tracking of the packages of Amazon orders, " +
        "whose tracking links no longer have an itemId.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        // Order details page: Q5.i.J(trackingLink, "itemId", false), then move-result.
        AmazonOrderPackagesFingerprint.method.apply {
            val instructions = instructions.toList()
            val itemIdIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "itemId"
            }
            val callIndex = (itemIdIndex until instructions.size).firstOrNull {
                instructions[it].opcode == Opcode.INVOKE_STATIC
            } ?: throw PatchException("itemId lookup not found")
            val resultInstruction = instructions[callIndex + 1]
            if (resultInstruction.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("itemId result not found")

            val linkRegister = (instructions[callIndex] as FiveRegisterInstruction).registerC
            val itemIdRegister = (resultInstruction as OneRegisterInstruction).registerA
            addInstructions(
                callIndex + 2,
                """
                    invoke-static { v$linkRegister, v$itemIdRegister }, $EXTENSION_CLASS->packageId(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$itemIdRegister
                """
            )
        }

        // Tracking link: rewrite every returned value.
        AmazonTrackingLinkFingerprint.method.apply {
            instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .reversed()
                .forEach { (index, instruction) ->
                    val register = (instruction as OneRegisterInstruction).registerA
                    addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS->trackingLink(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """
                    )
                }
        }
    }
}
