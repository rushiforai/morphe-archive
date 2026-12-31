package app.template.patches.x

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPACE_HOST_ROW_CLASS = "Lapp/template/extension/xswipe/SpaceHostRow;"

/**
 * One row of participant avatars in a Space.
 *
 * X 12.53.0-prod.01 keeps the room composables in com.x.spaces.ui.room.b
 * (row = x, chunked() in R and w). In 12.54.3-prod.01 R8 repackaged them:
 * the row/cell/sheet-grid methods live in
 * com.google.android.gms.internal.mlkit_vision_common.o6 (row = i,
 * chunked() in h) and the big room method with the other chunked() in the
 * sibling class e6 (q). com.x.spaces.ui.room.b still exists in 12.54.3 but
 * is an unrelated data class, so the version is told apart by whether b
 * still has the row method, not by whether the class exists.
 *
 * The row signature is identical in both versions except the flow type
 * (kotlinx/coroutines/flow/j in 12.53, flow/k in 12.54.3), so it is matched
 * by shape instead of by fingerprint.
 */
private fun MutableMethod.isHostRowSpacesRow(): Boolean {
    val parameters = parameterTypes.map { it.toString() }
    return returnType == "V" && parameters.size == 13 &&
        parameters[0] == "Ljava/util/List;" && parameters[1] == "I" &&
        parameters[2] == "Z" && parameters[3] == "Z" &&
        parameters[4] == "Ljava/lang/Long;" && parameters[5] == "Z" &&
        parameters[6] == "Lkotlin/jvm/functions/Function1;" &&
        parameters[7].startsWith("Lkotlinx/coroutines/flow/") &&
        parameters[8] == "Ljava/lang/String;" &&
        parameters[9] == "Landroidx/compose/ui/Modifier;" &&
        parameters[10] == "Landroidx/compose/runtime/Composer;" &&
        parameters[11] == "I" && parameters[12] == "I"
}

@Suppress("unused")
val hostRowPatch = patch(
    name = "Hosts on their own row",
    description = "In a Space, the host and co-hosts get a centered first row of their own.",
    default = true
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        val oldRoom = mutableClassDefBy("Lcom/x/spaces/ui/room/b;")
        val is1253 = oldRoom.methods.any { it.isHostRowSpacesRow() }
        // Classes holding the two chunked() calls that split participants
        // into rows: both in room/b on 12.53; o6 (sheet grid) and e6 (room)
        // on 12.54.3. No other chunked() exists in any of these classes.
        val gridClasses = if (is1253) {
            listOf(oldRoom)
        } else {
            listOf(
                mutableClassDefBy("Lcom/google/android/gms/internal/mlkit_vision_common/o6;"),
                mutableClassDefBy("Lcom/google/android/gms/internal/mlkit_vision_common/e6;"),
            )
        }

        var hooked = 0
        // Rebuild the rows right after X splits the participant list.
        for (gridClass in gridClasses) {
            for (method in gridClass.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for (index in instructions.indices.reversed()) {
                    val call = instructions[index] as? FiveRegisterInstruction ?: continue
                    val reference = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (reference.name != "chunked") continue
                    val rows = (instructions[index + 1] as OneRegisterInstruction).registerA
                    val columns = call.registerD
                    require(rows != columns) { "Hosts on their own row: column count overwritten" }
                    method.addInstructions(
                        index + 2,
                        """
                            invoke-static { v$rows, v$columns }, $SPACE_HOST_ROW_CLASS->split(Ljava/util/List;I)Ljava/util/List;
                            move-result-object v$rows
                        """
                    )
                    hooked++
                }
            }
        }
        check(hooked == 2) { "Hosts on their own row: expected 2 participant row splits, found $hooked" }

        // Center the cells of a row that is not full.
        val row = gridClasses.first().methods.first { it.isHostRowSpacesRow() }
        val instructions = row.implementation!!.instructions.toList()
        val index = instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            reference?.parameterTypes?.firstOrNull()?.toString() == "Lcom/x/spaces/model/u;"
        }
        require(index >= 0) { "Spaces participant cell not found" }
        // Cell call registers: participant, Z, Z, Long, Z, Function1, Modifier, ...
        val modifier = (instructions[index] as RegisterRangeInstruction).startRegister + 6

        // The later index first, so the insert at 0 does not shift it.
        row.addInstructions(
            index,
            """
                invoke-static/range {v$modifier .. v$modifier}, $SPACE_HOST_ROW_CLASS->center(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$modifier
                check-cast v$modifier, Landroidx/compose/ui/Modifier;
            """
        )
        row.addInstructions(0, "invoke-static/range {p0 .. p1}, $SPACE_HOST_ROW_CLASS->row(Ljava/util/List;I)V")
    }
}
