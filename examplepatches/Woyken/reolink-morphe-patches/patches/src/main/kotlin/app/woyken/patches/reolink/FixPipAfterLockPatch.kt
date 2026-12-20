package app.woyken.patches.reolink

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PIP_ACTIVITY = "Lcom/android/bc/PlayerPictureInPictureActivity;"
private const val PIP_RECEIVER = "Lcom/android/bc/PlayerPictureInPictureActivity\$2;"

/**
 * The PiP activity deliberately tears its stream down on ACTION_SCREEN_OFF and
 * clears `mIsNeedToGoPreview` in onStop(). After a manual lock/unlock that
 * leaves the floating window frozen, and tapping expand finishes the activity
 * instead of returning to the player.
 *
 * Two minimal edits:
 *  - leave the stream alone when the screen turns off (the activity's own
 *    onStart() reopens it on unlock);
 *  - keep `mIsNeedToGoPreview` true in onStop(), so the existing expand path
 *    calls gotoPlayerActivity() rather than finish().
 */
@Suppress("unused")
val fixPipAfterLock = bytecodePatch(
    name = "Fix PiP after lock",
    description = "Keeps the PiP stream alive when the screen is locked and makes the expand button " +
        "reopen the live player after unlocking, instead of dismissing the window.",
    default = true,
) {
    compatibleWith(REOLINK)

    execute {
        val receiver = mutableClassDefBy(PIP_RECEIVER)
        val onReceive = receiver.methods.single { method ->
            method.name == "onReceive" && method.parameterTypes.size == 2
        }
        val receiveInstructions = onReceive.implementation!!.instructions.toList()
        val closeIndex = receiveInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ref?.name?.contains("closeCurrentChannel") == true
        }
        check(closeIndex >= 0) { "screen-off closeCurrentChannel call not found" }
        // The synthetic bridge has no return value; a nop leaves the branch
        // intact and lets the activity keep its observer/stream until onStop.
        onReceive.replaceInstruction(closeIndex, "nop")

        val activity = mutableClassDefBy(PIP_ACTIVITY)
        val onStop = activity.methods.single { method ->
            method.name == "onStop" && method.returnType == "V"
        }
        val stopInstructions = onStop.implementation!!.instructions.toList()
        val flagIndex = stopInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT_BOOLEAN && ref?.name == "mIsNeedToGoPreview"
        }
        check(flagIndex >= 0) { "mIsNeedToGoPreview write not found in onStop" }
        val write = stopInstructions[flagIndex] as TwoRegisterInstruction
        onStop.addInstructions(flagIndex, "const/4 v${write.registerA}, 0x1")
    }
}
