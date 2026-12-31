package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val CALL_PARAMS = "Ljlf;"
private const val GROUP_CALL_PARAMS = "Lnlf;"
private const val CALL_STRING = "Ljava/lang/String;"
private const val CALL_JSON = "Lorg/json/JSONObject;"
private const val CALL_USE_CASE_BASE = "Lit6;"

private const val SHOULD_BLOCK = "shouldBlock(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z"
private const val SHOULD_BLOCK_GROUP = "shouldBlockGroup(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z"

// klf.a0(Object): UI-side funnel of every 1-1 voice/video call (params jlf). The log string is unique.
private object MakeCallUseCaseFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(checkCast(CALL_PARAMS), string("MakeCall SensitiveData micro now allowed")),
)

// olf.a0(Object): UI-side funnel of every group call start (params nlf). "micro_call_group" also exists in q9t,
// whose method does not cast its argument to nlf.
private object MakeGroupCallUseCaseFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(checkCast(GROUP_CALL_PARAMS), string("micro_call_group")),
)

private fun hasPublicFinalField(type: String, name: String, fieldType: String) =
    mutableClassDefBy(type).fields.any {
        it.name == name && it.type == fieldType && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            AccessFlags.FINAL.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    }

/**
 * Every Zalo class, field and method the extension reflects on (CallConfirm), so a Zalo update fails the patch
 * instead of failing on the user's device.
 */
private fun checkReflectedMembers(call: MutableMethod, group: MutableMethod) {
    // 1-1 params (jlf): a calleeId, b displayName, c avatar, d isVideo, e source, f extraInfo.
    check(hasPublicFinalField(CALL_PARAMS, "a", CALL_STRING)) { "Confirm before calling: jlf.a" }
    check(hasPublicFinalField(CALL_PARAMS, "b", CALL_STRING)) { "Confirm before calling: jlf.b" }
    check(hasPublicFinalField(CALL_PARAMS, "c", CALL_STRING)) { "Confirm before calling: jlf.c" }
    check(hasPublicFinalField(CALL_PARAMS, "d", "Z")) { "Confirm before calling: jlf.d" }
    check(hasPublicFinalField(CALL_PARAMS, "e", "I")) { "Confirm before calling: jlf.e" }
    check(hasPublicFinalField(CALL_PARAMS, "f", CALL_JSON)) { "Confirm before calling: jlf.f" }
    // Group params (nlf): a partners, b groupId, c groupName, d groupAvatar, e source.
    check(hasPublicFinalField(GROUP_CALL_PARAMS, "a", "Ljava/util/ArrayList;")) { "Confirm before calling: nlf.a" }
    check(hasPublicFinalField(GROUP_CALL_PARAMS, "b", "I")) { "Confirm before calling: nlf.b" }
    check(hasPublicFinalField(GROUP_CALL_PARAMS, "c", CALL_STRING)) { "Confirm before calling: nlf.c" }
    check(hasPublicFinalField(GROUP_CALL_PARAMS, "d", CALL_STRING)) { "Confirm before calling: nlf.d" }
    check(hasPublicFinalField(GROUP_CALL_PARAMS, "e", "I")) { "Confirm before calling: nlf.e" }
    // The extension re-invokes <useCase class>.getDeclaredMethod(name, Object) on the hooked method itself.
    check(call.definingClass == "Lklf;") { "Unexpected 1-1 call use case ${call.definingClass}" }
    check(group.definingClass == "Lolf;") { "Unexpected group call use case ${group.definingClass}" }
    listOf(call, group).forEach { method ->
        check(method.name == "a0") { "Confirm before calling: ${method.definingClass}->${method.name} is not a0" }
        check(method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;"))
        check(method.returnType == "V")
        check(mutableClassDefBy(method.definingClass).superclass == CALL_USE_CASE_BASE) {
            "Confirm before calling: ${method.definingClass} no longer extends $CALL_USE_CASE_BASE"
        }
        // Hook needs one free register (v0) and a method entry that nothing jumps to.
        val locals = method.implementation!!.registerCount - 2
        check(locals >= 1) { "Confirm before calling: ${method.definingClass}->${method.name} has no free register" }
    }
}

private fun MutableMethod.hookEntry(extensionMethod: String) {
    addInstructionsWithLabels(0, """
        const-string v0, "$name"
        invoke-static {p0, p1, v0}, $CALL_CONFIRM->$extensionMethod
        move-result v0
        if-eqz v0, :nezumi_call
        return-void
    """.trimIndent(), ExternalLabel("nezumi_call", getInstruction(0)))
}

@Suppress("unused")
val confirmBeforeCallingPatch = patch(
    name = "Confirm before calling",
    description = "Asks for confirmation before starting a voice, video or group call, so a mis-tap does not ring anyone.",
    default = true,
) {
    category("Calls")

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
        registerApplied(PatchId.CONFIRM_BEFORE_CALLING)

        check(MakeCallUseCaseFingerprint.matchAll(1..1).size == 1)
        check(MakeGroupCallUseCaseFingerprint.matchAll(1..1).size == 1)
        val call = MakeCallUseCaseFingerprint.method
        val group = MakeGroupCallUseCaseFingerprint.method
        checkReflectedMembers(call, group)

        // Foreground activity tracking (the dialog needs one), after everything else in attachBaseContext.
        val attach = mainApplicationAttachBaseContext()
        val attachReturn = attach.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(attachReturn > attachBaseContextSuperIndex(attach))
        attach.addInstruction(attachReturn, "invoke-static {p0}, $CALL_CONFIRM->install(Landroid/content/Context;)V")
        registerTouched(PatchId.CONFIRM_BEFORE_CALLING, attach)

        // Method entry: `if (CallConfirm.shouldBlock(this, params, "a0")) return;` The entry is never a branch
        // target (nothing jumps to index 0 of a method), so the check always runs.
        call.hookEntry(SHOULD_BLOCK)
        group.hookEntry(SHOULD_BLOCK_GROUP)

        registerHooks(PatchId.CONFIRM_BEFORE_CALLING, call, group)
        attachNezumiSettings("attachConfirmBeforeCalling")
    }
}
