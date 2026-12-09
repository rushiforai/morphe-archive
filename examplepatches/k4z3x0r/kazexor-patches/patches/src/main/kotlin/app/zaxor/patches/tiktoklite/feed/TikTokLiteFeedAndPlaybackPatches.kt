// patches/src/main/kotlin/app/zaxor/patches/tiktoklite/feed/TikTokLiteFeedAndPlaybackPatches.kt
// Kotlin / Morphe Patcher 2.7 / 6 Zero-R8 Feed, Playback & UI patches for TikTok Lite X0R
// Portions inspired by KyVexo/tiktok-lite-patches (GPL-3.0).

package app.zaxor.patches.tiktoklite.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.zaxor.patches.shared.isParamIntact
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tiktoklite.settings.tikTokLiteSettingsMenuPatch
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.CATEGORY_FEED
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.CATEGORY_UI
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.COMPATIBILITY_TIKTOK_LITE
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.HOOKS_CLASS
import app.zaxor.patches.tiktoklite.shared.TikTokLiteFeatureId
import app.zaxor.patches.tiktoklite.shared.hookTtlReturnFilter
import app.zaxor.patches.tiktoklite.shared.markTikTokLiteFeatureApplied
import app.zaxor.patches.tiktoklite.shared.ttlLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val AWEME_CLASS = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
private const val VIDEO_CLASS = "Lcom/ss/android/ugc/aweme/feed/model/Video;"

// 1. Hide Feed Ads
@Suppress("unused")
val tikTokLiteHideFeedAdsPatch = patch(
    name = "Hide feed ads",
    description = "Live-toggleable filtering of sponsored ad entries from MiniLite and main TikTok Lite feed lists (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_FEED)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.HIDE_FEED_ADS)
        var hooked = 0
        val targets = listOf(
            "Lcom/ss/android/ugc/aweme/minilite/feed/data/bean/FeedItemList;" to "getItems",
            "Lcom/ss/android/ugc/aweme/minilite/feed/data/bean/FeedItemList;" to "getAwemeList",
            "Lcom/ss/android/ugc/aweme/main/homepage/fragment/data/model/FeedItemList;" to "getItems",
            "Lcom/ss/android/ugc/aweme/main/homepage/fragment/data/model/FeedItemList;" to "getAwemeList",
            "Lcom/ss/android/ugc/aweme/kids/recommendfeed/model/KFeedItemList;" to "getItems",
            "Lcom/ss/android/ugc/aweme/stemfeed/presenter/StemFeedItemList;" to "getItems",
        )
        for ((owner, accessor) in targets) {
            val m = Fingerprint(
                definingClass = owner,
                name = accessor,
                parameters = emptyList(),
                returnType = "Ljava/util/List;",
            ).methodOrNull ?: continue
            if (hookTtlReturnFilter(m, "filterFeed", "Ljava/util/List;")) hooked++
        }
        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate FeedItemList accessors.")
        }
    }
}

// 2. Stop Video Looping
@Suppress("unused")
val tikTokLiteStopVideoLoopingPatch = patch(
    name = "Stop video looping",
    description = "Live-toggleable hook on TTVideoEngine / TTVideoEngineImpl preventing automatic video replay (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PLAYBACK)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.STOP_VIDEO_LOOPING)
        var hooked = 0
        val targets = listOf(
            Fingerprint(
                definingClass = "Lcom/ss/ttvideoengine/TTVideoEngine;",
                parameters = listOf("Z"),
                returnType = "V",
                strings = listOf("set looping value:"),
            ),
            Fingerprint(
                definingClass = "Lcom/ss/ttvideoengine/TTVideoEngineImpl;",
                parameters = listOf("Z"),
                returnType = "V",
                strings = listOf("setLooping:"),
            ),
        )
        for (fp in targets) {
            val m = fp.methodOrNull ?: continue
            val impl = m.implementation ?: continue
            if (impl.registerCount >= 256) continue
            m.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterVideoLooping(Z)Z
                    move-result p1
                """.trimIndent(),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate TTVideoEngine looping hooks.")
        }
    }
}

// 3. Show Exact Counts
@Suppress("unused")
val tikTokLiteShowExactCountsPatch = patch(
    name = "Show exact counts",
    description = "Live-toggleable replacement of abbreviated 1.2K/1.0M counters with exact locale-formatted numbers (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_UI)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.SHOW_EXACT_COUNTS)
        val formatters = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            parameters = listOf("J"),
            returnType = "Ljava/lang/String;",
            strings = listOf("1.0M"),
        ).matchAllOrNull()?.map { it.method }.orEmpty()

        var hooked = 0
        for (m in formatters) {
            if (m.ttlLocalRegisterCount() < 1) continue
            val orig = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isExactCountsActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_ttl_orig_counts
                    invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->formatExactCount(J)Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_ttl_orig_counts", orig),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate compact count formatters.")
        }
    }
}

// 4. Show Video Seekbar
@Suppress("unused")
val tikTokLiteShowSeekbarPatch = patch(
    name = "Show video seekbar",
    description = "Live-toggleable forcing of the interactive video timeline scrubber on feed videos (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PLAYBACK)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.SHOW_VIDEO_SEEKBAR)
        var hooked = 0

        val bindSeekbar = Fingerprint(
            parameters = listOf(AWEME_CLASS, "Ljava/lang/String;", "Z", "Z"),
            returnType = "V",
            strings = listOf("progress_bar_show"),
        ).methodOrNull
        if (bindSeekbar != null && bindSeekbar.ttlLocalRegisterCount() >= 1) {
            val orig = bindSeekbar.getInstruction(0)
            bindSeekbar.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isSeekbarActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_ttl_seek_keep
                    move-object/from16 v0, p1
                    if-eqz v0, :zaxor_ttl_seek_keep
                    iget-object v0, v0, $AWEME_CLASS->video:$VIDEO_CLASS
                    if-eqz v0, :zaxor_ttl_seek_keep
                    const/16 p3, 0x1
                """.trimIndent(),
                ExternalLabel("zaxor_ttl_seek_keep", orig),
            )
            hooked++
        }

        Fingerprint(
            name = "setDraftProgressBar",
            parameters = listOf("Z"),
            returnType = "V",
        ).matchAllOrNull()?.forEach { match ->
            val m = match.method
            if (m.ttlLocalRegisterCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isSeekbarActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_ttl_draft_keep
                        const/16 p1, 0x1
                    """.trimIndent(),
                    ExternalLabel("zaxor_ttl_draft_keep", orig),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate video seekbar hooks.")
        }
    }
}

// 5. Prefer Clean Playback Download
@Suppress("unused")
val tikTokLitePreferCleanDownloadPatch = patch(
    name = "Prefer clean playback download",
    description = "Live-toggleable preference for the cleaner playback source URL on permitted video saves (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PLAYBACK)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.PREFER_CLEAN_DOWNLOAD)
        val candidates = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "V",
            strings = listOf("video-download"),
            custom = { method, _ ->
                method.parameterTypes.map(CharSequence::toString).take(4) == listOf(
                    AWEME_CLASS,
                    "Ljava/lang/String;",
                    "Ljava/lang/String;",
                    "Ljava/util/List;",
                )
            },
        ).matchAllOrNull()?.map { it.method }.orEmpty()

        var hooked = 0
        for (m in candidates) {
            if (m.ttlLocalRegisterCount() < 3) continue
            val orig = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isCleanDownloadActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_ttl_orig_src
                    move-object/from16 v0, p0
                    if-eqz v0, :zaxor_ttl_orig_src
                    iget-object v0, v0, $AWEME_CLASS->video:$VIDEO_CLASS
                    if-eqz v0, :zaxor_ttl_orig_src
                    invoke-virtual { v0 }, $VIDEO_CLASS->getPlayAddr()Lcom/ss/android/ugc/aweme/feed/model/VideoUrlModel;
                    move-result-object v0
                    if-eqz v0, :zaxor_ttl_orig_src
                    invoke-virtual { v0 }, Lcom/ss/android/ugc/aweme/feed/model/VideoUrlModel;->getUrlList()Ljava/util/List;
                    move-result-object v1
                    if-eqz v1, :zaxor_ttl_orig_src
                    invoke-interface { v1 }, Ljava/util/List;->isEmpty()Z
                    move-result v2
                    if-nez v2, :zaxor_ttl_orig_src
                    const/4 v2, 0x0
                    invoke-interface { v1, v2 }, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v2
                    check-cast v2, Ljava/lang/String;
                    if-eqz v2, :zaxor_ttl_orig_src
                    invoke-virtual { v2 }, Ljava/lang/String;->isEmpty()Z
                    move-result v0
                    if-nez v0, :zaxor_ttl_orig_src
                    move-object/16 p2, v2
                    move-object/16 p3, v1
                """.trimIndent(),
                ExternalLabel("zaxor_ttl_orig_src", orig),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate video-download source selector.")
        }
    }
}

// 6. Pause First Video On Launch
@Suppress("unused")
val tikTokLitePauseFirstVideoPatch = patch(
    name = "Pause first video on launch",
    description = "Adds an off-by-default switch to pause the first For You video on a fresh cold launch (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PLAYBACK)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.PAUSE_FIRST_VIDEO)
        val matches = Fingerprint(
            name = "onRenderFirstFrame",
            returnType = "V",
            custom = { method, classDef ->
                method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    classDef.methods.any { it.name == "getPlayViewContainer" && it.returnType == "Landroid/widget/FrameLayout;" }
            },
        ).matchAllOrNull()?.map { it.method }.orEmpty()

        var hooked = 0
        for (m in matches) {
            if (!m.isParamIntact(0)) continue
            val rets = m.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (rets.isEmpty()) continue
            for ((idx, _) in rets.asReversed()) {
                m.addInstructions(
                    idx,
                    "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->onFirstFrameRendered(Ljava/lang/Object;)V",
                )
            }
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate onRenderFirstFrame feed view holder.")
        }
    }
}
