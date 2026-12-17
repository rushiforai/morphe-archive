/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt
// Kotlin / Morphe Patcher / 29 Atomic Clean-Room Instagram Feed, Reels Filters, Profile & Gesture patches

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramLaunchOnFollowingFeedPatch = bytecodePatch(
    name = "Instagram Launch Directly on Following Feed",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LAUNCH_ON_FOLLOWING_FEED)
    }
}

@Suppress("unused")
val instagramLaunchOnDmInboxPatch = bytecodePatch(
    name = "Instagram Launch Directly on DM Inbox",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LAUNCH_ON_DM_INBOX)
    }
}

@Suppress("unused")
val instagramFilterReelsCaptionKeywordsPatch = bytecodePatch(
    name = "Instagram Filter Reels by Caption Keywords",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FILTER_REELS_CAPTION_KEYWORDS)
    }
}

@Suppress("unused")
val instagramHideLowViewReelsPatch = bytecodePatch(
    name = "Instagram Hide Low-View Reels",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_LOW_VIEW_REELS)
    }
}

@Suppress("unused")
val instagramHideAlreadyWatchedReelsPatch = bytecodePatch(
    name = "Instagram Hide Already-Watched Reels",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_ALREADY_WATCHED_REELS)
    }
}

@Suppress("unused")
val instagramHideAiLabeledReelsPatch = bytecodePatch(
    name = "Instagram Hide AI-Labeled Reels",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_AI_LABELED_REELS)
    }
}

@Suppress("unused")
val instagramHidePaidPartnershipReelsPatch = bytecodePatch(
    name = "Instagram Hide Paid Partnership Reels",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PAID_PARTNERSHIP_REELS)
    }
}

@Suppress("unused")
val instagramHideLivesInReelsPatch = bytecodePatch(
    name = "Instagram Hide Live Broadcasts in Reels",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_LIVES_IN_REELS)
    }
}

@Suppress("unused")
val instagramHideMadeWithEditsBadgePatch = bytecodePatch(
    name = "Instagram Hide Made-With-Edits Badges",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_MADE_WITH_EDITS_BADGE)
    }
}

@Suppress("unused")
val instagramFilterSpamBotCommentsPatch = bytecodePatch(
    name = "Instagram Filter Spam & Bot Comments",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FILTER_SPAM_BOT_COMMENTS)
    }
}

@Suppress("unused")
val instagramShowExactPostTimePatch = bytecodePatch(
    name = "Instagram Show Exact Post Timestamps",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_EXACT_POST_TIME)
    }
}

@Suppress("unused")
val instagramShowExactReelTimePatch = bytecodePatch(
    name = "Instagram Show Exact Reel Timestamps",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_EXACT_REEL_TIME)
    }
}

@Suppress("unused")
val instagramShowExactStoryTimePatch = bytecodePatch(
    name = "Instagram Show Exact Story Timestamps",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_EXACT_STORY_TIME)
    }
}

@Suppress("unused")
val instagramRevealHiddenLikeCountsPatch = bytecodePatch(
    name = "Instagram Reveal Hidden Like Counts",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REVEAL_HIDDEN_LIKE_COUNTS)
    }
}

@Suppress("unused")
val instagramShowMutualFollowBadgePatch = bytecodePatch(
    name = "Instagram Show Mutual Follow Indicator",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_MUTUAL_FOLLOW_BADGE)
    }
}

@Suppress("unused")
val instagramViewSentFollowRequestsPatch = bytecodePatch(
    name = "Instagram View Sent Follow Requests",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.VIEW_SENT_FOLLOW_REQUESTS)
    }
}

@Suppress("unused")
val instagramJumpProfileGridToDatePatch = bytecodePatch(
    name = "Instagram Jump Profile Grid to Date",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.JUMP_PROFILE_GRID_TO_DATE)
    }
}

@Suppress("unused")
val instagramDisplayProfileAsListPatch = bytecodePatch(
    name = "Instagram Display Profile Posts as List",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISPLAY_PROFILE_AS_LIST)
    }
}

@Suppress("unused")
val instagramAutoExpandLongCaptionsPatch = bytecodePatch(
    name = "Instagram Auto-Expand Long Captions",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AUTO_EXPAND_LONG_CAPTIONS)
    }
}

@Suppress("unused")
val instagramPreservePostCaptionsPatch = bytecodePatch(
    name = "Instagram Preserve Copied Post Captions",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PRESERVE_POST_CAPTIONS)
    }
}

@Suppress("unused")
val instagramInlineCommentSearchPatch = bytecodePatch(
    name = "Instagram Inline Comment Keyword Search",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.INLINE_COMMENT_SEARCH)
    }
}

@Suppress("unused")
val instagramOpenCommentsNoKeyboardPatch = bytecodePatch(
    name = "Instagram Open Comments Without Keyboard",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OPEN_COMMENTS_NO_KEYBOARD)
    }
}

@Suppress("unused")
val instagramPreventCommentTapReplyPatch = bytecodePatch(
    name = "Instagram Prevent Reply on Comment Tap",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PREVENT_COMMENT_TAP_REPLY)
    }
}

@Suppress("unused")
val instagramDisableDoubleTapLikePatch = bytecodePatch(
    name = "Instagram Disable Double-Tap Like Gesture",
    description = "Blocks accidental double-tap likes on Feed posts via the Window touch proxy. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_DOUBLETAP_LIKE)
    }
}

@Suppress("unused")
val instagramDisableSwipeToCameraPatch = bytecodePatch(
    name = "Instagram Disable Swipe-to-Camera Gesture",
    description = "Blocks accidental left-edge swipes from launching the Story camera. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_SWIPE_TO_CAMERA)
    }
}

@Suppress("unused")
val instagramDisableTabSwipingPatch = bytecodePatch(
    name = "Instagram Disable Horizontal Tab Swiping",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_TAB_SWIPING)
    }
}

@Suppress("unused")
val instagramSwipeLeftOpenProfilePatch = bytecodePatch(
    name = "Instagram Swipe Left to Open Profile",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SWIPE_LEFT_OPEN_PROFILE)
    }
}

@Suppress("unused")
val instagramConfirmPullToRefreshPatch = bytecodePatch(
    name = "Instagram Confirm Before Pull-to-Refresh",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CONFIRM_PULL_TO_REFRESH)
    }
}

@Suppress("unused")
val instagramSkipSaveCollectionsPickerPatch = bytecodePatch(
    name = "Instagram Skip Save Collections Picker",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SKIP_SAVE_COLLECTIONS_PICKER)
    }
}
