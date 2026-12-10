package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val REQUEST_PACKET = "Lcom/zing/zalocore/connection/socket/RequestPacket;"

private object UnifiedTextTypingFingerprint : Fingerprint(
    returnType = REQUEST_PACKET,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;", "I", "Z", "Z"),
    filters = listOf(
        literal(206),
        literal(10306),
        literal(106),
        fieldAccess(opcode = Opcode.IPUT_SHORT, definingClass = REQUEST_PACKET, name = "g"),
        literal(31),
        fieldAccess(opcode = Opcode.IPUT_BYTE, definingClass = REQUEST_PACKET, name = "h"),
    ),
)

@Suppress("unused")
val hideTextTypingPatch = bytecodePatch(
    name = "Ẩn trạng thái đang nhập",
    description = "Thêm tùy chọn ẩn báo hiệu đang nhập tin nhắn.",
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
        registerApplied(PatchId.HIDE_TEXT_TYPING)
        check(UnifiedTextTypingFingerprint.matchAll(1..1).size == 1)
        val method = UnifiedTextTypingFingerprint.method
        val first = method.implementation!!.instructions.first()
        check(method.implementation!!.registerCount >= 8)
        method.addInstructionsWithLabels(0, """
            const/4 v0, 0x3
            if-eq p1, v0, :zen_send_typing
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $CHAT_OPTIONS->isTypingHidden(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :zen_send_typing
            const/4 p1, 0x3
        """.trimIndent(), ExternalLabel("zen_send_typing", first))
        registerHooks(PatchId.HIDE_TEXT_TYPING, method)
        attachZenSettings("attachTyping")
    }
}
