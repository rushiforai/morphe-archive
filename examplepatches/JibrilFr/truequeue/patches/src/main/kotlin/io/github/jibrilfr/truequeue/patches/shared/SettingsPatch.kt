package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode

private const val SETTINGS_SCREEN = "$EXTENSION/settings/SettingsScreen;"

/** Creates the main screen of the settings of Morphe. */
private object MorpheSettingsFingerprint : Fingerprint(
    definingClass = "Lapp/morphe/extension/music/settings/preference/MusicPreferenceFragment;",
    name = "initialize",
    filters = listOf(
        methodCall(name = "initialize", opcode = Opcode.INVOKE_SUPER),
    ),
)

/** Adds the settings to those of Morphe. Without its patches there is no screen for them, and everything is on. */
internal val settingsPatch = patch {
    dependsOn(extensionPatch, textsPatch)

    // Once every patch is applied, since those of Morphe can come after these ones.
    finalize {
        val match = MorpheSettingsFingerprint.matchOrNull() ?: return@finalize
        match.method.addInstructions(
            match.instructionMatches.single().index + 1,
            "invoke-static { p0 }, $SETTINGS_SCREEN->add(Landroid/preference/PreferenceFragment;)V",
        )
    }
}

/** Shows the setting of a feature. Call it from the patch of the feature. */
internal fun showSetting(method: String) =
    Fingerprint(definingClass = SETTINGS_SCREEN, name = method).method.returnEarly(true)
