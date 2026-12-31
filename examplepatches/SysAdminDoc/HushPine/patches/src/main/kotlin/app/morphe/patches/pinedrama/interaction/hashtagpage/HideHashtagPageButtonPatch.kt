/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.hashtagpage

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction

internal const val HASHTAG_PAGE_BUTTON = "Lapp/morphe/extension/pinedrama/feed/HashtagPageButton;"
internal const val HASHTAG_PAGE_ACTIVITY = "Lcom/ss/android/ugc/aweme/challenge/ui/ChallengeDetailActivity;"

/** The hashtag page's onResume, which PineDrama keeps by its real name like any activity's. */
internal object HashtagPageResumeFingerprint : Fingerprint(
    definingClass = HASHTAG_PAGE_ACTIVITY,
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Hands the page to the extension first thing in its onResume. The button is found from a layout
 * listener, so the hook goes in front of PineDrama's own code and nothing here has to come after it.
 */
internal fun MutableMethod.hookHashtagPageResume() {
    addInstruction(
        0,
        "invoke-static/range {p0 .. p0}, $HASHTAG_PAGE_BUTTON->onHashtagResume(Landroid/app/Activity;)V",
    )
}

/**
 * The hashtag half of Hushfeed's Hide sound page buttons. PineDrama keeps TikTok's hashtag page
 * (ChallengeDetailActivity) with its camera button, ShootAssem's container, at the bottom. It has
 * no sound page, so the sound page half has nothing to hook here.
 */
@Suppress("unused")
val hideHashtagPageButtonPatch = bytecodePatch(
    name = "Hide hashtag page button",
    description = "Hides the button at the bottom of a hashtag page that opens the camera to post " +
        "a video with that hashtag. Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        HashtagPageResumeFingerprint.method.hookHashtagPageResume()
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableHideHashtagButton()V",
        )
    }
}
