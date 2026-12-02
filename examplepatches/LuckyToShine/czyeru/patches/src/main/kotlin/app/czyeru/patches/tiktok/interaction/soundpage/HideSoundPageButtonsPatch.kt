/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.interaction.soundpage

import app.morphe.patcher.Fingerprint
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.tiktok.misc.settings.settingsPatch
import app.czyeru.util.addInstruction

private const val SOUND_PAGE_BUTTONS =
    "Lapp/czyeru/extension/tiktok/feed/SoundPageButtons;"

/** The sound page's onResume (from Hushfeed's SoundPageBlockPatch). Its class keeps its name in every build. */
internal object MusicDetailActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/music/ui/MusicDetailActivity;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val hideSoundPageButtonsPatch = bytecodePatch(
    name = "Hide sound page buttons",
    description = "Adds a switch that hides Jam Sound and Use sound at the bottom of a sound's " +
        "page, the one the spinning record on a video opens. Off until you turn it on in " +
        "Hushfeed settings > Feed screen.",
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        // The same front-of-onResume hook as Block sound on sound pages: the buttons are found
        // from a layout listener, so nothing here has to come after TikTok's code.
        MusicDetailActivityOnResumeFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $SOUND_PAGE_BUTTONS->onResume(Landroid/app/Activity;)V",
        )

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableHideSoundPageButtons()V",
        )
    }
}
