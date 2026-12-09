// patches/src/main/kotlin/app/zaxor/patches/facebook/ads/FacebookWaveOAdsAndFeedPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 19 Wave O Ads, AI & Feed Reading Patches for Facebook X0R (589.0.0.103.55)
// Adapted from SysAdminDoc/HushFacebook v0.27.0 (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.ads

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
import app.zaxor.patches.facebook.shared.FacebookConstants.BASE_MODEL_WITH_TREE_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_ADS
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_FEED_AI
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.GRAPHQL_STORY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_FEED_MEDIA_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.currentFacebookState
import app.zaxor.patches.facebook.shared.ensureFacebookFeedFunnelHooked
import app.zaxor.patches.facebook.shared.ensureFacebookPluginSocketHooked
import app.zaxor.patches.facebook.shared.ensureFacebookPostMenuHooked
import app.zaxor.patches.facebook.shared.ensureFacebookReelPagesHooked
import app.zaxor.patches.facebook.shared.ensureFacebookSearchResultsHooked
import app.zaxor.patches.facebook.shared.fbBranchTargets
import app.zaxor.patches.facebook.shared.fbDescriptor
import app.zaxor.patches.facebook.shared.fbFindModelAccessor
import app.zaxor.patches.facebook.shared.fbHookBooleanReturns
import app.zaxor.patches.facebook.shared.fbHookFloatReturns
import app.zaxor.patches.facebook.shared.fbHookIntReturns
import app.zaxor.patches.facebook.shared.fbHookObjectReturns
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
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun wireStoryAccessorStub(stubName: String, accessor: Method) {
    val stub = mutableClassDefBy(WAVE_O_FEED_MEDIA_HOOKS_CLASS).methods.singleOrNull { it.name == stubName } ?: return
    if (stub.fbLocalRegisterCount() < 1) {
        throw PatchException("Facebook wireStoryAccessorStub: $stubName lacks a scratch register disjoint from p0.")
    }
    stub.addInstructions(
        0,
        """
            instance-of v0, p0, $GRAPHQL_STORY_DESC
            if-nez v0, :zaxor_story_cast_ok
            const/4 v0, 0x0
            return-object v0
            :zaxor_story_cast_ok
            check-cast p0, $GRAPHQL_STORY_DESC
            invoke-virtual { p0 }, $GRAPHQL_STORY_DESC->${accessor.name}()${accessor.returnType}
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
}

private fun hookStringMatchedMethods(
    needles: List<String>,
    voidGateSig: String? = null,
    boolReturnSig: String? = null,
    intReturnSig: String? = null,
    floatReturnSig: String? = null,
    objReturnSig: String? = null,
    nullGateSig: String? = null,
): Int {
    val matched = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
            if (needles.any { methodContainsString(m, it) }) {
                matched += m
            }
        }
    }
    var hooked = 0
    for (m in matched) {
        val mut = findMutableFbMethod(m)
        when {
            m.returnType == "V" && voidGateSig != null -> {
                if (fbPrependVoidGate(mut, voidGateSig)) hooked++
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
            m.returnType.startsWith("L") && objReturnSig != null -> {
                val cast = m.returnType.takeIf { it != "Ljava/lang/Object;" }
                if (fbHookObjectReturns(mut, objReturnSig, cast) > 0) hooked++
            }
            m.returnType.startsWith("L") && nullGateSig != null -> {
                if (fbPrependNullGate(mut, nullGateSig)) hooked++
            }
        }
    }
    return hooked
}

// ==================== 1. Hide Sponsored Reels ====================

@Suppress("unused")
val facebookHideSponsoredReelsPatch = patch(
    name = "Hide sponsored reels",
    description = "Removes sponsored Reels, ReelsAdPool vends, profile reel ads, and instream mid-roll ad-break fetches across Watch & Reels.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookReelPagesHooked()
        val gateSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->blockReelAdInsert()Z"
        var hooked = hookStringMatchedMethods(
            needles = listOf(
                "VideoHomeDataControllerImpl.maybeInsertAds",
                "VideoHomeDataControllerAdsUtil.maybeInsertFbShortsRealtimeIntentItem",
                "VideoHomeDataControllerSfdAdsUtil",
                "Kicking off banner ads fetch",
                "Kicking off video ad fetch",
                "FBFetchReelsVideoAdsQuery",
                "InstreamExtendedBreakQuery",
                "ProfileReelsAsyncAdsQuery",
            ),
            voidGateSig = gateSig,
            nullGateSig = gateSig,
        )
        // Gate POE ad render runnable by __redex_internal_original_name
        val poeRunners = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (fbRedexOriginalName(cd) == "VideoHomeDataControllerPoeAdsUtil\$renderPoeItemToUiBuffer\$1") {
                cd.methods.firstOrNull { it.name == "run" && it.returnType == "V" && it.implementation != null }
                    ?.let { poeRunners += it }
            }
        }
        for (m in poeRunners) {
            if (fbPrependVoidGate(findMutableFbMethod(m), gateSig)) hooked++
        }
        // Also suppress floating ReelsAdsFloatingCtaPlugin socket if present
        ensureFacebookPluginSocketHooked(
            socketName = "IndicatorPillSocket",
            primaryPlugin = "com.facebook.feedback.comments.plugins.indicatorpill.reelsadsfloatingcta.ReelsAdsFloatingCtaPlugin",
        )
        if (hooked == 0) {
            throw PatchException("Facebook Hide Sponsored Reels: Expected Reel ad insertion/fetch hooks, hooked 0.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SPONSORED_REELS)
    }
}

// ==================== 2. Hide Sponsored Marketplace Listings ====================

@Suppress("unused")
val facebookHideSponsoredMarketplacePatch = patch(
    name = "Hide sponsored Marketplace listings",
    description = "Filters boosted and sponsored Marketplace listings on React Native's FBTigonCallbacks networking bridge and blocks Marketplace video ad drawers.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val callbacksDesc = "Lcom/facebook/fbreactmodules/network/FBTigonRequest\$FBTigonCallbacks;"
        classDefByOrNull(callbacksDesc)?.let { cd ->
            val mutCd = mutableClassDefBy(cd.type)
            for (m in mutCd.methods) {
                if (m.implementation == null || m.name == "<init>" || m.name == "<clinit>") continue
                val strIdx = m.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
                if (strIdx >= 0 && (methodContainsString(m, "didReceiveNetworkData") ||
                        methodContainsString(m, "didReceiveNetworkIncrementalData"))
                ) {
                    val reg = m.fbParamRegisterName(strIdx)
                    m.addInstructions(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterMarketplaceResponseBody(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object $reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }
        // Also hook Marketplace video ad drawer & query methods
        val videoGate = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->blockMarketplaceVideoAd()Z"
        hooked += hookStringMatchedMethods(
            needles = listOf(
                "MarketplaceVideoAdQuery",
                "MarketplaceVideoAdComponent_",
                "com.facebook.fbreactcomponents.marketplacevideo.MarketplaceVideoAdsComponentSpec",
            ),
            voidGateSig = videoGate,
            nullGateSig = videoGate,
        )
        if (hooked == 0) {
            throw PatchException("Facebook Hide Sponsored Marketplace: No Marketplace networking or video ad anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SPONSORED_MARKETPLACE)
    }
}

// ==================== 3. Hide Sponsored Search Results ====================

@Suppress("unused")
val facebookHideSponsoredSearchPatch = patch(
    name = "Hide sponsored search results",
    description = "Strips SEARCH_ADS, TOP_POSITION_SEARCH_ADS, and MARKETPLACE_BOOSTED_LISTING_SEARCH_ADS modules from Facebook Search results pages.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookSearchResultsHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SPONSORED_SEARCH)
    }
}

// ==================== 4. Hide Affiliate Product Links ====================

@Suppress("unused")
val facebookHideAffiliateLinksPatch = patch(
    name = "Hide affiliate product links",
    description = "Removes floating affiliate product cards, commission badges, shop CTAs, and affiliate comment cards across posts and Reels.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val boolSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->keepAffiliateFlag(Z)Z"
        val objSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterAffiliateObject(Ljava/lang/Object;)Ljava/lang/Object;"
        val voidSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->hideAffiliateElement()Z"
        var hooked = hookStringMatchedMethods(
            needles = listOf(
                "AFFILIATE_EYEBROW",
                "isFooterHidden\$",
                "filterCtasForCategorySuppression",
                "affiliate_profile_cta_entry_point",
                "commission_label_impression",
            ),
            voidGateSig = voidSig,
            boolReturnSig = boolSig,
            objReturnSig = objSig,
        )
        val floatingPlugin = "Lcom/facebook/feedback/comments/plugins/indicatorpill/organicaffiliatefloatingcta/OrganicAffiliateFloatingCtaPlugin;"
        classDefByOrNull(floatingPlugin)?.let { cd ->
            val mutCd = mutableClassDefBy(cd.type)
            for (m in mutCd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "Z" && fbHookBooleanReturns(m, boolSig) > 0) hooked++
                else if (m.returnType.startsWith("L") && fbPrependNullGate(m, voidSig)) hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Hide Affiliate Links: No affiliate card, commission, or CTA anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_AFFILIATE_LINKS)
    }
}

// ==================== 5. Hide AI-Detected Posts ====================

@Suppress("unused")
val facebookHideAiDetectedPostsPatch = patch(
    name = "Hide AI-detected posts",
    description = "Filters News Feed posts and Reels carrying Facebook's ai_generated_detected_info or creator self-disclosed AI metadata.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        ensureFacebookReelPagesHooked()
        var wired = 0
        fbFindModelAccessor(GRAPHQL_STORY_DESC, "ai_generated_detected_info", "XFBAIGeneratedDetectedInfo")?.let {
            wireStoryAccessorStub("readDetectedAiInfo", it)
            wired++
        }
        val genAiPlugin = "Lcom/facebook/feed/plugins/header/subtitle/impl/genaitransparency/GenAiTransparencyPlugin;"
        if (classDefByOrNull(genAiPlugin) != null) wired++
        if (wired == 0) {
            throw PatchException("Facebook Hide AI-Detected Posts: Neither ai_generated_detected_info accessor nor GenAiTransparencyPlugin found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_AI_DETECTED_POSTS)
    }
}

// ==================== 6. Hide Meta AI Questions Under Posts ====================

@Suppress("unused")
val facebookHideMetaAiPostQuestionsPatch = patch(
    name = "Hide Meta AI questions under posts",
    description = "Suppresses Meta AI deep-dive question pills and below-caption AI prompts via DeepDivePillSocket and FeedStoryCtaSelectorSocket.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        if (ensureFacebookPluginSocketHooked(
                socketName = "DeepDivePillSocket",
                primaryPlugin = "com.facebook.feed.plugins.attachments.deepdivepill.impl.genai.GenAiDeepDivePillPlugin",
            )
        ) hooked++
        if (ensureFacebookPluginSocketHooked(
                socketName = "FeedStoryCtaSelectorSocket",
                primaryPlugin = "com.facebook.feed.plugins.calltoaction.impl.genaideepdive.GenAiDeepDiveCtaPlugin",
            )
        ) hooked++
        // Direct DeepDivePillSocket inline plugin check hook (585–589 shape)
        val pillSockets = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "DeepDivePillSocket") &&
                    methodContainsString(m, "com.facebook.feed.plugins.attachments.deepdivepill.impl.genai.GenAiDeepDivePillPlugin")
                ) {
                    pillSockets += m
                }
            }
        }
        for (sm in pillSockets) {
            val mut = findMutableFbMethod(sm)
            val code = mut.instructions.toList()
            val branchTargets = fbBranchTargets(code)
            val pluginNameRegs = linkedSetOf<Int>()
            var socketIdx = -1
            for (idx in code.indices) {
                val ins = code[idx]
                if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                    val regA = (ins as OneRegisterInstruction).registerA
                    val str = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
                    if (str != null && str.startsWith("com.facebook.feed.plugins.attachments.deepdivepill.impl.")) {
                        pluginNameRegs += regA
                    } else if (str == "DeepDivePillSocket" && socketIdx < 0) {
                        socketIdx = idx
                    }
                }
            }
            val pluginNameReg = pluginNameRegs.singleOrNull() ?: continue
            if (pluginNameReg !in 0..15 || socketIdx < 0) continue
            val patches = mutableListOf<Pair<Int, Pair<Int, Int>>>()
            // Walk forward from "DeepDivePillSocket" until pluginNameReg is overwritten,
            // hooking the plugin-enabled check (2-arg static returning Z followed by move-result + if-eqz).
            for (idx in (socketIdx + 1) until code.size) {
                val ins = code[idx]
                val op = ins.opcode
                if (op.setsRegister() && ins is OneRegisterInstruction && ins.registerA == pluginNameReg) {
                    break
                }
                if (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    val next = code.getOrNull(idx + 1)
                    val branch = code.getOrNull(idx + 2)
                    if (ref != null && ref.returnType == "Z" &&
                        ref.parameterTypes.size == 2 &&
                        next?.opcode == Opcode.MOVE_RESULT &&
                        branch?.opcode == Opcode.IF_EQZ
                    ) {
                        val ansReg = (next as OneRegisterInstruction).registerA
                        val brReg = (branch as OneRegisterInstruction).registerA
                        // Note: dexlib2 addInstructions(idx + 2, ...) inserts strictly BEFORE any labels
                        // anchored on code[idx + 2] (e.g. `goto 00d8`), so branches to code[idx + 2]
                        // stay attached to `if-eqz` and never enter our hook with stale pluginNameReg.
                        if (ansReg in 0..15 && ansReg == brReg && ansReg != pluginNameReg && (idx + 1) !in branchTargets) {
                            patches += (idx + 2) to (ansReg to pluginNameReg)
                            break
                        }
                    }
                }
            }
            for ((insIdx, regs) in patches.asReversed()) {
                val (ansReg, nameReg) = regs
                mut.addInstructions(
                    insIdx,
                    """
                        invoke-static { v$ansReg, v$nameReg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterDeepDivePillPlugin(ZLjava/lang/String;)Z
                        move-result v$ansReg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        hooked += hookStringMatchedMethods(
            needles = listOf(
                "com.facebook.feed.plugins.attachments.deepdivepill.impl.genai.GenAiDeepDivePillPlugin",
                "com.facebook.feed.plugins.calltoaction.impl.genaideepdive.GenAiDeepDiveCtaPlugin",
            ),
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->hidePostPrompt(Z)Z",
        )
        if (hooked == 0) {
            throw PatchException("Facebook Hide Meta AI Questions: Neither DeepDivePillSocket nor GenAiDeepDiveCtaPlugin matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_META_AI_POST_QUESTIONS)
    }
}

// ==================== 7. Hide Meta AI in Search ====================

@Suppress("unused")
val facebookHideMetaAiSearchPatch = patch(
    name = "Hide Meta AI in Search",
    description = "Removes Meta AI answer modules and AI summary cards from Facebook Search results pages.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookSearchResultsHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_META_AI_SEARCH)
    }
}

// ==================== 8. Advanced Feed Content, Source & Language Filters ====================

@Suppress("unused")
val facebookAdvancedFeedFiltersPatch = patch(
    name = "Advanced feed content & source filters",
    description = "Wires schema-keyed GraphQLStory accessors (message, actors, attachments, attached_story, feedback) into the feed funnel for allowlists, blocked sources, and content filtering.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        var wired = 0
        fbFindModelAccessor(GRAPHQL_STORY_DESC, "message", "TextWithEntities")?.let {
            wireStoryAccessorStub("readStoryMessage", it); wired++
        }
        fbFindModelAccessor(GRAPHQL_STORY_DESC, "actors", "Actor", isList = true)?.let {
            wireStoryAccessorStub("readStoryActors", it); wired++
        }
        fbFindModelAccessor(GRAPHQL_STORY_DESC, "attachments", "StoryAttachment", isList = true)?.let {
            wireStoryAccessorStub("readStoryAttachments", it); wired++
        }
        fbFindModelAccessor(GRAPHQL_STORY_DESC, "attached_story", "Story")?.let {
            wireStoryAccessorStub("readStoryAttachedStory", it); wired++
        }
        fbFindModelAccessor(GRAPHQL_STORY_DESC, "feedback", "Feedback")?.let {
            wireStoryAccessorStub("readStoryFeedback", it); wired++
        }
        if (wired == 0) {
            throw PatchException("Facebook Advanced Feed Filters: Expected schema-keyed GraphQLStory accessors, wired 0.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.ADVANCED_FEED_FILTERS)
    }
}

// ==================== 9. Hide Post Prompts & UI Clutter ====================

@Suppress("unused")
val facebookHidePostPromptsPatch = patch(
    name = "Hide post prompts & UI clutter",
    description = "Hides 'Are you interested?' bumpers, header Follow/Join links, easy-hide X button, and friend reaction bubble overlays on posts.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val boolSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->hidePostPrompt(Z)Z"
        val voidSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->hidePostPromptVoid()Z"
        var hooked = hookStringMatchedMethods(
            needles = listOf(
                "NTFeedStoryBumperComponent",
                "GroupsFeedStoryHeaderTitleMenuHelperImpl.appendActionableForumJoinButton",
                "biz_disco_feed_story_easy_hide",
                "_collapse_repost_bubble_row",
            ),
            voidGateSig = voidSig,
            boolReturnSig = boolSig,
            nullGateSig = voidSig,
        )
        // Zero-Redex NTFeedStoryBumperComponent: locate the class whose public 0-arg <init> loads the literal,
        // then hook its single static 1-arg boolean predicate (`hasBumper`) so every bumper prompt is suppressed.
        val bumperClasses = mutableSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val hasCtor = cd.methods.any { m ->
                m.name == "<init>" &&
                    AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation != null &&
                    methodContainsString(m, "NTFeedStoryBumperComponent")
            }
            if (hasCtor) bumperClasses += cd.type
        }
        for (cls in bumperClasses) {
            val hasBumper = mutableClassDefBy(cls).methods.singleOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.size == 1 &&
                    m.implementation != null
            }
            if (hasBumper != null && fbHookBooleanReturns(hasBumper, boolSig) > 0) {
                hooked++
            }
        }
        val followPlugin = "Lcom/facebook/feedplugins/plugins/header/titletext/publicfiguregraph/PublicFigureFollowOrSubscribeTextPlugin;"
        classDefByOrNull(followPlugin)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "Z" && fbHookBooleanReturns(m, boolSig) > 0) hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Hide Post Prompts: No bumper, follow, join, or bubble anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_POST_PROMPTS)
    }
}

// ==================== 10. Show Full Post Text ====================

@Suppress("unused")
val facebookShowFullPostTextPatch = patch(
    name = "Show full post text",
    description = "Expands truncated post bodies and Reels descriptions by disabling truncation flags and raising message line limits.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = hookStringMatchedMethods(
            needles = listOf(
                "FeedStoryContentWithExtensionComponentSpec",
                "updateState:FeedStoryContentWithExtensionComponent.toggleAllowTruncation",
                "updateState:FbShortsViewerDescriptionComponent.doTextExpansion",
            ),
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->allowTextTruncation(Z)Z",
            intReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterMessageTruncationLines(I)I",
        )
        // 584–589 message_truncation_line_limit key (0x32d58eae) + exact 2-method CharacterStyle/cutConfig/CharSequence/String cutter signature
        val lineLimitKey = 0x32d58eae
        val lineMethods = mutableListOf<Method>()
        val cutterMethods = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (m.name == "<init>" || m.name == "<clinit>") continue
                if (m.returnType == "I" && impl.instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == lineLimitKey }) {
                    lineMethods += m
                }
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Landroid/text/SpannableString;" &&
                    m.parameterTypes.size >= 4 &&
                    m.parameterTypes[0].toString() == "Landroid/text/style/CharacterStyle;" &&
                    !m.parameterTypes[1].toString().startsWith("Ljava/") &&
                    !m.parameterTypes[1].toString().startsWith("Landroid/") &&
                    m.parameterTypes.any { it.toString() == "Ljava/lang/CharSequence;" } &&
                    m.parameterTypes.any { it.toString() == "Ljava/lang/String;" }
                ) {
                    cutterMethods += m
                }
            }
        }
        val lineHookSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterMessageTruncationLines(I)I"
        for (m in lineMethods) {
            val mut = findMutableFbMethod(m)
            val key = "boolRet:${mut.fbDescriptor()}:$lineHookSig"
            if (fbHookIntReturns(mut, lineHookSig) > 0 || key in currentFacebookState().hookedMethods) {
                hooked++
            }
        }
        for (m in cutterMethods) {
            if (fbHookObjectReturns(
                    findMutableFbMethod(m),
                    "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterTruncatedSpannable(Landroid/text/SpannableString;)Landroid/text/SpannableString;",
                ) > 0
            ) {
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Show Full Post Text: No FeedStoryContentWithExtension or FbShortsViewerDescription anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.SHOW_FULL_POST_TEXT)
    }
}

// ==================== 11. Fold Long Text ====================

@Suppress("unused")
val facebookFoldLongTextPatch = patch(
    name = "Fold long text",
    description = "Folds overly long comments and posts down to a configurable line limit via CommentBodyTruncationUtil.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = hookStringMatchedMethods(
            needles = listOf("CommentBodyTruncationUtil.maybeTruncateCommentBody"),
            intReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterMessageTruncationLines(I)I",
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->allowTextTruncation(Z)Z",
        )
        // 587–589: hook message_truncation_line_limit (0x32d58eae) int resolvers AND (II)->cutConfig factories
        val lineLimitKey = 0x32d58eae
        val lineMethods = mutableListOf<Method>()
        val cutConfigTypes = mutableSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (m.name == "<init>" || m.name == "<clinit>") continue
                if (m.returnType == "I" && impl.instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == lineLimitKey }) {
                    lineMethods += m
                }
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Landroid/text/SpannableString;" &&
                    m.parameterTypes.size >= 3 &&
                    m.parameterTypes[0].toString() == "Landroid/text/style/CharacterStyle;" &&
                    m.parameterTypes.any { it.toString() == "Ljava/lang/CharSequence;" } &&
                    !m.parameterTypes[1].toString().startsWith("Ljava/") &&
                    !m.parameterTypes[1].toString().startsWith("Landroid/")
                ) {
                    cutConfigTypes += m.parameterTypes[1].toString()
                }
            }
        }
        for (m in lineMethods) {
            if (fbHookIntReturns(findMutableFbMethod(m), "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterMessageTruncationLines(I)I") > 0) {
                hooked++
            }
        }
        if (cutConfigTypes.isNotEmpty()) {
            val factories = mutableListOf<Method>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                for (m in cd.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.implementation != null &&
                        m.returnType in cutConfigTypes &&
                        m.parameterTypes.map { it.toString() } == listOf("I", "I")
                    ) {
                        factories += m
                    }
                }
            }
            for (f in factories) {
                val mut = findMutableFbMethod(f)
                val p0 = mut.fbParamRegisterName(0)
                val p1 = mut.fbParamRegisterName(1)
                mut.addInstructions(
                    0,
                    """
                        invoke-static/range { $p0 .. $p0 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterCommentTruncationChars(I)I
                        move-result $p0
                        invoke-static/range { $p1 .. $p1 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterMessageTruncationLines(I)I
                        move-result $p1
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Fold Long Text: No CommentBodyTruncationUtil or post truncation anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.FOLD_LONG_TEXT)
    }
}

// ==================== 12. Turn Off Auto-Translation ====================

@Suppress("unused")
val facebookDisableAutoTranslationPatch = patch(
    name = "Turn off auto-translation",
    description = "Keeps posts, comments, and Reels captions in their original language by intercepting GraphQLTranslatabilityType and caption translation flags.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = hookStringMatchedMethods(
            needles = listOf(
                "updateState:FbShortsViewerFooterComponent.updateAutoTranslateTriggered",
                "skip_ucs_caption_translation",
                "updateState:CommentBodyComponent.updateIsTranslated",
            ),
            voidGateSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->shouldDisableAutoTranslation()Z",
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->skipCaptionTranslation(Z)Z",
        )
        // Hook BaseModelWithTree translation type enum getter (key -1684513784)
        val transKey = -1684513784
        val getters = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.superclass != BASE_MODEL_WITH_TREE_DESC && cd.type != GRAPHQL_STORY_DESC) return@classDefForEach
            for (m in cd.methods) {
                if (m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && m.implementation != null &&
                    m.implementation!!.instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == transKey }
                ) {
                    getters += m
                }
            }
        }
        for (g in getters) {
            if (fbHookObjectReturns(
                    findMutableFbMethod(g),
                    "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterTranslationType(Ljava/lang/Object;)Ljava/lang/Object;",
                    g.returnType,
                ) > 0
            ) hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Turn Off Auto-Translation: No translation type or caption translation anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_AUTO_TRANSLATION)
    }
}

// ==================== 13. See Who Shared ====================

@Suppress("unused")
val facebookSeeWhoSharedPatch = patch(
    name = "See who shared",
    description = "Adds a 'See who shared' action to the post three-dot menu wired alongside Facebook's native reshares list launcher.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookPostMenuHooked()
        var foundLauncher = false
        classDefForEach { cd ->
            if (foundLauncher || isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { methodContainsString(it, "Activity is required to launch reshares list") }) {
                foundLauncher = true
            }
        }
        if (!foundLauncher) {
            throw PatchException("Facebook See Who Shared: Native reshares list launcher anchor not found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.SEE_WHO_SHARED)
    }
}

// ==================== 14. Photo Carousel in Feed ====================

@Suppress("unused")
val facebookPhotoCarouselPatch = patch(
    name = "Photo carousel in feed",
    description = "Switches multi-photo post collage grids to a horizontal swipeable carousel using MultiMediaAttachmentHScrollPlugin.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val carouselPlugin = "com.facebook.feedplugins.attachments.album.MultiMediaAttachmentHScrollPlugin"
        val tables = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.map { it.toString() } == listOf("I") &&
                    methodContainsString(m, carouselPlugin)
                ) {
                    tables += m
                }
            }
        }
        val nameTable = tables.singleOrNull()
            ?: throw PatchException("Facebook Photo Carousel: Expected 1 album layout name table, found ${tables.size}.")
        val owner = classDefByOrNull(nameTable.definingClass)
            ?: throw PatchException("Facebook Photo Carousel: Missing owner ${nameTable.definingClass}.")
        val keys = nameTable.implementation?.instructions?.filterIsInstance<SwitchPayload>()
            ?.firstOrNull()?.switchElements?.map { it.key }?.toSet()
            ?: throw PatchException("Facebook Photo Carousel: Name table lacks switch payload.")
        val applies = owner.methods.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Z" &&
                m.parameterTypes.lastOrNull()?.toString() == "I" &&
                m.implementation?.instructions?.filterIsInstance<SwitchPayload>()
                    ?.any { p -> p.switchElements.map { it.key }.toSet() == keys } == true
        } ?: throw PatchException("Facebook Photo Carousel: Missing album layout check switch on ${owner.type}.")

        val mut = findMutableFbMethod(applies)
        if (mut.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Photo Carousel: Layout check lacks 1 local register.")
        }
        val numReg = mut.implementation!!.registerCount - 1
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { v$numReg .. v$numReg }, ${nameTable.fbDescriptor()}
                move-result-object v0
                invoke-static { v0 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->skipNonCarouselAlbumLayout(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :zaxor_album_keep
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_album_keep", first),
        )
        markFacebookFeatureApplied(FacebookFeatureId.FEED_PHOTO_CAROUSEL)
    }
}

// ==================== 15. Hide the Feeds Header ====================

@Suppress("unused")
val facebookHideFeedsHeaderPatch = patch(
    name = "Hide the Feeds header",
    description = "Hides the top navigation bar on the chronological Feeds tab via FeedFiltersFragment.shouldInitializeNavBar.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val fragDesc = "Lcom/facebook/feed/fragment/FeedFiltersFragment;"
        val frag = classDefByOrNull(fragDesc)
            ?: throw PatchException("Facebook Hide Feeds Header: $fragDesc not found.")
        val mutCd = mutableClassDefBy(frag.type)
        val navBarMethod = mutCd.methods.firstOrNull {
            it.name == "shouldInitializeNavBar" && it.returnType == "Z" && it.implementation != null
        } ?: throw PatchException("Facebook Hide Feeds Header: shouldInitializeNavBar()Z not found on $fragDesc.")
        val hooked = fbHookBooleanReturns(
            navBarMethod,
            "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->shouldShowFeedsHeader(Z)Z",
        )
        if (hooked == 0) {
            throw PatchException("Facebook Hide Feeds Header: No boolean returns hooked on shouldInitializeNavBar.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_FEEDS_HEADER)
    }
}

// ==================== 16. Post Action Buttons Customizer ====================

@Suppress("unused")
val facebookPostActionButtonsPatch = patch(
    name = "Post action buttons customizer",
    description = "Hides Messenger 'Send message' dwell CTAs below posts and disables empty-space UFI wrapper taps opening comments.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        if (ensureFacebookPluginSocketHooked(
                socketName = "FeedStoryCtaSelectorSocket",
                primaryPlugin = "com.facebook.feed.plugins.calltoaction.impl.messaging.MessagePostAuthorDwellCTAPlugin",
            )
        ) hooked++
        val gate = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->hidePostActionRowItem()Z"
        hooked += hookStringMatchedMethods(
            needles = listOf(
                "UFIFeedbackFlyoutLauncherComponent",
                "com.facebook.feed.plugins.calltoaction.impl.messaging.MessagePostAuthorDwellCTAPlugin",
            ),
            voidGateSig = gate,
            nullGateSig = gate,
        )
        if (hooked == 0) {
            throw PatchException("Facebook Post Action Buttons: No UFIFeedbackFlyoutLauncherComponent or SendMessage CTA anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.POST_ACTION_BUTTONS)
    }
}

// ==================== 17. Post & Reel Three-Dot Menu Filter ====================

@Suppress("unused")
val facebookPostMenuItemsFilterPatch = patch(
    name = "Post & reel three-dot menu filter",
    description = "Filters promotional rows from post three-dot menus and expands collapsed post menus on first tap.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookPostMenuHooked()
        hookStringMatchedMethods(
            needles = listOf("fds_control_type_preference_signal_positive"),
            boolReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->openFullPostMenuImmediately(Z)Z",
        )
        markFacebookFeatureApplied(FacebookFeatureId.POST_MENU_ITEMS_FILTER)
    }
}

// ==================== 18. Ask Before Liking or Following ====================

@Suppress("unused")
val facebookConfirmLikeFollowPatch = patch(
    name = "Ask before liking or following",
    description = "Requires a double-tap confirmation within 4 seconds before executing accidental Like, Reaction, or Follow actions across posts, comments, and Reels.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val anchors = listOf(
            "BaseReactionsFooterHelper.onLikeButtonClicked_litho_footer",
            "LikeButtonFeedUFIFooterItemPlugin.onReactionSelected",
            "LikePluginUtil.onReactionLikeClicked",
            "InlineCommentActionsComponentSpec.onReactionLikeClicked",
            "Missing ShortFormVideoContext. Cannot follow profile.",
            "story_header_follow_profile",
        )
        val targets = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
                if (anchors.any { methodContainsString(m, it) }) targets += m
            }
        }
        var hooked = 0
        for (m in targets) {
            val mut = findMutableFbMethod(m)
            if (mut.fbLocalRegisterCount() < 2) continue
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    const/4 v0, 0x0
                    const-string v1, "confirm_action"
                    invoke-static { v0, v1 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->shouldConfirmReactionOrFollow(Landroid/view/View;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_confirm_allow
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_confirm_allow", first),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Ask Before Liking: No Like/Reaction/Follow trace anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.CONFIRM_LIKE_FOLLOW)
    }
}

// ==================== 19. Hide, Resize & Square-Crop Profile Pictures ====================

@Suppress("unused")
val facebookProfilePicturesStylePatch = patch(
    name = "Hide, resize & square-crop profile pictures",
    description = "Customizes profile picture rendering and corner radius across posts, comments, and friend lists.",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val hooked = hookStringMatchedMethods(
            needles = listOf(
                "FeedStoryBaseHeader.shell.fds",
                "comment_profile_picture",
                "CommentComponentHelper.createActorPic",
                "FriendsItemTetraComponent",
            ),
            nullGateSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->hideProfilePicture()Z",
            floatReturnSig = "$WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterProfilePictureCornerRadius(F)F",
        )
        if (hooked == 0) {
            throw PatchException("Facebook Profile Pictures Style: No header/comment/friend avatar anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.PROFILE_PICTURES_STYLE)
    }
}
