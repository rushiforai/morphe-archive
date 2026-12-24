package semicoloncolonel.mobilestream.patches.paramount.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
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
//
// 3. The server's filters (option "Remove the server's limits", off by
//    default). Paramount+ 17.5.0. The session-token response
//    (irdeto-control/session-token.json) matches the device model against
//    server rules and returns filters for the stream. On a Galaxy S25 Ultra they
//    were dai-excl "resolution:2560x1440,resolution:3840x2160" and dai-sr
//    ":6000000" (the DAI ad parameters), and the same filters as b(0,6000000)
//    and r(...) segments of the non-DAI stream URL. The app passes them on, so
//    every stream, Top Gun: Maverick included, topped out at 1080p and 6 Mbps.
//    The option routes DaiParamsDto.daiExclude, DaiParamsDto.daiSr, and
//    DrmSessionNetworkResponse.streamingUrl through ParamountServerQuality,
//    which drops the resolution and bitrate filters and keeps the language
//    filters. The manifest then listed 1440p and 2160p HEVC and Dolby Vision
//    up to 16 Mbps, and the S25 decoded 2560x1440. It did not reach 2160p:
//    the log showed "Retry enabled for HDCP failure", and the screen reports
//    HDCP level 1, the same limit HBO Max hit on this phone.

private const val AVIA_TRACK =
    "Lcom/paramount/android/avia/player/player/core/network/AviaAdaptiveTrackSelection;"

private const val SERVER_QUALITY =
    "Lsemicoloncolonel/mobilestream/extension/paramount/misc/ParamountServerQuality;"
private const val DRM_REMOTE = "Lcom/paramount/android/pplus/data/drm/impl/internal/remote/"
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
    extendWith("extensions/extension.mpe")

    val serverLimits by booleanOption(
        key = "serverLimits",
        default = false,
        title = "Remove the server's limits",
        description = "Experimental. Removes the resolution and bitrate limits that Paramount+ sets for " +
            "each phone model, so titles can play above 1080p where your plan and screen allow.",
    )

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

        if (serverLimits == true) {
            // Each getter has one register, so the field is read into p0.
            fun route(cls: String, field: String, names: Set<String>, helper: String) {
                val type = DRM_REMOTE + cls
                val getters = (mutableClassDefByOrNull(type) ?: throw PatchException("${cls.trimEnd(';')} not found"))
                    .methods.filter {
                        it.name in names && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
                    }
                if (getters.isEmpty()) throw PatchException("${cls.trimEnd(';')} getters not found")
                getters.forEach {
                    it.addInstructions(
                        0,
                        """
                            iget-object p0, p0, $type->$field:Ljava/lang/String;
                            invoke-static { p0 }, $SERVER_QUALITY->$helper(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object p0
                            return-object p0
                        """,
                    )
                }
            }
            route("DaiParamsDto;", "daiExclude", setOf("getDaiExclude", "component2"), "exclude")
            route("DaiParamsDto;", "daiSr", setOf("getDaiSr", "component4"), "bitrate")
            route("DrmSessionNetworkResponse;", "streamingUrl", setOf("getStreamingUrl", "component6"), "url")
        }
    }
}
