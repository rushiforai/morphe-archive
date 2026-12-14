/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt
// Kotlin / Morphe Patcher / 29 Atomic Clean-Room Instagram Reels, Video & Story Playback patches

package app.zaxor.patches.instagram.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_AUDIO_FOCUS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramSingleReelScrollLockPatch = bytecodePatch(
    name = "Instagram Single-Reel Vertical Scroll Lock",
    description = "Locks vertical Reels scrolling after opening a shared Reel link to eliminate doomscrolling. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SINGLE_REEL_SCROLL_LOCK)
    }
}

@Suppress("unused")
val instagramSessionReelsQuotaLimiterPatch = bytecodePatch(
    name = "Instagram Per-Session Reels Quota Limiter",
    description = "Enforces a configurable maximum Reels count per browsing session. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SESSION_REELS_QUOTA_LIMITER)
    }
}

@Suppress("unused")
val instagramMindfulConsciousGatePatch = bytecodePatch(
    name = "Instagram Mindful 5-Second Conscious Gate",
    description = "Adds a brief mindful breathing pause before entering distracting feeds. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_AUDIO_FOCUS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MINDFUL_CONSCIOUS_GATE)
    }
}

@Suppress("unused")
val instagramDisableFeedVideoAutoplayPatch = bytecodePatch(
    name = "Instagram Disable Feed Video Autoplay",
    description = "Stops videos in Home Feed from playing automatically until tapped. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_FEED_VIDEO_AUTOPLAY)
    }
}

@Suppress("unused")
val instagramTapFeedVideoToPausePatch = bytecodePatch(
    name = "Instagram Tap Feed Video to Pause",
    description = "Makes tapping a feed video pause playback instead of toggling mute. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.TAP_FEED_VIDEO_TO_PAUSE)
    }
}

@Suppress("unused")
val instagramDisableVideoLoopingPatch = bytecodePatch(
    name = "Instagram Disable Automatic Video Looping",
    description = "Stops Reels and feed videos from automatically repeating at the end. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_VIDEO_LOOPING)
    }
}

@Suppress("unused")
val instagramStartFeedVideosSoundPatch = bytecodePatch(
    name = "Instagram Start Feed Videos With Sound",
    description = "Starts feed videos with audio enabled by default. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.START_FEED_VIDEOS_SOUND)
    }
}

@Suppress("unused")
val instagramStartReelsWithSoundPatch = bytecodePatch(
    name = "Instagram Start Reels With Sound",
    description = "Starts Reels playback with sound enabled by default. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.START_REELS_WITH_SOUND)
    }
}

@Suppress("unused")
val instagramStartStoriesWithSoundPatch = bytecodePatch(
    name = "Instagram Start Stories With Sound",
    description = "Starts Stories playback with sound enabled by default. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.START_STORIES_WITH_SOUND)
    }
}

@Suppress("unused")
val instagramHold2xFeedVideoSpeedPatch = bytecodePatch(
    name = "Instagram Press-and-Hold 2x Feed Speed",
    description = "Plays feed videos at 2x speed while holding the screen edge. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HOLD_2X_FEED_VIDEO_SPEED)
    }
}

@Suppress("unused")
val instagramAutoScrollReelsFeedPatch = bytecodePatch(
    name = "Instagram Auto-Scroll Reels Feed",
    description = "Automatically advances to the next Reel once the current clip ends. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AUTOSCROLL_REELS_FEED)
    }
}

@Suppress("unused")
val instagramAutoScrollHomeFeedPatch = bytecodePatch(
    name = "Instagram Auto-Scroll Home Feed",
    description = "Provides hands-free automatic scrolling across the Home Feed. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AUTOSCROLL_HOME_FEED)
    }
}

@Suppress("unused")
val instagramAutoScrollPhotoCarouselsPatch = bytecodePatch(
    name = "Instagram Auto-Scroll Photo Carousels",
    description = "Automatically advances multi-slide Carousel posts at a comfortable pace. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AUTOSCROLL_PHOTO_CAROUSELS)
    }
}

@Suppress("unused")
val instagramFeedVideoScrubSeekbarPatch = bytecodePatch(
    name = "Instagram Feed Video Scrub Seekbar",
    description = "Displays a scrubbable progress seekbar beneath feed videos. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FEED_VIDEO_SCRUB_SEEKBAR)
    }
}

@Suppress("unused")
val instagramStoryPlaybackSeekbarPatch = bytecodePatch(
    name = "Instagram Story Playback Scrub Seekbar",
    description = "Adds interactive timeline scrubbing to video Stories. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_PLAYBACK_SEEKBAR)
    }
}

@Suppress("unused")
val instagramStoryPlaybackSpeedCtrlPatch = bytecodePatch(
    name = "Instagram Story Playback Speed Control",
    description = "Adds playback speed presets directly inside the Story viewer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_PLAYBACK_SPEED_CTRL)
    }
}

@Suppress("unused")
val instagramResumeLongVideoPosPatch = bytecodePatch(
    name = "Instagram Resume Long Video Position",
    description = "Remembers and resumes playback position on long videos. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.RESUME_LONG_VIDEO_POS)
    }
}

@Suppress("unused")
val instagramResumeReelsAfterScrollPatch = bytecodePatch(
    name = "Instagram Resume Reels After Scrolling",
    description = "Resumes interrupted Reels smoothly when returning to the clip. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.RESUME_REELS_AFTER_SCROLL)
    }
}

@Suppress("unused")
val instagramKeepHomeScrollPositionPatch = bytecodePatch(
    name = "Instagram Keep Scroll Position in Home",
    description = "Preserves your exact scroll anchor in Home Feed across tab switches. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_HOME_SCROLL_POSITION)
    }
}

@Suppress("unused")
val instagramRememberReelSpeedPatch = bytecodePatch(
    name = "Instagram Remember Preferred Reel Speed",
    description = "Keeps your chosen Reels playback speed sticky across clips. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REMEMBER_REEL_SPEED)
    }
}

@Suppress("unused")
val instagramSleepScreenWhenPausedPatch = bytecodePatch(
    name = "Instagram Allow Screen Sleep When Paused",
    description = "Allows normal screen timeout whenever Reels or video playback is paused. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SLEEP_SCREEN_WHEN_PAUSED)
    }
}

@Suppress("unused")
val instagramControlMiniReelCommentsPatch = bytecodePatch(
    name = "Instagram Control Mini Reel Above Comments",
    description = "Enables pause and seek controls on the minimized Reel above the comments drawer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CONTROL_MINI_REEL_COMMENTS)
    }
}

@Suppress("unused")
val instagramOpenReelLinksDirectlyPatch = bytecodePatch(
    name = "Instagram Open Reel Links Directly on Reel",
    description = "Opens shared Reel links directly on that exact Reel without feed redirection. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OPEN_REEL_LINKS_DIRECTLY)
    }
}

@Suppress("unused")
val instagramSwipeSavedReelsFeedPatch = bytecodePatch(
    name = "Instagram Swipe Through Saved Reels Feed",
    description = "Enables continuous vertical swiping through saved Reels collections. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SWIPE_SAVED_REELS_FEED)
    }
}

@Suppress("unused")
val instagramShowWatchAgainFeedPatch = bytecodePatch(
    name = "Instagram Show Watch Again in Feed",
    description = "Displays a clean Watch Again button at the end of feed videos. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_WATCH_AGAIN_FEED)
    }
}

@Suppress("unused")
val instagramRevealHiddenStoryMentionsPatch = bytecodePatch(
    name = "Instagram Reveal Hidden Story Mentions",
    description = "Surfaces hidden tagged accounts mentioned inside Stories. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.REVEAL_HIDDEN_STORY_MENTIONS)
    }
}

@Suppress("unused")
val instagramStoryViewerChangeAlertsPatch = bytecodePatch(
    name = "Instagram Story Viewer Change Alerts",
    description = "Tracks new Story viewers locally and surfaces viewer list diffs. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_VIEWER_CHANGE_ALERTS)
    }
}

@Suppress("unused")
val instagramStoryLikeActivityHistoryPatch = bytecodePatch(
    name = "Instagram Story Like Activity History",
    description = "Records local history of accounts that liked your Stories. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_LIKE_ACTIVITY_HISTORY)
    }
}

@Suppress("unused")
val instagramQuickArchiveActiveStoryPatch = bytecodePatch(
    name = "Instagram Quick Archive Active Story",
    description = "Adds a 1-tap shortcut to archive the currently viewed Story. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PLAYBACK)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.QUICK_ARCHIVE_ACTIVE_STORY)
    }
}
