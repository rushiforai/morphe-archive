package io.github.jordanwoodson.patches.twitch.fold

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.localCount
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.thisRegister
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

@Suppress("unused")
val tabletopModePatch = bytecodePatch(
    name = "Tabletop mode",
    description = "Keeps the player above the fold and chat below it on a half-open foldable.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // The extension follows the fold in the main activity's window and finds the theatre's player in it.
        MainScreenCreateFingerprint.twitchMatch("main screen onCreate").method.apply {
            addInstructions(0, invokeStatic("$TWITCH_FOLD->attach(Landroid/app/Activity;)V", thisRegister()))
        }

        // Twitch's screens choose their upright or sideways layout by this helper. In tabletop mode it answers
        // upright, whichever way the half-open device is turned.
        IsPortraitFingerprint.twitchMatch("upright helper").method.apply {
            if (localCount() < 1) throw PatchException("Twitch: the upright helper has no local register")
            addInstructionsWithLabels(
                0,
                """
                    ${invokeStatic("$TWITCH_FOLD->portrait(Landroid/content/Context;)Z", argumentRegister(0, "Landroid/content/Context;"))}
                    move-result v0
                    if-eqz v0, :lurk_real_orientation
                    return v0
                    :lurk_real_orientation
                    nop
                """,
            )
        }

        twitchSettings.add(
            SwitchSetting(
                "tabletop_mode",
                "Tabletop mode",
                "On a foldable that is half open with the fold across the screen, keeps the stream on the upright " +
                    "half and starts chat under the fold. Native player only. Other phones and postures are unchanged.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
