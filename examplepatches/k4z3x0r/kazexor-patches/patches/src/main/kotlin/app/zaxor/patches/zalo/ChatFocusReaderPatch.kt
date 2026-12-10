/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object FocusReaderChatViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val chatFocusReaderPatch = patch(
    name = "Chat focus reader",
    description = "Opt-in compact floating pill inside ChatView to hide the composer (and optionally header) for distraction-free reading and jump quickly to the top or latest message.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.01", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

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

        // Hook ChatView.I5(View, Bundle) right after invoke-super (uses 0 local registers).
        check(FocusReaderChatViewCreatedFingerprint.matchAll(1..1).size == 1)
        val chatViewCreated = FocusReaderChatViewCreatedFingerprint.method
        val insns = chatViewCreated.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == chatViewCreated.name
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        chatViewCreated.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $CHAT_FOCUS_READER->attachChat(Ljava/lang/Object;Landroid/view/View;)V",
        )

        registerTouched(PatchId.CHAT_FOCUS_READER, chatViewCreated)
        attachZaxorSettings("attachChatFocusReader")
    }
}
