package app.template.patches.deepseek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val MODEL_PICKER_HOOKS =
    "Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;"

/** Constructor of DeepSeek's model config (shape + presence-bits literal 0x2009f). */
internal val deepSeekModelConfigConstructor = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "L",
        "L",
        "L",
        "L",
        "L",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Ljava/util/List;",
        "L",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
    ),
    filters = listOf(
        literal(0x2009f),
        opcode(Opcode.RETURN_VOID),
    ),
)

/**
 * hxreborn-inspired "Show Expert and Vision models". The synthetic model-config
 * constructor copies its switchable boolean into the model object; before return we
 * let the extension force that field true for the "expert"/"vision" model types while
 * the setting is on. Everything else keeps the host value.
 */
@Suppress("unused")
val deepSeekShowExpertAndVisionModelsPatch = patch(
    name = "Show Expert and Vision models",
    description = "Lists the Expert and Vision models in the model picker. UI experiment " +
        "only: server-side model access, credits and generation quotas remain enforced. " +
        "Switchable from Morphe settings. Off by default.",
    default = false,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(
            "Lapp/template/extension/phaseai/deepseek/DeepSeekSettingsStatus;",
            "expertVision",
        )
        val match = deepSeekModelConfigConstructor.match()
        val method = match.method
        val returnIndex = match.instructionMatches.last().index
        val assignments = method.implementation!!.instructions.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.IPUT_OBJECT && instruction.opcode != Opcode.IPUT_BOOLEAN) {
                return@mapNotNull null
            }
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@mapNotNull null
            instruction.opcode to field
        }
        val modelType = assignments.firstOrNull { (opcode, field) ->
            opcode == Opcode.IPUT_OBJECT && field.type == "Ljava/lang/String;"
        }?.second ?: throw PatchException("Model config constructor does not assign the model type field")
        val switchable = assignments.filter { it.first == Opcode.IPUT_BOOLEAN }
            .map { it.second }
            .distinct()
            .getOrNull(2) ?: throw PatchException("Model config constructor does not assign the switchable field")
        val owner = method.definingClass
        val switchableName = switchable.name
        method.addInstructions(
            returnIndex,
            """
            iget-object v0, p0, $owner->${modelType.name}:Ljava/lang/String;
            iget-boolean v1, p0, $owner->$switchableName:Z
            invoke-static {v0, v1}, $MODEL_PICKER_HOOKS->expertOrVisionSwitchable(Ljava/lang/String;Z)Z
            move-result v1
            iput-boolean v1, p0, $owner->$switchableName:Z
            """.trimIndent(),
        )
    }
}
