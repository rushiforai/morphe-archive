package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.requireLocals

/** Asks the extension first at the start of this onAudioFocusChange(int), a method of the app's own focus listener. */
internal fun MutableMethod.askAboutFocusLoss() {
    requireLocals(1)
    val hook = "Lio/github/jordanwoodson/extension/shared/AudioInterruptions;->" +
        "ignore(Landroid/media/AudioManager\$OnAudioFocusChangeListener;I)Z"
    addInstructionsWithLabels(
        0,
        """
            ${invokeStatic(hook, thisRegister(), argumentRegister(0, "I"))}
            move-result v0
            if-eqz v0, :original
            return-void
        """,
        ExternalLabel("original", getInstruction(0)),
    )
}

/** The setting of Audio interruptions in [app], the same in every app. */
internal fun audioInterruptionsSetting(app: String) = ChoiceSetting(
    "audio_focus",
    "Audio interruptions",
    "What $app does when another app plays sound. Calls always pause.",
    Section.PLAYBACK,
    default = "0",
    choices = listOf(
        "Pause ($app's default)" to "0",
        "Keep playing during short sounds" to "1",
        "Keep playing" to "2",
    ),
)
