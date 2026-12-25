package app.template.patches.bing.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal data class AdComposableTarget(
    val fingerprint: Fingerprint,
    val owner: String,
    val trace: String,
)

// Verified against Bing / Copilot 34.7.441217022 (441217022) and
// 34.7.441218006 (441218006).
internal val adsCardContent = AdComposableTarget(
    fingerprint = Fingerprint(
        definingClass = "Lay;",
        name = "a",
        returnType = "V",
        parameters = listOf(
            "Lxw;",
            "Lty;",
            "Lkotlin/jvm/functions/Function1;",
            "Landroidx/compose/ui/geometry/Rect;",
            "Lkotlin/jvm/functions/Function1;",
            "Z",
            "Landroidx/compose/runtime/Composer;",
            "I",
        ),
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.AdsCardContent (AdsCardView.kt:392)"),
        ),
    ),
    owner = "Lay;",
    trace = "AdsCardContent (AdsCardView.kt:392)",
)

internal val legacyAdsCardContent = AdComposableTarget(
    fingerprint = Fingerprint(
        definingClass = "Lay;",
        name = "d",
        returnType = "V",
        parameters = listOf(
            "Landroidx/compose/ui/Modifier;",
            "Lxw;",
            "Lty;",
            "Luy;",
            "Lkotlin/jvm/functions/Function1;",
            "Lkotlin/jvm/functions/Function1;",
            "Landroidx/compose/ui/geometry/Rect;",
            "Lkotlin/jvm/functions/Function1;",
            "Landroidx/compose/runtime/Composer;",
            "I",
        ),
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.LegacyAdsCardView (AdsCardView.kt:283)"),
        ),
    ),
    owner = "Lay;",
    trace = "LegacyAdsCardView (AdsCardView.kt:283)",
)

internal val compactAdsCardContent = AdComposableTarget(
    fingerprint = Fingerprint(
        definingClass = "Lay;",
        name = "c",
        returnType = "V",
        parameters = listOf(
            "Landroidx/compose/ui/Modifier;",
            "Lxw;",
            "Lty;",
            "Lkotlin/jvm/functions/Function1;",
            "Lkotlin/jvm/functions/Function1;",
            "Landroidx/compose/ui/geometry/Rect;",
            "Lkotlin/jvm/functions/Function1;",
            "Landroidx/compose/runtime/Composer;",
            "I",
        ),
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.CompactAdsCardView (AdsCardView.kt:200)"),
        ),
    ),
    owner = "Lay;",
    trace = "CompactAdsCardView (AdsCardView.kt:200)",
)

internal val adsCardViewTop = AdComposableTarget(
    fingerprint = Fingerprint(
        definingClass = "Lay;",
        name = "b",
        returnType = "V",
        parameters = listOf(
            "Landroidx/compose/ui/Modifier;",
            "Lxw;",
            "Lkotlin/jvm/functions/Function1;",
            "Lty;",
            "Landroidx/compose/runtime/Composer;",
            "I",
            "I",
        ),
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.AdsCardView (AdsCardView.kt:88)"),
        ),
    ),
    owner = "Lay;",
    trace = "AdsCardView (AdsCardView.kt:88)",
)

/** Additional answer-card ad composables (34.7) anchored only by their unique source trace. */
internal val extraAdComposables: List<Fingerprint> = listOf(
    Fingerprint(
        returnType = "V",
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.HorizontalAdListView (HorizontalAdListView.kt:41)"),
        ),
    ),
    Fingerprint(
        returnType = "V",
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.MultimediaAdView (MultimediaAdView.kt:53)"),
        ),
    ),
    Fingerprint(
        returnType = "V",
        filters = listOf(
            string("com.microsoft.copilotn.features.answercard.ads.view.AdsSummaryView (AdsSummaryView.kt:14)"),
        ),
    ),
)
