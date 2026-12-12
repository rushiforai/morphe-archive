/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/CompactInboxLayoutPatch.kt
// Kotlin / Morphe Patcher 2.x / Clean-room compact inbox row density patch

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMPACT_NORMAL_MSG_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val COMPACT_COMMON_ITEM_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"
private val PADDING_8_5_DP_BITS = java.lang.Float.floatToRawIntBits(8.5f) // 0x41080000

internal val compactInboxLayoutPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.COMPACT_INBOX_LAYOUT)

        // 1. Structurally discover module layout-params field (k), top-padding setter (K),
        //    and bottom-padding field (n) from TabMsgCommonItemModuleView.<init> (zero hardcoded R8 names).
        val commonItemCls = classDefBy(COMPACT_COMMON_ITEM_VIEW)
        val commonCtor = commonItemCls.methods.single { it.name == "<init>" && it.parameterTypes.size == 2 }
        val ctorInsns = checkNotNull(commonCtor.implementation).instructions.toList()
        val padConstIdx = ctorInsns.indexOfFirst { ins ->
            (ins.opcode == Opcode.CONST_HIGH16 || ins.opcode == Opcode.CONST) &&
                (ins as? NarrowLiteralInstruction)?.narrowLiteral == PADDING_8_5_DP_BITS
        }
        check(padConstIdx >= 0) { "CompactInboxLayout: 8.5dp padding constant not found in TabMsgCommonItemModuleView.<init>" }
        val window = ctorInsns.subList(padConstIdx, minOf(ctorInsns.size, padConstIdx + 14))
        val layoutParamsField = window.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.name
        } ?: error("CompactInboxLayout: layout params field not found")
        val topPadSetter = window.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
            }?.name
        } ?: error("CompactInboxLayout: top padding setter not found")
        val bottomPadField = window.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IPUT) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf { it.type == "I" }?.name
        } ?: error("CompactInboxLayout: bottom padding field not found")

        bakeStringStub(COMPACT_INBOX_LAYOUT, "bakedLayoutParamsField", layoutParamsField)
        bakeStringStub(COMPACT_INBOX_LAYOUT, "bakedTopPadSetter", topPadSetter)
        bakeStringStub(COMPACT_INBOX_LAYOUT, "bakedBottomPadField", bottomPadField)

        // 2. Locate NormalMsgModuleView's bind-row method (convRowType, Z)V cleanly whether or not
        //    CleanChatListPatch already wrapped it into a $zaxorOrig trampoline.
        val convRowType = ZaloConversationMenuAnchor.resolveConversationRowType()
        val normalMsgCls = mutableClassDefBy(COMPACT_NORMAL_MSG_VIEW)
        val listItemType = commonItemCls.methods.single { it.name == "getMListItemModule" }.returnType
        val listItemCls = classDefBy(listItemType)
        val charSeqSetters = listItemCls.methods
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") }
            .map { it.name }
            .toSet()

        val bindRowCandidates = normalMsgCls.methods.filter {
            !it.name.contains('$') &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z")
        }
        val bindRow = bindRowCandidates.singleOrNull { method ->
            val insns = method.implementation?.instructions ?: emptyList()
            insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                (ref.definingClass == listItemType && ref.name in charSeqSetters) ||
                    (ref.definingClass == COMPACT_NORMAL_MSG_VIEW && ref.name.endsWith("\$zaxorOrig"))
            }
        } ?: bindRowCandidates.single { it.name == "R" }

        val wrapper = ZaloPolicyKernel.wrapVoidMethodWithPostHook(
            cls = normalMsgCls,
            orig = bindRow,
            copyName = "${bindRow.name}\$zaxorCompactOrig",
            postHookSmali = "invoke-static/range {p0 .. p1}, $COMPACT_INBOX_LAYOUT->afterBindRow(Landroid/view/View;Ljava/lang/Object;)V",
        )

        registerHooks(PatchId.COMPACT_INBOX_LAYOUT, wrapper)
        attachZaxorSettings("attachCompactInboxLayout")
    }
}
