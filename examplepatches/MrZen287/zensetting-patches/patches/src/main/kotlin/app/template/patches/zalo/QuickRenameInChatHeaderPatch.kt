package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// [Antigravity 2026-12-06] Ported from kazexor-patches QuickRenameInChatHeaderPatch
private object QuickRenameChatViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private object ChatAliasOpenSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("phonebook_update_alias_in_csc_right_menu"),
        string("STR_PROFILE_UID"),
        string("STR_PROFILE_DPN"),
    ),
)

@Suppress("unused")
val quickRenameInChatHeaderPatch = bytecodePatch(
    name = "Đổi tên gợi nhớ nhanh ở tiêu đề chat",
    description = "Nhấn giữ tên người nhận ở thanh tiêu đề chat 1-1 để mở nhanh bảng đổi tên gợi nhớ.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.QUICK_RENAME_IN_CHAT_HEADER)
        check(QuickRenameChatViewFingerprint.matchAll(1..1).size == 1)
        check(ChatAliasOpenSheetFingerprint.matchAll(1..1).size == 1)

        val chatView = QuickRenameChatViewFingerprint.method
        val aliasOpen = ChatAliasOpenSheetFingerprint.method
        val presenterType = aliasOpen.definingClass
        val presenterClass = classDefBy(presenterType)
        val isGroupMethod = presenterClass.methods.single { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                (m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "GROUP"
                } == true)
        }
        val chatViewClass = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;")
        val presenterField = chatViewClass.fields.single { it.type == presenterType }

        bakeStringStub(CHAT_QUICK_RENAME, "bakedPresenterField", presenterField.name)
        bakeStringStub(CHAT_QUICK_RENAME, "bakedIsGroupMethod", isGroupMethod.name)
        bakeStringStub(CHAT_QUICK_RENAME, "bakedOpenAliasMethod", aliasOpen.name)

        val insns = chatView.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        chatView.addInstruction(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $CHAT_QUICK_RENAME->attach(Ljava/lang/Object;Landroid/view/View;)V",
        )
        registerHooks(PatchId.QUICK_RENAME_IN_CHAT_HEADER, chatView)
        attachZenSettings("attachQuickRename")
    }
}
