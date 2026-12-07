package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object SendGuardActionFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("currentChat"),
        string("qm_send_from_chatbar"),
    ),
)

@Suppress("unused")
val confirmSendGuardPatch = patch(
    name = "Confirm send guard",
    description = "Mark sensitive chats or work groups in Chat Info or Conversation long-press menu to require a 1-tap confirmation dialog before sending messages (with optional 60-second temporary unlock).",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32)),
    ))

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CONFIRM_SEND_GUARD)
        check(SendGuardActionFingerprint.matchAll(1..1).size == 1)
        val sendMethod = SendGuardActionFingerprint.method
        val presenterCls = classDefBy(sendMethod.definingClass)

        // Structurally resolve conversation ID getter (reads Conversation.b) on ChatPresenter.
        val convIdGetter = presenterCls.methods.single { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                            ref.definingClass == "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;" && ref.name == "b"
                        } == true
                } == true &&
                m.implementation?.instructions?.none { ins ->
                    (ins as? ReferenceInstruction)?.reference?.toString()?.contains("substring") == true
                } == true
        }
        // Resolve ChatView.v8() (input text getter) and presenter's view field structurally.
        val sendInsns = sendMethod.implementation!!.instructions.toList()
        val composerCallIdx = sendInsns.indices.first { idx ->
            val ins = sendInsns[idx]
            (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/zing/zalo/ui/chat/ChatView;" &&
                        it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
                } == true
        }
        val composerTextGetter = (sendInsns[composerCallIdx] as ReferenceInstruction).reference as MethodReference
        val presenterTypes = setOfNotNull(presenterCls.type, presenterCls.superclass)
        val viewField = sendInsns.take(composerCallIdx).reversed().mapNotNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf { ref ->
                ref.definingClass in presenterTypes &&
                    ref.type.startsWith("L") &&
                    !ref.type.startsWith("Ljava/") &&
                    !ref.type.startsWith("Landroid/")
            }
        }.first()

        bakeStringStub(CONFIRM_SEND_GUARD, "bakedSendMethodName", sendMethod.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedConvIdMethodName", convIdGetter.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedViewFieldName", viewField.name)
        bakeStringStub(CONFIRM_SEND_GUARD, "bakedComposerTextMethod", composerTextGetter.name)

        val impl = sendMethod.implementation!!
        check(impl.registerCount >= 2) { "Send guard target lacks free local register v0" }
        val first = impl.instructions.first()
        sendMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $CONFIRM_SEND_GUARD->interceptSend(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_send_guard_allow
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_send_guard_allow", first),
        )

        installSharedConversationMenuHook(PatchId.CONFIRM_SEND_GUARD)
        enableConversationMenuContributor("isSendGuardPatchApplied")
        registerChatInfoRowFeature(PatchId.CONFIRM_SEND_GUARD, CONFIRM_SEND_GUARD)
        registerHooks(PatchId.CONFIRM_SEND_GUARD, sendMethod)
        attachZaxorSettings("attachConfirmSendGuard")
    }
}
