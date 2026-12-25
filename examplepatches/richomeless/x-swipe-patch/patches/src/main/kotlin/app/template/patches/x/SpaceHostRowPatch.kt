package app.template.patches.x

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** One row of participant avatars in a Space, X 12.53.0-prod.01. */
private object HostRowFingerprint : Fingerprint(
    definingClass = "Lcom/x/spaces/ui/room/b;",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;", "I", "Z", "Z", "Ljava/lang/Long;", "Z",
        "Lkotlin/jvm/functions/Function1;", "Lkotlinx/coroutines/flow/j;", "Ljava/lang/String;",
        "Landroidx/compose/ui/Modifier;", "Landroidx/compose/runtime/Composer;", "I", "I",
    ),
)

private const val SPACE_HOST_ROW_CLASS = "Lapp/template/extension/xswipe/SpaceHostRow;"

@Suppress("unused")
val hostRowPatch = patch(
    name = "Hosts on their own row",
    description = "Experimental: in a Space, the host and co-hosts get a centered first row of their own.",
    default = false
) {
    category("Spaces")
    compatibleWith(COMPATIBILITY_X)

    dependsOn(xExtensionPatch)

    execute {
        var hooked = 0
        // Rebuild the rows right after X splits the participant list.
        for (method in mutableClassDefBy("Lcom/x/spaces/ui/room/b;").methods) {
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
        check(hooked > 0) { "Hosts on their own row: participant rows not found" }

        // Center the cells of a row that is not full.
        val row = HostRowFingerprint.method
        val instructions = row.implementation!!.instructions.toList()
        val index = instructions.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            reference?.parameterTypes?.firstOrNull()?.toString() == "Lcom/x/spaces/model/u;"
        }
        require(index >= 0) { "Spaces participant cell not found" }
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
