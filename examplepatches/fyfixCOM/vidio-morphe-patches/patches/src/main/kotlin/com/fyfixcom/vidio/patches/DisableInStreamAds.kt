package com.fyfixcom.vidio.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.fyfixcom.vidio.patches.shared.COMPATIBILITY_VIDIO

/**
 * Skips every in-stream video ad (pre-roll, mid-roll, live ad breaks).
 *
 * [MediaItemCreator.setupAds] is the only place where an ad tag URL from the
 * playback response is attached to the player's media item. Returning the
 * builder unchanged is exactly what the stock code does when the response
 * carries no ad (`Ad == null` or a blank URL), so the player simply starts
 * the content directly and no AdsMediaSource is ever created.
 */
@Suppress("unused")
val disableInStreamAdsPatch = bytecodePatch(
    name = "Disable in-stream video ads",
    description = "Skips pre-roll, mid-roll and live ad breaks: the ad tag is never attached to the media item, so playback starts directly. Original APK: https://www.vidio.com/",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDIO)

    execute {
        SetupAdsFingerprint.method.addInstructions(
            0,
            """
                return-object p1
            """,
        )
    }
}
