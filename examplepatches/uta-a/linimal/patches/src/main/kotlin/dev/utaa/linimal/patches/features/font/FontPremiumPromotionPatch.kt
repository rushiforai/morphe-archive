package dev.utaa.linimal.patches.features.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.utaa.linimal.patches.core.LinimalResourceIds
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.recordFeatureStatus
import dev.utaa.linimal.patches.status.recordUnappliedFeatureStatus
import dev.utaa.linimal.patches.status.recordUnsafeFeatureStatus
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.ComposeRuntimeTypes
import dev.utaa.linimal.patches.util.INT
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.branchTargetAddress
import dev.utaa.linimal.patches.util.branchTargetAddresses
import dev.utaa.linimal.patches.util.instructionAddress
import dev.utaa.linimal.patches.util.instructionWritesAnyRegister
import dev.utaa.linimal.patches.util.registerSurvivesBetween
import dev.utaa.linimal.patches.util.resolveComposeRuntimeTypes

private const val HOOKS = "Ldev/utaa/linimal/extension/features/font/FontPromotionHooks;"
private const val HIDE = "shouldHidePromotion"

private val bannerModel = Fingerprint(
    name = "toString", returnType = STRING, parameters = emptyList(),
    strings = listOf(", textStringResId=", ", badgeDrawableResId=", "SlimBannerState(isVisible=", ", onXButtonClicked="),
)
private val bannerContent = Fingerprint(
    returnType = VOID, strings = listOf("slimBannerBadge"),
)

val fontPremiumPromotionPatch = bytecodePatch(
    name = "Premium promotion in font settings",
    description = "公式フォント画面の限定フォントへの加入案内だけを非表示にできるようにします。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) PatchAvailability.REQUIRED else PatchAvailability.UNAVAILABLE
    }
    dependsOn(fontSettingsEntryPatch)

    execute {
        val ids = listOf(PatchId.FONT_PREMIUM_PROMOTION)
        val models = bannerModel.matchAllOrNull().orEmpty()
        val model = models.singleOrNull()
        if (model == null) {
            recordUnappliedFeatureStatus(ids, 1, models.size, "FontPromotionModelNotUnique")
            return@execute
        }
        val candidates = bannerContent.matchAllOrNull().orEmpty()
        val target = candidates.singleOrNull()
        if (target == null) {
            recordUnappliedFeatureStatus(ids, 1, candidates.size, "FontPromotionContentNotUnique")
            return@execute
        }
        val hook = mutableClassDefByOrNull(HOOKS)?.methods?.singleOrNull {
            it.name == HIDE && it.parameterTypes.isEmpty() && it.returnType == BOOLEAN &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }
        if (hook == null) {
            recordUnsafeFeatureStatus(ids, 1, 1, "FontPromotionHookMissing")
            return@execute
        }
        val plan = fontPromotionInjection(
            model.originalMethod, target.method, resolveComposeRuntimeTypes(),
            LinimalResourceIds.string("line_fontsettings_banner_exclusivefontforlyp"),
            LinimalResourceIds.string("line_fontsettings_banner_exclusivefontforlinep"),
        )
        if (plan == null) {
            recordUnsafeFeatureStatus(ids, 1, 1, "FontPromotionShapeMismatch")
            return@execute
        }
        injectFontPromotion(target.method, plan)
        recordFeatureStatus(ids, 1, 1, "FontPromotionVisibilityGuarded")
    }
}

internal data class FontPromotionInjection(val index: Int, val text: FieldReference, val lyp: Int, val line: Int)

/** 26.19.2 の SlimBannerState は boolean と int が各一つ。バッジは boxed Integer で別のフィールド。 */
private fun Method.bannerField(opcode: Opcode, type: String): FieldReference? {
    val impl = implementation ?: return null
    val read = impl.instructions.singleOrNull { it.opcode == opcode } as? Instruction22c ?: return null
    if (read.registerB != impl.registerCount - 1 || AccessFlags.STATIC.isSet(accessFlags)) return null
    return (read.reference as? FieldReference)?.takeIf { it.definingClass == definingClass && it.type == type }
}

/** shouldExecute の内側で isVisible を読む一箇所。非表示側は同じ Composer の endRestartGroup から始まる。 */
internal fun fontPromotionInjection(
    model: Method, content: Method, compose: ComposeRuntimeTypes?, lyp: Int?, line: Int?,
): FontPromotionInjection? {
    if (compose == null || lyp == null || line == null || lyp <= 0 || line <= 0 || lyp == line) return null
    val visible = model.bannerField(Opcode.IGET_BOOLEAN, BOOLEAN) ?: return null
    val text = model.bannerField(Opcode.IGET, INT) ?: return null
    if (!AccessFlags.STATIC.isSet(content.accessFlags) || content.returnType != VOID ||
        content.parameterTypes.map(CharSequence::toString) != listOf(model.definingClass, compose.modifier, compose.composer, INT)
    ) return null
    val impl = content.implementation ?: return null
    val code = impl.instructions.toList()
    val state = code.firstOrNull() as? TwoRegisterInstruction ?: return null
    if (impl.tryBlocks.isNotEmpty() || state.opcode != Opcode.MOVE_OBJECT_FROM16 || state.registerA != 0 ||
        state.registerB != impl.registerCount - 4 || state.registerB <= 12
    ) return null

    fun readIndex(field: FieldReference) = code.indices.singleOrNull {
        (code[it] as? ReferenceInstruction)?.reference == field
    }
    val load = readIndex(visible) ?: return null
    val index = load + 1
    val flag = code[load] as? Instruction22c ?: return null
    val textIndex = readIndex(text) ?: return null
    val stringId = code[textIndex] as? Instruction22c ?: return null
    if (flag.opcode != Opcode.IGET_BOOLEAN || flag.registerA != 4 || flag.registerB != 0 ||
        stringId.opcode != Opcode.IGET || stringId.registerB != 0 || !registerSurvivesBetween(code, 0, 0, load)
    ) return null

    fun isFlagInstruction(at: Int, opcode: Opcode) =
        code.getOrNull(at)?.opcode == opcode && (code[at] as? OneRegisterInstruction)?.registerA == 4
    val execute = code.getOrNull(load - 3) as? Instruction35c ?: return null
    val end = code.getOrNull(index + 1) as? Instruction35c ?: return null
    val check = execute.reference as? MethodReference ?: return null
    val close = end.reference as? MethodReference ?: return null
    if (execute.opcode != Opcode.INVOKE_VIRTUAL || execute.registerCount != 3 ||
        check.definingClass != compose.composerImpl || check.name != compose.shouldExecuteMethod ||
        check.parameterTypes.map(CharSequence::toString) != listOf(INT, BOOLEAN) || check.returnType != BOOLEAN ||
        !isFlagInstruction(load - 2, Opcode.MOVE_RESULT) || !isFlagInstruction(load - 1, Opcode.IF_EQZ) ||
        !isFlagInstruction(index, Opcode.IF_NEZ) || end.opcode != Opcode.INVOKE_VIRTUAL || end.registerCount != 1 ||
        end.registerC != execute.registerC || end.registerC == 4 || close.definingClass != compose.composerImpl ||
        close.name != compose.endRestartGroupMethod || close.parameterTypes.isNotEmpty() ||
        close.returnType != compose.endRestartGroupResult
    ) return null

    // 非表示時は再 Compose 用の callback を登録して return。表示側にだけ本文の読み出しがある。
    val hidden = listOf(
        Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.NEW_INSTANCE,
        Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID,
    )
    val show = index + 1 + hidden.size
    val gate = instructionAddress(code, load)..instructionAddress(code, index)
    if (show > textIndex || code.subList(index + 1, show).map { it.opcode } != hidden ||
        branchTargetAddress(code, index) != instructionAddress(code, show) ||
        branchTargetAddress(code, index + 3) != instructionAddress(code, code.lastIndex) ||
        code.last().opcode != Opcode.RETURN_VOID || branchTargetAddresses(code).any { it in gate }
    ) return null

    // v10, v12 はここまで未定義のローカル。後続から先頭側へ戻る経路や wide の上位半分も拒否する。
    val scratch = setOf(10, 12)
    if (code.take(index).any { instructionWritesAnyRegister(it, scratch) } ||
        branchTargetAddresses(code.drop(index)).any { it < 0 }
    ) return null
    return FontPromotionInjection(index, text, lyp, line)
}

/** モデルには書き戻さない。加入案内以外（新着、他の特典、アップグレード等）は hook も呼ばない。 */
internal fun injectFontPromotion(method: MutableMethod, plan: FontPromotionInjection) {
    method.addInstructionsWithLabels(
        plan.index,
        """
            if-eqz v4, :original
            iget v10, v0, ${plan.text.definingClass}->${plan.text.name}:I
            const v12, ${plan.lyp}
            if-eq v10, v12, :promotion
            const v12, ${plan.line}
            if-ne v10, v12, :original
            :promotion
            invoke-static { }, $HOOKS->$HIDE()Z
            move-result v10
            if-eqz v10, :original
            const/4 v4, 0x0
        """.trimIndent(),
        ExternalLabel("original", method.getInstruction(plan.index)),
    )
}
