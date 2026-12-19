/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3332
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.misc.medianotification

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.misc.media.MediaSessionSetPlaybackStateFingerprint
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.MEDIA_NOTIFICATION_CONTROLS
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "$PATCHES_PATH/MediaNotificationControlsPatch;"

@Suppress("unused")
val mediaNotificationControlsPatch = bytecodePatch(
    name = MEDIA_NOTIFICATION_CONTROLS.title,
    description = MEDIA_NOTIFICATION_CONTROLS.summary,
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: PLAYER",
                "SETTINGS: MEDIA_NOTIFICATION_CONTROLS"
            ),
            MEDIA_NOTIFICATION_CONTROLS
        )

        hookPlaybackState()

        // Android 12 and lower show the notification actions as the media buttons.
        // Don't add the previous/next actions, otherwise the buttons remain visible but do nothing.
        PlaybackNotificationAddActionFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p3 }, $EXTENSION_CLASS->hideNotificationAction(I)Z
                move-result v0
                if-eqz v0, :add_action
                return-void
                :add_action
                nop
            """
        )

        // Previous and Next can rewind and fast forward instead,
        // using the same seek as the media session rewind and fast forward actions.
        seekInsteadOfSkip(MediaSessionSkipToNextFingerprint, MediaSessionFastForwardFingerprint)
        seekInsteadOfSkip(MediaSessionSkipToPreviousFingerprint, MediaSessionRewindFingerprint)
    }
}

/**
 * Filters the available actions of the playback state before the media session receives it.
 */
context(_: BytecodePatchContext)
private fun hookPlaybackState() = MediaSessionSetPlaybackStateFingerprint.let {
    // Other patches can hook the same call, which shifts its index.
    it.clearMatch()

    it.method.apply {
        val index = it.instructionMatches.first().index
        val register = getInstruction<FiveRegisterInstruction>(index).registerD

        addInstructions(
            index,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->changePlaybackState(Landroid/media/session/PlaybackState;)Landroid/media/session/PlaybackState;
                move-result-object v$register
            """
        )
    }
}

context(_: BytecodePatchContext)
private fun seekInsteadOfSkip(
    skipFingerprint: Fingerprint,
    seekFingerprint: Fingerprint,
) {
    val skipMethod = skipFingerprint.method
    val seekMethod = seekFingerprint.match(skipFingerprint.classDef).originalMethod

    // Newer versions seek in the media session callback as well as in the delegated player callback.
    MediaSessionSeekRelativeFingerprint(skipFingerprint.classDef.superclass!!, seekMethod.name)
        .matchAll()
        .forEach { match ->
            match.method.apply {
                val instructions = implementation!!.instructions
                for (index in instructions.lastIndex - 1 downTo 0) {
                    val amount = instructions[index]
                    if (!isSeekAmount(amount, instructions[index + 1])) continue

                    val register = (amount as OneRegisterInstruction).registerA
                    addInstructions(
                        index + 1,
                        """
                            invoke-static/range { v$register .. v${register + 1} }, $EXTENSION_CLASS->getSeekLength(J)J
                            move-result-wide v$register
                        """
                    )
                }
            }
        }

    skipMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->seekInsteadOfSkip()Z
            move-result v0
            if-eqz v0, :skip
            invoke-virtual { p0 }, $seekMethod
            return-void
            :skip
            nop
        """
    )
}

/**
 * The seek call consumes the constant as its first argument. Flag lookups also load a long but return boolean.
 */
private fun isSeekAmount(amount: Instruction, call: Instruction): Boolean {
    when (amount.opcode) {
        Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16 -> Unit
        else -> return false
    }

    if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false

    val target = (call as ReferenceInstruction).reference as MethodReference
    if (target.returnType != "V" || target.parameterTypes.firstOrNull() != "J") return false

    val register = (amount as OneRegisterInstruction).registerA
    return when (call) {
        is FiveRegisterInstruction -> call.registerD == register && call.registerE == register + 1
        is RegisterRangeInstruction -> call.startRegister + 1 == register
        else -> false
    }
}
