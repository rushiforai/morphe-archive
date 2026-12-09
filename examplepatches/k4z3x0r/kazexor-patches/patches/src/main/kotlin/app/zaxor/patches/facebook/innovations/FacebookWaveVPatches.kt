// patches/src/main/kotlin/app/zaxor/patches/facebook/innovations/FacebookWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Wave V Facebook Parity & Original Capability Patches (Zero-Redex, Non-Root)

package app.zaxor.patches.facebook.innovations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_ADS
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_CHATS_NAV
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_COMMENTS_SEARCH
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_FEED_AI
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_INNOVATIONS
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_REELS_STORIES
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SYSTEM
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_VIDEO_AUDIO
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.FRAGMENT_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.MAIN_TAB_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_V_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.currentFacebookState
import app.zaxor.patches.facebook.shared.ensureFacebookDispatchTouchHooked
import app.zaxor.patches.facebook.shared.ensureFacebookFeedFunnelHooked
import app.zaxor.patches.facebook.shared.ensureFacebookGrootPlayerHooked
import app.zaxor.patches.facebook.shared.ensureFacebookLifecycleHooked
import app.zaxor.patches.facebook.shared.ensureFacebookPostMenuHooked
import app.zaxor.patches.facebook.shared.ensureFacebookReelPagesHooked
import app.zaxor.patches.facebook.shared.ensureFacebookSearchResultsHooked
import app.zaxor.patches.facebook.shared.ensureFacebookTabBarFilterHooked
import app.zaxor.patches.facebook.shared.ensureFacebookVideoPlayerParamsHooked
import app.zaxor.patches.facebook.shared.fbDescriptor
import app.zaxor.patches.facebook.shared.fbHookBooleanReturns
import app.zaxor.patches.facebook.shared.fbHookFloatReturns
import app.zaxor.patches.facebook.shared.fbHookIntReturns
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbPrependNullGate
import app.zaxor.patches.facebook.shared.fbPrependVoidGate
import app.zaxor.patches.facebook.shared.findLifecycleMethodInHierarchy
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.formatStaticInvokeCall
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

private fun hookWaveVByStrings(
    needles: List<String>,
    boolReturnSig: String? = null,
    intReturnSig: String? = null,
    floatReturnSig: String? = null,
    voidGateSig: String? = null,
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
            m.returnType.startsWith("L") && nullGateSig != null -> {
                if (fbPrependNullGate(mut, nullGateSig)) hooked++
            }
        }
    }
    return hooked
}

// ==================== 1. Bottom-Anchored Navigation Tab Bar ====================

@Suppress("unused")
val facebookBottomAnchoredTabBarPatch = patch(
    name = "Bottom-anchored navigation tab bar",
    description = "Anchors the main navigation tab strip to the bottom of FbMainTabActivity with safe system inset padding for ergonomic one-handed reach.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookTabBarFilterHooked()

        findLifecycleMethodInHierarchy(MAIN_TAB_ACTIVITY_DESC, "onResume", emptyList(), "V")?.let { onResume ->
            val key = "wavev:bottomTab:${onResume.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                onResume.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $WAVE_V_HOOKS_CLASS->applyBottomAnchoredTabBar(Landroid/app/Activity;)V",
                )
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "fb4a_bottom_tabs_override_enabled",
                "TabBarViewPager.init",
            ),
            boolReturnSig = "$WAVE_V_HOOKS_CLASS->forceBottomAnchoredTabsFlag(Z)Z",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_BOTTOM_ANCHORED_TAB_BAR)
    }
}

// ==================== 2. Comment Sheet Layout & Compact Options ====================

@Suppress("unused")
val facebookCommentSheetCompactOptionsPatch = patch(
    name = "Comment sheet layout & compact options",
    description = "Adds compact row density, clearer timestamps, and streamlined reaction-strip layout overrides for comment sheets.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()

        findLifecycleMethodInHierarchy(FRAGMENT_ACTIVITY_DESC, "onResume", emptyList(), "V")?.let { onResume ->
            val key = "wavev:compactCommentSheet:${onResume.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                onResume.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $WAVE_V_HOOKS_CLASS->applyCompactCommentSheetLayout(Landroid/app/Activity;)V",
                )
            }
        }

        val popoverDesc = "Lcom/facebook/ufiservices/flyout/params/PopoverParams;"
        classDefByOrNull(popoverDesc)?.let { cd ->
            for (ctor in mutableClassDefBy(cd.type).methods.filter { it.name == "<init>" && it.implementation != null }) {
                val fIdx = ctor.parameterTypes.indexOfFirst { it.toString() == "F" }
                if (fIdx >= 0) {
                    val reg = ctor.fbParamRegisterName(fIdx)
                    val key = "wavev:popoverRatio:${ctor.fbDescriptor()}"
                    if (currentFacebookState().hookedMethods.add(key)) {
                        ctor.addInstructions(
                            0,
                            """
                                invoke-static/range { $reg .. $reg }, $WAVE_V_HOOKS_CLASS->overrideCompactCommentSheetRatio(F)F
                                move-result $reg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "CommentActionsWithSimplifiedReactionsComponent",
                "CommentFlyoutTopContentSocket",
            ),
            boolReturnSig = "$WAVE_V_HOOKS_CLASS->enableCompactCommentOptions(Z)Z",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_COMMENT_SHEET_COMPACT_OPTIONS)
    }
}

// ==================== 3. Hide Marketplace & Watch Promo Banners ====================

@Suppress("unused")
val facebookHideMarketplaceWatchBannersPatch = patch(
    name = "Hide Marketplace & Watch promo banners",
    description = "Filters promotional carousel headers, upsell cards, and promo banners from Marketplace and Watch feeds.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        ensureFacebookReelPagesHooked()

        val callbacksDesc = "Lcom/facebook/fbreactmodules/network/FBTigonRequest\$FBTigonCallbacks;"
        classDefByOrNull(callbacksDesc)?.let { cd ->
            val mutCd = mutableClassDefBy(cd.type)
            for (m in mutCd.methods) {
                if (m.implementation == null || m.name == "<init>" || m.name == "<clinit>") continue
                val strIdx = m.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
                if (strIdx >= 0 && (methodContainsString(m, "didReceiveNetworkData") ||
                        methodContainsString(m, "didReceiveNetworkIncrementalData"))
                ) {
                    val key = "wavev:mpWatchJson:${m.fbDescriptor()}"
                    if (currentFacebookState().hookedMethods.add(key)) {
                        val reg = m.fbParamRegisterName(strIdx)
                        m.addInstructions(
                            0,
                            """
                                invoke-static/range { $reg .. $reg }, $WAVE_V_HOOKS_CLASS->filterMarketplaceAndWatchBannerJson(Ljava/lang/String;)Ljava/lang/String;
                                move-result-object $reg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "MarketplacePromoBanner",
                "WatchPromoBanner",
                "VideoHomePromoHeader",
                "MarketplaceUpsell",
                "WatchUpsell",
            ),
            boolReturnSig = "$WAVE_V_HOOKS_CLASS->keepMarketplaceWatchBanner(Z)Z",
            voidGateSig = "$WAVE_V_HOOKS_CLASS->shouldHideMarketplaceWatchBanner()Z",
            nullGateSig = "$WAVE_V_HOOKS_CLASS->shouldHideMarketplaceWatchBanner()Z",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_HIDE_MARKETPLACE_WATCH_BANNERS)
    }
}

// ==================== 4. Video & Photo CDN Quality Preference ====================

@Suppress("unused")
val facebookMediaCdnQualityPreferencePatch = patch(
    name = "Video & photo CDN quality preference",
    description = "Exposes High, Balanced, and Data-Saver media quality policies wired into HeroServicePlayer, AbrContextAwareConfiguration, and media decode hooks.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookVideoPlayerParamsHooked()
        ensureFacebookGrootPlayerHooked()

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
                val key = "wavev:cdnQual:${mut.fbDescriptor()}"
                if (currentFacebookState().hookedMethods.add(key)) {
                    val reg = mut.fbParamRegisterName(strIdx)
                    mut.addInstructions(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_V_HOOKS_CLASS->applyMediaCdnQualityLabel(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object $reg
                        """.trimIndent(),
                    )
                }
            }
        }

        val abrDesc = "Lcom/facebook/exoplayer/formatevaluator/configuration/AbrContextAwareConfiguration;"
        classDefByOrNull(abrDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "I" && m.parameterTypes.isEmpty() && m.implementation != null &&
                    (m.name.contains("MaxBitrate") || m.name.contains("InitialBitrate"))
                ) {
                    fbHookIntReturns(m, "$WAVE_V_HOOKS_CLASS->applyMediaCdnBitratePolicy(I)I")
                }
            }
        }

        val decodeOptionsDesc = "Lcom/facebook/imagepipeline/common/ImageDecodeOptions;"
        classDefByOrNull(decodeOptionsDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "I" && m.parameterTypes.isEmpty() && m.implementation != null &&
                    m.name.contains("Sample", ignoreCase = true)
                ) {
                    fbHookIntReturns(m, "$WAVE_V_HOOKS_CLASS->resolvePhotoDecodeSampleSize(I)I")
                }
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.FB_MEDIA_CDN_QUALITY_PREFERENCE)
    }
}

// ==================== 5. Stories Hold-to-Pause & Tap-Zone Sensitivity ====================

@Suppress("unused")
val facebookStoryHoldPauseSensitivityPatch = patch(
    name = "Stories hold-to-pause & tap-zone sensitivity",
    description = "Adds configurable hold-to-pause delay threshold and left/right edge tap-zone margins inside the Story viewer.",
    default = false,
) {
    category(CATEGORY_REELS_STORIES)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookDispatchTouchHooked()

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
        taps.singleOrNull()?.let { tapMethod ->
            val mut = findMutableFbMethod(tapMethod)
            val key = "wavev:storySensitivity:${mut.fbDescriptor()}"
            if (mut.fbLocalRegisterCount() >= 1 && currentFacebookState().hookedMethods.add(key)) {
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p2 }, $WAVE_V_HOOKS_CLASS->shouldSuppressStoryTapForSensitivity(Landroid/view/MotionEvent;Landroid/view/View;)Z
                        move-result v0
                        if-eqz v0, :zaxor_wavev_story_tap_orig
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_wavev_story_tap_orig", first),
                )
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "StoryViewerLongPress",
                "StoryViewerTapController",
                "story_hold_to_pause",
            ),
            intReturnSig = "$WAVE_V_HOOKS_CLASS->applyStoryHoldPauseDelayMs(I)I",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_STORY_HOLD_PAUSE_SENSITIVITY)
    }
}

// ==================== 6. Hide People You May Know in Groups & Search ====================

@Suppress("unused")
val facebookHidePymkGroupsSearchPatch = patch(
    name = "Hide People You May Know in Groups & Search",
    description = "Extends People You May Know and friend-suggestion module filtering into Groups feeds and Facebook Search results.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        ensureFacebookSearchResultsHooked()

        val userSession = "Lcom/facebook/auth/usersession/FbUserSession;"
        val graphqlResult = "Lcom/facebook/graphql/executor/GraphQLResult;"
        val searchContext = "Lcom/facebook/search/results/model/SearchResultsMutableContext;"

        val builders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null) continue
                val params = m.parameterTypes.map { it.toString() }
                if (params.size >= 3 &&
                    params[0] == userSession &&
                    params[1] == graphqlResult &&
                    params[2] == searchContext &&
                    m.returnType.startsWith("L") &&
                    !m.returnType.startsWith("Ljava/")
                ) {
                    builders += m
                }
            }
        }
        builders.map { it.returnType }.distinct().singleOrNull()?.let { pageType ->
            val mutPage = mutableClassDefBy(pageType)
            val pageCtor = mutPage.methods
                .filter { m ->
                    m.name == "<init>" && m.implementation != null &&
                        m.parameterTypes.count { it.toString() == IMMUTABLE_LIST_DESC } >= 3
                }
                .maxByOrNull { it.parameterTypes.size }
            if (pageCtor != null) {
                val firstListIdx = pageCtor.parameterTypes.indexOfFirst { it.toString() == IMMUTABLE_LIST_DESC }
                val key = "wavev:pymkSearch:${pageCtor.fbDescriptor()}"
                if (firstListIdx >= 0 && currentFacebookState().hookedMethods.add(key)) {
                    val listReg = pageCtor.fbParamRegisterName(firstListIdx)
                    val origFirst = pageCtor.getInstruction(0)
                    pageCtor.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { $listReg .. $listReg }, $WAVE_V_HOOKS_CLASS->filterPymkGroupsSearchModules(Ljava/util/List;)Ljava/util/List;
                            move-result-object $listReg
                            if-eqz $listReg, :zaxor_wavev_pymk_copy_skip
                            invoke-static/range { $listReg .. $listReg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
                            move-result-object $listReg
                        """.trimIndent(),
                        ExternalLabel("zaxor_wavev_pymk_copy_skip", origFirst),
                    )
                }
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "GroupsPeopleYouMayKnow",
                "PYMK_GROUPS",
                "SEARCH_PYMK",
                "PeopleYouMayKnowSearch",
                "PaginatedGroupsPeopleYouMayInviteFeedUnit",
            ),
            boolReturnSig = "$WAVE_V_HOOKS_CLASS->shouldHidePymkGroupSearchElement(Z)Z",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_HIDE_PYMK_GROUPS_SEARCH)
    }
}

// ==================== 7. Quick Copy Post Clean Text & Link ====================

@Suppress("unused")
val facebookQuickCopyPostCleanPatch = patch(
    name = "Quick copy post clean text & link",
    description = "Adds a one-tap post overflow menu action copying clean post text and tracking-stripped permalink URL.",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookPostMenuHooked()

        val menuDesc = "Landroid/view/Menu;"
        val viewDesc = "Landroid/view/View;"
        val playerOriginDesc = "Lcom/facebook/video/common/playerorigin/PlayerOrigin;"
        val videoMenus = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType == "V" && m.implementation != null && methodContainsString(m, "VideoFeedStoryMenuHelper")) {
                    val ps = m.parameterTypes.map { it.toString() }
                    if (ps.size >= 3 && ps[0] == menuDesc && ps[1] == viewDesc &&
                        ps[2].startsWith("L") && ps.last() == playerOriginDesc
                    ) {
                        videoMenus += m
                    }
                }
            }
        }
        videoMenus.singleOrNull()?.let { videoMenu ->
            val mutMenu = findMutableFbMethod(videoMenu)
            val key = "wavev:quickCopyMenu:${mutMenu.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                val rMenu = mutMenu.fbParamRegisterName(0)
                val rProps = mutMenu.fbParamRegisterName(2)
                mutMenu.addInstruction(
                    0,
                    "invoke-static/range { $rMenu .. $rProps }, $WAVE_V_HOOKS_CLASS->onPostMenuOpeningForQuickCopy(Landroid/view/Menu;Landroid/view/View;Ljava/lang/Object;)V",
                )
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.FB_QUICK_COPY_POST_CLEAN)
    }
}

// ==================== 8. Compact Nested Comment Reply Indentation ====================

@Suppress("unused")
val facebookCompactCommentRepliesPatch = patch(
    name = "Compact nested comment reply indentation",
    description = "Tightens deep nested comment reply margins so multi-level reply threads remain readable on narrow screens.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()

        findLifecycleMethodInHierarchy(FRAGMENT_ACTIVITY_DESC, "onResume", emptyList(), "V")?.let { onResume ->
            val key = "wavev:compactReplyIndent:${onResume.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                onResume.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $WAVE_V_HOOKS_CLASS->applyCompactCommentReplyIndentation(Landroid/app/Activity;)V",
                )
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "CommentReplyIndentation",
                "reply_indent",
                "updateState:CommentSection.expandReplySection",
                "ViewMoreRepliesComponent.render",
            ),
            intReturnSig = "$WAVE_V_HOOKS_CLASS->clampCommentReplyIndentPx(I)I",
            floatReturnSig = "$WAVE_V_HOOKS_CLASS->clampCommentReplyIndentDp(F)F",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_COMPACT_COMMENT_REPLIES)
    }
}

// ==================== 9. Auto-Mute Autoplay Videos on Cellular Data ====================

@Suppress("unused")
val facebookAutoMuteCellularVideosPatch = patch(
    name = "Auto-mute autoplay videos on cellular data",
    description = "Checks ConnectivityManager.isActiveNetworkMetered() to automatically mute feed and Watch autoplay videos on cellular data while keeping Wi-Fi audio intact.",
    default = false,
) {
    category(CATEGORY_VIDEO_AUDIO)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        ensureFacebookVideoPlayerParamsHooked()

        val plays = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.implementation != null &&
                    methodContainsString(m, "FbGrootPlayer.play")
                ) {
                    plays += m
                }
            }
        }
        plays.singleOrNull()?.let { play ->
            val mutPlay = findMutableFbMethod(play)
            val key = "wavev:cellularMutePlay:${mutPlay.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                mutPlay.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $WAVE_V_HOOKS_CLASS->onGrootPlayerPlayCellularMute(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "stories_video_default_audible",
                "WarionSoundStateManager.restoreSoundToggleState",
                "sound_on_when_exit",
            ),
            boolReturnSig = "$WAVE_V_HOOKS_CLASS->shouldMuteAutoplayOnCellular(Z)Z",
            floatReturnSig = "$WAVE_V_HOOKS_CLASS->filterCellularVideoVolume(F)F",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_AUTO_MUTE_CELLULAR_VIDEOS)
    }
}

// ==================== 10. Hide Create Story & Create Reel Prompt Cards ====================

@Suppress("unused")
val facebookHideCreateStoryReelCardsPatch = patch(
    name = "Hide Create Story & Create Reel prompt cards",
    description = "Strips Create Story and Create Reel callout prompt cards from feed top surfaces and the Stories tray.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()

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
            val key = "wavev:createStoryTray:${mut.fbDescriptor()}"
            if (listIdx >= 0 && currentFacebookState().hookedMethods.add(key)) {
                val reg = mut.fbParamRegisterName(listIdx)
                val isImmut = mut.parameterTypes[listIdx].toString() == IMMUTABLE_LIST_DESC
                if (isImmut) {
                    val origFirst = mut.getInstruction(0)
                    mut.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_V_HOOKS_CLASS->filterCreateStoryReelTrayItems(Ljava/util/List;)Ljava/util/List;
                            move-result-object $reg
                            if-eqz $reg, :zaxor_wavev_create_story_copy_skip
                            invoke-static/range { $reg .. $reg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
                            move-result-object $reg
                        """.trimIndent(),
                        ExternalLabel("zaxor_wavev_create_story_copy_skip", origFirst),
                    )
                } else {
                    mut.addInstructions(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_V_HOOKS_CLASS->filterCreateStoryReelTrayItems(Ljava/util/List;)Ljava/util/List;
                            move-result-object $reg
                        """.trimIndent(),
                    )
                }
            }
        }

        hookWaveVByStrings(
            needles = listOf(
                "CreateStoryCard",
                "CreateReelCard",
                "StoryCreationCard",
                "ReelsCreationPrompt",
                "SelfStoryBucket",
                "CREATE_STORY_CARD",
            ),
            boolReturnSig = "$WAVE_V_HOOKS_CLASS->keepCreateStoryReelCard(Z)Z",
            voidGateSig = "$WAVE_V_HOOKS_CLASS->shouldHideCreateStoryReelCard()Z",
            nullGateSig = "$WAVE_V_HOOKS_CLASS->shouldHideCreateStoryReelCard()Z",
        )

        markFacebookFeatureApplied(FacebookFeatureId.FB_HIDE_CREATE_STORY_REEL_CARDS)
    }
}

// ==================== 11. Memory-Safe Image Decode Cap ====================

@Suppress("unused")
val facebookLowRamImageDecodeCapPatch = patch(
    name = "Memory-safe image decode cap",
    description = "Routes BitmapFactory decode calls through a bounded memory-pressure guard enforcing safe downsampling and RGB_565 config on low-RAM Android devices.",
    default = false,
) {
    category(CATEGORY_SYSTEM)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()

        val bmpFactoryDesc = "Landroid/graphics/BitmapFactory;"
        val optsDesc = "Landroid/graphics/BitmapFactory\$Options;"
        val bmpDesc = "Landroid/graphics/Bitmap;"
        val decodeByteArrayOrig = "decodeByteArray([BII$optsDesc)$bmpDesc"
        val decodeStreamOrig = "decodeStream(Ljava/io/InputStream;Landroid/graphics/Rect;$optsDesc)$bmpDesc"
        val decodeFileOrig = "decodeFile(Ljava/lang/String;$optsDesc)$bmpDesc"

        fun rewriteDecodeTarget(insn: Instruction): String? {
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return null
            val ref = insn.fbMethodRef() ?: return null
            if (ref.definingClass != bmpFactoryDesc) return null
            val sig = ref.name + ref.parameterTypes.joinToString("", "(", ")") + ref.returnType
            return when (sig) {
                decodeByteArrayOrig ->
                    "$WAVE_V_HOOKS_CLASS->decodeByteArrayCapped([BII$optsDesc)$bmpDesc"
                decodeStreamOrig ->
                    "$WAVE_V_HOOKS_CLASS->decodeStreamCapped(Ljava/io/InputStream;Landroid/graphics/Rect;$optsDesc)$bmpDesc"
                decodeFileOrig ->
                    "$WAVE_V_HOOKS_CLASS->decodeFileCapped(Ljava/lang/String;$optsDesc)$bmpDesc"
                else -> null
            }
        }

        val owners = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { m -> m.implementation?.instructions?.any { rewriteDecodeTarget(it) != null } == true }) {
                owners += cd.type
            }
        }

        var hooked = 0
        for (ownerType in owners) {
            val mutOwner = mutableClassDefBy(ownerType)
            for (m in mutOwner.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, insn) ->
                    rewriteDecodeTarget(insn)?.let { Triple(idx, insn, it) }
                }
                for ((idx, insn, targetSig) in sites.asReversed()) {
                    val call = formatStaticInvokeCall(insn, targetSig) ?: continue
                    m.replaceInstruction(idx, call)
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Facebook Memory-Safe Image Decode Cap: No BitmapFactory.decode* call sites matched.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.FB_LOW_RAM_IMAGE_DECODE_CAP)
    }
}

// ==================== 12. Feed Scroll Position & Crash-Restore Bookmark ====================

@Suppress("unused")
val facebookFeedScrollPositionBookmarkPatch = patch(
    name = "Feed scroll position & crash-restore bookmark",
    description = "Locally persists the last viewed feed story ID and timestamp on FbMainTabActivity to restore reading context after restarts or crashes.",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookFeedFunnelHooked()

        findLifecycleMethodInHierarchy(MAIN_TAB_ACTIVITY_DESC, "onResume", emptyList(), "V")?.let { onResume ->
            val key = "wavev:bookmarkResume:${onResume.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                onResume.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $WAVE_V_HOOKS_CLASS->onMainFeedResumedRestoreBookmark(Landroid/app/Activity;)V",
                )
            }
        }

        findLifecycleMethodInHierarchy(MAIN_TAB_ACTIVITY_DESC, "onPause", emptyList(), "V")?.let { onPause ->
            val key = "wavev:bookmarkPause:${onPause.fbDescriptor()}"
            if (currentFacebookState().hookedMethods.add(key)) {
                onPause.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $WAVE_V_HOOKS_CLASS->onMainFeedPausedFlushBookmark(Landroid/app/Activity;)V",
                )
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.FB_FEED_SCROLL_POSITION_BOOKMARK)
    }
}
