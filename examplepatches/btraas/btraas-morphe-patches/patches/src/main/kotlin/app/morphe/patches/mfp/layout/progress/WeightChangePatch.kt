package app.morphe.patches.mfp.layout.progress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/WeightProgressPatch;"

/** The progress screen fragment's onCreateView (the Progress tab and the weight progress screen). */
internal object ProgressFragmentCreateViewFingerprint : Fingerprint(
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    filters = listOf(string("state_graph_period"), string("add_or_edit_entry_on_start")),
)

/** User weight service method that returns the goal weight in pounds (100 lb if none is set). */
internal object GoalWeightFingerprint : Fingerprint(
    returnType = "F",
    parameters = listOf(),
    filters = listOf(literal(100.0f)),
    custom = { _, classDef ->
        classDef.methods.any { it.returnType == "Lcom/myfitnesspal/platform/units/Weight;" && it.parameterTypes.isEmpty() }
    }
)

@Suppress("unused")
val weightChangePatch = bytecodePatch(
    name = "Weight change",
    description = "Shows the estimated weekly weight change for the selected time range above the weight chart, " +
        "and the change since the previous entry on each weight entry: green toward the goal weight, red away from it.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(sharedExtensionPatch)

    execute {
        ProgressFragmentCreateViewFingerprint.method.apply {
            // Every return: the last one is for a missing view, not the created view. The
            // extension ignores a null view.
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
                .reversed().forEach { returnIndex ->
                    val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
                    addInstruction(
                        returnIndex,
                        "invoke-static { v$register }, $EXTENSION_CLASS->onProgressViewCreated(Landroid/view/View;)V"
                    )
                }
            // The fragment, while p0 still holds it: the app reuses the register later.
            addInstruction(0, "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onProgressViewCreating(Ljava/lang/Object;)V")
        }

        mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == "goalWeightMethodName" }.apply {
            val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"${GoalWeightFingerprint.originalMethod.name}\"")
        }
    }
}
