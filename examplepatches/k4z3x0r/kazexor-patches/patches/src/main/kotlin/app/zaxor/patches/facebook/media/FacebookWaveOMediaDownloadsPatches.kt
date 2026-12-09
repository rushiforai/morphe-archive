// patches/src/main/kotlin/app/zaxor/patches/facebook/media/FacebookWaveOMediaDownloadsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 15 Wave O Native Downloads & Video/Audio Playback Patches (589.0.0.103.55)
// Adapted from SysAdminDoc/HushFacebook v0.27.0 (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_DOWNLOADS
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_VIDEO_AUDIO
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMERSIVE_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.MAIN_TAB_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.PROFILE_FRAGMENT_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_FEED_MEDIA_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_PLAYER_NAV_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookDispatchTouchHooked
import app.zaxor.patches.facebook.shared.ensureFacebookGrootPlayerHooked
import app.zaxor.patches.facebook.shared.ensureFacebookPostMenuHooked
import app.zaxor.patches.facebook.shared.ensureFacebookVideoPlayerParamsHooked
import app.zaxor.patches.facebook.shared.fbHookBooleanReturns
import app.zaxor.patches.facebook.shared.fbHookFloatReturns
import app.zaxor.patches.facebook.shared.fbHookIntReturns
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbPrependVoidGate
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private fun hookMediaByStrings(
    needles: List<String>,
    boolReturnSig: String? = null,
    intReturnSig: String? = null,
    floatReturnSig: String? = null,
    voidGateSig: String? = null,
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
            m.returnType == "Z" && boolReturnSig != null -> {
                if (fbHookBooleanReturns(mut, boolReturnSig) > 0) hooked++
            }
            m.returnType == "I" && intReturnSig != null -> {
                if (fbHookIntReturns(mut, intReturnSig) > 0) hooked++
            }
            m.returnType == "F" && floatReturnSig != null -> {
                if (fbHookFloatReturns(mut, floatReturnSig) > 0) hooked++
            }
            m.returnType == "V" && voidGateSig != null -> {
                if (fbPrependVoidGate(mut, voidGateSig)) hooked++
            }
        }
    }
    return hooked
}

// ==================== 20. Download Any Photo ====================

@Suppress("unused")
val facebookDownloadPhotoPatch = patch(
    name = "Download any photo",
    description = "Unlocks native photo downloads and injects a 'Save photo (Facebook X0R)' action into post three-dot menus.",
    default = true,
) {
    category(CATEGORY_DOWNLOADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookPostMenuHooked()
        hookMediaByStrings(
            needles = listOf("newSavePhotoAction", "subscribeToEncodedImage"),
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->allowPhotoDownload(Z)Z",
        )
        markFacebookFeatureApplied(FacebookFeatureId.DOWNLOAD_PHOTO)
    }
}

// ==================== 21. Download Any Video ====================

@Suppress("unused")
val facebookDownloadVideoPatch = patch(
    name = "Download any video",
    description = "Captures VideoPlayerParams media streams and injects a 'Download video (Facebook X0R)' action into post three-dot menus.",
    default = true,
) {
    category(CATEGORY_DOWNLOADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookVideoPlayerParamsHooked()
        ensureFacebookPostMenuHooked()
        markFacebookFeatureApplied(FacebookFeatureId.DOWNLOAD_VIDEO)
    }
}

// ==================== 22. Download Any Reel ====================

@Suppress("unused")
val facebookDownloadReelPatch = patch(
    name = "Download any reel",
    description = "Captures Reels VideoPlayerParams streams and adds native Reel download actions to post & Reel menus.",
    default = true,
) {
    category(CATEGORY_DOWNLOADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookVideoPlayerParamsHooked()
        ensureFacebookPostMenuHooked()
        // Also hook Reel menu fillers taking (Menu, View, ...) if present
        val reelMenus = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
                val ps = m.parameterTypes.map { it.toString() }
                if (ps.size >= 2 && ps[0] == "Landroid/view/Menu;" && ps[1] == "Landroid/view/View;" &&
                    (methodContainsString(m, "fds_control_download_video") || methodContainsString(m, "fds_control_clear_mode"))
                ) {
                    reelMenus += m
                }
            }
        }
        for (m in reelMenus) {
            val mut = findMutableFbMethod(m)
            val menuReg = mut.fbParamRegisterName(0)
            val viewReg = mut.fbParamRegisterName(1)
            mut.addInstruction(
                0,
                "invoke-static/range { $menuReg .. $viewReg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->onReelMoreMenuFilled(Landroid/view/Menu;Landroid/view/View;)V",
            )
        }
        markFacebookFeatureApplied(FacebookFeatureId.DOWNLOAD_REEL)
    }
}

// ==================== 23. Download Any Story ====================

@Suppress("unused")
val facebookDownloadStoryPatch = patch(
    name = "Download any story",
    description = "Unlocks Story photo & video saving in StoryViewerMoreButtonCallback and captures active Story media streams.",
    default = true,
) {
    category(CATEGORY_DOWNLOADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookVideoPlayerParamsHooked()
        val moreBtnDesc = "Lcom/facebook/stories/viewer/ui/buckets/regular/topbar/menu/StoryViewerMoreButtonCallback;"
        var hooked = 0
        classDefByOrNull(moreBtnDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "Z" && fbHookBooleanReturns(m, "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->allowPhotoDownload(Z)Z") > 0) {
                    hooked++
                }
            }
        }
        hooked += hookMediaByStrings(
            needles = listOf("save_story_attempted"),
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->allowPhotoDownload(Z)Z",
        )
        if (hooked == 0 && classDefByOrNull(moreBtnDesc) == null) {
            throw PatchException("Facebook Download Story: Neither StoryViewerMoreButtonCallback nor save_story_attempted found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.DOWNLOAD_STORY)
    }
}

// ==================== 24. Keep Playing in Background ====================

@Suppress("unused")
val facebookVideoBackgroundPlayPatch = patch(
    name = "Keep playing in background",
    description = "Enables BackgroundPlaybackManager eligibility and prevents FbGrootPlayer from pausing when Facebook moves to the background or screen turns off.",
    default = true,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        val mgrDesc = "Lcom/facebook/video/bgplayback/manager/BackgroundPlaybackManager;"
        classDefByOrNull(mgrDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                val ln = m.name.lowercase()
                if (m.returnType == "Z" &&
                    (ln.contains("eligible") || ln.contains("allow") || ln.contains("enable") ||
                        ln.contains("background") || ln.contains("canplay") || ln.contains("should") ||
                        methodContainsString(m, "background"))
                ) {
                    fbHookBooleanReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableBackgroundPlay(Z)Z")
                }
            }
        }
        hookMediaByStrings(
            needles = listOf("BackgroundPlaybackManager.onBackground", "FullscreenBackgroundPlaybackHandler"),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableBackgroundPlay(Z)Z",
        )
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_BACKGROUND_PLAY)
    }
}

// ==================== 25. Picture-in-Picture Mode ====================

private val pipManifestPatch = resourcePatch {
    execute {
        val mainName = MAIN_TAB_ACTIVITY_DESC.removePrefix("L").removeSuffix(";").replace('/', '.')
        val immName = IMMERSIVE_ACTIVITY_DESC.removePrefix("L").removeSuffix(";").replace('/', '.')
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == mainName || name == immName || name.endsWith(".FbMainTabActivity") || name.endsWith(".ImmersiveActivity")) {
                    el.setAttribute("android:supportsPictureInPicture", "true")
                }
            }
        }
    }
}

@Suppress("unused")
val facebookVideoPictureInPicturePatch = patch(
    name = "Picture-in-picture mode",
    description = "Enables Android supportsPictureInPicture on FbMainTabActivity & ImmersiveActivity and unlocks Facebook's Reels/Video PiP eligibility checks.",
    default = true,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch, pipManifestPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        val pipSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enablePictureInPicture(Z)Z"
        var hooked = hookMediaByStrings(
            needles = listOf("fb_shorts_viewer_pip", "reels_pip_container"),
            boolReturnSig = pipSig,
        )
        val cfgDesc = "Lcom/facebook/video/reels/pip/ui/ReelsPipViewerConfig;"
        classDefByOrNull(cfgDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "Z" && fbHookBooleanReturns(m, pipSig) > 0) {
                    hooked++
                }
            }
        }

        // Android 12+ Reels PiP surface-check arming gates (zero-Redex discovery via android.software.picture_in_picture).
        val fn0Desc = "Lkotlin/jvm/functions/Function0;"
        fun Method.methodCalls(): List<Pair<Int, MethodReference>> =
            implementation?.instructions?.mapIndexedNotNull { idx, insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { idx to it }
            } ?: emptyList()

        fun MethodReference.isPipSurfaceCheck(): Boolean =
            returnType == "Z" &&
                parameterTypes.size == 3 &&
                parameterTypes[1].toString() == fn0Desc &&
                parameterTypes[2].toString() == fn0Desc

        fun wrapPipSurfaceCheck(method: Method, callIndex: Int): Boolean {
            val mut = findMutableFbMethod(method)
            val insns = mut.implementation?.instructions?.toList() ?: return false
            if (callIndex + 1 >= insns.size || insns[callIndex + 1].opcode != Opcode.MOVE_RESULT) return false
            val reg = (insns[callIndex + 1] as OneRegisterInstruction).registerA
            mut.addInstructions(
                callIndex + 2,
                """
                    invoke-static/range { v$reg .. v$reg }, $pipSig
                    move-result v$reg
                """.trimIndent(),
            )
            return true
        }

        val deviceChecks = mutableListOf<Method>()
        val reelsTabArms = mutableListOf<Method>()
        val reelPlayArms = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (m.returnType == "Z" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/app/Activity;") &&
                    methodContainsString(m, "android.software.picture_in_picture")
                ) {
                    deviceChecks += m
                } else if (m.returnType == "V" &&
                    methodContainsString(m, "ai_styles_drafts") &&
                    methodContainsString(m, "ai_styles_receiver") &&
                    methodContainsString(m, "fb_shorts_viewer")
                ) {
                    reelsTabArms += m
                } else if (m.returnType == "V" &&
                    methodContainsString(m, "VideoHomeDataControllerImpl.onLeaveFbShortsAdsView") &&
                    methodContainsString(m, "UNIFIED_PLAYER_VDD_IN_WARION")
                ) {
                    reelPlayArms += m
                }
            }
        }
        val deviceCheck = deviceChecks.singleOrNull()
        if (deviceCheck != null) {
            val dcSig = deviceCheck.parameterTypes.joinToString("")
            fun Method.deviceCheckIndexOrNull(): Int? =
                methodCalls().singleOrNull { (_, ref) ->
                    ref.definingClass == deviceCheck.definingClass &&
                        ref.name == deviceCheck.name &&
                        ref.parameterTypes.joinToString("") == dcSig
                }?.first

            reelsTabArms.singleOrNull()?.let { arm ->
                val dcIdx = arm.deviceCheckIndexOrNull()
                if (dcIdx != null) {
                    val helperRef = arm.methodCalls().lastOrNull { (idx, ref) ->
                        idx < dcIdx &&
                            ref.definingClass == arm.definingClass &&
                            ref.returnType == "Z" &&
                            ref.parameterTypes.size == 1
                    }?.second
                    if (helperRef != null) {
                        val helperSig = helperRef.parameterTypes.joinToString("")
                        val helper = classDefByOrNull(helperRef.definingClass)?.methods?.singleOrNull {
                            it.name == helperRef.name &&
                                it.returnType == "Z" &&
                                it.parameterTypes.joinToString("") == helperSig
                        }
                        val checkIdx = helper?.methodCalls()?.lastOrNull { (_, ref) -> ref.isPipSurfaceCheck() }?.first
                        if (helper != null && checkIdx != null && wrapPipSurfaceCheck(helper, checkIdx)) {
                            hooked++
                        }
                    }
                }
            }

            reelPlayArms.singleOrNull()?.let { arm ->
                val dcIdx = arm.deviceCheckIndexOrNull()
                if (dcIdx != null) {
                    val checkIdx = arm.methodCalls().lastOrNull { (idx, ref) ->
                        idx < dcIdx && ref.isPipSurfaceCheck()
                    }?.first
                    if (checkIdx != null && wrapPipSurfaceCheck(arm, checkIdx)) {
                        hooked++
                    }
                }
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_PICTURE_IN_PICTURE)
    }
}

// ==================== 26. Default Playback Quality ====================

@Suppress("unused")
val facebookDefaultPlaybackQualityPatch = patch(
    name = "Default playback quality",
    description = "Applies your chosen default video resolution (1080p/720p/480p/360p) via HeroServicePlayer.setCustomQualityInternal and AbrContextAwareConfiguration.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val setters = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "HeroServicePlayer.setCustomQualityInternal")) {
                    setters += m
                }
            }
        }
        for (m in setters) {
            val mut = findMutableFbMethod(m)
            val strIdx = mut.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
            if (strIdx >= 0) {
                val reg = mut.fbParamRegisterName(strIdx)
                mut.addInstructions(
                    0,
                    """
                        invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->selectDefaultVideoQuality(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object $reg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        val abrDesc = "Lcom/facebook/exoplayer/formatevaluator/configuration/AbrContextAwareConfiguration;"
        classDefByOrNull(abrDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "I" && m.parameterTypes.isEmpty() && m.implementation != null &&
                    (m.name.contains("MaxBitrate") || m.name.contains("InitialBitrate"))
                ) {
                    if (fbHookIntReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->selectMaxVideoBitrateKbps(I)I") > 0) {
                        hooked++
                    }
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Default Playback Quality: Neither HeroServicePlayer.setCustomQualityInternal nor AbrContextAwareConfiguration matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.DEFAULT_PLAYBACK_QUALITY)
    }
}

// ==================== 27. Keep Feed Videos Muted ====================

@Suppress("unused")
val facebookKeepFeedVideosMutedPatch = patch(
    name = "Keep feed videos muted",
    description = "Keeps feed and story videos muted across sessions and after closing fullscreen video playback.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val hooked = hookMediaByStrings(
            needles = listOf(
                "stories_video_default_audible",
                "WarionSoundStateManager.restoreSoundToggleState",
                "sound_on_when_exit",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->keepFeedVideoMuted(Z)Z",
            floatReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterStoryVolume(F)F",
        )
        if (hooked == 0) {
            // Also ensure GrootPlayer hook can enforce mute policy cleanly
            ensureFacebookGrootPlayerHooked()
        }
        markFacebookFeatureApplied(FacebookFeatureId.KEEP_FEED_VIDEOS_MUTED)
    }
}

// ==================== 28. Tap to Play (Strict No-Autoplay) ====================

@Suppress("unused")
val facebookVideoTapToPlayPatch = patch(
    name = "Tap to play (no autoplay)",
    description = "Blocks feed video autoplay on FbGrootPlayer and VideoAutoPlaySettingsChecker until you explicitly tap the screen.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDispatchTouchHooked()
        ensureFacebookGrootPlayerHooked()
        hookMediaByStrings(
            needles = listOf("Shared preference is expected to be present in VideoAutoPlaySettingsChecker but was null"),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->allowAutoPlay(Z)Z",
        )
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_TAP_TO_PLAY)
    }
}

// ==================== 29. Resume Long Videos ====================

@Suppress("unused")
val facebookResumeLongVideosPatch = patch(
    name = "Resume long videos",
    description = "Remembers playback position locally for long videos via FbGrootPlayer bind, seek, and release hooks keyed by VideoPlayerParams.",
    default = true,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookVideoPlayerParamsHooked()
        ensureFacebookGrootPlayerHooked()
        markFacebookFeatureApplied(FacebookFeatureId.RESUME_LONG_VIDEOS)
    }
}

// ==================== 30. Video Buffer & Background Wakeup Fix ====================

@Suppress("unused")
val facebookVideoBufferTuningPatch = patch(
    name = "Video buffer & ExoPlayer wakeup fix",
    description = "Tunes video LoadControl buffer watermarks and fixes ExoPlayerImplInternal's 10ms background wake-up battery drain.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = hookMediaByStrings(
            needles = listOf(
                "Target buffer size reached with less than 500ms of buffered media data.",
                "ExoPlayerImplInternal",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->shouldRestExoWakeup(Z)Z",
            intReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterBufferMs(I)I",
        )
        if (hooked == 0) {
            val loadControls = mutableListOf<Method>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                for (m in cd.methods) {
                    if (m.name == "shouldContinueLoading" && m.returnType == "Z" && m.implementation != null) {
                        loadControls += m
                    }
                }
            }
            for (m in loadControls) {
                if (fbHookBooleanReturns(findMutableFbMethod(m), "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->shouldRestExoWakeup(Z)Z") > 0) {
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Video Buffer Tuning: No ExoPlayerImplInternal or LoadControl anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_BUFFER_TUNING)
    }
}

// ==================== 31. Frame Step Seeking ====================

@Suppress("unused")
val facebookVideoFrameStepPatch = patch(
    name = "Frame step seeking",
    description = "Hooks FbGrootPlayer frame-accurate seek pipeline for step-by-step paused video inspection.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        var foundTrigger = false
        classDefForEach { cd ->
            if (foundTrigger || isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { methodContainsString(it, "BY_INITIAL_FRAME_PERFECT_SEEK") ||
                    methodContainsString(it, "FbGrootPlayer.attachPlayerViewInternal") }
            ) {
                foundTrigger = true
            }
        }
        if (!foundTrigger) {
            throw PatchException("Facebook Frame Step: Neither BY_INITIAL_FRAME_PERFECT_SEEK nor attachPlayerViewInternal found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_FRAME_STEP)
    }
}

// ==================== 32. Skip Silent Parts ====================

@Suppress("unused")
val facebookVideoSkipSilencePatch = patch(
    name = "Skip silent parts",
    description = "Activates ExoPlayer's native AudioSink silence-skipping mode on video and Reels playback.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val listeners = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "onSkipSilenceEnabledChanged" &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("Z") &&
                    m.implementation != null
                ) {
                    listeners += m
                }
            }
        }
        for (m in listeners) {
            val mut = findMutableFbMethod(m)
            val pReg = mut.fbParamRegisterName(0)
            mut.addInstructions(
                0,
                """
                    invoke-static/range { $pReg .. $pReg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableSkipSilence(Z)Z
                    move-result $pReg
                """.trimIndent(),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Skip Silent Parts: No onSkipSilenceEnabledChanged(Z)V anchors found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.VIDEO_SKIP_SILENCE)
    }
}

// ==================== 33. Pinch to Zoom Media & Profiles ====================

@Suppress("unused")
val facebookPinchToZoomPatch = patch(
    name = "Pinch to zoom media & profiles",
    description = "Enables two-finger pinch-to-zoom across Stories, videos, photos, and ProfileFragment via ScaleGestureDetector.",
    default = true,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDispatchTouchHooked()
        classDefByOrNull(PROFILE_FRAGMENT_DESC)?.let { cd ->
            val mutCd = mutableClassDefBy(cd.type)
            val onViewCreated = mutCd.methods.firstOrNull {
                it.name == "onViewCreated" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    it.implementation != null
            }
            if (onViewCreated != null) {
                val viewReg = onViewCreated.fbParamRegisterName(0)
                onViewCreated.addInstruction(
                    0,
                    "invoke-static/range { $viewReg .. $viewReg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onProfileViewCreated(Landroid/view/View;)V",
                )
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.PINCH_TO_ZOOM)
    }
}

// ==================== 34. Keep Progress Bar & Controls Visible ====================

@Suppress("unused")
val facebookKeepProgressBarPatch = patch(
    name = "Keep progress bar & controls visible",
    description = "Forces scrubbers to stay visible on short and long Reels and suppresses FeedFullscreenVideoControlsPlugin auto-hide.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = hookMediaByStrings(
            needles = listOf(
                "FbShortsViewerBottomSeekBarPlugin",
                "VDDScrubberPlugin.updateToActiveScrubber",
                "VDDScrubberPlugin.updateToPassiveScrubber",
                "UDDScrubberBasePlugin.updateProgress",
                "VideoControlsExtension",
                "ai_styles_drafts",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->keepProgressBarVisible(Z)Z",
        )
        val fsControlsDesc = "Lcom/facebook/feed/video/fullscreen/orion/FeedFullscreenVideoControlsPlugin;"
        val fsClass = classDefByOrNull(fsControlsDesc)
        // Check both FeedFullscreenVideoControlsPlugin AND its superclass (585–589 fade timer lives in superclass)
        val controlClasses = listOfNotNull(fsClass?.type, fsClass?.superclass).distinct()
        for (clsType in controlClasses) {
            classDefByOrNull(clsType)?.let { cd ->
                for (m in mutableClassDefBy(cd.type).methods) {
                    if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                    val callsFadeTimer = m.implementation!!.instructions.any { insn ->
                        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                        ref != null && ref.definingClass == "Landroid/os/Handler;" &&
                            (ref.name == "sendEmptyMessageDelayed" || ref.name == "postDelayed")
                    }
                    if (callsFadeTimer && m.returnType == "V") {
                        if (fbPrependVoidGate(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->suppressControlsAutoHide()Z")) {
                            hooked++
                        }
                    } else if (m.returnType == "Z" && fbHookBooleanReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->keepProgressBarVisible(Z)Z") > 0) {
                        hooked++
                    }
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Keep Progress Bar: No scrubber or FeedFullscreenVideoControlsPlugin anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.KEEP_PROGRESS_BAR)
    }
}
