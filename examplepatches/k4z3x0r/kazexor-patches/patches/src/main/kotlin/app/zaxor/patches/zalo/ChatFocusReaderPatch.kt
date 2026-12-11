/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal val chatFocusReaderPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CHAT_FOCUS_READER, selfReportedHook = true)

        // Structurally resolve ChatView's ChatInputBar, SwipeItemListView, and superclass ZdsActionBar
        // by unique unobfuscated class types (zero hardcoded obfuscated field names).
        val chatViewCls = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;")
        val inputBarField = chatViewCls.fields.single {
            it.type == "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
        }
        val listViewField = chatViewCls.fields.single {
            it.type == "Lcom/zing/zalo/ui/widget/recyclerview/SwipeItemListView;"
        }
        var actionBarFieldName: String? = null
        var curType: String? = chatViewCls.type
        var hops = 0
        while (curType != null && hops < 8) {
            val cls = classDefByOrNull(curType) ?: break
            val match = cls.fields.firstOrNull {
                it.type == "Lcom/zing/zalo/zdesign/component/header/ZdsActionBar;"
            }
            if (match != null) {
                actionBarFieldName = match.name
                break
            }
            curType = cls.superclass
            hops++
        }
        checkNotNull(actionBarFieldName) { "ChatFocusReader: ZdsActionBar field not found in ChatView hierarchy" }

        // Structurally resolve R8-obfuscated RecyclerView.scrollToPosition(I)V:
        // unique (I)V calling View.awakenScrollBars()Z without calling setScrollState(I)V
        // (which distinguishes it from jumpToPositionForSmoothScroller).
        val rvCls = classDefBy("Landroidx/recyclerview/widget/RecyclerView;")
        val scrollToPosMethod = rvCls.methods.single { m ->
            if (m.returnType != "V" || m.parameterTypes.map(CharSequence::toString) != listOf("I")) return@single false
            val refs = m.implementation?.instructions?.mapNotNull { ins ->
                (ins as? ReferenceInstruction)?.reference?.toString()
            } ?: return@single false
            refs.contains("Landroid/view/View;->awakenScrollBars()Z") &&
                !refs.contains("Landroidx/recyclerview/widget/RecyclerView;->setScrollState(I)V")
        }

        bakeStringStub(CHAT_FOCUS_READER, "bakedInputBarField", inputBarField.name)
        bakeStringStub(CHAT_FOCUS_READER, "bakedListViewField", listViewField.name)
        bakeStringStub(CHAT_FOCUS_READER, "bakedActionBarField", actionBarFieldName)
        bakeStringStub(CHAT_FOCUS_READER, "bakedScrollToPositionMethod", scrollToPosMethod.name)

        // Hook ChatView.onViewCreated right after invoke-super (uses 0 local registers).
        val chatViewCreated = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p0 .. p1}, $CHAT_FOCUS_READER->attachChat(Ljava/lang/Object;Landroid/view/View;)V",
            matchSameMethodSuper = true,
        )

        registerTouched(PatchId.CHAT_FOCUS_READER, chatViewCreated)
        attachZaxorSettings("attachChatFocusReader")
    }
}
