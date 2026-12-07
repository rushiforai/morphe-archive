// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/FixPlayNextOrderPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / FIFO ordering fix for 'Play next' queue insertion
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAY_NEXT_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val fixPlayNextOrderPatch = patch(
    name = "Fix 'Play next' queue order",
    description = "Fixes SoundCloud's 'Play next' insertion order so consecutive taps play in natural FIFO order right after the current track without shifting the playing slot.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FIX_PLAY_NEXT_ORDER)

        val queueManager = "${SC_ROOT}features/playqueue/PlayQueueManager;"
        val queueContext = "${SC_ROOT}foundation/playqueue/PlayQueueContext;"
        val insertAtSig = "$queueManager->n(I[${SC_ROOT}foundation/domain/TrackUrn;Ljava/lang/String;)$queueContext"

        val playNext = exactMethod(
            queueManager,
            name = "p",
            returnType = queueContext,
            parameters = listOf("Ljava/lang/String;", "[${SC_ROOT}foundation/domain/TrackUrn;"),
        )
        val idx = playNext.indexOfFirstOrThrow(what = "PlayQueueManager.n insert call") { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRefOrNull()?.toString() == insertAtSig
        }
        val call = playNext.getInstruction(idx) as FiveRegisterInstruction
        if (call.registerCount != 4 ||
            playNext.getInstruction(idx + 1).opcode != Opcode.MOVE_RESULT_OBJECT ||
            playNext.getInstruction(idx + 2).opcode != Opcode.RETURN_OBJECT
        ) {
            throw PatchException("SoundCloud PlayQueueManager.p insert shape changed")
        }
        val resultReg = (playNext.getInstruction(idx + 1) as OneRegisterInstruction).registerA
        playNext.replaceInstruction(
            idx,
            "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF} }, " +
                "$PLAY_NEXT_CLASS->insert(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;",
        )
        playNext.addInstructions(idx + 2, "check-cast v$resultReg, $queueContext")
    }
}
