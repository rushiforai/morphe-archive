package dev.utaa.linimal.patches.features.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.utaa.linimal.patches.core.LinimalResourceIds
import dev.utaa.linimal.patches.settings.settingsEntryPatch
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.patchStatusCollector
import dev.utaa.linimal.patches.status.recordUnappliedFeatureStatus
import dev.utaa.linimal.patches.util.branchTargetAddress
import dev.utaa.linimal.patches.util.instructionAddress
import dev.utaa.linimal.patches.util.isSafeInjectionIndex

private const val HOOKS = "Ldev/utaa/linimal/extension/features/PremiumHooks;"
private const val SUPPRESS = "$HOOKS->shouldSuppressUnsendPromotion()Z"
private const val MENU = "Lcom/linecorp/line/chat/ui/impl/message/contextmenu/"
private const val ELIGIBLE = ", isPremiumUnsendEligibleUser="
private const val EXPECTED = 5

/** 各画面の一意性と注入位置をすべて確認してから変更する。設定・Patch ID は従来のものを使う。 */
val premiumUnsendPromotionPatch = bytecodePatch(
    name = "Premium prompt on unsend",
    description = "送信取消時に出る LINE Premium の案内を、実行時設定で非表示にできるようにします。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) PatchAvailability.REQUIRED else PatchAvailability.UNAVAILABLE
    }
    dependsOn(settingsEntryPatch)
    execute {
        // 探索例外は任意機能の中だけで処理する。書き換え開始後の例外は隠さない。
        val targets = try {
            findUnsendPromotionTargets()
        } catch (_: Exception) {
            recordUnappliedFeatureStatus(listOf(PatchId.PREMIUM_UNSEND), EXPECTED, 0, "PremiumUnsendLookupFailed")
            return@execute
        }
        applyUnsendPromotionTargets(targets)
    }
}

internal fun applyUnsendPromotionTargets(targets: List<() -> Unit>) {
    if (targets.size != EXPECTED) {
        recordUnappliedFeatureStatus(listOf(PatchId.PREMIUM_UNSEND), EXPECTED, targets.size, "PremiumUnsendShapeMismatch")
        return
    }
    targets.forEach { it() }
    patchStatusCollector.record(PatchId.PREMIUM_UNSEND, EXPECTED, targets.size, "PremiumUnsendPromotionGuarded")
}

internal fun BytecodePatchContext.findUnsendPromotionTargets(): List<() -> Unit> =
    listOfNotNull(confirmationTarget(), historyTarget(), timeoutTarget()) + findUnsendGuideTargets()

private val Instruction.ref get() = (this as? ReferenceInstruction)?.reference
private val Instruction.reg get() = (this as? OneRegisterInstruction)?.registerA

/** 通常の加入案内とライトプランの両分岐が合流する、期限超過専用の表示入口。規約同意画面は対象外。 */
private fun BytecodePatchContext.timeoutTarget(): (() -> Unit)? {
    val message = LinimalResourceIds.string("chathistory_message_format_unsent_aftertimelimit") ?: return null
    val match = Fingerprint(
        returnType = "V",
        strings = listOf("UnsendLitePlanUpgradePopupFragment", "ARGUMENT_UTS_PARAM", "ARG_UTM_DATA"),
    ).matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val method = match.method
    val impl = method.implementation ?: return null
    val types = method.parameterTypes.map { it.toString() }
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || types.size != 3 ||
        !types[1].startsWith("Landroidx/fragment/app/") || types.any { !it.startsWith('L') } ||
        impl.registerCount <= types.size || impl.tryBlocks.isNotEmpty()
    ) return null
    val sites = timeoutShowSites(impl, types[1]) ?: return null
    return { injectTimeoutPromotion(method, message, sites) }
}

/** Lite の画面状態・重複チェックは LINE に任せ、表示直前の 3 か所だけを置換する。 */
internal fun timeoutShowSites(impl: MethodImplementation, manager: String): List<Int>? {
    val code = impl.instructions.toList()
    val fragments = code.filter { it.opcode == Opcode.NEW_INSTANCE }.map { it.ref.toString() }
    val dialog = "${MENU}UnsendMessagePromotionDialog;"
    if (fragments.count { it == "${MENU}UnsendLitePlanUpgradePopupFragment;" } != 2 ||
        fragments.count { it == dialog } != 1
    ) return null
    val sites = mutableListOf<Int>()
    var lite = 0
    var normal = 0
    for ((i, instruction) in code.withIndex()) {
        val call = instruction.ref as? MethodReference ?: continue
        if (call.returnType != "V") continue
        val types = call.parameterTypes.map { it.toString() }
        when {
            call.definingClass == "Landroidx/fragment/app/DialogFragment;" && call.name == "show" &&
                types == listOf(manager, "Ljava/lang/String;") -> lite++
            call.definingClass == dialog && types == listOf(manager) -> normal++
            else -> continue
        }
        // OFF 時も v0 を上書きするので、表示引数に使われず、直後に終了する位置に限定。
        val args = instruction as? FiveRegisterInstruction ?: return null
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL || args.registerCount != types.size + 1 ||
            args.registerC == 0 || args.registerD == 0 || (args.registerCount == 3 && args.registerE == 0) ||
            code.getOrNull(i + 1)?.opcode != Opcode.RETURN_VOID || !isSafeInjectionIndex(impl, i)
        ) return null
        sites += i
    }
    return sites.takeIf { lite == 2 && normal == 1 }
}

internal fun injectTimeoutPromotion(method: MutableMethod, message: Int, sites: List<Int>) {
    for (index in sites.asReversed()) {
        method.addInstructionsWithLabels(index, """
            const v0, $message
            invoke-static {v0}, $HOOKS->replaceTimeoutPromotion(I)Z
            move-result v0
            if-eqz v0, :original
            return-void
        """.trimIndent(), ExternalLabel("original", method.getInstruction(index)))
    }
}

/** 通常の履歴はすでに描画済み。資格の非同期取得・キャッシュの後、リンクを追加する部分だけを飛ばす。 */
private fun BytecodePatchContext.historyTarget(): (() -> Unit)? {
    val id = LinimalResourceIds.string("chat_premiumunsend_link_learnmoreaboutfeature") ?: return null
    val match = Fingerprint(
        returnType = "Ljava/lang/Object;",
        filters = listOf(literal(id)),
        custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/CharSequence;" },
    ).matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val method = match.method
    val impl = method.implementation ?: return null
    val code = impl.instructions.toList()
    val start = code.indices.singleOrNull { (code[it] as? NarrowLiteralInstruction)?.narrowLiteral == id } ?: return null
    val end = code.lastIndex - 1
    if (!isSafeInjectionIndex(impl, start) || !isUnsendLinkBlock(code, start, end)) return null
    val reg = code[start].reg ?: return null
    return { injectHistoryLink(method, start, end, reg) }
}

internal fun injectHistoryLink(method: MutableMethod, start: Int, end: Int, reg: Int) {
    method.addInstructionsWithLabels(start, """
        invoke-static {}, $SUPPRESS
        move-result v$reg
        if-nez v$reg, :noLink
    """.trimIndent(), ExternalLabel("noLink", method.getInstruction(end)))
}

internal fun isUnsendLinkBlock(code: List<Instruction>, start: Int, end: Int): Boolean {
    if (start < 4 || start >= end || end != code.lastIndex - 1 ||
        code[start].opcode != Opcode.CONST || code[start - 4].opcode != Opcode.IF_NEZ ||
        branchTargetAddress(code, start - 4) != instructionAddress(code, end) ||
        code[end].opcode != Opcode.SGET_OBJECT || code.last().opcode != Opcode.RETURN_OBJECT ||
        code[end].reg != code.last().reg
    ) return false
    val calls = code.subList(start, end).mapNotNull { it.ref as? MethodReference }
    val span = calls.indexOfFirst { it.definingClass == "Landroid/text/SpannableString;" && it.name == "setSpan" }
    val appends = calls.indices.filter { calls[it].definingClass == "Landroid/text/SpannableStringBuilder;" && calls[it].name == "append" }
    val text = calls.indices.singleOrNull { calls[it].definingClass == "Landroid/widget/TextView;" && calls[it].name == "setText" }
        ?: return false
    return span >= 0 && appends.size == 2 && span < appends.first() && appends.last() < text
}

/** PremiumData の toString は複数のフィールド名を先に連結するため、後続の append(Z) と両側のキーで特定。 */
private fun BytecodePatchContext.eligibleField(): FieldReference? {
    val match = Fingerprint(
        name = "toString", returnType = "Ljava/lang/String;",
        strings = listOf("PremiumData(isPremiumSubscribedUser=", ELIGIBLE, ", premiumUnsendUtsParams="),
    ).matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val code = match.originalMethod.implementation?.instructions?.toList() ?: return null
    val key = code.indices.singleOrNull { (code[it].ref as? StringReference)?.string == ELIGIBLE } ?: return null
    val read = code.getOrNull(key + 4) ?: return null
    val append = code.getOrNull(key + 5)?.ref as? MethodReference ?: return null
    if (read.opcode != Opcode.IGET_BOOLEAN || append.name != "append" || append.parameterTypes.singleOrNull()?.toString() != "Z" ||
        (code.getOrNull(key + 6)?.ref as? StringReference)?.string != ", premiumUnsendUtsParams="
    ) return null
    return (read.ref as? FieldReference)?.takeIf { it.definingClass == match.originalClassDef.type && it.type == "Z" }
}

/** 特典を使える場合は LINE 自身の分岐でこの位置を通らない。確認画面の種類だけを通常版に戻す。 */
private fun BytecodePatchContext.confirmationTarget(): (() -> Unit)? {
    val eligible = eligibleField() ?: return null
    val match = Fingerprint(
        returnType = "V", strings = listOf("REQUEST_PARAM", "UTS_LOG_PARAM"),
        custom = { method, _ -> method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE && it.ref.toString() == "${MENU}SilentUnsendMessageLdsDialog;"
        } == true },
    ).matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val method = match.method
    val impl = method.implementation ?: return null
    val code = impl.instructions.toList()
    val plan = unsendConfirmationPlan(code, eligible) ?: return null
    if (!isSafeInjectionIndex(impl, plan.index)) return null
    return { injectConfirmation(method, plan) }
}

internal fun injectConfirmation(method: MutableMethod, plan: ConfirmationPlan) {
    method.addInstructionsWithLabels(plan.index, """
        sget-object v${plan.temp}, ${plan.type}->SUPPORT_SILENTLY:${plan.type}
        if-ne v${plan.temp}, v${plan.mode}, :unchanged
        invoke-static {}, $SUPPRESS
        move-result v${plan.temp}
        if-eqz v${plan.temp}, :unchanged
        sget-object v${plan.mode}, ${plan.type}->DESCRIPTION_AND_WARNING:${plan.type}
    """.trimIndent(), ExternalLabel("unchanged", method.getInstruction(plan.index)))
}

internal data class ConfirmationPlan(val index: Int, val mode: Int, val temp: Int, val type: String)

internal fun unsendConfirmationPlan(code: List<Instruction>, eligible: FieldReference): ConfirmationPlan? {
    val i = code.indices.singleOrNull { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].ref == eligible } ?: return null
    if (i < 2 || i + 2 >= code.size) return null
    val temp = code[i].reg ?: return null
    val check = code[i - 1] as? TwoRegisterInstruction ?: return null
    val mode = check.registerA
    val resume = branchTargetAddress(code, i + 1) ?: return null
    if (resume <= instructionAddress(code, i + 2) || resume >= instructionAddress(code, code.size)) return null
    val simple = code[i - 2].ref as? FieldReference ?: return null
    if (code[i - 2].opcode != Opcode.SGET_OBJECT || simple.name != "SIMPLE" || simple.definingClass != simple.type ||
        check.opcode != Opcode.IF_EQ || check.registerB != code[i - 2].reg || mode == temp ||
        code[i + 1].opcode != Opcode.IF_NEZ || code[i + 1].reg != temp ||
        resume != branchTargetAddress(code, i - 1) ||
        code[i + 2].opcode != Opcode.IGET_OBJECT || code[i + 2].reg != temp ||
        (code[i + 2] as TwoRegisterInstruction).registerB == temp
    ) return null
    val modes = code.take(i).filter { it.opcode == Opcode.SGET_OBJECT && it.reg == mode }
        .mapNotNull { it.ref as? FieldReference }.filter { it.definingClass == simple.type && it.type == simple.type }
    if (modes.none { it.name == "SUPPORT_SILENTLY" } || modes.none { it.name == "DESCRIPTION_AND_WARNING" }) return null
    return ConfirmationPlan(i + 2, mode, temp, simple.type)
}
