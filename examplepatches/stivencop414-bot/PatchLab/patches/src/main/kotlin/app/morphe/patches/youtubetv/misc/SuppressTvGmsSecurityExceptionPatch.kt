package app.morphe.patches.youtubetv.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.localRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SECURITY_EXCEPTION_TYPE = "Ljava/lang/SecurityException;"
private const val REMOTE_EXCEPTION_TYPE = "Landroid/os/RemoteException;"
private const val RUNTIME_EXCEPTION_TYPE = "Ljava/lang/RuntimeException;"
private const val GMS_SERVICE_BROKER_DESCRIPTOR = "com.google.android.gms.common.internal.IGmsServiceBroker"
private const val GMS_CLIENT_LOG_TAG = "GmsClient"
private const val GMS_GET_SERVICE_FAILED_MESSAGE = "IGmsServiceBroker.getService failed"
private const val SUPPRESSED_LOG_MESSAGE = "$GMS_GET_SERVICE_FAILED_MESSAGE (SecurityException suppressed by PatchLab)"
private const val HANDLER_TYPE = "Landroid/os/Handler;"
private const val POST_INIT_FAIL_LABEL = "patchlab_tv_security_exception_post_init_fail"
private const val RETURN_LABEL = "patchlab_tv_security_exception_return"

private val POST_INIT_HANDLER_PARAMS = listOf(
    "I",
    "Landroid/os/IBinder;",
    "Landroid/os/Bundle;",
    "I",
)

private val LOG_W_THROWABLE_PARAMS = listOf(
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/Throwable;",
)

/**
 * Matches the GmsClient method that requests a service from IGmsServiceBroker and catches
 * SecurityException with a bare rethrow, alongside either GMS's onPostInitHandler(int, IBinder, Bundle, int)
 * failure path or its Handler-message disconnect callback.
 */
internal object TvGmsServiceBrokerSecurityExceptionFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        GMS_SERVICE_BROKER_DESCRIPTOR,
        GMS_CLIENT_LOG_TAG,
        GMS_GET_SERVICE_FAILED_MESSAGE,
    ),
    custom = { method, classDef ->
        val implementation = method.implementation
        implementation != null &&
            implementation.tryBlocks.any { tryBlock ->
                tryBlock.exceptionHandlers.any { it.exceptionType == SECURITY_EXCEPTION_TYPE }
            } &&
            implementation.instructions.zipWithNext().any { (instruction, next) ->
                instruction.opcode == Opcode.MOVE_EXCEPTION && next.opcode == Opcode.THROW
            } &&
            (classDef.findPostInitHandler() != null || classDef.findHandlerMessageSender() != null)
    },
)

private fun Method.isPostInitHandler(): Boolean =
    returnType == "V" && parameterTypes.map { it.toString() } == POST_INIT_HANDLER_PARAMS

private fun ClassDef.findPostInitHandler(): Method? = methods.firstOrNull { it.isPostInitHandler() }

private fun Method.isHandlerMessageSender(): Boolean {
    if (returnType != "V" || parameterTypes.isNotEmpty()) return false
    val body = implementation?.instructions ?: return false
    var sendsMessage = false
    var obtainsThreeIntMessage = false
    for (instruction in body) {
        val reference = instruction.getReference<MethodReference>() ?: continue
        if (reference.definingClass != HANDLER_TYPE) continue
        when (reference.name) {
            "sendMessage" -> sendsMessage = true
            "obtainMessage" -> if (reference.parameterTypes.size == 3) obtainsThreeIntMessage = true
        }
    }
    return sendsMessage && obtainsThreeIntMessage
}

private fun ClassDef.findHandlerMessageSender(): Method? = methods.firstOrNull { it.isHandlerMessageSender() }

private data class PostInitFailureTarget(
    val postLogInstruction: BuilderInstruction,
    val tagRegister: Int,
    val messageRegister: Int,
)

private fun findPostInitFailureTarget(
    definingClass: String,
    methodInstructions: List<BuilderInstruction>,
    siblingHandlerIndices: List<Int>,
): PostInitFailureTarget? {
    for (handlerIdx in siblingHandlerIndices) {
        var cursor = handlerIdx + 1
        if (cursor >= methodInstructions.size) continue

        // Follow a leading trampoline goto (e.g. RuntimeException -> shared RemoteException block).
        val first = methodInstructions[cursor]
        if (first is BuilderOffsetInstruction &&
            (first.opcode == Opcode.GOTO || first.opcode == Opcode.GOTO_16 || first.opcode == Opcode.GOTO_32)
        ) {
            cursor = first.target.location.index
        }

        val logSearchEnd = minOf(cursor + 8, methodInstructions.size)
        var logIdx = -1
        for (i in cursor until logSearchEnd) {
            val ref = methodInstructions[i].getReference<MethodReference>() ?: continue
            if (ref.definingClass == "Landroid/util/Log;" &&
                ref.name == "w" &&
                ref.parameterTypes.map { it.toString() } == LOG_W_THROWABLE_PARAMS &&
                methodInstructions[i] is FiveRegisterInstruction
            ) {
                logIdx = i
                break
            }
        }
        if (logIdx < 0 || logIdx + 1 >= methodInstructions.size) continue

        val postLogIdx = logIdx + 1
        val postInitSearchEnd = minOf(postLogIdx + 12, methodInstructions.size)
        val invokesPostInit = (postLogIdx until postInitSearchEnd).any { i ->
            val ref = methodInstructions[i].getReference<MethodReference>() ?: return@any false
            ref.definingClass == definingClass &&
                ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == POST_INIT_HANDLER_PARAMS
        }
        if (!invokesPostInit) continue

        val logInsn = methodInstructions[logIdx] as FiveRegisterInstruction
        return PostInitFailureTarget(
            postLogInstruction = methodInstructions[postLogIdx],
            tagRegister = logInsn.registerC,
            messageRegister = logInsn.registerD,
        )
    }
    return null
}

@Suppress("unused")
val suppressTvGmsSecurityExceptionPatch = patch(
    name = "Prevent GMS SecurityException crash",
    description = "[Experimental] Replaces the SecurityException rethrow in GmsClient's " +
        "IGmsServiceBroker.getService call with a warning log and GMS's permanent INTERNAL_ERROR " +
        "connection-failure path (avoiding 5-second DeadObjectException reconnect loops on low-RAM TVs; " +
        "falls back to the disconnect callback if needed), so failed GMS package verification on re-signed " +
        "APKs no longer crashes YouTube TV.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtubeTv())

    execute {
        TvGmsServiceBrokerSecurityExceptionFingerprint.methodOrNull?.apply {
            if (AccessFlags.STATIC.isSet(accessFlags)) return@apply
            val locals = localRegisterCount()
            if (locals < 3) return@apply

            val impl = implementation ?: return@apply
            val methodInstructions = impl.instructions.toList()

            val matchingTryBlock = impl.tryBlocks.firstOrNull { tryBlock ->
                tryBlock.exceptionHandlers.any { handler ->
                    val idx = handler.handler.location.index
                    handler.exceptionType == SECURITY_EXCEPTION_TYPE &&
                        idx + 1 < methodInstructions.size &&
                        methodInstructions[idx].opcode == Opcode.MOVE_EXCEPTION &&
                        methodInstructions[idx + 1].opcode == Opcode.THROW
                }
            } ?: return@apply

            val exceptionHandlerIndex = matchingTryBlock.exceptionHandlers
                .first { it.exceptionType == SECURITY_EXCEPTION_TYPE }
                .handler.location.index

            val exceptionRegister = (methodInstructions[exceptionHandlerIndex] as? OneRegisterInstruction)?.registerA
                ?: return@apply
            val throwRegister = (methodInstructions[exceptionHandlerIndex + 1] as? OneRegisterInstruction)?.registerA
                ?: return@apply
            if (exceptionRegister != throwRegister || exceptionRegister >= 16) return@apply

            val throwIndex = exceptionHandlerIndex + 1

            // Primary path: reuse the RemoteException/RuntimeException onPostInitHandler(8, null, null, m.get())
            // block in this method so GmsClient disconnects cleanly with INTERNAL_ERROR instead of triggering a
            // 5-second DeadObjectException reconnect loop. Note that MutableMethodImplementation splits try blocks
            // per handler, so scan across all impl.tryBlocks.
            val siblingFailIndices = impl.tryBlocks
                .asSequence()
                .flatMap { it.exceptionHandlers.asSequence() }
                .filter { it.exceptionType == REMOTE_EXCEPTION_TYPE || it.exceptionType == RUNTIME_EXCEPTION_TYPE }
                .map { it.handler.location.index }
                .distinct()
                .toList()

            val postInitTarget = findPostInitFailureTarget(definingClass, methodInstructions, siblingFailIndices)
            if (postInitTarget != null &&
                postInitTarget.tagRegister < 16 &&
                postInitTarget.messageRegister < 16 &&
                postInitTarget.tagRegister != postInitTarget.messageRegister &&
                postInitTarget.tagRegister != exceptionRegister &&
                postInitTarget.messageRegister != exceptionRegister
            ) {
                replaceInstruction(throwIndex, "const-string v${postInitTarget.tagRegister}, \"$GMS_CLIENT_LOG_TAG\"")
                addInstructionsWithLabels(
                    throwIndex + 1,
                    """
                        const-string v${postInitTarget.messageRegister}, "$SUPPRESSED_LOG_MESSAGE"
                        invoke-static {v${postInitTarget.tagRegister}, v${postInitTarget.messageRegister}, v$exceptionRegister}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
                        goto :$POST_INIT_FAIL_LABEL
                    """.trimIndent(),
                    ExternalLabel(POST_INIT_FAIL_LABEL, postInitTarget.postLogInstruction),
                )
                return@apply
            }

            // Fallback path: pick two free low registers dynamically and call the DeadObjectException disconnect callback
            // via invoke-virtual/range so methods with >= 16 locals (p0 >= v16) always assemble cleanly.
            val freeLowRegs = (0 until minOf(locals, 16)).filter { it != exceptionRegister }
            if (freeLowRegs.size < 2) return@apply
            val tagRegister = freeLowRegs[0]
            val msgRegister = freeLowRegs[1]

            val returnVoidInstruction = methodInstructions.lastOrNull { it.opcode == Opcode.RETURN_VOID } ?: return@apply
            val callbackName = mutableClassDefBy(definingClass).methods
                .firstOrNull { it.isHandlerMessageSender() }?.name
                ?: throw PatchException("No GmsClient failure handler callback found in $definingClass")

            replaceInstruction(throwIndex, "const-string v$tagRegister, \"$GMS_CLIENT_LOG_TAG\"")
            addInstructionsWithLabels(
                throwIndex + 1,
                """
                    const-string v$msgRegister, "$SUPPRESSED_LOG_MESSAGE"
                    invoke-static {v$tagRegister, v$msgRegister, v$exceptionRegister}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
                    invoke-virtual/range {p0 .. p0}, $definingClass->$callbackName()V
                    goto :$RETURN_LABEL
                """.trimIndent(),
                ExternalLabel(RETURN_LABEL, returnVoidInstruction),
            )
        }
    }
}
