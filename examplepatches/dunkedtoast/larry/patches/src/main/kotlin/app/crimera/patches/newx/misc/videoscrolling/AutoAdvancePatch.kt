package app.crimera.patches.newx.misc.videoscrolling

import app.crimera.bytecode.insertHook
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AUTO_ADVANCE = "persistent_video_settings_auto_advance_enabled"

private object VideoSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/x/media/playback/settings/persistent/",
    name = "<init>",
    filters = listOf(string(AUTO_ADVANCE)),
)

@Suppress("unused")
val stopVideoAutoAdvancePatch =
    patch(
        name = "NewX: Stop auto-playing the next video",
        description = "Turns off X's auto-advance by default, so a video that ends does not move on to another one. " +
            "The switch in the video player's menu still works.",
    ) {
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        execute {
            val method = requireExactlyOne("NewX video settings", VideoSettingsFingerprint.scopedMatchAll()).method
            val body = method.instructions.toList()
            val key = body.indexOfFirst { it.getReference<StringReference>()?.string == AUTO_ADVANCE }
            val read = key + 1
            val isRead = body[read].getReference<MethodReference>()?.let {
                it.name == "getBoolean" && it.parameterTypes.joinToString("") == "Ljava/lang/String;Z"
            }
            if (isRead != true) throw PatchException("NewX no longer reads auto-advance with a default")

            // The default shares a register with other constants, so it may only be cleared if nothing reads it later.
            val default = body[read].registersUsed.last()
            val next = body.drop(read + 1).first { default in it.registersUsed }
            val overwritten = (next is NarrowLiteralInstruction || next.getReference<StringReference>() != null) &&
                (next as OneRegisterInstruction).registerA == default
            if (!overwritten) throw PatchException("NewX uses the auto-advance default for something else")

            method.insertHook(index = read, relocateBranchTargets = false) { constInt(default, 0) }
        }
    }
