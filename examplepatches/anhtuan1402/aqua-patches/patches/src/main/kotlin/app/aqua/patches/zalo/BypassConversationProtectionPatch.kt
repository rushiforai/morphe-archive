package app.aqua.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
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
        checkCast(BLOCK_SHARING_STATE),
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

@Suppress("unused")
val bypassConversationProtectionPatch = patch(
    name = "Bypass conversation protection",
    description = "Unblock screenshots, screen recording, forwarding, copying and saving media in protected conversations when enabled in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(ConversationProtectedFingerprint.matchAll(1..1).size == 1)
        check(ConversationProtectedFlowFingerprint.matchAll(1..1).size == 1)

        val protectedMethod = ConversationProtectedFingerprint.method
        check(protectedMethod.implementation!!.registerCount >= 1)
        val protectedFirst = protectedMethod.implementation!!.instructions.first()
        protectedMethod.addInstructions(
            0,
            """
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0}, $CHAT_OPTIONS->isConversationProtectionBypassed(Landroid/content/Context;)Z
                move-result v0
                if-eqz v0, :aqua_original_protection
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("aqua_original_protection", protectedFirst),
        )

        val flowMethod = ConversationProtectedFlowFingerprint.method
        check(flowMethod.implementation!!.registerCount >= 2)
        val flowFirst = flowMethod.implementation!!.instructions.first()
        flowMethod.addInstructions(
            0,
            """
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v0
                invoke-static {v0}, $CHAT_OPTIONS->isConversationProtectionBypassed(Landroid/content/Context;)Z
                move-result v0
                if-eqz v0, :aqua_original_protection_flow
                new-instance v0, Lkotlinx/coroutines/flow/FlowKt__BuildersKt${'$'}flowOf${'$'}${'$'}inlined${'$'}unsafeFlow${'$'}2;
                sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-direct {v0, v1}, Lkotlinx/coroutines/flow/FlowKt__BuildersKt${'$'}flowOf${'$'}${'$'}inlined${'$'}unsafeFlow${'$'}2;-><init>(Ljava/lang/Object;)V
                return-object v0
            """.trimIndent(),
            ExternalLabel("aqua_original_protection_flow", flowFirst),
        )

        attachAquaSettings("attachConversationProtection")
    }
}
