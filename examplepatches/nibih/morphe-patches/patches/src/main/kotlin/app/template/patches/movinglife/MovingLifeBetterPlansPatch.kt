package app.template.patches.movinglife

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PLANS_BRIDGE_CLASS = "Lapp/template/extension/MovingLifePlansBridge;"
private const val SUSER_PLAN_DAO_CLASS = "Lcom/senssun/user/db/dao/SUserPlanDao;"
private const val SUSER_PLAN_CLASS = "Lcom/senssun/user/db/model/SUserPlan;"

private val PlanActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/moving/movinglife/ui/user/plan/PlanActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val WeightReportActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/moving/movinglife/ui/weight/report/WeightReportActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Adds the Smart Plan Coach & Body Insights overlay (Metabolic/Bone/Muscle Ages,
 * Cardiac Index, Mosteller BSA, FFMI/SMI, Tanaka Zone 2 HR, 4-Compartment %, and
 * dynamic calorie/protein & EMA ETA coaching) to PlanActivity and WeightReportActivity,
 * and feeds active plan goal progress to the Weight & Trend widget.
 */
@Suppress("unused")
val movingLifeBetterPlansPatch = bytecodePatch(
    name = "Better plans & body insights",
    description = "Adds Smart Plan Coach (dynamic calories, protein, EMA ETA), Metabolic/Bone/Muscle Ages, and Cardiac Index/BSA/FFMI insights to MovingLife Plans & Reports.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefByOrNull(SUSER_PLAN_DAO_CLASS)?.methods?.forEach { method ->
            if (method.name != "readEntity" || method.implementation == null) return@forEach
            val params = method.parameterTypes
            if (params == listOf("Landroid/database/Cursor;", "I") && method.returnType == SUSER_PLAN_CLASS) {
                val retIndices = method.instructions.indices.filter { idx ->
                    method.instructions[idx].opcode == Opcode.RETURN_OBJECT
                }
                for (retIdx in retIndices.asReversed()) {
                    val reg = (method.instructions[retIdx] as? OneRegisterInstruction)?.registerA ?: continue
                    method.addInstructions(
                        retIdx,
                        "invoke-static/range { v$reg .. v$reg }, $PLANS_BRIDGE_CLASS->onPlanLoaded(Ljava/lang/Object;)V",
                    )
                }
            } else if (params == listOf("Landroid/database/Cursor;", SUSER_PLAN_CLASS, "I") && method.returnType == "V") {
                val retIndices = method.instructions.indices.filter { idx ->
                    method.instructions[idx].opcode == Opcode.RETURN_VOID
                }
                for (retIdx in retIndices.asReversed()) {
                    method.addInstructions(
                        retIdx,
                        "invoke-static/range { p2 .. p2 }, $PLANS_BRIDGE_CLASS->onPlanLoaded(Ljava/lang/Object;)V",
                    )
                }
            }
        }

        listOf(PlanActivityOnCreateFingerprint, WeightReportActivityOnCreateFingerprint).forEach { fp ->
            val method = fp.methodOrNull ?: return@forEach
            val retIndices = method.instructions.indices.filter { idx ->
                method.instructions[idx].opcode == Opcode.RETURN_VOID
            }
            for (retIdx in retIndices.asReversed()) {
                method.addInstructions(
                    retIdx,
                    "invoke-static/range { p0 .. p0 }, $PLANS_BRIDGE_CLASS->attachCoachOverlay(Landroid/app/Activity;)V",
                )
            }
        }
    }
}
