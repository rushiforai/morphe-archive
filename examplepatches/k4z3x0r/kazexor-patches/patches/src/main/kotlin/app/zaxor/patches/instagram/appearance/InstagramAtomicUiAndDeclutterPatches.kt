/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt
// Kotlin / Morphe Patcher / 29 Atomic Clean-Room Instagram UI, Notes, Stories, Feed & Button Hider patches

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramHideNotesTrayInboxPatch = bytecodePatch(
    name = "Instagram Hide Notes Tray in Inbox",
    description = "Hides the Notes bubble tray at the top of Direct Messages. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_NOTES_TRAY_INBOX)
    }
}

@Suppress("unused")
val instagramHideNotesOnAvatarsPatch = bytecodePatch(
    name = "Instagram Hide Notes on Profile Avatars",
    description = "Hides floating Note bubbles attached to profile pictures. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_NOTES_ON_AVATARS)
    }
}

@Suppress("unused")
val instagramSplitNotesTrayRowsPatch = bytecodePatch(
    name = "Instagram Split Notes Tray Into Rows",
    description = "Separates the Notes row cleanly from the Active Now inbox bar. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SPLIT_NOTES_TRAY_ROWS)
    }
}

@Suppress("unused")
val instagramHideInstantsShelfPatch = bytecodePatch(
    name = "Instagram Hide Instants Shelf",
    description = "Removes the Instants media shelf from your Instagram navigation and inbox. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INSTANTS_SHELF)
    }
}

@Suppress("unused")
val instagramHideHiddenDmRequestsPatch = bytecodePatch(
    name = "Instagram Hide Hidden DM Requests",
    description = "Hides the Hidden Requests entry inside the Direct Messages inbox. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_HIDDEN_DM_REQUESTS)
    }
}

@Suppress("unused")
val instagramHideNewMsgSuggestionsPatch = bytecodePatch(
    name = "Instagram Hide New Message Suggestions",
    description = "Hides the floating New Message button and suggested DM contact cards. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_NEW_MSG_SUGGESTIONS)
    }
}

@Suppress("unused")
val instagramHideStoriesTrayHomePatch = bytecodePatch(
    name = "Instagram Hide Stories Tray on Home",
    description = "Hides the Stories tray across the top of the Home feed. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_STORIES_TRAY_HOME)
    }
}

@Suppress("unused")
val instagramHideHomeFeedPostsPatch = bytecodePatch(
    name = "Instagram Hide Home Feed Posts",
    description = "Hides algorithmic Home feed posts for distraction-free messaging and search. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_HOME_FEED_POSTS)
    }
}

@Suppress("unused")
val instagramHideExploreMediaGridPatch = bytecodePatch(
    name = "Instagram Hide Explore Media Grid",
    description = "Hides the Explore discovery grid while keeping the Search bar functional. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_EXPLORE_MEDIA_GRID)
    }
}

@Suppress("unused")
val instagramHideProfileHighlightsPatch = bytecodePatch(
    name = "Instagram Hide Profile Highlights Tray",
    description = "Hides the Story Highlights tray on user profile screens. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_HIGHLIGHTS)
    }
}

@Suppress("unused")
val instagramHidePostCommentsSectionPatch = bytecodePatch(
    name = "Instagram Hide Post Comments Section",
    description = "Hides the comments preview and comment drawer entry on posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_POST_COMMENTS_SECTION)
    }
}

@Suppress("unused")
val instagramHidePostCaptionsOverlayPatch = bytecodePatch(
    name = "Instagram Hide Post Captions Overlay",
    description = "Hides caption text overlays on Reels and feed posts for clean media viewing. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_POST_CAPTIONS_OVERLAY)
    }
}

@Suppress("unused")
val instagramHideProfileFollowerCountsPatch = bytecodePatch(
    name = "Instagram Hide Profile Follower Counts",
    description = "Hides Followers and Following numeric counters on profile headers. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_FOLLOWER_COUNTS)
    }
}

@Suppress("unused")
val instagramHideProfileBannersTabsPatch = bytecodePatch(
    name = "Instagram Hide Profile Banners & Tabs",
    description = "Hides promotional profile banners and unused secondary profile tabs. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_BANNERS_TABS)
    }
}

@Suppress("unused")
val instagramHideSubtitleUnderNamesPatch = bytecodePatch(
    name = "Instagram Hide Subtitle Line Under Names",
    description = "Hides location, paid-partnership, and secondary subtitle lines under usernames. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SUBTITLE_UNDER_NAMES)
    }
}

@Suppress("unused")
val instagramHideActivityBubblesPatch = bytecodePatch(
    name = "Instagram Hide Floating Activity Bubbles",
    description = "Hides floating friend-activity bubbles overlaid on Reels and posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_ACTIVITY_BUBBLES)
    }
}

@Suppress("unused")
val instagramHideFeedLikeButtonsPatch = bytecodePatch(
    name = "Instagram Hide Feed Like Buttons",
    description = "Hides the heart/like button beneath feed posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FEED_LIKE_BUTTONS)
    }
}

@Suppress("unused")
val instagramHideFeedSaveButtonsPatch = bytecodePatch(
    name = "Instagram Hide Feed Save Buttons",
    description = "Hides the bookmark/save button beneath feed posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FEED_SAVE_BUTTONS)
    }
}

@Suppress("unused")
val instagramHideReelsSaveButtonPatch = bytecodePatch(
    name = "Instagram Hide Reels Save Button",
    description = "Hides the save button inside the Reels action rail. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_SAVE_BUTTON)
    }
}

@Suppress("unused")
val instagramHidePostShareButtonPatch = bytecodePatch(
    name = "Instagram Hide Post Share Button",
    description = "Hides the paper-plane share button on feed posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_POST_SHARE_BUTTON)
    }
}

@Suppress("unused")
val instagramHidePostRepostButtonPatch = bytecodePatch(
    name = "Instagram Hide Post Repost Button",
    description = "Hides the Repost/Reshare action button on posts and Reels. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_POST_REPOST_BUTTON)
    }
}

@Suppress("unused")
val instagramHideSharesheetGroupBtnPatch = bytecodePatch(
    name = "Instagram Hide Group Button on Sharesheet",
    description = "Hides the Create Group shortcut inside the Instagram sharesheet. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SHARESHEET_GROUP_BTN)
    }
}

@Suppress("unused")
val instagramHidePostAudioIconPatch = bytecodePatch(
    name = "Instagram Hide Audio Icon on Posts",
    description = "Hides the floating audio mute/unmute icon overlay on feed posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_POST_AUDIO_ICON)
    }
}

@Suppress("unused")
val instagramHideReels2xPopupPatch = bytecodePatch(
    name = "Instagram Hide Reels 2x Speed Popup",
    description = "Hides the floating 2x speed indicator popup while fast-forwarding Reels. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_2X_POPUP)
    }
}

@Suppress("unused")
val instagramHideCommentGifsEmojiRowPatch = bytecodePatch(
    name = "Instagram Hide Comment GIFs & Emoji Row",
    description = "Hides the quick-emoji bar and GIF attachments inside comment sections. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_COMMENT_GIFS_EMOJI_ROW)
    }
}

@Suppress("unused")
val instagramHideReelsCommentBarPatch = bytecodePatch(
    name = "Instagram Hide Reels Comment Input Bar",
    description = "Hides the bottom comment composer bar and author comment pills on Reels. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_COMMENT_BAR)
    }
}

@Suppress("unused")
val instagramHideStoryReplyComposerPatch = bytecodePatch(
    name = "Instagram Hide Story Reply Composer",
    description = "Hides the Send Message reply box at the bottom of the Story viewer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_STORY_REPLY_COMPOSER)
    }
}

@Suppress("unused")
val instagramHideDmInboxSearchBarPatch = bytecodePatch(
    name = "Instagram Hide DM Inbox Search Bar",
    description = "Hides the top search bar inside the Direct Messages inbox. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_DM_INBOX_SEARCH_BAR)
    }
}
