package org.ungoogled.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VEHICLE = "Lorg/ungoogled/car/CarVehicle;"

internal fun BytecodePatchContext.addCarSettings() {
    // Maps 26.44.06 builds its regular car settings and driving menu separately.
    addSettingsRows("Ltyj;", "a", 11, 0)
    addSettingsRows("Lrni;", "e", 0, 2)

    // The projected routing code chooses TWO_WHEELER when its car vehicle provider returns MOTORCYCLE.
    for (owner in listOf("Ltql;", "Lpkz;")) {
        val vehicle = mutableClassDefBy(owner).methods.singleOrNull {
            it.name == "d" && it.parameterTypes.isEmpty() && it.returnType == "Lplq;"
        } ?: throw PatchException("Maps' car vehicle provider not found: $owner")
        val original = vehicle.implementation!!.instructions.first()
        if (original.opcode != Opcode.MONITOR_ENTER) throw PatchException("Maps' car vehicle provider changed: $owner")
        vehicle.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $VEHICLE->mode()I
                move-result v0
                if-lez v0, :stock
                add-int/lit8 v0, v0, -0x2
                if-nez v0, :car
                sget-object v0, Lplq;->d:Lplq;
                return-object v0
                :car
                sget-object v0, Lplq;->b:Lplq;
                return-object v0
            """,
            ExternalLabel("stock", original),
        )
    }

    // Maps checks the rollout flag before using the motorcycle vehicle type for
    // projected route requests. Keep the remaining projection checks here.
    val support = mutableClassDefBy("Lbwbm;").methods.singleOrNull {
        it.name == "l" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("Maps' projected two-wheeler check not found")
    val flag = support.implementation!!.instructions.withIndex().singleOrNull { (_, instruction) ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        field?.definingClass == "Lcqob;" && field.name == "g" && instruction.opcode == Opcode.IGET_BOOLEAN
    } ?: throw PatchException("Maps' projected two-wheeler rollout changed")
    val register = (flag.value as TwoRegisterInstruction).registerA
    support.addInstructions(flag.index + 1, """
        invoke-static {v$register}, $VEHICLE->twoWheelerAvailable(Z)Z
        move-result v$register
    """)
}

private fun BytecodePatchContext.addSettingsRows(owner: String, name: String, builder: Int, firstLocal: Int) {
    val method = mutableClassDefBy(owner).methods.singleOrNull { it.name == name }
        ?: throw PatchException("Maps' car settings builder not found: $owner")
    val index = method.implementation!!.instructions.indexOfLast { instruction ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == "Lbwpw;" && call.name == "h" &&
            call.returnType == "Lcom/google/common/collect/ImmutableList;" &&
            (instruction as? Instruction35c)?.registerC == builder
    }
    if (index < 0) throw PatchException("Maps' car settings rows changed: $owner")

    // The row constructor uses six contiguous locals. They are dead at the list build.
    val row = "v$firstLocal"
    val title = "v${firstLocal + 1}"
    val action = "v${firstLocal + 2}"
    val summary = "v${firstLocal + 3}"
    val icon = "v${firstLocal + 4}"
    val event = "v${firstLocal + 5}"
    // Some equipment-specific rows branch directly to the list build. Start the
    // new first row at that same branch target and keep Maps' existing rows in order.
    method.replaceInstruction(index, "new-instance $row, Luar;")
    method.addInstructions(
        index + 1,
        """
            invoke-static {}, $VEHICLE->title()Ljava/lang/CharSequence;
            move-result-object $title
            invoke-static {}, $VEHICLE->openSettings()Ljava/lang/Runnable;
            move-result-object $action
            const/4 $summary, 0x0
            const/4 $icon, 0x0
            const/4 $event, 0x0
            invoke-direct/range {$row .. $event}, Luar;-><init>(Ljava/lang/CharSequence;Ljava/lang/Runnable;Ljava/lang/CharSequence;Lbhoc;Lbxyl;)V
            new-instance $title, Lcqsc;
            const/4 $action, 0x3
            invoke-direct {$title, $action, $row}, Lcqsc;-><init>(ILbhhr;)V
            invoke-virtual {v$builder}, Lbwpw;->h()Lcom/google/common/collect/ImmutableList;
            move-result-object v$builder
            invoke-static {}, Lcom/google/common/collect/ImmutableList;->builder()Lbwpw;
            move-result-object $action
            invoke-virtual {$action, $title}, Lbwpw;->i(Ljava/lang/Object;)V
            const/4 $title, 0x0
            invoke-static {$title}, $CAR_DISPLAY_PREF->createRow(Z)Ljava/lang/Object;
            move-result-object $title
            invoke-virtual {$action, $title}, Lbwpw;->i(Ljava/lang/Object;)V
            const/4 $title, 0x1
            invoke-static {$title}, $CAR_DISPLAY_PREF->createRow(Z)Ljava/lang/Object;
            move-result-object $title
            invoke-virtual {$action, $title}, Lbwpw;->i(Ljava/lang/Object;)V
            invoke-static {}, $CAR_DISPLAY_PREF->createAlertPositionRow()Ljava/lang/Object;
            move-result-object $title
            invoke-virtual {$action, $title}, Lbwpw;->i(Ljava/lang/Object;)V
            invoke-virtual {$action, v$builder}, Lbwpw;->k(Ljava/lang/Iterable;)V
            invoke-virtual {$action}, Lbwpw;->h()Lcom/google/common/collect/ImmutableList;
        """,
    )
}
