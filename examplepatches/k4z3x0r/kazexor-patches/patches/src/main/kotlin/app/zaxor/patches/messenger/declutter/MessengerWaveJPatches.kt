/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/MessengerWaveJPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave J: Deep Declutter & KillSwitch Surgeon (4 curated suites covering 19 Hub toggles)

package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureCallButtonsHooked
import app.zaxor.patches.messenger.shared.ensureChatLongPressMenuHooked
import app.zaxor.patches.messenger.shared.ensureSearchSectionsHooked
import app.zaxor.patches.messenger.shared.ensureTitleBarButtonsHooked
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val AVATAR_STICKER_GATES = setOf(
    "com.facebook.messaging.avatar.avatartab.plugins.AvatarAvatartabKillSwitch",
    "com.facebook.stickers.keyboardls.avatartab.plugins.core.KeyboardlsAvatartabCoreKillSwitch",
    "com.facebook.messaging.composer.avatar.plugins.stickersuggestions.StickerSuggestionsKillSwitch",
    "com.facebook.messaging.avatar.socialstickers.plugins.disclaimer.AvatarSocialstickersDisclaimerKillSwitch",
)

private val BUSINESS_REPLY_GATES = setOf(
    "com.facebook.messaging.business.plugins.suggestedreply.SuggestedReplyKillSwitch",
    "com.facebook.messaging.composer.quickreply.plugins.quickreplydataloader.ComposerQuickreplyQuickreplydataloaderKillSwitch",
    "com.facebook.messaging.composer.quickreply.plugins.quickreplyvisibility.ComposerQuickreplyQuickreplyvisibilityKillSwitch",
    "com.facebook.messaging.business.plugins.icebreaker.BusinessIcebreakerKillSwitch",
)

private val BUSINESS_TYPING_GATES = setOf(
    "com.facebook.messaging.business.agent.plugins.biim.BusinessAgentBiimKillSwitch",
    "com.facebook.messaging.business.bmop.plugins.BusinessBmopKillSwitch",
    "com.facebook.messaging.business.plugins.icebreaker.reengagement.BusinessIcebreakerReengagementKillSwitch",
)

private val CHAT_MOMENTS_GATES = setOf(
    "com.facebook.messaging.inbox.jewel.plugins.savedmoment.InboxJewelSavedmomentKillSwitch",
    "com.facebook.messaging.inbox.jewel.plugins.suggestedmoment.InboxJewelSuggestedmomentKillSwitch",
    "com.facebook.messaging.navigation.plugins.momentsfolder.NavigationMomentsfolderKillSwitch",
    "com.facebook.messaging.photobucket.plugins.momentadded.PhotobucketMomentaddedKillSwitch",
)

private val CUSTOMIZE_SHORTCUT_GATES = setOf(
    "com.facebook.messaging.msys.thread.threadcustomization.plugins.MsysThreadThreadcustomizationKillSwitch",
    "com.facebook.messaging.accounttheme.plugins.settings.AccountthemeSettingsKillSwitch",
)

private val EVENT_PROMPT_GATES = setOf(
    "com.facebook.messaging.events.plugins.qp.EventsQpKillSwitch",
    "com.facebook.messaging.events.plugins.reminder.EventsReminderKillSwitch",
    "com.facebook.messaging.events.plugins.threadview.EventsThreadviewKillSwitch",
    "com.facebook.messaging.events.plugins.xma.EventsXmaKillSwitch",
)

private val GAMES_IN_CALLS_GATES = setOf(
    "com.facebook.messaging.games.plugins.composerentrypoint.GamesComposerentrypointKillSwitch",
    "com.facebook.messaging.games.plugins.dailygamechallenge.GamesDailygamechallengeKillSwitch",
    "com.facebook.messaging.games.plugins.horizongamingchallenge.GamesHorizongamingchallengeKillSwitch",
    "com.facebook.messaging.games.plugins.launcher.mobile.GamesLauncherMobileKillSwitch",
    "com.facebook.messaging.games.plugins.threadlist.GamesThreadlistKillSwitch",
)

private val JOINED_COMMUNITIES_GATES = setOf(
    "com.facebook.messaging.communitymessaging.plugins.communitieschatsdrawerfoldersection.CommunitymessagingCommunitieschatsdrawerfoldersectionKillSwitch",
    "com.facebook.messaging.communitymessaging.plugins.folderslist.CommunitymessagingFolderslistKillSwitch",
    "com.facebook.messaging.communitymessaging.plugins.communitynavigation.CommunitymessagingCommunitynavigationKillSwitch",
)

private val YOUR_STORY_SHARE_GATES = setOf(
    "com.facebook.messaging.msys.thread.xma.plugins.storyshare.MsysThreadXmaStoryshareKillSwitch",
    "com.facebook.messaging.publicchats.plugins.sharetostory.PublicchatsSharetostoryKillSwitch",
)

private val QUICKSNAP_SURFACE_GATES = setOf(
    "com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch",
    "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.quicksnapbutton.InboxTabCoreTabtoolbarbuttonQuicksnapbuttonKillSwitch",
    "com.facebook.messaging.closefriendsfeed.plugins.tab.ClosefriendsfeedTabKillSwitch",
    "com.facebook.messaging.inbox.jewel.plugins.quicksnapreaction.InboxJewelQuicksnapreactionKillSwitch",
    "com.facebook.messaging.inbox.jewel.plugins.quicksnapsent.InboxJewelQuicksnapsentKillSwitch",
)

@Suppress("unused")
val x0rBusinessAiClutterSurgeonPatch = bytecodePatch(
    name = "Business & AI chat clutter surgeon",
    description = "Strips 3D Avatar stickers, business quick-reply/typing suggestions, inline event prompts, and mini-games in calls via individual Hub switches. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_AVATAR_STICKERS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_EVENT_PROMPTS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_GAMES_IN_CALLS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_AVATAR_STICKERS, AVATAR_STICKER_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS, BUSINESS_REPLY_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS, BUSINESS_TYPING_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_EVENT_PROMPTS, EVENT_PROMPT_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_GAMES_IN_CALLS, GAMES_IN_CALLS_GATES, required = false)
    }
}

@Suppress("unused")
val x0rInboxMomentsDeclutterSuitePatch = bytecodePatch(
    name = "Inbox & Moments declutter suite",
    description = "Removes Chat Moments cards, joined community folders, recent Reels in Search, recent photo tray cards, Your Story share targets, and Quicksnap surfaces. [Toggle in Settings: Live/Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CHAT_MOMENTS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_JOINED_COMMUNITIES)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_RECENT_REELS_SEARCH)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_RECENT_PHOTO_CARD)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_YOUR_STORY_SHARE)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DISABLE_QUICKSNAP_SURFACES)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_CHAT_MOMENTS, CHAT_MOMENTS_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_JOINED_COMMUNITIES, JOINED_COMMUNITIES_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_YOUR_STORY_SHARE, YOUR_STORY_SHARE_GATES, required = false)
        hookPluginGates(MessengerFeatureId.X0R_DISABLE_QUICKSNAP_SURFACES, QUICKSNAP_SURFACE_GATES, required = false)
        ensureSearchSectionsHooked()
    }
}

@Suppress("unused")
val x0rChatProfileMenuDeclutterSuitePatch = bytecodePatch(
    name = "Chat & Profile menu declutter suite",
    description = "Lets you hide header audio/video call buttons, thread info rows, Customize theme upsells, Mark as read in long-press menus, and noisy Profile drawer rows. [Toggle in Settings: Live/Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CALL_BUTTONS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CHAT_MENU_ITEMS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CUSTOMIZE_SHORTCUTS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_MARK_AS_READ_ACTION)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_PROFILE_MENU_ITEMS)
        if (!ensureCallButtonsHooked()) {
            throw PatchException("Messenger x0rChatProfileMenuDeclutterSuite: Could not locate call button builders")
        }
        hookPluginGates(MessengerFeatureId.X0R_HIDE_CUSTOMIZE_SHORTCUTS, CUSTOMIZE_SHORTCUT_GATES, required = false)
        ensureChatLongPressMenuHooked()
    }
}

@Suppress("unused")
val x0rComposerBlockedPrivacyTidyPatch = bytecodePatch(
    name = "Composer & blocked-list privacy tidy",
    description = "Collapses secondary composer tools into the + drawer, hides the top new-message pencil button, and masks contact avatars on the Blocked Users list. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_COMPOSER_TOOLS_IN_PLUS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_BLOCKED_LIST_AVATARS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_NEW_MESSAGE_BUTTON)
        ensureTitleBarButtonsHooked()
    }
}
