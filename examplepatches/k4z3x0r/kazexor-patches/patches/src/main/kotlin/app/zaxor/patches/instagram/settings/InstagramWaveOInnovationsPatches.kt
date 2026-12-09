// patches/src/main/kotlin/app/zaxor/patches/instagram/settings/InstagramWaveOInnovationsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 14 Original Instagram X0R Wave O Innovation patches
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_DM
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_MEDIA
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETTINGS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STORIES
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_SYSTEM_INNOVATIONS_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureMediaBridges
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureTouchDispatchHook
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.ensureWaveOAbrQualityHook
import app.zaxor.patches.instagram.shared.ensureWaveODirectThreadHooks
import app.zaxor.patches.instagram.shared.ensureWaveOFullResPhotoHook
import app.zaxor.patches.instagram.shared.ensureWaveOMediaExtraBridges
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.ensureWaveOStoryLikeHook
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

// ── Innovation #1: Per-Account Workspaces & Profiles ─────────────────────────

@Suppress("unused")
val accountWorkspacesPatch = bytecodePatch(
    name = "Per-account X0R workspaces",
    description = "Detects active Instagram UserSession switches so different accounts (Personal vs Work/Creator) can track isolated X0R workspace profiles. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        // Hook UserSession.<init> taking String userId (first String param) cleanly
        mutableClassDefByOrNull(USER_SESSION)?.methods?.firstOrNull { m ->
            m.name == "<init>" && m.implementation != null &&
                m.parameterTypes.any { it.toString() == "Ljava/lang/String;" }
        }?.let { ctor ->
            val strIdx = ctor.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
            if (strIdx >= 0 && 0 !in ctor.igJumpTargets()) {
                val idReg = ctor.igParamVReg(strIdx)
                ctor.addInstructions(
                    0,
                    "invoke-static/range { v$idReg .. v$idReg }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->onActiveUserSessionChanged(Ljava/lang/String;)V",
                )
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.ACCOUNT_WORKSPACES)
    }
}

// ── Innovation #2: Smart Feed Content-Type Filter Pills ──────────────────────

@Suppress("unused")
val feedTypeFilterPillsPatch = bytecodePatch(
    name = "Smart Feed type filter pills",
    description = "Adds a floating All / Photos / Carousels / Videos quick-filter pill bar over Home so you can browse only photos or carousels on demand. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.FEED_TYPE_FILTER_PILLS)
    }
}

// ── Innovation #3: Scheduled Focus & Quiet Hours Rules ───────────────────────

@Suppress("unused")
val scheduledFocusRulesPatch = bytecodePatch(
    name = "Scheduled Quiet Hours & Focus rules",
    description = "Automatically blocks distracting Reels discovery and Explore feeds during user-configured Quiet Hours (e.g., 23:00–07:00) while keeping DMs open. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureReelsPageFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.SCHEDULED_FOCUS_RULES)
    }
}

// ── Innovation #4: OLED Burn-In HUD Dimmer & Pixel Shift ─────────────────────

@Suppress("unused")
val oledHudGuardPatch = bytecodePatch(
    name = "OLED burn-in HUD guard",
    description = "Subtly dims static bottom navigation bars after idle seconds and restores full brightness instantly on touch to prevent OLED screen burn-in. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        markInstagramFeatureApplied(InstagramFeatureId.OLED_HUD_GUARD)
    }
}

// ── Innovation #5: Carousel Contact-Sheet & Batch MediaStore Save ────────────

@Suppress("unused")
val carouselGridAndBatchSavePatch = bytecodePatch(
    name = "Carousel contact-sheet & batch HD save",
    description = "Provides a carousel slide-overview inspector and one-tap batch MediaStore saving for multi-photo/video album posts. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureWaveOFullResPhotoHook()
        markInstagramFeatureApplied(InstagramFeatureId.CAROUSEL_GRID_AND_BATCH_SAVE)
    }
}

// ── Innovation #6: Reels Edge-Swipe Brightness & Volume Studio ───────────────

@Suppress("unused")
val reelsGestureStudioPatch = bytecodePatch(
    name = "Reels edge-swipe brightness & volume gestures",
    description = "Adds MX-Player-style left-edge vertical swipe for per-window screen brightness and right-edge swipe for media volume during video playback. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.REELS_GESTURE_STUDIO)
    }
}

// ── Innovation #7: Accessibility Alt-Text & AI Description Reader ────────────

@Suppress("unused")
val accessibilityAltTextReaderPatch = bytecodePatch(
    name = "Accessibility Alt-Text reader",
    description = "Reads Instagram's hidden accessibility_caption Pando metadata so you can inspect and copy auto-generated or author-written image descriptions. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.ACCESSIBILITY_ALT_TEXT_READER)
    }
}

// ── Innovation #8: Offline Private Bookmark Vault ────────────────────────────

@Suppress("unused")
val offlineBookmarkVaultPatch = bytecodePatch(
    name = "Offline private bookmark vault",
    description = "Saves post captions, authors, and canonical URLs into a 100% local private vault on your device that stays intact even if the original post is deleted. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.OFFLINE_BOOKMARK_VAULT)
    }
}

// ── Innovation #9: Own Story Like History (Zero-Redex) ───────────────────────

@Suppress("unused")
val ownStoryLikeHistoryPatch = bytecodePatch(
    name = "Own Story like history log",
    description = "Logs your own Story heart taps locally using zero-Redex hooks so you can review Stories you liked even after 24 hours. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOStoryLikeHook()
        markInstagramFeatureApplied(InstagramFeatureId.OWN_STORY_LIKE_HISTORY)
    }
}

// ── Innovation #10: DM Quick-Reply Template Snippets ─────────────────────────

@Suppress("unused")
val dmQuickTemplatesPatch = bytecodePatch(
    name = "DM quick-reply template snippets",
    description = "Stores customizable quick-reply text snippets inside Instagram X0R so you can copy or paste frequent Direct Message replies in one tap. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.DM_QUICK_TEMPLATES)
    }
}

// ── Innovation #11: Storage Breakdown & Selective Cache Cleaner ──────────────

@Suppress("unused")
val storageBreakdownCleanerPatch = bytecodePatch(
    name = "Storage breakdown & selective cleaner",
    description = "Inspects exact MB usage across Video Cache, Image Cache, ExoPlayer buffers, and Temp files so you can purge individual buckets without logging out. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.STORAGE_BREAKDOWN_CLEANER)
    }
}

// ── Innovation #12: Thermal & Battery Saver Media Guard ──────────────────────

@Suppress("unused")
val thermalBatteryMediaGuardPatch = bytecodePatch(
    name = "Thermal & battery saver media guard",
    description = "Monitors Android thermal throttling and Battery Saver state to gracefully step down DASH video ABR bitrate when your phone gets hot or low on battery. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOAbrQualityHook()
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.THERMAL_BATTERY_MEDIA_GUARD)
    }
}

// ── Innovation #13: Caption Entity & Link Extractor ──────────────────────────

@Suppress("unused")
val captionLinkExtractorPatch = bytecodePatch(
    name = "Caption URL, @mention & #hashtag extractor",
    description = "Extracts clickable URLs, @handles, and #tags from non-selectable post captions with tracking parameters cleanly stripped. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.CAPTION_LINK_EXTRACTOR)
    }
}

// ── Innovation #14: Local Hook-Health Diagnostic Dashboard ───────────────────

@Suppress("unused")
val hookHealthTelemetryLocalPatch = bytecodePatch(
    name = "Local hook-health diagnostic dashboard",
    description = "Adds a 100% offline diagnostics card showing applied patches, active toggles, Quiet Hours, Thermal Guard, and Workspace status inside X0R Settings. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HOOK_HEALTH_TELEMETRY_LOCAL)
    }
}

// ── Wave P Fresh Upstream Sync (HushGram Dec 7-8, 2026) & Ergonomics (+8) ────

@Suppress("unused")
val reelsNoLongPressMenuPatch = bytecodePatch(
    name = "No menu on Reels long press",
    description = "Suppresses accidental long-press context menus on Reels while preserving edge-hold 2x playback speed (HushGram #187 upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureTouchDispatchHook()
        markInstagramFeatureApplied(InstagramFeatureId.REELS_NO_LONG_PRESS_MENU)
    }
}

@Suppress("unused")
val reelsStartOnFollowingPatch = bytecodePatch(
    name = "Open Reels tab on Following",
    description = "Prioritizes the Following / Friends Reels feed when switching to the Reels tab instead of algorithmic discovery (HushGram upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureReelsPageFilterHook()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.REELS_START_ON_FOLLOWING)
    }
}

@Suppress("unused")
val reelsDontSuggestAccountPatch = bytecodePatch(
    name = "Dont suggest posts from account in Reel menu",
    description = "Surfaces a quick account mute / dont-suggest action inside the Reels options menu for faster feed hygiene (HushGram upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureReelsPageFilterHook()
        ensureMediaBridges()
        ensureUserBridges()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.REELS_DONT_SUGGEST_ACCOUNT)
    }
}

@Suppress("unused")
val videoEndedReplayButtonPatch = bytecodePatch(
    name = "Replay button over ended video",
    description = "Shows a clean non-intrusive Replay button overlay when Stop video looping halts playback at the end of a Reel or Feed video (HushGram upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureWaveOPlayerHooks()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.VIDEO_ENDED_REPLAY_BUTTON)
    }
}

@Suppress("unused")
val searchDateFilterButtonPatch = bytecodePatch(
    name = "Search results date filter calendar",
    description = "Adds a quick calendar date-range filter trigger on Search results and Profile Reels tabs for jumping directly to historical posts (HushGram upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureParsedFeedItemFilterHook()
        ensureWaveOMediaExtraBridges()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.SEARCH_DATE_FILTER_BUTTON)
    }
}

@Suppress("unused")
val hideRecentStoriesInSearchPatch = bytecodePatch(
    name = "Hide Recent stories row in Search",
    description = "Hides the horizontal Recent story circles header row inside Search before typing while preserving text recent search history (HushGram #1014 upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureParsedFeedItemFilterHook()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_RECENT_STORIES_IN_SEARCH)
    }
}

@Suppress("unused")
val reelAccentCaptionTintPatch = bytecodePatch(
    name = "Accent-tinted Reel username and caption",
    description = "Applies your active Aurora X0R accent color subtly to Reels creator handles and caption highlights for instant legibility (HushGram upstream sync). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.REEL_ACCENT_CAPTION_TINT)
    }
}

@Suppress("unused")
val saveDmChatMediaGuardPatch = bytecodePatch(
    name = "Save non-ephemeral chat photos and videos",
    description = "Enables clean MediaStore saving on regular permanent Direct Message photos and videos while strictly excluding view-once and replay-once disappearing media (HushGram PR #1040). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    execute {
        ensureWaveODirectThreadHooks()
        ensureMediaBridges()
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_DM_CHAT_MEDIA_GUARD)
    }
}
