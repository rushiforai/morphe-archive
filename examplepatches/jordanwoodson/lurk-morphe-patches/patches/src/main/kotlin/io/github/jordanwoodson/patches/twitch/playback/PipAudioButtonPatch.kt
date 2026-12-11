package io.github.jordanwoodson.patches.twitch.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.thisRegister
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.freeRegister
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val PIP_AUDIO = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchPipAudio;"

/** The button's icon: headphones, white like Twitch's own pause and play. */
private val pipAudioIconPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_TWITCH)
    execute {
        get("res/drawable/lurk_pip_audio.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
                <path android:fillColor="#FFFFFFFF"
                    android:pathData="M12,3a9,9 0,0 0,-9 9v6.5A2.5,2.5 0,0 0,5.5 21H8v-8H5v-1a7,7 0,0 1,14 0v1h-3v8h2.5a2.5,2.5 0,0 0,2.5 -2.5V12a9,9 0,0 0,-9 -9z" />
            </vector>
            """.trimIndent() + "\n",
        )
    }
}

@Suppress("unused")
val pipAudioButtonPatch = bytecodePatch(
    name = "Audio button in picture-in-picture",
    description = "Adds a button to the picture-in-picture window that closes it and keeps the audio playing.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, pipAudioIconPatch)
    execute {
        // The button, after Twitch's own actions and before they are set on the activity.
        val actions = PipActionsFingerprint.twitchMatch("picture-in-picture actions")
        actions.method.apply {
            // The helper keeps the activity it sets the actions on: its only object field.
            val activity = actions.originalClassDef.fields.singleOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("L")
            } ?: throw PatchException("Twitch: the picture-in-picture helper's activity field changed")
            val set = actions.instructionMatches.last().index
            val list = (implementation!!.instructions[set] as FiveRegisterInstruction).registerD
            val self = thisRegister()
            val scratch = freeRegister(set, listOf(list, self), "the picture-in-picture actions")
            requireNotBranchTarget(set, "the picture-in-picture actions")
            addInstructions(set, """
                iget-object v$scratch, v$self, ${activity.definingClass}->${activity.name}:${activity.type}
                ${invokeStatic("$PIP_AUDIO->actions(Ljava/util/List;Landroid/app/Activity;)V", list, scratch)}
            """)
        }

        // The theatre's leave (its activity stopped): not "in picture-in-picture" for the button's leave, so it asks
        // for background audio as it does on Home with picture-in-picture off.
        val left = TheatreLeftFingerprint.twitchMatch("theatre left")
        left.method.apply {
            val read = left.instructionMatches[4].index
            val flag = implementation!!.instructions[read]
            val field = (flag as ReferenceInstruction).reference as FieldReference
            if (field.definingClass != definingClass || field.type != "Z") {
                throw PatchException("Twitch: the theatre's picture-in-picture flag changed")
            }
            val register = (flag as TwoRegisterInstruction).registerA
            requireNotBranchTarget(read + 1, "the theatre's picture-in-picture flag")
            addInstructions(read + 1, """
                ${invokeStatic("$PIP_AUDIO->inPictureInPicture(Z)Z", register)}
                move-result v$register
            """)
        }

        // The window gone: Twitch takes that for its close button and closes the theatre when the app is opened
        // again. Not after the button, so the stream is still there.
        val closed = PipClosedFingerprint.twitchMatch("picture-in-picture closed")
        closed.method.apply {
            val read = closed.instructionMatches[0].index
            val register = (implementation!!.instructions[read] as TwoRegisterInstruction).registerA
            requireNotBranchTarget(read + 1, "the closed picture-in-picture window")
            addInstructions(read + 1, """
                ${invokeStatic("$PIP_AUDIO->closed(Z)Z", register)}
                move-result v$register
            """)
        }

        // Twitch's saved background audio choice, read when the theatre is left and every few seconds during
        // background audio: Always for the button's leave.
        BackgroundAudioSettingFingerprint.twitchMatch("background audio setting").method.apply {
            val instructions = implementation!!.instructions
            val read = instructions.indices.singleOrNull { index ->
                val call = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                call != null && call.name == "getString" &&
                    call.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;")
            } ?: throw PatchException("Twitch: the background audio setting's read changed")
            if (instructions[read + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Twitch: the background audio setting's read changed")
            }
            val saved = (instructions[read + 1] as OneRegisterInstruction).registerA
            requireNotBranchTarget(read + 2, "the background audio setting")
            addInstructions(read + 2, """
                ${invokeStatic("$PIP_AUDIO->backgroundAudioChoice(Ljava/lang/String;)Ljava/lang/String;", saved)}
                move-result-object v$saved
            """)
        }

        twitchSettings.add(SwitchSetting("pip_audio_button", "Audio button in picture-in-picture",
            "Adds a button to the native player's picture-in-picture window that closes it and keeps the audio " +
                "playing.", Section.PLAYBACK, default = false))
    }
}
