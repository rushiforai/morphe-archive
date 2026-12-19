package app.template.patches.truecaller.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val HIDE_AD_CONTROLS_ROW = "truecaller.hide_ad_controls_row"

// The Privacy Center row "Control how ads appear to you": a kept Parcelable object of the settings
// framework (its singleton field is R8-named, so it is matched by type).
internal const val CONTROL_ADS = "Lcom/truecaller/settings/impl/ui/privacy/PrivacySettings\$Activity\$ControlAds;"
internal const val SETTINGS_CATEGORY_TYPE = "Lcom/truecaller/settings/impl/framework/ui/model/CategoryType;"

// A Heval Controls feature (#252 follow-up). The Privacy Center screen is built by one settings DSL
// lambda that adds each row with a static row builder (builder, CategoryType, title, ...)V, passing
// the row's CategoryType object. The ControlAds row is the one call whose CategoryType argument is
// the ControlAds singleton loaded right before it. While the switch is on, that one call is skipped,
// so the row is never added; the other rows and the lambda's other cases are untouched (the lambda
// is R8-merged, so nothing else in it is edited and it does not return early). The screen is built
// each time it opens, so no restart is needed.
@Suppress("unused")
val hideAdControlsRowPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = HIDE_AD_CONTROLS_ROW,
        name = "Hide ad controls in Privacy Center",
        description = "Hides the \"Control how ads appear to you\" row in Privacy Center.",
        category = TruecallerControlsCategory.PRIVACY,
        default = false,
    ),
    default = true,
) {
    classDefBy(CONTROL_ADS)

    // Collect first: mutating classes while iterating them is not allowed.
    val sites = mutableListOf<Triple<String, RowMethodKey, Int>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            insns.controlAdsRowCalls().forEach { call ->
                sites += Triple(classDef.type, RowMethodKey(method.name, method.returnType, method.parameterTypes.map(CharSequence::toString)), call)
            }
        }
    }
    val (type, key, call) = sites.singleOrNull() ?: throw PatchException(
        "expected one Privacy Center row built with ControlAds, found ${sites.size}: " +
            sites.joinToString { (type, key, _) -> "$type->${key.name}" },
    )
    val method = mutableClassDefBy(type).methods.single {
        it.name == key.name && it.returnType == key.returnType &&
            it.parameterTypes.map(CharSequence::toString) == key.parameters
    }
    method.requireNoBranchTargetAt(call, "Hide ad controls in Privacy Center")
    // The gate's scratch register: the one the instruction right after the call loads a constant
    // into (the next row's title id), as long as the call does not read it. It is dead at the call on
    // both paths, since the skip lands on that load. In 26.48.7 that register is the lambda's p0
    // (v13; R8 reuses it as a local once `this` is no longer read), which addHevalSkip refuses, so the
    // gate (the same four instructions) is written here.
    val insns = method.implementation!!.instructions.toList()
    val next = insns.getOrNull(call + 1)
    val scratch = (next as? OneRegisterInstruction)?.registerA?.takeIf {
        next.opcode in setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16)
    } ?: throw PatchException("${method.definingClass}->${method.name}: no constant load after the ControlAds row call")
    if (scratch in insns[call].argumentRegisters()) {
        throw PatchException("${method.definingClass}->${method.name}: v$scratch is an argument of the ControlAds row call")
    }
    if (scratch !in 0 until minOf(method.implementation!!.registerCount, 256)) {
        throw PatchException("${method.definingClass}->${method.name}: v$scratch is not a register below v256")
    }
    method.addInstructionsWithLabelsChecked(
        call,
        """
            const-string v$scratch, "$HIDE_AD_CONTROLS_ROW"
            invoke-static/range { v$scratch .. v$scratch }, $HEVAL_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
            move-result v$scratch
            if-nez v$scratch, :heval_skip
        """.trimIndent(),
        ExternalLabel("heval_skip", method.getInstruction(call + 1)),
    )
}

private fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private data class RowMethodKey(val name: String, val returnType: String, val parameters: List<String>)

/**
 * The row builder calls that take the ControlAds singleton: an `sget-object vX, ControlAds` directly
 * followed by a static void call with a CategoryType second parameter that receives vX there (the
 * first parameter is the one-register builder, so vX is the second argument register).
 */
private fun List<Instruction>.controlAdsRowCalls(): List<Int> = indices.mapNotNull { load ->
    val field = (this[load] as? ReferenceInstruction)?.reference as? FieldReference
    if (this[load].opcode != Opcode.SGET_OBJECT || field?.definingClass != CONTROL_ADS || field.type != CONTROL_ADS) {
        return@mapNotNull null
    }
    val register = (this[load] as OneRegisterInstruction).registerA
    val call = load + 1
    val insn = getOrNull(call) ?: return@mapNotNull null
    val reference = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
    val parameters = reference.parameterTypes.map(CharSequence::toString)
    val arguments = when (insn) {
        is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
        is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
        else -> return@mapNotNull null
    }
    val isRowBuilder = (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
        reference.returnType == "V" && parameters.size >= 2 && parameters[1] == SETTINGS_CATEGORY_TYPE &&
        arguments.getOrNull(1) == register
    call.takeIf { isRowBuilder }
}
