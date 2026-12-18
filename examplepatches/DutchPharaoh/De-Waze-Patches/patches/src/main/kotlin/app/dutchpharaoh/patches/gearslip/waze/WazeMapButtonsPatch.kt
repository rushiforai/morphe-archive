package app.dutchpharaoh.patches.gearslip.waze

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/WazeMapControlsPatch;"
private const val ACTION_STRIP = "Landroidx/car/app/model/ActionStrip;"

/**
 * `TemplatePartsKt.RightEdgeControls(actionStrip, mapActionStrip, modifier, modifier2, horizontal,
 * hideStop, composer, changed, default)`: draws an app's top row of buttons and its map buttons in one column on
 * the right edge of the map.
 */
internal object RightEdgeControlsFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/car/TemplatePartsKt;",
    name = "RightEdgeControls",
    returnType = "V",
    parameters = listOf(
        ACTION_STRIP,
        ACTION_STRIP,
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/ui/BiasAlignment\$Horizontal;",
        "Z",
        "Landroidx/compose/runtime/GapComposer;",
        "I",
        "I",
    ),
)

/**
 * Waze draws its own trip bar on the right edge of the map. Gearslip's map buttons (pan, zoom,
 * report) sit in a column on that same edge and cover it.
 *
 * For Waze only: the report button moves to the front of the top row, the pan button goes, and
 * the zoom buttons move to the bottom of the right edge.
 */
@Suppress("unused")
val wazeMapButtonsPatch = patch(
    name = "Waze map buttons",
    description = "Keeps Waze's trip bar on the right edge clear: the report button moves next to search, " +
        "the zoom button to the bottom right, and the pan button is removed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        RightEdgeControlsFingerprint.method.apply {
            // 1. Space the outer column for Waze: top row at the top, map buttons at the bottom.
            //    The first columnMeasurePolicy is the outer column.
            val columnPolicyIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/ColumnKt;" &&
                            it.name == "columnMeasurePolicy"
                    } == true
            }
            if (columnPolicyIndex < 0) throw PatchException("columnMeasurePolicy not found")
            val arrangementRegister = getInstruction<FiveRegisterInstruction>(columnPolicyIndex).registerC

            addInstructions(
                columnPolicyIndex,
                """
                    invoke-static/range { v$arrangementRegister .. v$arrangementRegister }, $EXTENSION_CLASS->arrangement(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$arrangementRegister
                    check-cast v$arrangementRegister, Landroidx/compose/foundation/layout/Arrangement${'$'}Vertical;
                """,
            )

            // 2. At the start, before any local is assigned: rework the strips and the modifier.
            //    p6 is the composer.
            addInstructions(
                0,
                """
                    move-object/from16 v0, p6
                    sget-object v1, Lapp/seb3thehacker/gearslip/car/CarAppStageKt;->LocalCarAppConnection:Landroidx/compose/runtime/StaticProvidableCompositionLocal;
                    invoke-virtual { v0, v1 }, Landroidx/compose/runtime/GapComposer;->consume(Landroidx/compose/runtime/ProvidableCompositionLocal;)Ljava/lang/Object;
                    move-result-object v0
                    invoke-static { v0 }, $EXTENSION_CLASS->setConnection(Ljava/lang/Object;)V

                    move-object/from16 v0, p0
                    move-object/from16 v1, p1
                    invoke-static { v0, v1 }, $EXTENSION_CLASS->top(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, $ACTION_STRIP
                    move-object/from16 p0, v0

                    invoke-static { v1 }, $EXTENSION_CLASS->map(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, $ACTION_STRIP
                    move-object/from16 p1, v1

                    move-object/from16 v0, p2
                    invoke-static { v0 }, $EXTENSION_CLASS->modifier(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Landroidx/compose/ui/Modifier;
                    move-object/from16 p2, v0
                """,
            )
        }
    }
}
