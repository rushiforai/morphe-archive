package app.gngpatch.patches.oqee.ads

import app.gngpatch.patches.oqee.shared.Constants.COMPATIBILITY_OQEE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * The backend sends the ads of a video inline in the `playback_infos` response.
 *
 * Every player (v1, v2 and Chromecast) reads them with the getters patched here. Without ads info,
 * the app takes the path it already has for ad-free videos and never requests anything from the IMA SDK.
 *
 * Same idea as https://noh.am/en/posts/oqee-no-ads/, which gives an empty VMAP to the IMA SDK on iOS.
 */
@Suppress("unused")
val disableVideoAdsPatch = patch(
    name = "Disable video ads",
    description = "Removes the ads played before and during replays and videos on demand.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OQEE)

    execute {
        // Only p0 is used, because these getters have no other register.
        PlaybackInfoGetAdsInfoFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return-object p0
            """,
        )

        // Not nullable, unlike the ads info.
        PlaybackInfoGetPreAdsFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p0
                return-object p0
            """,
        )
    }
}
