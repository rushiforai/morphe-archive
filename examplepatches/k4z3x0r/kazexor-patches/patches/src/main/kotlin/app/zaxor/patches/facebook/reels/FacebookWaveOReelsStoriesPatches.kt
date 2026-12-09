// patches/src/main/kotlin/app/zaxor/patches/facebook/reels/FacebookWaveOReelsStoriesPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 16 Wave O Reels & Stories Control Patches (589.0.0.103.55)
// Adapted from SysAdminDoc/HushFacebook v0.27.0 (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.reels

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_REELS_STORIES
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HERO_PLAYER_SETTING_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.VIDEO_PLAYER_PARAMS_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_PLAYER_NAV_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookDispatchTouchHooked
import app.zaxor.patches.facebook.shared.ensureFacebookGrootPlayerHooked
import app.zaxor.patches.facebook.shared.ensureFacebookReelPagesHooked
import app.zaxor.patches.facebook.shared.fbBranchTargets
import app.zaxor.patches.facebook.shared.fbHookBooleanReturns
import app.zaxor.patches.facebook.shared.fbHookFloatReturns
import app.zaxor.patches.facebook.shared.fbHookIntReturns
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbPrependBooleanFalseGate
import app.zaxor.patches.facebook.shared.fbPrependNullGate
import app.zaxor.patches.facebook.shared.fbPrependVoidGate
import app.zaxor.patches.facebook.shared.fbRedexOriginalName
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private fun hookReelsStoriesStrings(
    needles: List<String>,
    voidGateSig: String? = null,
    boolReturnSig: String? = null,
    boolFalseGateSig: String? = null,
    intReturnSig: String? = null,
    floatReturnSig: String? = null,
    nullGateSig: String? = null,
): Int {
    val found = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
            if (needles.any { methodContainsString(m, it) }) found += m
        }
    }
    var hooked = 0
    for (m in found) {
        val mut = findMutableFbMethod(m)
        when {
            m.returnType == "V" && voidGateSig != null -> {
                if (fbPrependVoidGate(mut, voidGateSig)) hooked++
            }
            m.returnType == "Z" && boolFalseGateSig != null -> {
                if (fbPrependBooleanFalseGate(mut, boolFalseGateSig)) hooked++
            }
            m.returnType == "Z" && boolReturnSig != null -> {
                if (fbHookBooleanReturns(mut, boolReturnSig) > 0) hooked++
            }
            m.returnType == "I" && intReturnSig != null -> {
                if (fbHookIntReturns(mut, intReturnSig) > 0) hooked++
            }
            m.returnType == "F" && floatReturnSig != null -> {
                if (fbHookFloatReturns(mut, floatReturnSig) > 0) hooked++
            }
            m.returnType.startsWith("L") && nullGateSig != null -> {
                if (fbPrependNullGate(mut, nullGateSig)) hooked++
            }
        }
    }
    return hooked
}

// ==================== 35. Turn Off Double-Tap to Like ====================

@Suppress("unused")
val facebookDisableDoubleTapLikePatch = patch(
    name = "Turn off double-tap to like",
    description = "Blocks accidental double-tap likes and heart-burst animations in GestureReactionComponent and FbShortsMutationUtil.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val gate = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->blockDoubleTapLike()Z"
        val hooked = hookReelsStoriesStrings(
            needles = listOf(
                "FbShortsMutationUtil.mutateViewerLikeReaction",
                "GestureReactionComponent",
                "like_double_tap",
            ),
            voidGateSig = gate,
            boolFalseGateSig = gate,
            nullGateSig = gate,
        )
        if (hooked == 0) {
            throw PatchException("Facebook Turn Off Double-Tap Like: No GestureReactionComponent or mutateViewerLikeReaction anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_DOUBLE_TAP_LIKE)
    }
}

// ==================== 36. Double-Tap Edges to Skip (Reels) ====================

@Suppress("unused")
val facebookReelsDoubleTapSkipPatch = patch(
    name = "Double-tap edges to skip (Reels)",
    description = "Enables double-tap left/right edge skipping inside the Reels viewer by hooking edge-skip eligibility flags.",
    default = true,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDispatchTouchHooked()
        var hooked = 0
        val edgeClasses = mutableListOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.fields.any { it.name == "\$edgeWidthPercent" }) {
                edgeClasses += cd.type
            }
        }
        for (type in edgeClasses) {
            for (m in mutableClassDefBy(type).methods) {
                if (m.returnType == "Z" && m.implementation != null) {
                    if (fbHookBooleanReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableReelsDoubleTapSkip(Z)Z") > 0) {
                        hooked++
                    }
                }
            }
        }
        hooked += hookReelsStoriesStrings(
            needles = listOf("FbShortsVideoControlComponent"),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableReelsDoubleTapSkip(Z)Z",
        )
        markFacebookFeatureApplied(FacebookFeatureId.REELS_DOUBLE_TAP_SKIP)
    }
}

// ==================== 37. Hold Reel for 2x Speed ====================

@Suppress("unused")
val facebookReelsHold2xSpeedPatch = patch(
    name = "Hold reel for 2x speed",
    description = "Enables press-and-hold 2x playback speed on Reels with configurable speed multiplier and suppresses repeating 2x NUX hints.",
    default = true,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDispatchTouchHooked()
        ensureFacebookGrootPlayerHooked()
        hookReelsStoriesStrings(
            needles = listOf(
                "LONG_PRESS_2X_SPEED",
                "feed_video_hold_2x_speed_nux_last_shown_ms",
                "updateState:RichVideoAttachmentComponent.updateHold2xNuxVisible",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableReelsHold2x(Z)Z",
            floatReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->getReelHoldSpeed(F)F",
        )
        markFacebookFeatureApplied(FacebookFeatureId.REELS_HOLD_2X_SPEED)
    }
}

// ==================== 38. Remember Reel Playback Speed ====================

@Suppress("unused")
val facebookKeepReelSpeedPatch = patch(
    name = "Remember reel playback speed",
    description = "Persists your chosen playback speed across Reels swipes instead of resetting to 1x on every new Reel.",
    default = true,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        val setters = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "Trying to set playback speed with invalid value")) {
                    setters += m
                }
            }
        }
        for (m in setters) {
            val mut = findMutableFbMethod(m)
            val fIdx = mut.parameterTypes.indexOfFirst { it.toString() == "F" }
            if (fIdx >= 0) {
                val reg = mut.fbParamRegisterName(fIdx)
                mut.addInstructions(
                    0,
                    """
                        invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterReelPlaybackSpeed(F)F
                        move-result $reg
                    """.trimIndent(),
                )
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.KEEP_REEL_SPEED)
    }
}

// ==================== 39. Tap Shows Video Controls (Reels) ====================

@Suppress("unused")
val facebookReelsTapShowsControlsPatch = patch(
    name = "Tap shows video controls (Reels)",
    description = "Changes single-tap behavior on Reels to show/hide video controls instead of muting or unmuting audio.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val hooked = hookReelsStoriesStrings(
            needles = listOf(
                "tap_to_show_player_control",
                "reels_controls_tap_unmute",
                "announceControlsShowingForScreenReaders",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->tapShowsReelControls(Z)Z",
        )
        if (hooked == 0) {
            ensureFacebookGrootPlayerHooked()
        }
        markFacebookFeatureApplied(FacebookFeatureId.REELS_TAP_SHOWS_CONTROLS)
    }
}

// ==================== 40. Newest Reels First ====================

@Suppress("unused")
val facebookNewestReelsFirstPatch = patch(
    name = "Newest reels first",
    description = "Sorts loaded Reels tab items newest-first in place inside FbShortsUDDCSRRanker.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val rankers = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "FbShortsUDDCSRRanker") &&
                    m.parameterTypes.any { it.toString() == "Ljava/util/List;" }
                ) {
                    rankers += m
                }
            }
        }
        for (m in rankers) {
            val mut = findMutableFbMethod(m)
            val listIdx = mut.parameterTypes.indexOfFirst { it.toString() == "Ljava/util/List;" }
            if (listIdx >= 0) {
                val reg = mut.fbParamRegisterName(listIdx)
                mut.addInstruction(
                    0,
                    "invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->sortReelsNewestFirst(Ljava/util/List;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Newest Reels First: No FbShortsUDDCSRRanker method taking List matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.NEWEST_REELS_FIRST)
    }
}

// ==================== 41. Gestures for Comments, Text Selection & Quick React ====================

@Suppress("unused")
val facebookReelsPostGesturesPatch = patch(
    name = "Gestures for comments, text selection & quick react",
    description = "Wires FbFragmentActivity touch dispatch & comment/reaction gesture anchors for quick comment open and selectable post text copy.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDispatchTouchHooked()
        val dockDesc = "Lcom/facebook/feedback/sharedcomponents/reactions/dock/RopeStyleUFIDockView;"
        var verified = classDefByOrNull(dockDesc) != null
        if (!verified) {
            classDefForEach { cd ->
                if (verified || isClassDefFromZaxor(cd)) return@classDefForEach
                if (cd.methods.any { methodContainsString(it, "ufi_comment_tap") }) verified = true
            }
        }
        if (!verified) {
            throw PatchException("Facebook Reels & Post Gestures: Neither RopeStyleUFIDockView nor ufi_comment_tap found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.REELS_POST_GESTURES)
    }
}

// ==================== 42. Clean Up Reels Overlays, Chips & Burn-In Guard ====================

@Suppress("unused")
val facebookCleanupReelsOverlaysPatch = patch(
    name = "Clean up Reels overlays, chips & burn-in guard",
    description = "Declutters Reels remix/Edits chips, Follow/Subscribe buttons, floating comment bubbles, and search pills.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val boolSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideReelOverlayElement(Z)Z"
        val voidSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideReelOverlayVoid()Z"
        val hooked = hookReelsStoriesStrings(
            needles = listOf(
                "XFBFBShortsRemixAttribution",
                "XFBFBShortsSoundtrackTitle",
                "FbShortsSearchElevatedCTAComponent",
                "video_author_follow_button",
                "fubs_video_subscribe_button",
                "FBShortsInlineCommentsQuery",
            ),
            voidGateSig = voidSig,
            boolReturnSig = boolSig,
            nullGateSig = voidSig,
        )
        if (hooked == 0) {
            throw PatchException("Facebook Clean Up Reels Overlays: No Reels overlay/chip/pill anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.CLEANUP_REELS_OVERLAYS)
    }
}

// ==================== 43. Reels Playback: Force Original Audio & No Loop ====================

@Suppress("unused")
val facebookReelsPlaybackBehaviorPatch = patch(
    name = "Reels playback: Force Original Audio & no loop",
    description = "Disables Meta AI audio dubbing (enableAudioDubbingSupport), stops infinite Reel looping (shouldLoopVideo), and suppresses 'Still watching?' and slow-connection toasts.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        var hooked = 0
        val dubbingFields = setOf("enableAudioDubbingSupport", "enableInPlayAudioDubbingSwitch")
        val dubbingHook = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->forceOriginalAudioFlag(Z)Z"
        val loopHook = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->allowReelLoop(Z)Z"

        // Rewrite HeroPlayerSetting.enableAudioDubbingSupport & VideoPlayerParams.shouldLoopVideo reads
        val fieldReaders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                val insns = m.implementation?.instructions ?: continue
                val hasTarget = insns.any { insn ->
                    if (insn.opcode != Opcode.IGET_BOOLEAN) return@any false
                    val f = (insn as ReferenceInstruction).reference as? FieldReference ?: return@any false
                    (f.definingClass == HERO_PLAYER_SETTING_DESC && f.name in dubbingFields) ||
                        (f.definingClass == VIDEO_PLAYER_PARAMS_DESC && f.name == "shouldLoopVideo")
                }
                if (hasTarget) fieldReaders += m
            }
        }
        for (m in fieldReaders) {
            val mut = findMutableFbMethod(m)
            val code = mut.instructions.toList()
            val branchTargets = fbBranchTargets(code)
            val reads = code.withIndex().filter { (idx, insn) ->
                if (insn.opcode != Opcode.IGET_BOOLEAN || (idx + 1) in branchTargets) return@filter false
                val f = (insn as ReferenceInstruction).reference as? FieldReference ?: return@filter false
                (f.definingClass == HERO_PLAYER_SETTING_DESC && f.name in dubbingFields) ||
                    (f.definingClass == VIDEO_PLAYER_PARAMS_DESC && f.name == "shouldLoopVideo")
            }
            for ((idx, insn) in reads.asReversed()) {
                val reg = (insn as OneRegisterInstruction).registerA
                val f = (insn as ReferenceInstruction).reference as FieldReference
                val sig = if (f.definingClass == HERO_PLAYER_SETTING_DESC) dubbingHook else loopHook
                mut.addInstructions(
                    idx + 1,
                    """
                        invoke-static/range { v$reg .. v$reg }, $sig
                        move-result v$reg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        // Also gate WeakSignalToastManager & SharedReelFriendSheet & AutoAdvanceIdleTimer
        val nagGate = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->suppressStillWatchingAndToasts()Z"
        hooked += hookReelsStoriesStrings(
            needles = listOf(
                "AutoAdvanceIdleTimer",
                "com.bloks.www.bloks.friending.link_sharing_upsell_bottomsheet",
            ),
            voidGateSig = nagGate,
            nullGateSig = nagGate,
        )
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (fbRedexOriginalName(cd) == "WeakSignalToastManager\$showToastRunnable\$1") {
                cd.methods.firstOrNull { it.name == "run" && it.returnType == "V" && it.implementation != null }?.let { run ->
                    if (fbPrependVoidGate(findMutableFbMethod(run), nagGate)) hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Reels Playback Behavior: No enableAudioDubbingSupport, shouldLoopVideo, or toast anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.REELS_PLAYBACK_BEHAVIOR)
    }
}

// ==================== 44. Followed-Only Reels & No Mid-Cards ====================

@Suppress("unused")
val facebookReelsFeedQualityFilterPatch = patch(
    name = "Followed-only Reels & strip mid-cards",
    description = "Strips 'Threads you might like' and promo mid-cards from Reels pages and supports followed-only filtering.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookReelPagesHooked()
        hookReelsStoriesStrings(
            needles = listOf("THREADS_MIDCARD", "FBShortsMidCardFeedUnit"),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterReelQualityItem(Z)Z",
        )
        markFacebookFeatureApplied(FacebookFeatureId.REELS_FEED_QUALITY_FILTER)
    }
}

// ==================== 45. Stop Story Auto-Advance ====================

@Suppress("unused")
val facebookStopStoryAutoAdvancePatch = patch(
    name = "Stop story auto-advance",
    description = "Prevents Stories from automatically advancing to the next card or bucket when the timer expires.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val gate = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->blockStoryAutoAdvance()Z"
        val autoPlayOffSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->forceStoryAutoPlayOff(Z)Z"
        var hooked = 0

        // Primary zero-Redex anchor: find StoryviewerAutoPlayNavigationController via its StoryCard method,
        // then hook its static (Controller)Z predicate that asks EndToEnd.isRunningEndToEndTest.
        // Returning true from that predicate natively disables auto-advance without affecting manual taps/swipes.
        val controllers = mutableSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf("Lcom/facebook/stories/model/StoryCard;") &&
                    m.implementation != null &&
                    methodContainsString(m, "StoryviewerAutoPlayNavigationController.moveToNextBucketOrThread")
                ) {
                    controllers += cd.type
                }
            }
        }
        for (controller in controllers) {
            val isAutoPlayOff = mutableClassDefBy(controller).methods.singleOrNull { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" &&
                    method.parameterTypes.map(Any::toString) == listOf(controller) &&
                    method.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.INVOKE_STATIC &&
                            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isRunningEndToEndTest"
                    } == true
            }
            if (isAutoPlayOff != null && fbHookBooleanReturns(isAutoPlayOff, autoPlayOffSig) > 0) {
                hooked++
            }
        }

        // Fallback if a future Facebook release removes the EndToEnd auto-play predicate.
        if (hooked == 0) {
            hooked = hookReelsStoriesStrings(
                needles = listOf(
                    "StoryviewerAutoPlayNavigationController.moveToNextBucketOrThread",
                    "StoryViewerNavigationDelegate.moveToNextBucketOrThreadOrExit",
                ),
                voidGateSig = gate,
                boolFalseGateSig = gate,
            )
        }
        if (hooked == 0) {
            throw PatchException("Facebook Stop Story Auto-Advance: No StoryviewerAutoPlayNavigationController anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.STOP_STORY_AUTO_ADVANCE)
    }
}

// ==================== 46. Story Viewer Tap Navigation ====================

@Suppress("unused")
val facebookStoryViewerTapsPatch = patch(
    name = "Story viewer tap navigation",
    description = "Guards StoryViewerTapController.onSingleTap against accidental center-screen story skips.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val taps = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;", "Landroid/view/View;") &&
                    m.implementation != null &&
                    methodContainsString(m, "StoryViewerTapController.onSingleTap")
                ) {
                    taps += m
                }
            }
        }
        val tapMethod = taps.singleOrNull()
            ?: throw PatchException("Facebook Story Viewer Taps: Expected 1 StoryViewerTapController.onSingleTap, found ${taps.size}.")
        val mut = findMutableFbMethod(tapMethod)
        if (mut.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Story Viewer Taps: onSingleTap lacks 1 local register.")
        }
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p2 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->blockStorySingleTapAdvance(Landroid/view/MotionEvent;Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :zaxor_story_tap_orig
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_story_tap_orig", first),
        )
        markFacebookFeatureApplied(FacebookFeatureId.STORY_VIEWER_TAPS)
    }
}

// ==================== 47. Hide Story Rings ====================

@Suppress("unused")
val facebookHideStoryRingsPatch = patch(
    name = "Hide story & live rings",
    description = "Suppresses Story and Live rings around avatars on FeedStoryRingComponent, comments, and FDSProfilePhoto.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val boolSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideStoryRing(Z)Z"
        var hooked = hookReelsStoriesStrings(
            needles = listOf(
                "FeedStoryRingComponent",
                "FeedLiveRingComponent",
                "com.facebook.feedback.comments.plugins.actorprofilepicture.ring.impl.storyring.StoryRingPlugin",
            ),
            boolReturnSig = boolSig,
        )
        // 585–589 structural decorator ring checks: FeedStoryRingComponent/FeedLiveRingComponent name themselves in <init>/<clinit>
        val graphQlActor = "Lcom/facebook/graphql/model/GraphQLActor;"
        val ringComponents = mutableSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m ->
                    (m.name == "<init>" || m.name == "<clinit>") &&
                        (methodContainsString(m, "FeedStoryRingComponent") || methodContainsString(m, "FeedLiveRingComponent"))
                }
            ) {
                ringComponents += cd.type
            }
        }
        val ringCheckMethods = mutableListOf<Method>()
        if (ringComponents.isNotEmpty()) {
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                val instantiatesRing = cd.methods.any { m ->
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.NEW_INSTANCE &&
                            ((insn as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type in ringComponents
                    } == true
                }
                if (!instantiatesRing) return@classDefForEach
                for (m in cd.methods) {
                    if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.returnType == "Z" &&
                        m.implementation != null &&
                        m.parameterTypes.map { it.toString() }.takeLast(3) == listOf(graphQlActor, "Z", "Z")
                    ) {
                        ringCheckMethods += m
                    }
                }
            }
        }
        for (m in ringCheckMethods) {
            if (fbHookBooleanReturns(findMutableFbMethod(m), boolSig) > 0) hooked++
        }
        val photoDesc = "Lcom/facebook/fds/profilephoto/FDSProfilePhoto;"
        classDefByOrNull(photoDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                val ln = m.name.lowercase()
                if (m.returnType == "Z" &&
                    (ln.contains("ring") || ln.contains("story") || ln.contains("live") ||
                        methodContainsString(m, "story_ring") || methodContainsString(m, "live_ring")) &&
                    fbHookBooleanReturns(m, boolSig) > 0
                ) {
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Hide Story Rings: No FeedStoryRingComponent or FDSProfilePhoto anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_STORY_RINGS)
    }
}

// ==================== 48. Hide Suggested Stories ====================

@Suppress("unused")
val facebookHideSuggestedStoriesPatch = patch(
    name = "Hide suggested stories",
    description = "Filters suggested non-friend story buckets and prompt cards out of the Stories tray.",
    default = true,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val parsers = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "StoriesTrayParser.parse") ||
                    methodContainsString(m, "StoriesTrayLightFetchControllerQueryOps.postProcessResult")
                ) {
                    parsers += m
                }
            }
        }
        for (m in parsers) {
            val mut = findMutableFbMethod(m)
            val listIdx = mut.parameterTypes.indexOfFirst {
                val t = it.toString()
                t == "Ljava/util/List;" || t == IMMUTABLE_LIST_DESC
            }
            if (listIdx >= 0) {
                val reg = mut.fbParamRegisterName(listIdx)
                val isImmut = mut.parameterTypes[listIdx].toString() == IMMUTABLE_LIST_DESC
                if (isImmut) {
                    val origFirst = mut.getInstruction(0)
                    mut.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterSuggestedStoryBuckets(Ljava/util/List;)Ljava/util/List;
                            move-result-object $reg
                            if-eqz $reg, :zaxor_story_copy_skip
                            invoke-static/range { $reg .. $reg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
                            move-result-object $reg
                        """.trimIndent(),
                        ExternalLabel("zaxor_story_copy_skip", origFirst),
                    )
                } else {
                    mut.addInstructions(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterSuggestedStoryBuckets(Ljava/util/List;)Ljava/util/List;
                            move-result-object $reg
                        """.trimIndent(),
                    )
                }
                hooked++
            }
        }
        hooked += hookReelsStoriesStrings(
            needles = listOf("skip_srtt_item_list"),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideStoryViewerClutter(Z)Z",
        )
        if (hooked == 0) {
            throw PatchException("Facebook Hide Suggested Stories: No StoriesTrayParser or skip_srtt_item_list anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SUGGESTED_STORIES)
    }
}

// ==================== 49. Round Stories Tray ====================

@Suppress("unused")
val facebookRoundStoriesTrayPatch = patch(
    name = "Round stories tray",
    description = "Compacts rectangular Stories tray tiles into a circular Instagram-style row on StoriesHScrollComponent.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val rowClasses = mutableSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { methodContainsString(it, "StoriesHScrollComponent.render") }) {
                rowClasses += cd.type
            }
        }
        var hooked = 0
        for (cls in rowClasses) {
            for (m in mutableClassDefBy(cls).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "I" && fbHookIntReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->scaleRoundStoryTileHeight(I)I") > 0) {
                    hooked++
                }
            }
        }
        if (hooked == 0 && rowClasses.isEmpty()) {
            throw PatchException("Facebook Round Stories Tray: StoriesHScrollComponent.render not found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.ROUND_STORIES_TRAY)
    }
}

// ==================== 50. Clean Up Story Viewer ====================

@Suppress("unused")
val facebookCleanupStoryViewerPatch = patch(
    name = "Clean up story viewer",
    description = "Removes quick-reply suggestions, attribution credits, Follow/Subscribe chips, end-card prompts, and Up Next overlays in Stories.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val boolSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideStoryViewerClutter(Z)Z"
        val voidSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideStoryViewerClutterVoid()Z"
        val hooked = hookReelsStoriesStrings(
            needles = listOf(
                "StoryViewerInspirationAttributionLinkSubtitleComponent",
                "ContextualReplyArtifactComponent",
                "StoryViewerAugmentChipGroupComponent",
                "StoryViewerExtensionForwardComponent",
                "PogGardenOverlayComponent",
                "ReplyBarContainerSection",
                "StoryViewerReactionBarSection",
                "story-end-card-bucket",
            ),
            voidGateSig = voidSig,
            boolReturnSig = boolSig,
            nullGateSig = voidSig,
        )
        if (hooked == 0) {
            throw PatchException("Facebook Clean Up Story Viewer: No Story viewer clutter component anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.CLEANUP_STORY_VIEWER)
    }
}
