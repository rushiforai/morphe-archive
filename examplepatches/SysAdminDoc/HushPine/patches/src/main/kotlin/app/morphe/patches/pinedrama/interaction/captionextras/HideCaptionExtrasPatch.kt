/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.captionextras

import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction

@Suppress("unused")
val hideCaptionExtrasPatch = bytecodePatch(
    name = "Hide caption extras",
    description = "Turns the words PineDrama marks for a search in a caption back into plain text, and " +
        "can leave out the hashtags and the See translation link, on videos and photo posts. All " +
        "three switches start off in HushPine settings > Feed screen.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val finish = CaptionFinishFingerprint.method
        // Everything is found before anything is written: the patcher keeps a failed patch's writes.
        finish.plainCaptionCheck()
        val dropHashtags = resolveCaptionHashtags(finish)
        val dropTranslateLink = resolveCaptionTranslateLink()

        finish.keepCaptionWordsPlain()
        dropHashtags()
        dropTranslateLink()
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableHideCaptionExtras()V",
        )
    }
}
