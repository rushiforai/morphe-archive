package app.lowmist.patches.telegramx.misc.tdlib

import app.lowmist.patches.telegramx.misc.extension.sharedExtensionPatch
import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Lets an extension class read and change the requests, results and updates of TDLib.
 * Call this from the execute block of a patch that depends on [tdlibHookPatch].
 *
 * @param extensionClass A class with an empty constructor that implements TdlibInterceptor.
 */
internal fun addTdlibInterceptor(extensionClass: String) {
    AddInterceptorsExtensionFingerprint.method.apply {
        addInstructions(
            // Before the return, so interceptors are in the order the patches are applied.
            instructions.lastIndex,
            """
                new-instance t0, $extensionClass
                invoke-direct { t0 }, $extensionClass-><init>()V
                invoke-interface { p0, t0 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
            """
        )
    }
}

/**
 * Puts TdlibHook.java between the app and TDLib.
 *
 * Telegram X is obfuscated, but TDLib is not. Everything the app knows of Telegram comes from TDLib, so most patches
 * only need to change that and no code of the app. It also makes them much less likely to break with an app update.
 */
internal val tdlibHookPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        fun InstructionMatch.replaceCall(caller: MutableMethod, extensionMethod: String) {
            // The extension calls the native method.
            getMethodCalled().apply {
                setAccessFlags((accessFlags and AccessFlags.PRIVATE.value.inv()) or AccessFlags.PUBLIC.value)
            }

            val registers = instruction.registersUsed
            val extensionCall = methodReference.toString().replaceBefore("(", "$TDLIB_EXTENSION_CLASS->$extensionMethod")
            caller.replaceInstruction(
                index,
                if (registers.any { it > 15 } || registers.size > 5) {
                    "invoke-static/range { v${registers.first()} .. v${registers.last()} }, $extensionCall"
                } else {
                    "invoke-static { ${registers.joinToString { "v$it" }} }, $extensionCall"
                }
            )
        }

        ReceiveFingerprint.apply {
            instructionMatches.single().replaceCall(method, "receive")
        }
        SendFingerprint.apply {
            instructionMatches.single().replaceCall(method, "send")
        }
    }
}
