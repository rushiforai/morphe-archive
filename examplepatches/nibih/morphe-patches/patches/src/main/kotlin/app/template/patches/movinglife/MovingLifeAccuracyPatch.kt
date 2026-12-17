package app.template.patches.movinglife

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACCURACY_BRIDGE_CLASS = "Lapp/template/extension/MovingLifeAccuracyBridge;"
private const val WIDGET_BRIDGE_CLASS = "Lapp/template/extension/MovingLifeWidgetBridge;"
private const val MYNDK_CLASS = "Lcom/example/jnipack/Myndk;"
private const val EIGHT_RESULT_DESC = "Lcom/example/jnipack/EightElectrodeResult;"
private const val FOUR_RESULT_DESC = "Lcom/example/jnipack/FourElectrodeResult;"
private const val INFO_DESC = "Lcom/example/jnipack/Info;"
private const val SWEIGHT_DAO_CLASS = "Lcom/senssun/weight/db/dao/SWeightDao;"
private const val SWEIGHT_CLASS = "Lcom/senssun/weight/db/model/SWeight;"

private val AccuracyMainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/moving/movinglife/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private fun getterFingerprint(methodName: String) = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == ACCURACY_BRIDGE_CLASS && method.name == methodName
    },
)

/**
 * Improves MovingLife's 8-electrode (feet + handle) and 4-electrode body composition calculations:
 * fixes locale/activity inputs, upgrades BMR/TDEE to clinical formulas, and supports calibration.
 */
@Suppress("unused")
val movingLifeAccuracyPatch = bytecodePatch(
    name = "Accurate body composition",
    description = "Upgrades MovingLife 8-electrode & 4-electrode calculations with clinical BMR/TDEE (Katch-McArdle / Mifflin-St Jeor / Cunningham), locale & activity fixes, exact BMI, and optional calibration offset.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val bmrFormula by stringOption(
        key = "bmrFormula",
        default = "katch_mcardle",
        values = mapOf(
            "Katch-McArdle (recommended)" to "katch_mcardle",
            "Mifflin-St Jeor" to "mifflin",
            "Cunningham (Athletes)" to "cunningham",
            "Keep Vendor Formula" to "vendor",
        ),
        title = "BMR & TDEE formula",
        description = "Clinical metabolic rate equation used to replace crude vendor BMR/AMR estimates.",
        required = true,
    )

    val activityLevel by stringOption(
        key = "activityLevel",
        default = "auto",
        values = mapOf(
            "Use App Profile (default)" to "auto",
            "Sedentary (1.2x)" to "sedentary",
            "Lightly Active (1.375x)" to "light",
            "Moderately Active (1.55x)" to "moderate",
            "Athlete / Very Active (1.725x)" to "athlete",
        ),
        title = "Activity level override",
        description = "Optional override passed into both the BIA engine and TDEE calculation.",
        required = true,
    )

    val regionMode by stringOption(
        key = "regionMode",
        default = "locale",
        values = mapOf(
            "Auto-match Device Locale (recommended)" to "locale",
            "Keep App Default" to "app",
        ),
        title = "BIA population profile",
        description = "Replaces empty or CN-defaulted nationality with your device country code for better population calibration.",
        required = true,
    )

    val fourEleModel by stringOption(
        key = "fourEleModel",
        default = "vendor",
        values = mapOf(
            "Enhanced Vendor BIA (default)" to "vendor",
            "50/50 Blend (Vendor + Sun 2003)" to "blend",
            "Sun et al. (2003) Clinical BIA" to "sun2003",
        ),
        title = "4-electrode body fat model",
        description = "Body fat model for feet-only scales (8-electrode handle scales always preserve full segmental BIA).",
        required = true,
    )

    val fatOffsetPct by stringOption(
        key = "fatOffsetPct",
        default = "0.0",
        title = "Body fat calibration offset (%)",
        description = "Optional +/- % shift (e.g. -2.0 or +1.5) to calibrate against DEXA/calipers; recalculates segments & lean mass consistently.",
        required = false,
    )

    execute {
        AccuracyMainActivityOnCreateFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $WIDGET_BRIDGE_CLASS->init(Landroid/content/Context;)V",
        )

        mapOf(
            "readBmrFormula" to (bmrFormula ?: "katch_mcardle"),
            "readActivityLevel" to (activityLevel ?: "auto"),
            "readRegionMode" to (regionMode ?: "locale"),
            "readFourEleModel" to (fourEleModel ?: "vendor"),
            "readFatOffsetPct" to (fatOffsetPct?.trim()?.ifEmpty { "0.0" } ?: "0.0"),
        ).forEach { (methodName, value) ->
            getterFingerprint(methodName).methodOrNull?.addInstructions(
                0,
                """
                    const-string v0, "$value"
                    return-object v0
                """.trimIndent(),
            )
        }

        // Hook every call site invoking Myndk.getResultEight* / getResultFour* across the app.
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/template/") || classDef.type == MYNDK_CLASS) {
                return@classDefForEach
            }

            val candidateMethods = classDef.methods.filter { method ->
                val insns = method.implementation?.instructions ?: return@filter false
                insns.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.definingClass == MYNDK_CLASS &&
                        ref.parameterTypes.firstOrNull() == INFO_DESC &&
                        (ref.returnType == EIGHT_RESULT_DESC || ref.returnType == FOUR_RESULT_DESC)
                }
            }
            if (candidateMethods.isEmpty()) return@classDefForEach

            val mutableClass = mutableClassDefByOrNull(classDef.type) ?: return@classDefForEach
            for (origMethod in candidateMethods) {
                val mutableMethod = mutableClass.methods.firstOrNull {
                    it.name == origMethod.name &&
                        it.parameterTypes == origMethod.parameterTypes &&
                        it.returnType == origMethod.returnType
                } ?: continue

                val insns = mutableMethod.instructions
                val hookIndices = mutableListOf<Triple<Int, Int, String>>()

                for (i in 0 until insns.size - 1) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass != MYNDK_CLASS) continue
                    if (ref.parameterTypes.firstOrNull() != INFO_DESC) continue
                    val ret = ref.returnType
                    if (ret != EIGHT_RESULT_DESC && ret != FOUR_RESULT_DESC) continue

                    val nextInsn = insns[i + 1]
                    if (nextInsn.opcode != Opcode.MOVE_RESULT_OBJECT) continue

                    val infoReg = when (insn) {
                        is Instruction35c -> insn.registerC
                        is Instruction3rc -> insn.startRegister
                        else -> continue
                    }
                    val resReg = (nextInsn as? OneRegisterInstruction)?.registerA ?: continue
                    hookIndices.add(Triple(i, infoReg, "$resReg|$ret"))
                }

                // Insert from bottom to top so earlier indices remain valid.
                for ((invokeIdx, infoReg, meta) in hookIndices.asReversed()) {
                    val sep = meta.indexOf('|')
                    val resReg = meta.substring(0, sep).toInt()
                    val retType = meta.substring(sep + 1)
                    val refineMethod = if (retType == EIGHT_RESULT_DESC) {
                        "refineEightElectrodeResult"
                    } else {
                        "refineFourElectrodeResult"
                    }

                    if (infoReg <= 15 && resReg <= 15) {
                        mutableMethod.addInstructions(
                            invokeIdx + 2,
                            "invoke-static { v$infoReg, v$resReg }, $ACCURACY_BRIDGE_CLASS->$refineMethod(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                    mutableMethod.addInstructions(
                        invokeIdx,
                        "invoke-static/range { v$infoReg .. v$infoReg }, $ACCURACY_BRIDGE_CLASS->prepareInfo(Ljava/lang/Object;)V",
                    )
                }
            }
        }

        // Non-destructively refine historical SWeight records as GreenDAO loads them from SQLite.
        mutableClassDefByOrNull(SWEIGHT_DAO_CLASS)?.methods?.forEach { method ->
            if (method.name != "readEntity" || method.implementation == null) return@forEach
            val params = method.parameterTypes
            if (params == listOf("Landroid/database/Cursor;", "I") && method.returnType == SWEIGHT_CLASS) {
                val retIndices = method.instructions.indices.filter { idx ->
                    method.instructions[idx].opcode == Opcode.RETURN_OBJECT
                }
                for (retIdx in retIndices.asReversed()) {
                    val reg = (method.instructions[retIdx] as? OneRegisterInstruction)?.registerA ?: continue
                    method.addInstructions(
                        retIdx,
                        "invoke-static/range { v$reg .. v$reg }, $ACCURACY_BRIDGE_CLASS->refineLoadedSWeight(Ljava/lang/Object;)V",
                    )
                }
            } else if (params == listOf("Landroid/database/Cursor;", SWEIGHT_CLASS, "I") && method.returnType == "V") {
                val retIndices = method.instructions.indices.filter { idx ->
                    method.instructions[idx].opcode == Opcode.RETURN_VOID
                }
                for (retIdx in retIndices.asReversed()) {
                    method.addInstructions(
                        retIdx,
                        "invoke-static/range { p2 .. p2 }, $ACCURACY_BRIDGE_CLASS->refineLoadedSWeight(Ljava/lang/Object;)V",
                    )
                }
            }
        }
    }
}
