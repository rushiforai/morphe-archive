/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.cricbuzz.patches.ads

import app.cricbuzz.patches.menu.moreMenuRowPatch
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.cricbuzz.patches.shared.Constants.COMPATIBILITY_CRICBUZZ
import org.w3c.dom.Element

/**
 * Cricbuzz serves every ad placement from its own database: an "Ads cache" of ad pages it fetches on start, one row
 * per placement (banner, interstitial, native, splash, ...). AdsRepositoryImpl's converter turns one row into the
 * item the UI renders, and returns null for a page type the build does not know. Making the converter return null
 * for every row leaves the cache empty; both lookups then return an empty answer, with no fallback elsewhere.
 *
 * The method is found by its shape (one AdPageEntity plus three maps in, one BaseAdItem out), not by its name, so a
 * renamed method in a later release still matches. The ad SDKs themselves are stopped by "Remove ads and trackers",
 * which this app is registered for, so no SDK ever starts either.
 */
private val adPageConverter = Fingerprint(
    definingClass = "Lcom/cricbuzz/android/data/repository/ads/AdsRepositoryImpl;",
    returnType = "Lcom/cricbuzz/android/data/entities/db/infra/ads/BaseAdItem;",
    parameters = listOf(
        "Lcom/cricbuzz/android/lithium/core/database/ads/AdPageEntity;",
        "Ljava/util/Map;",
        "Ljava/util/LinkedHashMap;",
        "Ljava/util/LinkedHashMap;",
    ),
)

/**
 * Home: FeaturedFragment sets up its header (Go Premium, Log In, profile icon) in onStart; onResume always follows
 * and is a straight line (super call, one field write), so the header is corrected at its end. Keeps its name.
 */
private val featuredOnResume = Fingerprint(
    definingClass = "Lcom/cricbuzz/android/lithium/app/view/fragment/home/featured/FeaturedFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

private val hideAdsFlag = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.hideads") }
    }
}

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads (Cricbuzz)",
    description = "Empties the ad cache, so no banner, interstitial, native or splash ad is requested, and hides Home's Go Premium button.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICBUZZ)
    dependsOn(menuPatch, hideAdsFlag, moreMenuRowPatch)

    execute {
        val method = adPageConverter.matchOrNull()?.method
            ?: throw PatchException("Cricbuzz: the ad page converter was not found")
        method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """.trimIndent(),
        )

        // Go Premium: after Cricbuzz's own header setup, at the end of onResume.
        val start = featuredOnResume.matchOrNull()?.method
            ?: throw PatchException("Cricbuzz: FeaturedFragment.onResume was not found")
        val returns = start.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }.map { it.index }
        if (returns.size != 1) throw PatchException("Cricbuzz: FeaturedFragment.onResume has ${returns.size} returns")
        returns.reversed().forEach { index ->
            start.addInstructions(index, "invoke-static/range {p0 .. p0}, Lapp/jigar/extension/CricbuzzRows;->homeHeader(Ljava/lang/Object;)V")
        }
    }
}
