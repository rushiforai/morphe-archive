package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val BLOCK_SHARING_STATE = "Lcom/zing/zalo/comm/privacy/data/model/BlockSharingState;"

private object ConversationProtectedFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/ConcurrentHashMap;", name = "get"),
        methodCall(definingClass = "Lkotlinx/coroutines/flow/MutableStateFlow;", name = "getValue"),
        methodCall(definingClass = BLOCK_SHARING_STATE, name = "a", returnType = "Z"),
    ),
)

private object ConversationProtectedFlowFingerprint : Fingerprint(
    returnType = "Lkotlinx/coroutines/flow/Flow;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Ljava/lang/Boolean;", name = "FALSE"),
        methodCall(definingClass = "Ljava/util/concurrent/ConcurrentHashMap;", name = "computeIfAbsent"),
        methodCall(definingClass = "Lkotlinx/coroutines/flow/FlowKt;", name = "o"),
    ),
)

// Centralized FLAG_SECURE (0x2000 = 8192) controller (plt.a(Z)V) used by protected chats,
// FeedImageViewer, media viewers, and ChatHeadManager HostFrameLayout windows.
private object GlobalFlagSecureFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z"),
    filters = listOf(
        literal(8192),
        string("ChatHeadManager"),
        methodCall(definingClass = "Landroid/view/Window;", name = "addFlags"),
        methodCall(definingClass = "Landroid/view/Window;", name = "clearFlags"),
    ),
)

@Suppress("unused")
val bypassConversationProtectionPatch = patch(
    name = "Bypass conversation protection",
    description = "Unblock screenshots, screen recording, forwarding, copying and saving media in protected conversations when enabled in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.BYPASS_CONVERSATION_PROTECTION)
        check(ConversationProtectedFingerprint.matchAll(1..1).size == 1)
        check(ConversationProtectedFlowFingerprint.matchAll(1..1).size == 1)
        check(GlobalFlagSecureFingerprint.matchAll(1..1).size == 1)

        val protectedMethod = ConversationProtectedFingerprint.method
        check(protectedMethod.implementation!!.registerCount >= 1)
        val protectedFirst = protectedMethod.implementation!!.instructions.first()
        protectedMethod.addInstructionsWithLabels(0, """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $CHAT_OPTIONS->isConversationProtectionBypassed(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :zaxor_original_protection
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("zaxor_original_protection", protectedFirst))

        val flowMethod = ConversationProtectedFlowFingerprint.method
        check(flowMethod.implementation!!.registerCount >= 2)
        val flowFirst = flowMethod.implementation!!.instructions.first()
        flowMethod.addInstructionsWithLabels(0, """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $CHAT_OPTIONS->isConversationProtectionBypassed(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :zaxor_original_protection_flow
            new-instance v0, Lkotlinx/coroutines/flow/FlowKt__BuildersKt${'$'}flowOf${'$'}${'$'}inlined${'$'}unsafeFlow${'$'}2;
            sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-direct {v0, v1}, Lkotlinx/coroutines/flow/FlowKt__BuildersKt${'$'}flowOf${'$'}${'$'}inlined${'$'}unsafeFlow${'$'}2;-><init>(Ljava/lang/Object;)V
            return-object v0
        """.trimIndent(), ExternalLabel("zaxor_original_protection_flow", flowFirst))

        val secureMethod = GlobalFlagSecureFingerprint.method
        check(secureMethod.implementation!!.registerCount >= 3)
        val secureFirst = secureMethod.implementation!!.instructions.first()
        secureMethod.addInstructionsWithLabels(0, """
            if-eqz p1, :zaxor_allow_flag_secure_change
            invoke-static {}, $CHAT_OPTIONS->isGlobalFlagSecureBypassed()Z
            move-result v0
            if-eqz v0, :zaxor_allow_flag_secure_change
            const/4 p1, 0x0
        """.trimIndent(), ExternalLabel("zaxor_allow_flag_secure_change", secureFirst))

        registerHooks(PatchId.BYPASS_CONVERSATION_PROTECTION, protectedMethod, flowMethod, secureMethod)
        attachZaxorSettings("attachConversationProtection")
    }
}
