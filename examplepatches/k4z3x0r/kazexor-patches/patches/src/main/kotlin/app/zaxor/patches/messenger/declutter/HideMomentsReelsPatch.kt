// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideMomentsReelsPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideChatMomentsPatch = bytecodePatch(
    name = "Hide Chat Moments",
    description = "Hides the Chat Moments navigation folder from your Messenger sidebar and tabs. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CHAT_MOMENTS)
        hookPluginGates(
            MessengerFeatureId.HIDE_CHAT_MOMENTS,
            setOf("com.facebook.messaging.navigation.plugins.momentsfolder.NavigationMomentsfolderKillSwitch"),
            required = true,
        )
    }
}

@Suppress("unused")
val hideReelsBadgePatch = bytecodePatch(
    name = "Hide Reels badge",
    description = "Hides distracting Reels badges on chat rows and previews. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_REELS_BADGE)
        hookPluginGates(
            MessengerFeatureId.HIDE_REELS_BADGE,
            setOf("com.facebook.messaging.reels.plugins.badge.ReelsBadgeKillSwitch"),
            required = true,
        )
    }
}
