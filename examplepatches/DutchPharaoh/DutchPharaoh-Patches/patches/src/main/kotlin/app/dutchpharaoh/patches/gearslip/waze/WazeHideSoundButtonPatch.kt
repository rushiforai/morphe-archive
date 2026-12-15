package app.dutchpharaoh.patches.gearslip.waze

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/WazeMapControlsPatch;"

/**
 * Removes Waze's sound button from the top row and keeps its place at the right end free, so the
 * other buttons stay where they were and Waze's trip bar ("Alerts bar in Android Auto") can start
 * in that corner.
 *
 * In split screen (the player docked beside the map) Gearslip folds the top row behind one
 * three-dots button at the top of the button column. For Waze that button moves one place left,
 * so the corner stays free there too.
 */
@Suppress("unused")
val wazeHideSoundButtonPatch = patch(
    name = "Waze hide sound button",
    description = "Removes Waze's sound button from the top row. Its place stays free, so the other " +
        "buttons don't move and Waze's trip bar can start in the top-right corner, also in split screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    dependsOn(wazeMapButtonsPatch)

    execute {
        RightEdgeControlsFingerprint.method.apply {
            // Keep the sound button's place free: pad the end of the top row's modifier.
            // The row's modifier is materialized right after its measure policy.
            val rowPolicyIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/RowKt;" &&
                            it.name == "rowMeasurePolicy"
                    } == true
            }
            if (rowPolicyIndex < 0) throw PatchException("rowMeasurePolicy not found")

            val materializeIndex = (rowPolicyIndex + 1 until instructions.size).firstOrNull { index ->
                val instruction = getInstruction(index)
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.name == "materializeModifier"
            } ?: throw PatchException("Row modifier not found")

            val moveResultIndex = materializeIndex + 1
            if (getInstruction(moveResultIndex).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Unexpected instruction after materializeModifier")
            }
            val modifierRegister = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

            addInstructions(
                moveResultIndex + 1,
                """
                    invoke-static/range { v$modifierRegister .. v$modifierRegister }, $EXTENSION_CLASS->topRowModifier(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$modifierRegister
                    check-cast v$modifierRegister, Landroidx/compose/ui/Modifier;
                """,
            )

            // Split screen: the three-dots button the top row folds behind is the only GsIconButton
            // here. Its Modifier (4th argument) is left at the default; hand it one with the free
            // place at its right, and clear that argument's bit in the defaults mask (last argument).
            val moreButtonIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    instruction.getReference<MethodReference>()?.name?.startsWith("GsIconButton") == true
            }
            if (moreButtonIndex < 0) throw PatchException("Three-dots GsIconButton not found")
            val moreButton = getInstruction<RegisterRangeInstruction>(moreButtonIndex)
            val moreButtonParameters = moreButton.getReference<MethodReference>()!!.parameterTypes
            if (moreButtonParameters.getOrNull(3)?.toString() != "Landroidx/compose/ui/Modifier;" ||
                moreButtonParameters.last().toString() != "I"
            ) {
                throw PatchException("Unexpected GsIconButton parameters: $moreButtonParameters")
            }
            val moreModifierRegister = moreButton.startRegister + 3
            val defaultsRegister = moreButton.startRegister + moreButton.registerCount - 1
            // The two registers are not next to each other, so this needs the 4-bit register form.
            if (defaultsRegister > 15) throw PatchException("GsIconButton registers out of range: v$defaultsRegister")

            addInstructions(
                moreButtonIndex,
                """
                    invoke-static { }, $EXTENSION_CLASS->moreButtonModifier()Ljava/lang/Object;
                    move-result-object v$moreModifierRegister
                    invoke-static { v$moreModifierRegister, v$defaultsRegister }, $EXTENSION_CLASS->moreButtonDefaults(Ljava/lang/Object;I)I
                    move-result v$defaultsRegister
                    check-cast v$moreModifierRegister, Landroidx/compose/ui/Modifier;
                """,
            )

            // GsIconButton itself: Gearslip's build dropped its modifier parameter, since no Gearslip
            // call passes one. On first composition it takes Modifier.Companion
            // (sget-object vC, Modifier$Companion;->$$INSTANCE, then move-object vM, vC). Right after
            // that, let a modifier passed by the caller win. vC is free again at that point: it is
            // only written, not read, until the next sget.
            val iconButtonReference = moreButton.getReference<MethodReference>()!!
            mutableClassDefBy(iconButtonReference.definingClass).methods.single { method ->
                method.name == iconButtonReference.name &&
                    method.parameterTypes.map { it.toString() } == iconButtonReference.parameterTypes.map { it.toString() }
            }.apply {
                val companionIndex = instructions.indexOfFirst { instruction ->
                    instruction.opcode == Opcode.SGET_OBJECT &&
                        instruction.getReference<FieldReference>()?.let {
                            it.definingClass == "Landroidx/compose/ui/Modifier${'$'}Companion;" && it.name == "${'$'}${'$'}INSTANCE"
                        } == true
                }
                if (companionIndex < 0) throw PatchException("GsIconButton: Modifier.Companion not found")
                val companionRegister = getInstruction<OneRegisterInstruction>(companionIndex).registerA

                val moveIndex = (companionIndex + 1 until minOf(instructions.size, companionIndex + 20)).firstOrNull { index ->
                    val instruction = getInstruction(index)
                    instruction.opcode == Opcode.MOVE_OBJECT &&
                        (instruction as TwoRegisterInstruction).registerB == companionRegister
                } ?: throw PatchException("GsIconButton: modifier move not found")
                val modifierRegister = getInstruction<TwoRegisterInstruction>(moveIndex).registerA
                if (modifierRegister > 15 || companionRegister > 15) {
                    throw PatchException("GsIconButton: registers out of range")
                }

                addInstructions(
                    moveIndex + 1,
                    """
                        move-object/from16 v$companionRegister, p3
                        invoke-static { v$modifierRegister, v$companionRegister }, $EXTENSION_CLASS->iconButtonModifier(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$modifierRegister
                        check-cast v$modifierRegister, Landroidx/compose/ui/Modifier;
                    """,
                )
            }

            // Before the strips are reworked (the "Waze map buttons" code at the start).
            addInstruction(0, "invoke-static { }, $EXTENSION_CLASS->enableHideSound()V")
        }
    }
}
