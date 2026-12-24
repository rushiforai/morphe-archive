package app.plexseek.patches.plex.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.plexseek.patches.shared.Constants.COMPATIBILITY_PLEX

private const val EXTENSION_CLASS = "Lapp/plexseek/extension/KeyFix;"

// Names kept by R8: React Native and JNI look these classes up by name.
private const val KEY_HANDLER = "Ltv/plex/video/KeyHandler;"
private const val KEY_HANDLER_CONTROLLER = "Ltv/plex/video/react/KeyHandlerController;"
private const val NITRO_PLAYER = "Lcom/margelo/nitro/plexplayer/PlatformPlayerAdapter;"
private const val PLAYER_NEXT_MODULE = "Ltv/plex/video/next/react/PlayerNextModule;"
private const val KEY_EVENT = "Landroid/view/KeyEvent;"
private const val EMIT = "$KEY_HANDLER->emitOnKeyEvent(Ljava/lang/String;Z)V"
private const val REMOTE_KEY = "Lcom/margelo/nitro/plexinput/RemoteKeysKt;->remoteKey($KEY_EVENT)Ljava/lang/String;"

/**
 * `KeyHandler.emitOnKeyEvent(KeyEvent)`: tells the player's JavaScript about a remote key.
 *
 * ```kotlin
 * fun emitOnKeyEvent(event: KeyEvent) = emitOnKeyEvent(event.remoteKey(), event.action == ACTION_UP)
 * ```
 */
private object EmitOnKeyEventFingerprint : Fingerprint(
    definingClass = KEY_HANDLER,
    name = "emitOnKeyEvent",
    returnType = "V",
    parameters = listOf(KEY_EVENT),
)

/**
 * `KeyHandlerController.onInterceptedKeyDispatched(KeyEvent)`: tells JavaScript about the key and
 * returns whether the player consumes it. It never consumes the select key.
 */
private object OnInterceptedKeyDispatchedFingerprint : Fingerprint(
    definingClass = KEY_HANDLER_CONTROLLER,
    name = "onInterceptedKeyDispatched",
    returnType = "Z",
    parameters = listOf(KEY_EVENT),
)

@Suppress("unused")
val keepPlayingAfterSeekPatch = patch(
    name = "Keep playing after confirming a seek",
    description = "Fixes the new player staying paused after a seek on the seek bar is confirmed with the " +
        "select key: Plex 2026.23.1 confirms the seek when the key goes down, and when it comes up the " +
        "same press is handled once more as a click on play/pause.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLEX)

    extendWith("extensions/plexseek.mpe")

    execute {
        // 1. The select key coming up after it confirmed a seek is not passed on to React Native.
        OnInterceptedKeyDispatchedFingerprint.method.let { dispatched ->
            val implementation = dispatched.implementation!!
            if (implementation.registerCount < 4) {
                throw PatchException("$KEY_HANDLER_CONTROLLER: too few registers in onInterceptedKeyDispatched")
            }

            val returns = implementation.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
            if (returns.isEmpty()) throw PatchException("$KEY_HANDLER_CONTROLLER: onInterceptedKeyDispatched never returns")

            // Later indices first, so earlier ones stay valid. Only the result register is used
            // here: the method overwrites the register holding the event on some paths.
            returns.reversed().forEach { (index, instruction) ->
                val result = (instruction as OneRegisterInstruction).registerA
                dispatched.addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static/range { v$result .. v$result }, $EXTENSION_CLASS->consume(Z)Z
                        move-result v$result
                    """
                )
            }

            // On entry the event is still in p1, and no local holds a value yet.
            dispatched.addInstructions(
                0,
                """
                    invoke-virtual { p1 }, $KEY_EVENT->getKeyCode()I
                    move-result v0
                    invoke-virtual { p1 }, $KEY_EVENT->getAction()I
                    move-result v1
                    invoke-static { v0, v1 }, $EXTENSION_CLASS->begin(II)V
                """
            )
        }

        // 2. Seek commands from JavaScript: the Nitro player object and the React Native module.
        listOf(
            NITRO_PLAYER to listOf("D"),
            PLAYER_NEXT_MODULE to listOf("D", "D"),
        ).forEach { (type, parameters) ->
            mutableClassDefBy(type).methods.singleOrNull {
                it.name == "seek" && it.parameterTypes.map(CharSequence::toString) == parameters
            }?.addInstructions(0, "invoke-static { }, $EXTENSION_CLASS->onSeekCommand()V")
                ?: throw PatchException("$type: seek(${parameters.joinToString("")}) not found")
        }

        // 3. The player's JavaScript hears "up" together with "down" for the confirming keys.
        val method = EmitOnKeyEventFingerprint.method
        // The replacement uses v0, v1, p0 (this) and p1 (the event).
        if (method.implementation!!.registerCount != 4) {
            throw PatchException("$KEY_HANDLER: unexpected register count in emitOnKeyEvent")
        }

        method.removeInstructions(0, method.implementation!!.instructions.size)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $REMOTE_KEY
                move-result-object v0
                invoke-virtual { p1 }, $KEY_EVENT->getAction()I
                move-result v1
                invoke-virtual { p1 }, $KEY_EVENT->getRepeatCount()I
                move-result p1
                invoke-static { v0, v1, p1 }, $EXTENSION_CLASS->keyAction(Ljava/lang/String;II)I
                move-result p1

                # -1: tell nothing. 0: down. 1: up. 2: down, then up.
                if-ltz p1, :done
                const/4 v1, 0x1
                if-eq p1, v1, :send_up
                const/4 v1, 0x0
                invoke-virtual { p0, v0, v1 }, $EMIT
                if-eqz p1, :done
                const/4 v1, 0x1
                :send_up
                invoke-virtual { p0, v0, v1 }, $EMIT
                :done
                return-void
            """
        )
    }
}
