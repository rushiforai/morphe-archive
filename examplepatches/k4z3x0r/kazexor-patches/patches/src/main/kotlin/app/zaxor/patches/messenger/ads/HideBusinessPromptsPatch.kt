// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HideBusinessPromptsPatch.kt
package app.zaxor.patches.messenger.ads

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideAdContextBannerPatch = bytecodePatch(
    name = "Hide ad context banner",
    description = "Hides click-to-message ad context banners inside business conversations. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_AD_CONTEXT_BANNER)
        hookPluginGates(
            MessengerFeatureId.HIDE_AD_CONTEXT_BANNER,
            setOf("com.facebook.messaging.nativepagereply.plugins.adscontextprovider.threadviewbanner.CTMAdsThreadViewBannerImplementation"),
            required = true,
        )
    }
}

@Suppress("unused")
val hideSuggestedRepliesPatch = bytecodePatch(
    name = "Hide business suggested replies",
    description = "Hides automatic business suggested reply chips inside chats. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_SUGGESTED_REPLIES)
        hookPluginGates(
            MessengerFeatureId.HIDE_SUGGESTED_REPLIES,
            setOf("com.facebook.messaging.business.plugins.suggestedreply.SuggestedReplyKillSwitch"),
            required = true,
        )
    }
}

@Suppress("unused")
val hideBusinessSuggestionsPatch = bytecodePatch(
    name = "Hide business typing suggestions",
    description = "Hides business suggest-as-you-type prompts in message composers. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_BUSINESS_SUGGESTIONS)
        hookPluginGates(
            MessengerFeatureId.HIDE_BUSINESS_SUGGESTIONS,
            setOf("com.facebook.messaging.business.plugins.suggestasyoutype.SAYTKillSwitch"),
            required = true,
        )
    }
}
