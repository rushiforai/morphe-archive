package io.github.electroheavenvn.patches.zalo

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import io.github.electroheavenvn.patches.zalo.Constants.COMPATIBILITY_ZALO

/** Flips one boolean stub in ehvn.MorphePatchFeatures from false to true. */
internal fun markFeature(methodName: String) {
    mutableClassDefBy("Lehvn/MorphePatchFeatures;").methods.single {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }.returnEarly(true)
}

/**
 * A \[dummy\] patch that only records a ZaloXposed feature selection at build time.
 */
internal fun featurePatch(
    name: String,
    description: String,
    methodName: String,
) = patch(
    name = name,
    description = description,
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)
    extendWith("extensions/extension.mpe")
    execute {
        markFeature(methodName)
    }
}

// Name and description of most of the following patches are intentionally set
// to the same as other patches to boost the rank in the Morphe Community Patches page.

@Suppress("unused")
val chatHeadsPatch = featurePatch(
    name = "Chat heads instead of Android bubbles",
    description = "Mini Chat chat-head mode instead of Android bubbles.",
    methodName = "enableChatHead",
)

@Suppress("unused")
val disappearingTtlPatch = featurePatch(
    name = "Custom disappearing TTL",
    description = "Override the disappearing-message timer.",
    methodName = "enableTTLOverride",
)

@Suppress("unused")
val antiRecallPatch = featurePatch(
    name = "Keep recalled messages",
    description = "Prevent incoming messages from being recalled.",
    methodName = "enableAntiRecall",
)

@Suppress("unused")
val antiDeletePatch = featurePatch(
    name = "Keep deleted messages",
    description = "Prevent incoming messages from being deleted.",
    methodName = "enableAntiDelete",
)

@Suppress("unused")
val shareHiddenStickerPacksPatch = featurePatch(
    name = "Share hidden sticker packs",
    description = "Allow sharing sticker packs hidden by Zalo.",
    methodName = "allowShareHiddenStickerPack",
)

@Suppress("unused")
val disableChatEffectsPatch = featurePatch(
    name = "Disable chat effects",
    description = "Hide fullscreen chat effects.",
    methodName = "disableFullscreenEffects",
)

@Suppress("unused")
val originalQualityPatch = featurePatch(
    name = "Send photos in original quality",
    description = "Send photos in original quality by default.",
    methodName = "isOriginalQualityDefault",
)

@Suppress("unused")
val silentTypingPatch = featurePatch(
    name = "Hide text typing",
    description = "Suppress outbound typing status.",
    methodName = "enableSilentTyping",
)

@Suppress("unused")
val blockSendSeenPatch = featurePatch(
    name = "Hide read receipts",
    description = "Suppress outbound seen status.",
    methodName = "blockSendSeen",
)

@Suppress("unused")
val hideMediaBoxPatch = featurePatch(
    name = "Hide Media Box in Messages",
    description = "Hide the Media Box in Messages.",
    methodName = "hideMediaBox",
)

@Suppress("unused")
val hideBusinessBoxPatch = featurePatch(
    name = "Hide Business Box in Messages",
    description = "Hide the Business Box in Messages.",
    methodName = "hideBizBox",
)

@Suppress("unused")
val blockAdsTrackingPatch = featurePatch(
    name = "Block ads & tracking",
    description = "Block/hide ads and limit tracking.",
    methodName = "isBlockAdsAndTracking",
)

@Suppress("unused")
val customBackgroundPatch = featurePatch(
    name = "Custom background",
    description = "Use a custom background image.",
    methodName = "enableCustomBackground",
)

@Suppress("unused")
val extendedConverMenuPatch = featurePatch(
    name = "Extend conversation menu",
    description = "Allows extending conversation menu: grid menu, group right menu, and group settings menu.",
    methodName = "enableExtendedConversationMenu",
)

@Suppress("unused")
val customizeBottomRowPatch = featurePatch(
    name = "Customize navigation tabs",
    description = "Customize the bottom navigation row.",
    methodName = "enableBottomRowCustomization",
)

@Suppress("unused")
val customRingtonePatch = featurePatch(
    name = "Custom sounds",
    description = "Use a custom call ringtone.",
    methodName = "enableCustomRingtone",
)

@Suppress("unused")
val unlockZCloudPatch = featurePatch(
    name = "Unlock ZCloud",
    description = "Unlock ZCloud features. Does not increase My Documents capacity (server side checks).",
    methodName = "unlockZCloud",
)

@Suppress("unused")
val unlockZStylePatch = featurePatch(
    name = "Unlock zStyle",
    description = "Unlock ZStyle features. Does not unlock the profile customization feature exclusive to ZStyle (server side checks).",
    methodName = "unlockZStyle",
)

@Suppress("unused")
val fakeGroupRolePatch = featurePatch(
    name = "Fake group role",
    description = "Fake my role in groups (client side only).",
    methodName = "enableFakeGroupRole",
)

@Suppress("unused")
val restoreProfileMusicPatch = featurePatch(
    name = "Restore profile music",
    description = "Restore the old ZingMP3 music on the profile page, replace the ZStyle options.",
    methodName = "restoreProfileMusic",
)

@Suppress("unused")
val restoreGoogleDriveBackupPatch = featurePatch(
    name = "Restore Google Drive backup",
    description = "Restore Google Drive backup support.",
    methodName = "restoreGoogleDriveBackup",
)

@Suppress("unused")
val customThemePatch = featurePatch(
    name = "Custom theme",
    description = "Enable custom theme support. Exclusive to EHVN Patches/ZaloXposed.",
    methodName = "enableCustomTheme",
)