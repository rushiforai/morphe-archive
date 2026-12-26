package app.morphe.patches.youtubetv.features

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtubetv.core.TV_PREFS_DESCRIPTOR
import app.morphe.patches.youtubetv.core.patchLabTvCorePatch
import app.morphe.util.returnEarly

internal object TvAdsGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isAdsPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvSponsorBlockGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isSponsorBlockPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvRydGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isRydPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvLayoutGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isLayoutPatched",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val removeTvAdsPatch = patch(
    name = "Remove ads",
    description = "[Experimental] Blocks YouTube for Android TV video preroll/midroll/postroll ads, ad breaks, " +
        "sponsored mastheads, brand shelves, paid-content overlays, and upsells across JSON.parse, fetch/Response, " +
        "XHR, and initial SSR data using a fast-path scanner with adaptive low-RAM polling and ad-mute restore.",
    default = true,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvAdsGateFingerprint.method.returnEarly(true)
    }
}

@Suppress("unused")
val tvSponsorBlockPatch = patch(
    name = "SponsorBlock",
    description = "[Experimental] Automatically skips sponsored segments, self-promotions, intros, outros, " +
        "interaction reminders, previews, and off-topic music segments on YouTube for Android TV (plus optional " +
        "DeArrow clean titles) via PatchLab's native CORS-free bridge with TV HUD notifications.",
    default = true,
) {
    category("SponsorBlock")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvSponsorBlockGateFingerprint.method.returnEarly(true)
    }
}

@Suppress("unused")
val tvReturnYouTubeDislikePatch = patch(
    name = "Return YouTube Dislike",
    description = "[Experimental] Displays estimated dislike counts directly on YouTube for Android TV's Dislike " +
        "button via Return YouTube Dislike (https://returnyoutubedislikeapi.com) with local caching and zero account telemetry.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvRydGateFingerprint.method.returnEarly(true)
    }
}

@Suppress("unused")
val hideTvShortsAndPromosPatch = patch(
    name = "Hide Shorts and promos",
    description = "[Experimental] Hides YouTube Premium upsell banners, mealbar promos, and survey dialogs, and " +
        "adds a PatchLab TV settings toggle to hide Shorts shelves and the Shorts navigation entry.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvLayoutGateFingerprint.method.returnEarly(true)
    }
}
