package semicoloncolonel.mobilestream.patches.paramount.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.paramount.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Paramount+ 17.3.0. Two client-side limits keep playback below the best
// rendition the server already sends, and this patch lifts both.
//
// 1. Bandwidth. Avia's AviaAdaptiveTrackSelection.canSelectFormat decides
//    whether a rendition fits the measured bandwidth, so a slow estimate drops
//    the player to a lower rendition. canSelectFormat now answers only with
//    shouldInclude, Avia's own check of the device and server caps: UHD only on
//    UHD-capable devices, no HEVC when it is disabled, and the max size,
//    bitrate, and frame rate in the player config. Bandwidth is ignored.
//
// 2. A self-imposed bitrate ceiling. On L1 devices gd2 sets config.maxBitrate
//    to a hard-coded 2-5.4 Mbps (a data-saver/device default), which caps
//    playback near 720p. That one value is enforced twice: AviaPlayer feeds it
//    to Media3's DefaultTrackSelector.Parameters.maxVideoBitrate, and
//    shouldInclude drops any rendition above it. Config.getMaxBitrate now
//    returns -1 ("no cap"), so neither path throttles and the highest rendition
//    the server offers can be chosen.
//
// What stays: the server's own height cap (config.maxVideoSize), the Widevine
// L3 SD restriction (maxVideoSizeSd), the frame-rate and HEVC limits, and the
// UHD device-capability gate. The decoder-error fallbacks lower maxVideoSize
// and maxVideoSizeSd (never maxBitrate), and shouldInclude still honours those,
// so they keep working. Entitlement, DRM level, and HDCP are untouched; this
// only stops the client throttling renditions the server already delivers.

private const val AVIA_TRACK =
    "Lcom/paramount/android/avia/player/player/core/network/AviaAdaptiveTrackSelection;"

private const val AVIA_CONFIG =
    "Lcom/paramount/android/avia/player/player/core/AbstractAviaPlayer\$Config;"

internal object ShouldIncludeFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, classDef ->
        classDef.type == AVIA_TRACK && method.name == "shouldInclude" && method.parameterTypes.size == 1
    }
)

internal object CanSelectFormatFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, classDef ->
        classDef.type == AVIA_TRACK && method.name == "canSelectFormat"
    }
)

internal object GetMaxBitrateFingerprint : Fingerprint(
    returnType = "J",
    custom = { method, classDef ->
        classDef.type == AVIA_CONFIG && method.name == "getMaxBitrate" && method.parameterTypes.isEmpty()
    }
)

@Suppress("unused")
val highestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays the highest quality your device and plan allow, instead of lowering it to match " +
        "the measured connection speed. Turn it off if videos buffer.",
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY, Constants.INTERNATIONAL_COMPATIBILITY)

    execute {
        val format = ShouldIncludeFingerprint.method.parameterTypes.single()
        CanSelectFormatFingerprint.method.returnEarly(
            """
                invoke-direct/range { p0 .. p1 }, $AVIA_TRACK->shouldInclude($format)Z
                move-result p1
                return p1
            """,
        )

        // Report no self-imposed bitrate cap. getMaxBitrate loads a wide field,
        // so its implementation already declares the v0/v1 pair this uses.
        GetMaxBitrateFingerprint.method.returnEarly(
            """
                const-wide/16 v0, -0x1
                return-wide v0
            """,
        )
    }
}
