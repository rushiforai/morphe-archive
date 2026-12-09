// patches/src/main/kotlin/app/zaxor/patches/instagram/reels/InstagramWaveOReelsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 17 Wave O Reels Controls & Content Filter patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.reels

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_PLAYBACK_STORIES_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureReelsFollowButtonFlagHook
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveOMediaExtraBridges
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val PINCH_CLEAR_MODE_FLAG = 0x81057f000a1998L
private val REEL_SEEK_BAR_BOOL_FLAGS = listOf(
    0x8108b1001031dcL,
    0x8108b1001131ddL,
    0x8108b1001431dfL,
)
private const val REEL_SEEK_BAR_MIN_DUR_FLAG = 0x8208b100291340L
private const val DOUBLE_TAP_SKIP_FLAG = 0x8111f1000164e2L
private const val DOUBLE_TAP_SKIP_SEC_FLAG = 0x8411f10002046fL
private const val DOUBLE_TAP_SKIP_EDGE_FLAG = 0x8411f10000046eL
private val REELS_AUTOSCROLL_BOOL_FLAGS = listOf(
    0x8108e8000a32feL,
    0x8108e8000032f9L,
    0x810d7500a24c26L,
)
private const val REELS_AUTOSCROLL_LEAD_MS_FLAG = 0x8208e8000c13c3L
private const val OPEN_REEL_LINKS_DIRECT_FLAG = 0x81033400080c42L

// ── 1. Clean Up Reels Overlay & Pinch Clear Mode ─────────────────────────────

@Suppress("unused")
val cleanUpReelsPatch = bytecodePatch(
    name = "Clean up Reels overlay & pinch clear mode",
    description = "Unlocks pinch-to-clear distraction-free Reels mode and hides Follow button and cluttered overlay chips over Reels videos. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val pinchLoads = igFindFlagLoads("Clean up Reels", PINCH_CLEAR_MODE_FLAG, setOf("Z"), strict = false)
        val answers = pinchLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->cleanUpReelsPinchClearModeFlag(I)Z" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        ensureReelsFollowButtonFlagHook()
        markInstagramFeatureApplied(InstagramFeatureId.CLEAN_UP_REELS)
    }
}

// ── 2. Always Show Reel Seek Bar ─────────────────────────────────────────────

@Suppress("unused")
val reelSeekBarAlwaysPatch = bytecodePatch(
    name = "Always show Reel seek bar",
    description = "Shows the interactive scrubbing bar on every Reel regardless of video length by lifting Instagram's minimum-duration gate. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val boolLoads = REEL_SEEK_BAR_BOOL_FLAGS.flatMap { flag ->
            igFindFlagLoads("Always show Reel seek bar", flag, setOf("Z"), strict = false)
        }
        val minDurLoads = igFindFlagLoads("Always show Reel seek bar", REEL_SEEK_BAR_MIN_DUR_FLAG, setOf("J"), strict = false)
        val answers = boolLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelSeekBarFlag(I)Z" } +
            minDurLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelSeekBarMinDuration(J)J" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.REEL_SEEK_BAR_ALWAYS)
    }
}

// ── 3. Double-Tap Left/Right Edges to Skip Reels ─────────────────────────────

@Suppress("unused")
val doubleTapSkipReelsPatch = bytecodePatch(
    name = "Double-tap edges to skip Reels",
    description = "Enables YouTube-style double-tap left/right edge seeking on Reels with customizable jump seconds and touch zone width. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val answers = mutableListOf<Pair<app.zaxor.patches.instagram.shared.IgFlagLoad, String>>()
        igFindFlagLoads("Double-tap skip Reels", DOUBLE_TAP_SKIP_FLAG, setOf("Z"), strict = false)
            .forEach { answers += it to "$WAVE_O_PLAYBACK_STORIES_CLASS->doubleTapSkipReelsFlag(I)Z" }
        igFindFlagLoads("Double-tap skip Reels", DOUBLE_TAP_SKIP_SEC_FLAG, setOf("F", "D"), strict = false).forEach { load ->
            val hook = if (load.answer == "F") {
                "$WAVE_O_PLAYBACK_STORIES_CLASS->doubleTapSkipSecondsFloat(F)F"
            } else {
                "$WAVE_O_PLAYBACK_STORIES_CLASS->doubleTapSkipSeconds(D)D"
            }
            answers += load to hook
        }
        igFindFlagLoads("Double-tap skip Reels", DOUBLE_TAP_SKIP_EDGE_FLAG, setOf("F", "D"), strict = false).forEach { load ->
            val hook = if (load.answer == "F") {
                "$WAVE_O_PLAYBACK_STORIES_CLASS->doubleTapSkipEdgeFloat(F)F"
            } else {
                "$WAVE_O_PLAYBACK_STORIES_CLASS->doubleTapSkipEdge(D)D"
            }
            answers += load to hook
        }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.DOUBLE_TAP_SKIP_REELS)
    }
}

// ── 4. Reel Tap-to-Pause & Volume Button Behavior ────────────────────────────

@Suppress("unused")
val reelTapAndVolumePatch = bytecodePatch(
    name = "Reel tap-to-pause & volume keys",
    description = "Lets single-tapping a Reel pause/resume cleanly instead of muting, with configurable hardware volume-key behavior. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.REEL_TAP_AND_VOLUME)
    }
}

// ── 5. Keep Reel Playback Speed Across Reels ─────────────────────────────────

@Suppress("unused")
val keepReelSpeedPatch = bytecodePatch(
    name = "Keep Reel playback speed",
    description = "Remembers your chosen 1.25x / 1.5x / 2x playback speed across consecutive Reels instead of resetting to 1x on every swipe. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        // Hook IgVideoPlayerImpl.setPlaybackSpeed(F)V or speed setter on player class
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (!cd.type.contains("IgVideoPlayerImpl")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                if (m.parameterTypes.map(Any::toString) == listOf("F") && m.igLoadsString("setPlaybackSpeed")) {
                    val speedReg = m.igParamVReg(0)
                    if (speedReg <= 15 && 0 !in m.igJumpTargets()) {
                        val mut = mutableClassDefBy(cd.type).methods.single {
                            it.name == m.name && it.returnType == "V" &&
                                it.parameterTypes.map(Any::toString) == listOf("F")
                        }
                        mut.addInstructions(
                            0,
                            """
                                invoke-static { v$speedReg }, $WAVE_O_PLAYBACK_STORIES_CLASS->filterReelSpeedReset(F)F
                                move-result v$speedReg
                                invoke-static { v$speedReg }, $WAVE_O_PLAYBACK_STORIES_CLASS->onReelSpeedSet(F)V
                            """.trimIndent(),
                        )
                    }
                    return@classDefForEach
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_REEL_SPEED)
    }
}

// ── 6. Keep Reels Auto-Scroll On ─────────────────────────────────────────────

@Suppress("unused")
val keepReelsAutoScrollPatch = bytecodePatch(
    name = "Keep Reels auto-scroll enabled",
    description = "Unlocks native Reels auto-scroll on all accounts and keeps it active across app restarts with tunable advance timing. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val boolLoads = REELS_AUTOSCROLL_BOOL_FLAGS.flatMap { flag ->
            igFindFlagLoads("Keep Reels auto-scroll", flag, setOf("Z"), strict = false)
        }
        val leadLoads = igFindFlagLoads("Keep Reels auto-scroll", REELS_AUTOSCROLL_LEAD_MS_FLAG, setOf("J"), strict = false)
        val answers = boolLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->keepReelsAutoScrollFlag(I)Z" } +
            leadLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->keepReelsAutoScrollLeadMs(J)J" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_REELS_AUTO_SCROLL)
    }
}

// ── 7. Control Reel While Comments Are Open ──────────────────────────────────

@Suppress("unused")
val controlReelAboveCommentsPatch = bytecodePatch(
    name = "Control Reel above comments sheet",
    description = "Allows tapping and scrubbing the playing Reel directly above the half-height Comments sheet without closing comments. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.CONTROL_REEL_ABOVE_COMMENTS)
    }
}

// ── 8. Show Exact Reel Timestamps ────────────────────────────────────────────

@Suppress("unused")
val showReelExactTimePatch = bytecodePatch(
    name = "Show exact Reel timestamps",
    description = "Reads the real Media taken_at Pando field to display exact Reel upload dates and times. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_REEL_EXACT_TIME)
    }
}

// ── 9. Filter Reels & Posts by Caption Keywords ──────────────────────────────

@Suppress("unused")
val filterByCaptionWordsPatch = bytecodePatch(
    name = "Filter posts & Reels by keywords",
    description = "Silently filters out feed posts and Reels whose captions or alt-text match your custom muted keyword blocklist. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOMediaExtraBridges()
        ensureParsedFeedItemFilterHook()
        ensureReelsPageFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.FILTER_BY_CAPTION_WORDS)
    }
}

// ── 10. Filter Reels by Views & Duration Metrics ─────────────────────────────

@Suppress("unused")
val filterReelsByMetricsPatch = bytecodePatch(
    name = "Filter Reels by view count & duration",
    description = "Filters algorithmic Reels by minimum play count and maximum duration using zero-reflection Pando bridges. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOMediaExtraBridges()
        ensureReelsPageFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.FILTER_REELS_BY_METRICS)
    }
}

// ── 11. Hide Live Streams in Reels ───────────────────────────────────────────

@Suppress("unused")
val hideLiveReelsPatch = bytecodePatch(
    name = "Hide Live broadcasts in Reels",
    description = "Strips unsolicited live broadcast preview cards out of your algorithmic Reels feed. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureReelsPageFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_LIVE_REELS)
    }
}

// ── 12. Hide Reels Suggestions & Catch-Up Cards ──────────────────────────────

@Suppress("unused")
val hideReelsSuggestionsPatch = bytecodePatch(
    name = "Hide Reels suggested cards & catch-up",
    description = "Removes suggested creators, friend-activity cards, and Threads/Stories promo cards inserted between Reels. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureReelsPageFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_SUGGESTIONS)
    }
}

// ── 13. Hide Already-Seen Reels ──────────────────────────────────────────────

@Suppress("unused")
val hideSeenReelsPatch = bytecodePatch(
    name = "Hide already-seen Reels",
    description = "Tracks locally watched Reels and filters repeats out of the algorithmic Reels discovery tab. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureReelsPageFilterHook()
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SEEN_REELS)
    }
}

// ── 14. Open Shared Reel Links Directly ──────────────────────────────────────

@Suppress("unused")
val openReelLinksDirectlyPatch = bytecodePatch(
    name = "Open shared Reel links directly",
    description = "Skips the 'Shared by @user — Follow?' profile sheet and jumps straight to the Reel when opening shared links. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        val loads = igFindFlagLoads("Open shared Reel links directly", OPEN_REEL_LINKS_DIRECT_FLAG, setOf("Z"), strict = false)
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->openReelLinksDirectFlag(I)Z" })
        }
        markInstagramFeatureApplied(InstagramFeatureId.OPEN_REEL_LINKS_DIRECTLY)
    }
}

// ── 15. Keep Bottom Tab Bar When Opening Reels ───────────────────────────────

@Suppress("unused")
val keepTabBarOnReelNavPatch = bytecodePatch(
    name = "Keep bottom tab bar on Reel navigation",
    description = "Keeps the bottom navigation bar visible when opening Reels from profiles, chats, or search results. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTabListHook()
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_TAB_BAR_ON_REEL_NAV)
    }
}

// ── 16. Let Screen Sleep When Reel Is Paused ─────────────────────────────────

@Suppress("unused")
val reelScreenSleepOnPausePatch = bytecodePatch(
    name = "Allow screen sleep when Reel is paused",
    description = "Releases FLAG_KEEP_SCREEN_ON whenever a Reel or feed video is paused so your display can sleep and save OLED battery. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.REEL_SCREEN_SLEEP_ON_PAUSE)
    }
}

// ── 17. Pause Reels Watch History ────────────────────────────────────────────

@Suppress("unused")
val pauseReelsWatchHistoryPatch = bytecodePatch(
    name = "Pause Reels watch history",
    description = "Blocks clips/write_seen_state telemetry at the Tigon layer so watched Reels aren't logged to your Reels Watch History. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        markInstagramFeatureApplied(InstagramFeatureId.PAUSE_REELS_WATCH_HISTORY)
    }
}
