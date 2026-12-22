package dev.utaa.linimal.patches.features.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.recordFeatureStatus
import dev.utaa.linimal.patches.status.recordUnappliedFeatureStatus
import dev.utaa.linimal.patches.status.recordUnsafeFeatureStatus
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.OBJECT
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.branchTargetAddress
import dev.utaa.linimal.patches.util.instructionAddress
import dev.utaa.linimal.patches.util.isSafeInjectionIndex

private const val FONT_MODEL = "Lcom/linecorp/line/premiumfont/ui/setting/FontSettingViewModel;"
private const val CMS_HOOKS = "Ldev/utaa/linimal/extension/features/font/FontPromotionHooks;"

private val fontConfiguration = Fingerprint(
    name = "toString", returnType = STRING, parameters = emptyList(),
    strings = listOf("PremiumFontConfiguration(isPremiumFontAvailable=", ", fontNewBadgeEndTime=", ", isPremiumFontCmsPopupEnabled="),
)
private val fontSettingsContent = Fingerprint(
    returnType = OBJECT,
    strings = listOf("selectFontItem(Ljava/lang/String;)V", "showIntroductionTooltipIfNeeded(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;"),
    custom = { _, owner -> owner.type == FONT_MODEL },
)

/** 通常の一覧を作った後の配信案内だけを対象とし、ほかの画面や契約状態には触れません。 */
val fontPremiumCmsPatch = bytecodePatch(
    name = "Font settings CMS popup",
    description = "フォント設定に入ったときの新着フォントの紹介を非表示にできるようにします。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) PatchAvailability.REQUIRED else PatchAvailability.UNAVAILABLE
    }
    dependsOn(fontPremiumDialogPatch)
    execute {
        val ids = listOf(PatchId.FONT_PREMIUM_CMS)
        val matches = fontSettingsContent.matchAllOrNull().orEmpty()
        val target = matches.singleOrNull()
        if (target == null) {
            recordUnappliedFeatureStatus(ids, 1, matches.size, "FontCmsScreenNotUnique")
            return@execute
        }
        val config = fontConfiguration.matchAllOrNull()?.singleOrNull()
        val field = config?.originalMethod?.implementation?.let(::cmsPopupField)
        val getter = config?.originalClassDef?.methods?.singleOrNull { method ->
            val body = method.implementation?.instructions?.toList().orEmpty()
            val read = body.firstOrNull() as? Instruction22c
            field != null && method.returnType == BOOLEAN && method.parameterTypes.isEmpty() &&
                body.size == 2 && read?.opcode == Opcode.IGET_BOOLEAN && read.reference == field &&
                body.last().opcode == Opcode.RETURN && (body.last() as? OneRegisterInstruction)?.registerA == read.registerA
        }
        val site = getter?.let { cmsPopupGate(target.method.implementation, it) }
        val hook = mutableClassDefByOrNull(CMS_HOOKS)?.methods?.singleOrNull {
            it.name == "allowCmsPopup" && it.parameterTypes == listOf(BOOLEAN) && it.returnType == BOOLEAN &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }
        if (site == null || hook == null) {
            recordUnsafeFeatureStatus(ids, 1, 1, "FontCmsGateMismatch")
            return@execute
        }
        val value = site.resultRegister
        target.method.addInstructions(
            site.insertionIndex,
            """
                invoke-static/range { v$value .. v$value }, $CMS_HOOKS->allowCmsPopup(Z)Z
                move-result v$value
            """.trimIndent(),
        )
        recordFeatureStatus(ids, 1, 1, "FontCmsPopupGuarded")
    }
}

/** 26.19.2 の設定モデルの並びは、利用可否・新着バッジ期限・配信ポップアップの順。 */
internal fun cmsPopupField(impl: MethodImplementation): FieldReference? {
    val code = impl.instructions.toList()
    if (code.take(3).map { it.opcode } != listOf(Opcode.IGET_BOOLEAN, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN)) return null
    val fields = code.take(3).map {
        val read = it as? Instruction22c ?: return null
        if (read.registerB != impl.registerCount - 1) return null
        read.reference as? FieldReference ?: return null
    }
    return fields.last().takeIf {
        fields.map { f -> f.type } == listOf(BOOLEAN, STRING, BOOLEAN) &&
            fields.all { f -> f.definingClass == it.definingClass } && fields.first() != it
    }
}

/** 配信設定が false の場合と、既に表示済みの場合が同じ非表示状態に合流することを確認します。 */
internal fun cmsPopupGate(impl: MethodImplementation?, getter: MethodReference): ThemeGateInjection? {
    val code = impl?.instructions?.toList() ?: return null
    val call = code.indices.singleOrNull {
        val invoke = code[it] as? Instruction35c
        invoke?.opcode == Opcode.INVOKE_VIRTUAL && invoke.registerCount == 1 && invoke.reference == getter
    } ?: return null
    val index = call + 2
    val result = code.getOrNull(call + 1) as? OneRegisterInstruction ?: return null
    val branch = code.getOrNull(index) as? OneRegisterInstruction ?: return null
    val seen = code.getOrNull(index + 1) as? Instruction22c ?: return null
    val second = code.getOrNull(index + 2) as? OneRegisterInstruction ?: return null
    if (result.opcode != Opcode.MOVE_RESULT || result.registerA !in 0 until impl.registerCount ||
        branch.opcode != Opcode.IF_EQZ || branch.registerA != result.registerA ||
        seen.opcode != Opcode.IGET_BOOLEAN || (seen.reference as? FieldReference)?.definingClass != FONT_MODEL ||
        second.opcode != Opcode.IF_NEZ || second.registerA != seen.registerA || !isSafeInjectionIndex(impl, index)
    ) return null
    val hidden = branchTargetAddress(code, index) ?: return null
    if (hidden != branchTargetAddress(code, index + 2) || hidden <= instructionAddress(code, index + 2) ||
        code.indices.none { code[it].opcode == Opcode.SGET_OBJECT && instructionAddress(code, it) == hidden }
    ) return null
    return ThemeGateInjection(index, result.registerA)
}
