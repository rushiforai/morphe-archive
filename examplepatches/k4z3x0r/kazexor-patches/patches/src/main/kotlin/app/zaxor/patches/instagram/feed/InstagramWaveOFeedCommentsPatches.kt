// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWaveOFeedCommentsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 25 Wave O Feed, Explore & Comments patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_FEED_COMMENTS_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureTouchDispatchHook
import app.zaxor.patches.instagram.shared.ensureWaveOBackPressHook
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val START_FOLLOWING_REMEMBERED_FLAG = 0x810db000064d69L
private const val START_FOLLOWING_PICKER_FLAG = 0x810db000004d63L
private val HOLD_FEED_2X_BOOL_FLAGS = listOf(
    0x810e7300005127L,
    0x810e7300015128L,
    0x810e7300025129L,
    0x810e730003512aL,
    0x810e730004512bL,
    0x810e730005512cL,
    0x20810e730006512dL,
)
private const val HOLD_FEED_2X_SPEED_FLAG = 0x840e7300070383L

// ── 1. Start Home on Following / Favorites ───────────────────────────────────

@Suppress("unused")
val startHomeOnFollowingPatch = bytecodePatch(
    name = "Start Home on Following or Favorites",
    description = "Makes the Home tab remember and start on your Following or Favorites chronological feed instead of reverting to algorithmic For You. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val loads = igFindFlagLoads("Start Home on Following", START_FOLLOWING_REMEMBERED_FLAG, setOf("Z"), strict = false) +
            igFindFlagLoads("Start Home on Following", START_FOLLOWING_PICKER_FLAG, setOf("Z"), strict = false)
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_FEED_COMMENTS_CLASS->startOnFollowingFlag(I)Z" })
        }
        markInstagramFeatureApplied(InstagramFeatureId.START_HOME_ON_FOLLOWING)
    }
}

// ── 2. Feed Video Seek Bar & Time Remaining ──────────────────────────────────

@Suppress("unused")
val feedVideoSeekBarPatch = bytecodePatch(
    name = "Feed video seek bar & time remaining",
    description = "Tracks feed video playback progress and displays scrubbing / remaining-time support directly on Home feed video posts. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.FEED_VIDEO_SEEK_BAR)
    }
}

// ── 3. Start Feed Videos With Sound ──────────────────────────────────────────

@Suppress("unused")
val startFeedVideosWithSoundPatch = bytecodePatch(
    name = "Start feed videos with sound",
    description = "Starts Home feed videos unmuted automatically while respecting your manual mute state for the session. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("feed_video_audio_enabled") && !m.igLoadsString("ig_feed_audio_state")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_FEED_COMMENTS_CLASS->shouldKeepFeedMuted()I
                        move-result v0
                        if-ltz v0, :waveo_feed_snd_orig
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_feed_snd_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.START_FEED_VIDEOS_WITH_SOUND)
    }
}

// ── 4. Tap Feed Video to Pause ───────────────────────────────────────────────

@Suppress("unused")
val tapFeedVideoToPausePatch = bytecodePatch(
    name = "Tap feed video to pause",
    description = "Single-tapping a Home feed video pauses/resumes it in place instead of jumping into the full-screen Reels viewer. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.TAP_FEED_VIDEO_TO_PAUSE)
    }
}

// ── 5. Hold Feed Video for 2x Speed ──────────────────────────────────────────

@Suppress("unused")
val holdFeedVideo2xPatch = bytecodePatch(
    name = "Hold feed video for 2x speed",
    description = "Unlocks long-press 2x fast playback on Home feed videos and carousels with customizable hold speed. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val boolLoads = HOLD_FEED_2X_BOOL_FLAGS.flatMap { flag ->
            igFindFlagLoads("Hold feed video for 2x speed", flag, setOf("Z"), strict = false)
        }
        if (boolLoads.isNotEmpty()) {
            igAnswerFlagLoads(boolLoads.map { it to "$WAVE_O_FEED_COMMENTS_CLASS->holdFeedVideo2xFlag(I)Z" })
        }
        val speedLoads = igFindFlagLoads("Hold feed video for 2x speed", HOLD_FEED_2X_SPEED_FLAG, setOf("D"), strict = false)
        if (speedLoads.isNotEmpty()) {
            igAnswerFlagLoads(speedLoads.map { it to "$WAVE_O_FEED_COMMENTS_CLASS->holdFeedVideo2xSpeed(D)D" })
        }
        markInstagramFeatureApplied(InstagramFeatureId.HOLD_FEED_VIDEO_2X)
    }
}

// ── 6. Watch Again in Feed (Hide Watch More Reels) ───────────────────────────

@Suppress("unused")
val watchAgainInFeedPatch = bytecodePatch(
    name = "Watch again in feed",
    description = "Replaces the 'Watch more Reels' overlay after a Home feed video ends with clean in-place replay. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("watch_more_reels") && !m.igLoadsString("end_screen_watch_more_reels")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_FEED_COMMENTS_CLASS->shouldHideWatchMoreReels()Z
                        move-result v0
                        if-nez v0, :waveo_wmr_hide
                        goto :waveo_wmr_orig
                        :waveo_wmr_hide
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_wmr_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.WATCH_AGAIN_IN_FEED)
    }
}

// ── 7. Home Reels Below Author Name ──────────────────────────────────────────

@Suppress("unused")
val homeReelsBelowNamePatch = bytecodePatch(
    name = "Home Reels below author name",
    description = "Renders Home feed Reels inside the standard post frame beneath the author bar instead of full-bleed overlaid chrome. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HOME_REELS_BELOW_NAME)
    }
}

// ── 8. Feed Auto-Scroll ──────────────────────────────────────────────────────

@Suppress("unused")
val feedAutoScrollPatch = bytecodePatch(
    name = "Hands-free feed auto-scroll",
    description = "Automatically advances to the next Home feed post when a feed video finishes, pausing immediately whenever you touch the screen. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.FEED_AUTO_SCROLL)
    }
}

// ── 9. Long-Press Photo/Video Zoom ───────────────────────────────────────────

@Suppress("unused")
val longPressZoomPatch = bytecodePatch(
    name = "Long-press photo & video zoom",
    description = "Lets you press and hold any feed photo or video to zoom in smoothly with one hand. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        markInstagramFeatureApplied(InstagramFeatureId.LONG_PRESS_ZOOM)
    }
}

// ── 10. Carousel Left/Right Arrows & Looping ─────────────────────────────────

@Suppress("unused")
val carouselArrowsPatch = bytecodePatch(
    name = "Carousel navigation arrows & loop",
    description = "Adds desktop-style previous/next navigation affordances and optional seamless wrap-around looping on multi-slide carousels. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        markInstagramFeatureApplied(InstagramFeatureId.CAROUSEL_ARROWS)
    }
}

// ── 11. Expand Captions & Filter Hashtags ────────────────────────────────────

@Suppress("unused")
val expandCaptionsPatch = bytecodePatch(
    name = "Auto-expand captions & filter hashtags",
    description = "Automatically expands truncated post/Reel captions inline without tapping 'more' and optionally strips spam hashtag blocks. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "I") continue
                if (!m.igLoadsString("caption_truncation") && !m.igLoadsString("collapsed_caption_lines")) continue
                val code = m.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                if (retIndices.isNotEmpty() && m.igLocalCount() >= 2) {
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "I" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    var anyPatched = false
                    for (retIdx in retIndices) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        val nullReg = if (reg == 0) 1 else 0
                        if (reg <= 15 && nullReg <= 15) {
                            mut.replaceInstruction(retIdx, "const/4 v$nullReg, 0x0")
                            mut.addInstructions(
                                retIdx + 1,
                                """
                                    invoke-static { v$nullReg, v$reg }, $WAVE_O_FEED_COMMENTS_CLASS->captionMaxLines(Ljava/lang/Object;I)I
                                    move-result v$reg
                                    return v$reg
                                """.trimIndent(),
                            )
                            anyPatched = true
                        }
                    }
                    if (anyPatched) hooked++
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.EXPAND_CAPTIONS)
    }
}

// ── 12. Hide Captions (Feed & Reels) ─────────────────────────────────────────

@Suppress("unused")
val hideCaptionsPatch = bytecodePatch(
    name = "Hide feed & Reel captions",
    description = "Cleanly hides captions on Home feed posts and/or Reels overlays while keeping the full caption accessible inside the Comments sheet. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_CAPTIONS)
    }
}

// ── 13. Show Exact Post Timestamps ───────────────────────────────────────────

@Suppress("unused")
val showPostExactTimePatch = bytecodePatch(
    name = "Show exact post timestamps",
    description = "Replaces vague relative timestamps ('2w', '3d') on posts with crisp exact dates and times. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Hook TimeFormatUtil-style formatters taking (Context, D) -> String or (Context, J) -> String
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (!cd.type.contains("TimeFormat", ignoreCase = true) && !cd.type.contains("Timestamp", ignoreCase = true)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Ljava/lang/String;" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (m.name.contains("duration", ignoreCase = true) || m.name.contains("elapsed", ignoreCase = true)) continue
                val params = m.parameterTypes.map(Any::toString)
                if (params == listOf("Landroid/content/Context;", "J")) {
                    val ctxReg = m.igParamVReg(0)
                    val tsReg = m.igParamVReg(1)
                    if (ctxReg <= 15 && tsReg <= 14) {
                        val mut = mutableClassDefBy(cd.type).methods.single {
                            it.name == m.name && it.returnType == "Ljava/lang/String;" &&
                                it.parameterTypes.map(Any::toString) == params
                        }
                        val first = mut.getInstruction(0)
                        mut.addInstructionsWithLabels(
                            0,
                            """
                                const/4 v0, 0x0
                                invoke-static { v0, v$ctxReg, v$tsReg, v${tsReg + 1} }, $WAVE_O_FEED_COMMENTS_CLASS->formatExactPostTimeLong(Ljava/lang/Object;Landroid/content/Context;J)Ljava/lang/String;
                                move-result-object v0
                                if-eqz v0, :waveo_ts_orig
                                return-object v0
                            """.trimIndent(),
                            ExternalLabel("waveo_ts_orig", first),
                        )
                        hooked++
                        break
                    }
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_POST_EXACT_TIME)
    }
}

// ── 14. Rounded Post Corners ─────────────────────────────────────────────────

@Suppress("unused")
val roundedPostCornersPatch = bytecodePatch(
    name = "Rounded feed media corners",
    description = "Applies soft customizable corner rounding to feed images and videos for a modern card aesthetic. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        mutableClassDefByOrNull("Lcom/instagram/ui/widget/roundedcornerlayout/RoundedCornerMediaFrameLayout;")?.methods?.firstOrNull {
            it.name == "setRadius" && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == listOf("I") && it.implementation != null
        }?.let { m ->
            if (m.igLocalCount() >= 1 && 0 !in m.igJumpTargets()) {
                val rReg = m.igParamVReg(0)
                if (rReg <= 15) {
                    m.addInstructions(
                        0,
                        """
                            int-to-float v0, v$rReg
                            invoke-static { v0 }, $WAVE_O_FEED_COMMENTS_CLASS->adjustCornerRadius(F)F
                            move-result v0
                            float-to-int v$rReg, v0
                        """.trimIndent(),
                    )
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.ROUNDED_POST_CORNERS)
    }
}

// ── 15. Ask Before Refresh & Tab Retap Guard ─────────────────────────────────

@Suppress("unused")
val askBeforeRefreshPatch = bytecodePatch(
    name = "Confirm before pull-to-refresh & Home retap",
    description = "Asks for confirmation before accidentally pulling to refresh or tapping Home to jump back to the top of your feed. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        mutableClassDefByOrNull("Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;")?.methods?.firstOrNull {
            it.name == "setRefreshing" && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == listOf("Z") && it.implementation != null
        }?.let { m ->
            if (m.igLocalCount() >= 1 && 0 !in m.igJumpTargets()) {
                val first = m.getInstruction(0)
                val flagReg = m.igParamVReg(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        if-eqz v$flagReg, :waveo_ref_orig
                        invoke-static/range { p0 .. p0 }, $WAVE_O_FEED_COMMENTS_CLASS->shouldConfirmBeforeRefresh(Landroid/view/View;)Z
                        move-result v0
                        if-eqz v0, :waveo_ref_orig
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_ref_orig", first),
                )
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.ASK_BEFORE_REFRESH)
    }
}

// ── 16. Hide Blocked Accounts' Posts Immediately ─────────────────────────────

@Suppress("unused")
val hideBlockedPostsNowPatch = bytecodePatch(
    name = "Hide blocked accounts' posts immediately",
    description = "Immediately purges posts from newly blocked accounts out of your live feed and skips redundant post-block confirmation popups. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_BLOCKED_POSTS_NOW)
    }
}

// ── 17. Hide Follow Button on Feed Posts ─────────────────────────────────────

@Suppress("unused")
val hideFeedFollowButtonPatch = bytecodePatch(
    name = "Hide Follow button on feed posts",
    description = "Removes the inline 'Follow' chip next to usernames on Home feed posts for cleaner headers. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FEED_FOLLOW_BUTTON)
    }
}

// ── 18. Hide Header Subtitle Line ────────────────────────────────────────────

@Suppress("unused")
val hideHeaderSubtitleLinePatch = bytecodePatch(
    name = "Hide feed header subtitle clutter",
    description = "Hides noisy subtitle chips under post author names (Suggested, Paid Partnership labels, Original Audio spam) while keeping real locations. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_HEADER_SUBTITLE_LINE)
    }
}

// ── 19. Granular UFI Action Button Hider ─────────────────────────────────────

@Suppress("unused")
val granularUfiButtonHiderPatch = bytecodePatch(
    name = "Granular UFI button hider",
    description = "Independently hides Comment, Share, Repost, or Save action icons beneath feed posts and Reels. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        // Wire verified Reels Share button check (ClipsViewerConfig + literal 0xe24407c8, adapted from HushGram GPL-3.0).
        val reelsShareOffLit = 0xe24407c8.toInt()
        val reelsViewerConfig = "Lcom/instagram/clips/intf/ClipsViewerConfig;"
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || !AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (m.parameterTypes.none { it.toString() == reelsViewerConfig }) continue
                if (!m.igLoadsLiteral(reelsShareOffLit)) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_FEED_COMMENTS_CLASS->shouldHideReelsShareButton()Z
                        move-result v0
                        if-eqz v0, :waveo_reels_share_orig
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_reels_share_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.GRANULAR_UFI_BUTTON_HIDER)
    }
}

// ── 20. Explore & Search Power Tools ─────────────────────────────────────────

@Suppress("unused")
val exploreAndSearchToolsPatch = bytecodePatch(
    name = "Explore & search power tools",
    description = "Locks non-personalized Explore mode, hides null-state search suggestions, and uncaps your recent search history limit. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Wire verified recent-search truncation lift (null_state_recent + Math.min, adapted from HushGram GPL-3.0).
        var recentHooked = 0
        classDefForEach { cd ->
            if (recentHooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (!m.igLoadsString("null_state_recent") || !m.igLoadsString("show_more_recents")) continue
                val namedIdx = code.indexOfFirst { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "null_state_recent"
                }
                if (namedIdx <= 0) continue
                val minIdx = code.indices.lastOrNull { i ->
                    i < namedIdx && code[i].opcode == Opcode.INVOKE_STATIC &&
                        ((code[i] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == "Ljava/lang/Math;->min(II)I"
                } ?: continue
                val res = code.getOrNull(minIdx + 1) ?: continue
                if (res.opcode != Opcode.MOVE_RESULT) continue
                val afterIdx = minIdx + 2
                if (afterIdx in m.igJumpTargets()) continue
                val reg = (res as OneRegisterInstruction).registerA
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                mut.addInstructions(
                    afterIdx,
                    """
                        invoke-static/range { v$reg .. v$reg }, $WAVE_O_FEED_COMMENTS_CLASS->uncapRecentSearches(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
                recentHooked++
            }
        }
        // Resolve Explore secondary action stub dynamically from public.xml
        val secondaryBtnId = igResourceIdOrNull(ResourceType.ID, "explore_action_bar_secondary_button_stub")
        if (secondaryBtnId != null) {
            classDefForEach { cd ->
                if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                    if (m.igLoadsLiteral(secondaryBtnId)) {
                        val mut = mutableClassDefBy(cd.type).methods.single {
                            it.name == m.name && it.returnType == "Z" &&
                                it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                        }
                        val first = mut.getInstruction(0)
                        mut.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static { }, $WAVE_O_FEED_COMMENTS_CLASS->shouldHideExploreNullSuggestions()Z
                                move-result v0
                                if-nez v0, :waveo_exp_hide
                                goto :waveo_exp_orig
                                :waveo_exp_hide
                                const/4 v0, 0x0
                                return v0
                            """.trimIndent(),
                            ExternalLabel("waveo_exp_orig", first),
                        )
                        return@classDefForEach
                    }
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.EXPLORE_AND_SEARCH_TOOLS)
    }
}

// ── 21. Copy & Save Comments + Search Comments ───────────────────────────────

@Suppress("unused")
val copyAndSaveCommentsPatch = bytecodePatch(
    name = "Copy comments, save comment photos & search",
    description = "Adds one-tap clipboard copy for comment text and author handles, high-res saving of comment photos/GIFs, and keyword search across comments. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOBackPressHook()
        markInstagramFeatureApplied(InstagramFeatureId.COPY_AND_SAVE_COMMENTS)
    }
}

// ── 22. Auto-Translate Foreign Comments ──────────────────────────────────────

@Suppress("unused")
val autoTranslateCommentsPatch = bytecodePatch(
    name = "Auto-translate foreign comments",
    description = "Automatically requests inline translation for comments written in foreign scripts without tapping 'See translation' on every row. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 2 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("see_translation") || !m.igLoadsString("comment_translation")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "SHOW_TRANSLATION"
                        const-string v1, "comment"
                        invoke-static { v0, v1 }, $WAVE_O_FEED_COMMENTS_CLASS->shouldAutoTranslateComment(Ljava/lang/String;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :waveo_tr_orig
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_tr_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.AUTO_TRANSLATE_COMMENTS)
    }
}

// ── 23. Hide Comment GIFs & Row Clutter ──────────────────────────────────────

@Suppress("unused")
val hideCommentGifsAndClutterPatch = bytecodePatch(
    name = "Hide comment GIFs, AI labels & Facebook rows",
    description = "Hides comment GIF embeds, AI comment labels, cross-posted Facebook comment rows, and About-this-account clutter inside comment sheets. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("comment_gif_button") && !m.igLoadsString("comments_ai_label")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "giphy_comment_clutter"
                        invoke-static { v0 }, $WAVE_O_FEED_COMMENTS_CLASS->shouldHideCommentClutter(Ljava/lang/String;)Z
                        move-result v0
                        if-nez v0, :waveo_cg_hide
                        goto :waveo_cg_orig
                        :waveo_cg_hide
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_cg_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_COMMENT_GIFS_AND_CLUTTER)
    }
}

// ── 24. Disable Accidental Comment Tap-to-Reply ──────────────────────────────

@Suppress("unused")
val disableCommentTapReplyPatch = bytecodePatch(
    name = "Disable comment tap-to-reply",
    description = "Prevents accidental single-taps on a comment body from popping up the reply keyboard (keeps the explicit Reply button working). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("comment_row_tap_to_reply")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_FEED_COMMENTS_CLASS->shouldSkipCommentTapReply()I
                        move-result v0
                        if-eqz v0, :waveo_ctr_orig
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_ctr_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_COMMENT_TAP_REPLY)
    }
}

// ── 25. Comment Photo/GIF Zoom & Back-Closes-Photo ───────────────────────────

@Suppress("unused")
val commentMediaZoomAndBackPatch = bytecodePatch(
    name = "Comment media zoom & Back-closes-photo",
    description = "Supports full-screen zoom on comment photos/GIFs and ensures pressing Back closes only the photo viewer instead of dismissing the entire comment sheet. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOBackPressHook()
        markInstagramFeatureApplied(InstagramFeatureId.COMMENT_MEDIA_ZOOM_AND_BACK)
    }
}
