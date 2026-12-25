package app.morphe.patches.mfp.layout.progress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.goals.goalWeightDatePatch
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val LIST_TYPES = setOf("Ljava/util/List;", "Ljava/util/ArrayList;", "Ljava/util/Collection;")

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/WeightChart;"

/**
 * The measurements screen's chart: chart(modifier, color attribute, entries, y range pair,
 * y step, x label spacing in days, composer, changed).
 */
internal object ProgressChartFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(string("ProgressChartHost")),
    custom = { method, _ ->
        method.parameterTypes.size == 8 && method.parameterTypes[2] == "Ljava/util/List;" &&
            method.parameterTypes[4] == "I" && method.parameterTypes[5] == "D"
    }
)

@Suppress("unused")
val weightChartPatch = bytecodePatch(
    name = "Weight chart",
    description = "Adds options for the number of labels and grid lines on the measurements screen's weight chart, " +
        "and an optional goal weight date, drawn as a dashed goal line.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch, weightChangePatch, goalWeightDatePatch)

    execute {
        ProgressChartFingerprint.method.apply {
            val pairType = parameterTypes[3].toString()

            // The line styles, from an array of one: add the goal line's.
            val listIndex = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_STATIC &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.returnType == "Ljava/util/List;" && ref.parameterTypes.map(CharSequence::toString) == listOf("[Ljava/lang/Object;")
                    }
            }
            val linesRegister = getInstruction<OneRegisterInstruction>(listIndex + 1).registerA
            addInstructions(
                listIndex + 2,
                """
                    invoke-static/range { v$linesRegister .. v$linesRegister }, $EXTENSION_CLASS->lines(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$linesRegister
                """
            )

            // The x values (days) given to the series builder: the first list put in a field.
            val xIndex = instructions.indexOfFirst {
                it.opcode == Opcode.IPUT_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).type == "Ljava/util/ArrayList;"
            }
            val xField = getInstruction<ReferenceInstruction>(xIndex).reference as FieldReference
            val xRegister = getInstruction<TwoRegisterInstruction>(xIndex).registerA
            addInstructions(
                xIndex + 1,
                "invoke-static { v$xRegister }, $EXTENSION_CLASS->register(Ljava/lang/Object;)V"
            )

            // The y range, y step and x label spacing.
            addInstructions(
                0,
                """
                    move-object/from16 v0, p2
                    move/from16 v2, p1
                    invoke-static { v0, v2 }, $EXTENSION_CLASS->entries(Ljava/util/List;I)Ljava/util/List;
                    move-result-object v0
                    move-object/from16 p2, v0
                    move-object/from16 v1, p3
                    invoke-static { v0, v1, v2 }, $EXTENSION_CLASS->yRange(Ljava/util/List;Ljava/lang/Object;I)Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, $pairType
                    move-object/from16 p3, v1
                    move/from16 v2, p4
                    invoke-static { v0, v1, v2 }, $EXTENSION_CLASS->yStep(Ljava/util/List;Ljava/lang/Object;I)I
                    move-result v2
                    move/from16 p4, v2
                    move-wide/from16 v1, p5
                    invoke-static { v0, v1, v2 }, $EXTENSION_CLASS->xSpacing(Ljava/util/List;D)D
                    move-result-wide v1
                    move-wide/from16 p5, v1
                """
            )

            // The series builder lambda: after it adds the entries' series, add the goal line's.
            mutableClassDefBy(xField.definingClass).methods.first {
                it.name == "invoke" && it.parameterTypes.size == 1
            }.apply {
                instructions.withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((instruction as ReferenceInstruction).reference as MethodReference).let { ref ->
                            ref.returnType == "V" && ref.parameterTypes.size == 2 &&
                                ref.parameterTypes.all { type -> type.toString() in LIST_TYPES }
                        }
                }.map { it.index }.reversed().forEach { index ->
                    val call = getInstruction<FiveRegisterInstruction>(index)
                    addInstructions(
                        index + 1,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, $EXTENSION_CLASS->addGoalSeries(Ljava/lang/Object;Ljava/lang/Object;)V"
                    )
                }
            }
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
