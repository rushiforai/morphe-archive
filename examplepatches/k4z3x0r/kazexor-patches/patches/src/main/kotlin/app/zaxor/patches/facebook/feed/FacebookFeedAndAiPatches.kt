// patches/src/main/kotlin/app/zaxor/patches/facebook/feed/FacebookFeedAndAiPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 7 Verified Zero-Stub Feed, Reels & Meta AI patches for Facebook X0R

package app.zaxor.patches.facebook.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_FEED_AI
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookFeedFunnelHooked
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.iface.Method

// 1. Hide suggested & PYMK posts
@Suppress("unused")
val facebookHideSuggestedPostsPatch = patch(
    name = "Hide suggested & PYMK posts",
    description = "Hides 'Suggested for you', Groups You Should Join, Quick Promotions, and People You May Know rows from the News Feed.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SUGGESTED_POSTS)
    }
}

// 2. Hide Reels in news feed
@Suppress("unused")
val facebookHideFeedReelsPatch = patch(
    name = "Hide Reels in news feed",
    description = "Removes inline Reels short-video shelves inserted between friends' posts in the Home News Feed.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_FEED_REELS)
    }
}

// 3. Hide Meta AI & AI summaries
@Suppress("unused")
val facebookHideMetaAiPatch = patch(
    name = "Hide Meta AI & AI summaries",
    description = "Hides Meta AI feed cards and AI prompt units (XFBFBImplicitMetaAIFeedUnit) across the News Feed.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_META_AI)
    }
}

// 4. Hide Stories tray in feed
@Suppress("unused")
val facebookHideStoriesTrayPatch = patch(
    name = "Hide Stories tray in feed",
    description = "Hides the top Stories tray (StoriesTrayFeedUnit / DiscoverFeedUnit) in the News Feed for a minimal posts-only layout (opt-in).",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_STORIES_TRAY)
    }
}

// 5. Hide Memories / Throwback cards
@Suppress("unused")
val facebookHideMemoriesCardsPatch = patch(
    name = "Hide Memories & Throwback cards",
    description = "Removes On This Day / Throwback promotional memory cards from the News Feed (opt-in).",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_MEMORIES_CARDS)
    }
}

// 6. Block background-return feed refresh
@Suppress("unused")
val facebookBlockReturnRefreshPatch = patch(
    name = "Block background-return feed refresh",
    description = "Prevents Facebook from discarding your scroll position and auto-refreshing the News Feed when returning from background.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val markers = setOf(
            "maybeRefreshStalePost-REFRESH_FROM_NETWORK_AND_CLEAR_UI",
            "onUserLeftApp runnable",
        )
        val targets = linkedSetOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType == "V" && m.implementation != null && markers.any { methodContainsString(m, it) }) {
                    targets += m
                }
            }
        }
        var hooked = 0
        for (stock in targets) {
            val mut = findMutableFbMethod(stock)
            if (mut.fbLocalRegisterCount() < 1) continue
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $HOOKS_CLASS->blockReturnRefresh()Z
                    move-result v0
                    if-eqz v0, :zaxor_orig_refresh
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_orig_refresh", first),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Block Return Refresh: No refresh trigger methods matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_RETURN_REFRESH)
    }
}

// 7. Hide posts by custom keywords
@Suppress("unused")
val facebookHidePostsByKeywordsPatch = patch(
    name = "Hide posts by custom keywords",
    description = "Filters News Feed posts matching custom comma-separated keywords configured live inside Facebook X0R Aurora Hub (opt-in).",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_POSTS_BY_KEYWORDS)
    }
}
