package app.noam.patches.bump.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/** Bump's renamed ContinuationImpl: any core call's last parameter, as every suspend function is compiled against it. */
internal fun BytecodePatchContext.continuationImpl(): String {
    val someCall = coreCallWrapper("mobile_api_power_action", "CorePowerActionInternal_power_action_session_send")
    return classDefBy(someCall.type).methods.single { it.key() == someCall.key }.parameterTypes.last().toString()
}

/** Bump's renamed kotlin.coroutines.Continuation, what ContinuationImpl's constructor takes. */
internal fun BytecodePatchContext.coroutineContinuation(): String {
    val continuationImpl = continuationImpl()
    return classDefBy(continuationImpl).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 1
    }?.parameterTypes?.single()?.toString() ?: throw PatchException("No ContinuationImpl constructor in $continuationImpl")
}

/** Lets the extension call Bump's suspend functions: Kotlin's renamed pieces for it, and a continuation Bump takes. */
internal val suspendCallsPatch = bytecodePatch {
    execute {
        val continuationImpl = continuationImpl()

        // Kotlin's own pieces, renamed: Continuation, Job() and CoroutineSingletons (whose COROUTINE_SUSPENDED a
        // waiting suspend function returns).
        val continuation = coroutineContinuation()
        // A Job is a context element with a key. JobSupport implements it, and Job() and CompletableDeferred() both make
        // a subclass of that one with no parent; either will do.
        val job = findMethods { _, method, _ ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && classDefByOrNull(method.returnType)?.let { made ->
                val base = made.superclass?.let { classDefByOrNull(it) }
                base != null && base.methods.any { it.name == "getKey" && it.parameterTypes.isEmpty() } &&
                    made.methods.any { it.name == "<init>" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() in base.interfaces }
            } == true
        }.firstOrNull() ?: throw PatchException("No maker of a Job")
        val singletons = findMethods { _, method, code ->
            method.name == "<clinit>" && code.any { it.stringReference == "COROUTINE_SUSPENDED" }
        }.singleOrNull()?.type ?: throw PatchException("No CoroutineSingletons")

        fun String.dotted() = removePrefix("L").removeSuffix(";").replace('/', '.')
        mutableClassDefBy(Constants.BRIDGE).methods.forEach { method ->
            val value = when (method.name) {
                "continuationInterface" -> continuation.dotted()
                "suspendedMarker" -> singletons.dotted()
                else -> return@forEach
            }
            method.replaceInstruction(0, "const-string v0, \"$value\"")
        }

        mutableClassDefBy(Constants.BRIDGE).methods.single { it.name == "job" }.addInstructions(
            0,
            """
                invoke-static { }, ${job.type}->${job.key}
                move-result-object v0
                return-object v0
            """,
        )

        // The continuation handed to them must be Bump's own ContinuationImpl.
        mutableClassDefBy(Constants.SUSPEND).apply {
            setSuperClass(continuationImpl)
            val init = methods.single { it.name == "<init>" }
            val superCall = init.code().indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT && it.methodReference?.name == "<init>" }
            if (superCall < 0) throw PatchException("No super call in ${Constants.SUSPEND}")
            init.replaceInstruction(superCall, "invoke-direct { p0, p1 }, $continuationImpl-><init>($continuation)V")
            init.addInstructions(superCall, "check-cast p1, $continuation")
        }
    }
}
