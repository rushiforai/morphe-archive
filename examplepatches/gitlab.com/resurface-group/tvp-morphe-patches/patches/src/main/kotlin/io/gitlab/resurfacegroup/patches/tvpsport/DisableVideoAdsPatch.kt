package io.gitlab.resurfacegroup.patches.tvpsport

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/*
 * ExoPlayer asks the app for an ads loader for every video that has an ad tag. Without a loader it
 * plays the video without ads.
 */

private object GetAdsLoaderFingerprint : Fingerprint(
    name = "getAdsLoader",
    returnType = "Lcom/google/android/exoplayer2/source/ads/AdsLoader;",
    strings = listOf("Preparing ads loader"),
)

@Suppress("unused")
val tvpSportDisableVideoAdsPatch = patch(
    name = "Disable video ads",
    description = "Removes the ads the app plays before and during videos and live streams. " +
        "Ads that are part of the broadcast picture stay.",
) {
    compatibleWith(TVP_SPORT)

    execute {
        GetAdsLoaderFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
