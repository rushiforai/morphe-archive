package dev.utaa.linimal.patches.features.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.utaa.linimal.patches.core.LinimalResourceIds
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.OBJECT
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.isSafeInjectionIndex
import dev.utaa.linimal.patches.util.registerSurvivesBetween

private const val GUIDE_HOOK =
    "Ldev/utaa/linimal/extension/features/PremiumHooks;->shouldSuppressUnsendPromotion()Z"
private const val VIEW = "Landroid/view/View;"
private const val SUBSCRIBER_MARKER = "PremiumData(isPremiumSubscribedUser="

/** 各経路につき一意な 1 件だけを返す。親が全件を確認するまで命令は変更しない。 */
internal fun BytecodePatchContext.findUnsendGuideTargets(): List<() -> Unit> =
    listOfNotNull(findUnsendChip(), findUnsendTooltip())

private fun BytecodePatchContext.findUnsendChip(): (() -> Unit)? {
    val text = LinimalResourceIds.string("chat_premiumunsend_tooltip_unsendmessagesdiscreetly") ?: return null
    val chip = Fingerprint(
        name = "<clinit>", returnType = VOID,
        filters = listOf(fieldAccess(name = "NON_SUBSCRIBER", opcode = Opcode.SGET_OBJECT), literal(text)),
        custom = { _, owner -> owner.methods.any { it.returnsMarker("PremiumUnsend") } },
    ).matchAllOrNull().orEmpty().singleOrNull()?.originalClassDef ?: return null
    val evaluator = Fingerprint(
        returnType = OBJECT,
        parameters = listOf("L"),
        filters = listOf(
            fieldAccess(name = "COROUTINE_SUSPENDED", opcode = Opcode.SGET_OBJECT),
            // 表示済みを保存する別の coroutine も同じチップを参照する。評価側だけにある分岐で区別する。
            fieldAccess(name = "LYP", opcode = Opcode.SGET_OBJECT),
            fieldAccess(definingClass = chip.type, type = chip.type, opcode = Opcode.SGET_OBJECT),
        ),
    ).matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val index = unsendChipReturnIndex(evaluator.originalMethod, chip.type) { type ->
        classDefByOrNull(type)?.methods?.any { it.returnsMarker("Gone") } == true
    } ?: return null
    return { injectUnsendChip(evaluator.method, index) }
}

private fun Method.returnsMarker(marker: String): Boolean {
    if (name != "toString" || returnType != STRING || parameterTypes.isNotEmpty()) return false
    val code = implementation?.instructions?.toList() ?: return false
    return code.size == 2 && code[0].string() == marker && code[1].opcode == Opcode.RETURN_OBJECT
}

/** 評価結果の末尾が PremiumUnsend / Gone の 2 択。中断や資格判定の戻り値には触れない。 */
internal fun unsendChipReturnIndex(method: Method, chip: String, isGone: (String) -> Boolean): Int? {
    val impl = method.implementation ?: return null
    val code = impl.instructions.toList()
    val index = code.size - 3
    if (index < 1 || impl.tryBlocks.isNotEmpty() || !isSafeInjectionIndex(impl, index)) return null
    fun returnedSingleton(at: Int): String? {
        val load = code[at - 1]
        val result = code[at]
        if (load.opcode != Opcode.SGET_OBJECT || result.opcode != Opcode.RETURN_OBJECT ||
            (load as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA
        ) return null
        return load.field()?.takeIf { it.definingClass == it.type }?.type
    }
    if (returnedSingleton(index) != chip || (code[index] as OneRegisterInstruction).registerA == 0) return null
    val gone = returnedSingleton(index + 2) ?: return null
    return index.takeIf { gone != chip && isGone(gone) }
}

internal fun injectUnsendChip(method: MutableMethod, index: Int) {
    // sget 自体は既存の分岐先。直後の return の前なら v0 は不要で、OFF 時の戻り値も残る。
    method.addInstructionsWithLabels(
        index,
        """
            invoke-static { }, $GUIDE_HOOK
            move-result v0
            if-nez v0, :gone
        """.trimIndent(),
        ExternalLabel("gone", method.getInstruction(index + 1)),
    )
}

private fun BytecodePatchContext.findUnsendTooltip(): (() -> Unit)? {
    val text = LinimalResourceIds.string("chat_premiumunsend_menu_unsendfrom7daysago") ?: return null
    val renderer = Fingerprint(
        returnType = VOID, filters = listOf(literal(text)),
    ).matchAllOrNull().orEmpty().singleOrNull()?.originalClassDef ?: return null
    val tooltip = Fingerprint(
        name = "run", parameters = emptyList(), returnType = VOID,
        filters = listOf(
            methodCall("Landroid/widget/PopupWindow;->isShowing()Z", Opcode.INVOKE_VIRTUAL),
            methodCall("$VIEW->isAttachedToWindow()Z", Opcode.INVOKE_VIRTUAL),
            fieldAccess(name = "PREMIUM_UNSEND_MESSAGE", opcode = Opcode.SGET_OBJECT),
            methodCall("Ljava/util/Map;->get($OBJECT)$OBJECT", Opcode.INVOKE_INTERFACE),
            fieldAccess(definingClass = renderer.type, opcode = Opcode.IGET_OBJECT),
            fieldAccess(name = "CENTER", opcode = Opcode.SGET_OBJECT),
        ),
    ).matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val constructor = tooltip.originalClassDef.methods.singleOrNull { it.name == "<init>" } ?: return null
    val premiumData = Fingerprint(
        name = "toString", returnType = STRING, strings = listOf(SUBSCRIBER_MARKER, ", isPremiumUnsendEnabled="),
    ).matchAllOrNull().orEmpty().singleOrNull()?.originalMethod ?: return null
    val caller = Fingerprint(
        filters = listOf(
            methodCall("Landroid/widget/PopupWindow;->showAtLocation(${VIEW}III)V", Opcode.INVOKE_VIRTUAL),
            methodCall(definingClass = constructor.definingClass, name = "<init>", opcode = Opcode.INVOKE_DIRECT),
            methodCall("$VIEW->post(Ljava/lang/Runnable;)Z", Opcode.INVOKE_VIRTUAL),
        ),
    ).matchAllOrNull().orEmpty().singleOrNull()?.originalMethod ?: return null
    val subscriber = unsendTooltipSubscriberField(premiumData, caller, constructor, tooltip.originalMethod) ?: return null
    return { injectUnsendTooltip(tooltip.method, subscriber) }
}

/** 会員向けにも使われるため、PremiumData の購読フラグが Runnable に渡ることを確認する。 */
internal fun unsendTooltipSubscriberField(
    premiumData: Method, caller: Method, constructor: Method, run: Method,
): FieldReference? {
    val data = premiumData.implementation?.instructions?.toList() ?: return null
    val marker = data.indices.singleOrNull { data[it].string() == SUBSCRIBER_MARKER } ?: return null
    val source = data.getOrNull(marker + 1)?.takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.field() ?: return null
    val code = caller.implementation?.instructions?.toList() ?: return null
    val read = code.indices.singleOrNull { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].field() == source }
        ?: return null
    val call = code.indices.singleOrNull {
        code[it].opcode == Opcode.INVOKE_DIRECT && (code[it] as ReferenceInstruction).reference == constructor
    } ?: return null
    val invoke = code[call] as FiveRegisterInstruction
    if (read >= call || invoke.registerCount != 5 || (code[read] as TwoRegisterInstruction).registerA != invoke.registerG ||
        !registerSurvivesBetween(code, invoke.registerG, read, call)
    ) return null

    val init = constructor.implementation ?: return null
    val params = constructor.parameterTypes.map { it.toString() }
    if (params.size != 4 || params.drop(1) != listOf(VIEW, "Ljava/util/Map;", BOOLEAN) ||
        !params.first().startsWith("L") || init.registerCount != 5
    ) return null
    val stores = init.instructions.toList()
    val store = stores.singleOrNull { it.opcode == Opcode.IPUT_BOOLEAN } as? TwoRegisterInstruction ?: return null
    if (store.registerA != 4 || store.registerB != 0 || !registerSurvivesBetween(stores, 4, -1, stores.indexOf(store))) {
        return null
    }
    val flag = store.field() ?: return null
    val body = run.implementation ?: return null
    val instructions = body.instructions.toList()
    if (flag.definingClass != run.definingClass || AccessFlags.STATIC.isSet(run.accessFlags) ||
        body.registerCount !in 2..16 || !isSafeInjectionIndex(body, 0) ||
        instructions.singleOrNull { it.opcode == Opcode.IGET_BOOLEAN }?.field() != flag ||
        instructions.lastOrNull()?.opcode != Opcode.RETURN_VOID
    ) return null
    val show = instructions.getOrNull(instructions.size - 2) ?: return null
    val target = (show as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return flag.takeIf {
        show.opcode == Opcode.INVOKE_VIRTUAL && target.returnType == BOOLEAN &&
            target.parameterTypes.size == 3 && target.parameterTypes.take(2).map { it.toString() } == listOf(VIEW, VIEW)
    }
}

internal fun injectUnsendTooltip(method: MutableMethod, subscriber: FieldReference) {
    // 長押しメニュー自体は既に表示済み。会員または設定 OFF なら元の案内処理を続ける。
    method.addInstructionsWithLabels(
        0,
        """
            iget-boolean v0, p0, ${subscriber.definingClass}->${subscriber.name}:Z
            if-nez v0, :show
            invoke-static { }, $GUIDE_HOOK
            move-result v0
            if-eqz v0, :show
            return-void
        """.trimIndent(),
        ExternalLabel("show", method.getInstruction(0)),
    )
}

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
