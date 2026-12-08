// patches/src/main/kotlin/app/zaxor/patches/facebook/ads/FacebookAdBlockerPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 3 Verified Zero-Stub Ad Blocker patches for Facebook X0R

package app.zaxor.patches.facebook.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_ADS
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_DESC
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookFeedFunnelHooked
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import app.zaxor.patches.facebook.shared.neuterFacebookClassVoidMethods
import com.android.tools.smali.dexlib2.iface.Method

private val AD_PREFETCH_SCHEDULERS = listOf(
    "Lcom/facebook/feed/push/adschannelbackgroundprefetch/FeedAdsChannelBackgroundPrefetchInitializerAppJob;",
    "Lcom/facebook/feed/push/adschannelemergingsurfaceprefetch/FeedAdsChannelEmergingSurfacePrefetchInitializerAppJob;",
    "Lcom/facebook/video/videohome/prefetching/ads/background/ReelsAdsBackgroundPrefetchAppJob;",
    "Lcom/facebook/stories/features/ads/prefetch/StoryViewerAdsPrefetchAppInitializationController;",
    "Lcom/facebook/stories/features/ads/prefetch/StoryViewerAdsPrefetchController;",
    "Lcom/facebook/addelivery/deliveryvalidation/cachedadsvalidator/NewsFeedAdCacheSyncInitializerAppJob;",
    "Lcom/facebook/feed/ads/mlranker/MlRankerAppJob;",
)

// 1. Hide sponsored posts (Feed)
@Suppress("unused")
val facebookHideSponsoredPostsPatch = patch(
    name = "Hide sponsored posts (Feed)",
    description = "Filters Sponsored, Promotion, and FBMultiAdsFeedUnit edges cleanly at the shared GraphQLFeedUnitEdge funnel without leaving blank gaps.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SPONSORED_POSTS)
    }
}

// 2. Hide sponsored stories
@Suppress("unused")
val facebookHideSponsoredStoriesPatch = patch(
    name = "Hide sponsored stories",
    description = "Removes sponsored ad cards from the Stories viewer across all four verified bucket insertion sources without touching friends' stories.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val directMarkers = listOf(
            "handling_inorganic_clash",
            "AdPaginatingBucketStaticInsertionDataSource.getBuckets",
            "StoryViewerMidCardDataSource.getBuckets",
        )
        val targets = linkedSetOf<Method>()
        val placementHelpers = linkedSetOf<Method>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (m.returnType == IMMUTABLE_LIST_DESC &&
                    m.parameterTypes.lastOrNull()?.toString() == IMMUTABLE_LIST_DESC
                ) {
                    if (directMarkers.any { methodContainsString(m, it) }) {
                        targets += m
                    }
                } else if (m.returnType == "Ljava/util/List;" &&
                    methodContainsString(m, "uninsertedMainAdsQueue")
                ) {
                    placementHelpers += m
                }
            }
        }

        // Resolve all 4th-source bucket producers invoking any uninsertedMainAdsQueue placement helper
        for (helper in placementHelpers) {
            val helperSig = helper.parameterTypes.map { it.toString() }
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                for (m in cd.methods) {
                    if (m.returnType != IMMUTABLE_LIST_DESC ||
                        m.parameterTypes.lastOrNull()?.toString() != IMMUTABLE_LIST_DESC ||
                        m.implementation == null
                    ) continue
                    val callsHelper = m.implementation!!.instructions.any { insn ->
                        val ref = insn.fbMethodRef()
                        ref != null &&
                            ref.definingClass == helper.definingClass &&
                            ref.name == helper.name &&
                            ref.returnType == helper.returnType &&
                            ref.parameterTypes.map { it.toString() } == helperSig
                    }
                    if (callsHelper) targets += m
                }
            }
        }

        var hooked = 0
        for (stock in targets) {
            val mut = findMutableFbMethod(stock)
            val listIdx = mut.parameterTypes.indexOfLast { it.toString() == IMMUTABLE_LIST_DESC }
            if (listIdx < 0 || mut.fbLocalRegisterCount() < 1) continue
            val listReg = mut.fbParamRegisterName(listIdx)
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $HOOKS_CLASS->hideSponsoredStories()Z
                    move-result v0
                    if-eqz v0, :zaxor_orig_story_buckets
                    return-object $listReg
                """.trimIndent(),
                ExternalLabel("zaxor_orig_story_buckets", first),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Facebook Hide Sponsored Stories: No story bucket ad sources were hooked (candidates=${targets.size}).")
        }

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SPONSORED_STORIES)
    }
}

// 3. Block ad prefetch & ML ranker jobs
@Suppress("unused")
val facebookBlockAdPrefetchPatch = patch(
    name = "Block ad prefetch & Audience Network",
    description = "Stops all 7 background WorkManager ad-prefetch and on-device ML ad-ranking jobs to save battery and mobile data.",
    default = true,
) {
    category(CATEGORY_ADS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var neutered = 0
        for (desc in AD_PREFETCH_SCHEDULERS) {
            neutered += neuterFacebookClassVoidMethods(desc, "blockAdPrefetch")
        }
        if (neutered == 0) {
            throw PatchException("Facebook Block Ad Prefetch: None of the 7 verified ad prefetch schedulers matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_AD_PREFETCH)
    }
}
