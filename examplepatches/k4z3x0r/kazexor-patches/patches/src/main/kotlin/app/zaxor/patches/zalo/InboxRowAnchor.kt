/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ROW_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val ROW_BASE = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"
private const val ORIGINAL = "\$zaxorInboxOriginal"
private const val TEXT = "Ljava/lang/CharSequence;"

/** Resolve on unmodified code once. Every consumer then edits the same three-register wrapper. */
internal val inboxRowAnchorPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        val convRowType = ZaloConversationMenuAnchor.resolveConversationRowType()
        val normalMsgCls = mutableClassDefBy(ROW_VIEW)
        val commonItemCls = classDefBy(ROW_BASE)
        // Structurally resolve the list-item module preview & title CharSequence setters.
        val listItemType = commonItemCls.methods.single { it.name == "getMListItemModule" }.returnType
        val listItemCls = classDefBy(listItemType)
        val charSeqSetters = listItemCls.methods
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") }
            .map { it.name }
        check(charSeqSetters.size == 2) { "Expected 2 CharSequence setters on $listItemType, found $charSeqSetters" }

        val candidates = normalMsgCls.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z")
        }
        val (bindRow, previewSetter) = InboxRowPlan.preview(candidates.associateWith { method ->
            checkNotNull(method.implementation).instructions.mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.takeIf { it.definingClass == listItemType && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(TEXT) && it.name in charSeqSetters }?.name
            }
        })
        val titleSetter = charSeqSetters.single { it != previewSetter }
        val previewSetterMethod = listItemCls.methods.single {
            it.name == previewSetter && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
        }
        val previewField = previewSetterMethod.implementation!!.instructions.firstNotNullOf { ins ->
            if (ins.opcode == Opcode.IGET_OBJECT) {
                ((ins as ReferenceInstruction).reference as? FieldReference)
                    ?.takeIf { it.definingClass == listItemType }?.name
            } else null
        }

        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemPreviewSetter", previewSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemTitleSetter", titleSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemPreviewField", previewField)

        check(candidates.none { it.name.endsWith(ORIGINAL) }) { "Inbox row already wrapped" }
        ZaloPolicyKernel.wrapVoidMethodWithPostHook(
            normalMsgCls, bindRow, copyName = bindRow.name + ORIGINAL, postHookSmali = "",
        )
    }
}

private object InboxRefreshFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("REBUILD_TAB_MSG_ITEM"),
        methodCall(parameters = listOf("Ljava/lang/String;", "Ljava/lang/Runnable;", "J"), returnType = "V"),
    ),
)

/** Use the same manager that owns the stock box producer; schedule its native refresh. */
internal fun bindInboxRefresh() {
    check(InboxRefreshFingerprint.matchAll(1..1).size == 1)
    val refresh = InboxRefreshFingerprint.originalMethod
    val owner = refresh.definingClass
    check(owner == ZaloMessagesBoxAnchor.resolveBuilderMethod("Inbox refresh").definingClass)
    val singleton = classDefBy(owner).methods.single { method ->
        if (!AccessFlags.PUBLIC.isSet(method.accessFlags) || !AccessFlags.STATIC.isSet(method.accessFlags) ||
            method.returnType != owner || method.parameterTypes.isNotEmpty()) return@single false
        val code = method.implementation?.instructions?.toList() ?: return@single false
        if (code.map { it.opcode } != listOf(Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL,
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT)) return@single false
        val companion = (code[0] as ReferenceInstruction).reference as? FieldReference ?: return@single false
        val call = (code[2] as ReferenceInstruction).reference as? MethodReference ?: return@single false
        companion.definingClass == owner && companion.name == "Companion" &&
            call.definingClass == companion.type && call.returnType == owner && call.parameterTypes.isEmpty()
    }
    bakeStringStub(MESSAGES_TAB, "bakedRefreshOwner", owner.removePrefix("L").removeSuffix(";").replace('/', '.'))
    bakeStringStub(MESSAGES_TAB, "bakedRefreshGetter", singleton.name)
    bakeStringStub(MESSAGES_TAB, "bakedRefreshMethod", refresh.name)
}

internal fun installInboxRowCallback(compact: Boolean = false): MutableMethod {
    val type = ZaloConversationMenuAnchor.resolveConversationRowType()
    val rows = mutableClassDefBy(ROW_VIEW).methods.filter {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(type, "Z")
    }
    val original = rows.single { it.name.endsWith(ORIGINAL) }
    val wrapper = rows.single { it.name + ORIGINAL == original.name }
    val code = checkNotNull(wrapper.implementation).instructions
    val first = code.first()
    check(first.opcode == Opcode.INVOKE_DIRECT_RANGE &&
        (first as ReferenceInstruction).reference.toString() == "$ROW_VIEW->${original.name}(${type}Z)V" &&
        code.last().opcode == Opcode.RETURN_VOID) { "Unexpected inbox row wrapper" }
    val target = if (compact) "$COMPACT_INBOX_LAYOUT->afterBindRow" else "$CLEAN_CHAT_LIST->afterBindNormalRow"
    val ref = "$target(Landroid/view/View;Ljava/lang/Object;)V"
    val exists = code.any { (it as? ReferenceInstruction)?.reference?.toString() == ref }
    val index = InboxRowPlan.insertionIndex(compact, exists, code.size)
    if (index != null) {
        check(!isParamRegisterClobbered(wrapper, 0, 1)) { "Inbox row parameters overwritten" }
        // Privacy and labels run before density changes in either selection order.
        wrapper.addInstructions(index, "invoke-static/range {p0 .. p1}, $ref")
    }
    return wrapper
}

/** 26.12.01 writes the title once and selects the preview in several mutually exclusive branches. */
internal object InboxRowPlan {
    fun <T> preview(calls: Map<T, List<String>>): Pair<T, String> {
        val rows = calls.filterValues { it.size > 1 }
        check(rows.size == 1) { "Expected one multi-branch inbox preview binder, found ${rows.size}" }
        val (row, setters) = rows.entries.single()
        val preview = setters.distinct().singleOrNull() ?: error("Ambiguous preview setters: $setters")
        val title = calls.values.filter { it.size == 1 }.singleOrNull()?.single()
        check(title != null && title != preview) { "Expected one separate title binder" }
        return row to preview
    }

    fun insertionIndex(compact: Boolean, exists: Boolean, size: Int): Int? = when {
        exists -> null
        compact -> size - 1
        else -> 1
    }
}
