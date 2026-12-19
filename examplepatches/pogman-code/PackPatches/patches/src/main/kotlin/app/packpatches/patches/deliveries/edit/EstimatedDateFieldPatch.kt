package app.packpatches.patches.deliveries.edit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val EXTENSION_CLASS = "Lapp/packpatches/extension/deliveries/EstimatedDateFieldPatch;"
private const val PICKER = "Lde/orrs/deliveries/ui/DatePickerView;"
private const val FIELD_NAME = "packPatchesEstimatedDate"

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun MutableMethod.lastIndexOf(predicate: (Instruction) -> Boolean) =
    instructions.indexOfLast(predicate).takeIf { it >= 0 } ?: throw PatchException("Not found in $name")

@Suppress("unused")
val estimatedDateFieldPatch = patch(
    name = "Estimated date field",
    description = "Adds an estimated delivery date field to the delivery form, below the category.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        val form = DeliveryFormFingerprint.classDef
        val field = "${form.type}->$FIELD_NAME:$PICKER"
        form.fields.add(
            ImmutableField(form.type, FIELD_NAME, PICKER, AccessFlags.PUBLIC.value, null, null, null).toMutable()
        )

        DeliveryFormFingerprint.method.apply {
            // Fills the field like the creation date: after its last setDate (registers free from there on).
            val fill = lastIndexOf { it.reference() == "$PICKER->setDate(Ljava/util/Date;)V" }
            val fillPicker = (getInstruction(fill) as FiveRegisterInstruction).registerC
            val fillDate = (getInstruction(fill) as FiveRegisterInstruction).registerD
            addInstructionsWithLabels(
                fill + 1,
                """
                    iget-object v$fillPicker, p0, $field
                    if-eqz v$fillPicker, :empty
                    iget-object v$fillDate, p0, ${form.type}->s:LR5/a;
                    const/4 v1, 0x0
                    invoke-static { v$fillDate, v1 }, Lcom/google/android/gms/internal/mlkit_vision_barcode/i0;->e(LR5/a;I)LQ5/k;
                    move-result-object v$fillDate
                    invoke-virtual { v$fillPicker, v$fillDate }, $PICKER->setDate(Ljava/util/Date;)V
                """,
                ExternalLabel("empty", getInstruction(fill + 1))
            )

            // Creates it once the form's date pickers are found.
            val found = lastIndexOf { it.opcode == Opcode.IPUT_OBJECT && it.reference()?.endsWith(":$PICKER") == true }
            val view = (getInstruction(found) as TwoRegisterInstruction).registerA
            addInstructions(
                found + 1,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->create(Landroid/view/View;)Landroid/view/View;
                    move-result-object v$view
                    check-cast v$view, $PICKER
                    iput-object v$view, p0, $field
                """
            )
        }

        form.methods.single { it.name == "onViewCreated" }.apply {
            // Its date dialog needs the fragment manager, like the other pickers.
            val set = lastIndexOf { it.reference() == "$PICKER->setFragmentManager(Landroidx/fragment/app/Y;)V" }
            val picker = (getInstruction(set) as FiveRegisterInstruction).registerC
            val manager = (getInstruction(set) as FiveRegisterInstruction).registerD
            addInstructionsWithLabels(
                set + 1,
                """
                    iget-object v$picker, p0, $field
                    if-eqz v$picker, :none
                    invoke-virtual { v$picker, v$manager }, $PICKER->setFragmentManager(Landroidx/fragment/app/Y;)V
                """,
                ExternalLabel("none", getInstruction(set + 1))
            )
        }

        // Saving: right after the carrier change, which clears the estimated date.
        form.methods.single { method ->
            method.implementation?.instructions?.any { it.reference() == "LR5/a;->K(LQ5/i;)V" } == true
        }.apply {
            val carrierChange = lastIndexOf { it.reference() == "LR5/a;->K(LQ5/i;)V" }
            // "Changed" flag, set right after; then the delivery is loaded again.
            val flagIndex = (carrierChange until instructions.size).first { getInstruction(it).opcode == Opcode.CONST_4 }
            val changed = (getInstruction(flagIndex) as OneRegisterInstruction).registerA
            val load = flagIndex + 1
            if (getInstruction(load).opcode != Opcode.IGET_OBJECT) throw PatchException("Delivery not loaded")
            val delivery = (getInstruction(load) as TwoRegisterInstruction).registerA
            // The fragment, in a low register (p0 is too high for iget-object here).
            val form = (getInstruction(load) as TwoRegisterInstruction).registerB
            // v13 to v15 are not used anymore in this method.
            addInstructionsWithLabels(
                load + 1,
                """
                    iget-object v13, v$form, $field
                    if-eqz v13, :done
                    invoke-virtual { v13 }, $PICKER->getDate()Ljava/util/Date;
                    move-result-object v13
                    invoke-static { v13 }, $EXTENSION_CLASS->value(Ljava/util/Date;)Ljava/lang/String;
                    move-result-object v13
                    sget-object v14, LR5/a;->t:LJ5/y;
                    const/4 v15, 0x1
                    invoke-virtual { v$delivery, v14, v15 }, LH5/a;->c(LJ5/z;Z)Ljava/lang/Object;
                    move-result-object v15
                    invoke-static { v13, v15 }, $EXTENSION_CLASS->changed(Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v15
                    if-eqz v15, :done
                    invoke-virtual { v$delivery, v14, v13 }, LH5/a;->n(LJ5/z;Ljava/lang/Object;)V
                    const/4 v$changed, 0x1
                """,
                ExternalLabel("done", getInstruction(load + 1))
            )
        }
    }
}
