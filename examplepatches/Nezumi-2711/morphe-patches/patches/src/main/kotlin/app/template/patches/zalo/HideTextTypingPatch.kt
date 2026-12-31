package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val REQUEST_PACKET = "Lcom/zing/zalocore/connection/socket/RequestPacket;"

// 26.12.01: direct (106/10306) and group (206) typing were merged into one packet builder
// (wjm.m(String,int,boolean,boolean) -> RequestPacket) used by the suspend sender wjm.u(String,int,boolean,boolean,Continuation).
// The sender is hooked: p1 = conversation id, p2 = typing kind (0 = text).
private object TextTypingSenderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "I", "Z", "Z", "L"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "I", "Z", "Z"),
            returnType = REQUEST_PACKET,
        ),
    ),
)

// Sanity check on the builder that sender calls: packet commands 106/10306 (direct) and 206 (group).
private object TypingPacketBuilderFingerprint : Fingerprint(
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

private fun suppressTextTyping(method: MutableMethod) {
    val instructions = method.implementation!!.instructions.toList()
    // Success result `new Result.Success(Unit)`: new-instance, sget-object <singleton>, invoke-direct <init>(Object)V
    val successIndex = instructions.indices.single { index ->
        index + 2 < instructions.size &&
            instructions[index].opcode == Opcode.NEW_INSTANCE &&
            instructions[index + 1].opcode == Opcode.SGET_OBJECT &&
            instructions[index + 2].opcode == Opcode.INVOKE_DIRECT &&
            ((instructions[index + 1] as ReferenceInstruction).reference as FieldReference).let {
                it.type == it.definingClass
            } &&
            ((instructions[index + 2] as ReferenceInstruction).reference as MethodReference).let {
                it.parameterTypes == listOf("Ljava/lang/Object;") &&
                    it.definingClass == ((instructions[index] as ReferenceInstruction).reference as TypeReference).type
            }
    }
    val resultType = ((instructions[successIndex] as ReferenceInstruction).reference as TypeReference).type
    val unitField = (instructions[successIndex + 1] as ReferenceInstruction).reference as FieldReference
    val first = instructions.first()
    check(method.implementation!!.registerCount >= 8)
    // Fresh calls only: the coroutine resume path re-enters with p1 == null and p2 == 0.
    method.addInstructionsWithLabels(0, """
        if-nez p2, :nezumi_send_typing
        if-eqz p1, :nezumi_send_typing
        invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
        move-result-object v0
        invoke-static {v0}, $CHAT_OPTIONS->isTypingHidden(Landroid/content/Context;)Z
        move-result v0
        if-eqz v0, :nezumi_send_typing
        new-instance v0, $resultType
        sget-object v1, ${unitField.definingClass}->${unitField.name}:${unitField.type}
        invoke-direct {v0, v1}, $resultType-><init>(Ljava/lang/Object;)V
        return-object v0
    """.trimIndent(), ExternalLabel("nezumi_send_typing", first))
}

@Suppress("unused")
val hideTextTypingPatch = patch(
    name = "Hide text typing",
    description = "Hides your typing indicator in direct and group chats.",
    default = true,
) {
    category("Privacy & security")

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
        check(TypingPacketBuilderFingerprint.matchAll(1..1).size == 1)
        check(TextTypingSenderFingerprint.matchAll(1..1).size == 1)
        suppressTextTyping(TextTypingSenderFingerprint.method)
        registerHooks(PatchId.HIDE_TEXT_TYPING, TextTypingSenderFingerprint.method)
        attachNezumiSettings("attachTyping")
    }
}