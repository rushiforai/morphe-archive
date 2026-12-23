package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private const val RETURN_FALSE = "const/4 v0, 0x0\nreturn v0"

// Removes both ad surfaces in the mobile app:
//   - The Google Mobile Ads SDK (display ads) never initialises, through its content provider.
//   - Video and audio preroll ads come from Google IMA. The app only attaches an IMA
//     AdsConfiguration to a MediaItem when its per-screen ad gate says the title carries ads.
//     Those gates read the ad unit that config loaded into e.e0 (video) and e.f0 (audio), and
//     return a boolean. The two video and live gates are obfuscated and rename between versions
//     (Y1/y1 on 2.0.75, a2/A1 on 2.0.76), so they are matched by the e.e0 read instead of the
//     name. The Android Auto gate keeps its name (u). Forcing each to return false means no
//     AdsConfiguration is ever attached, so IMA is never invoked and content plays straight away.
//     This is the no-ads path the app already handles, unlike an empty ad tag, which it treats as
//     a fatal load error.
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Stops the Google Mobile Ads SDK from starting and keeps the app from attaching " +
        "any video or audio preroll, so playback begins with no ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        // Google Mobile Ads content provider never initialises the SDK.
        Fingerprint(
            definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
            name = "attachInfo",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
        ).method.addInstructions(0, "return-void")

        // The video and live preroll gates, matched by the video ad unit field they read.
        fun videoAdGate(activity: String) = Fingerprint(
            definingClass = activity,
            returnType = "Z",
            parameters = listOf(),
            filters = listOf(
                fieldAccess(
                    definingClass = "Lpt/rtp/play/utils/e;",
                    name = "e0",
                    type = "Ljava/lang/String;",
                    opcode = Opcode.SGET_OBJECT,
                ),
            ),
        )

        videoAdGate("Lpt/rtp/play/EpisodioTvActivity;").method.addInstructions(0, RETURN_FALSE)
        videoAdGate("Lpt/rtp/play/DirectoTvActivity;").method.addInstructions(0, RETURN_FALSE)

        // The Android Auto preroll gate keeps its name across versions.
        Fingerprint(
            definingClass = "Lpt/rtp/play/androidauto/a;",
            name = "u",
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;"),
        ).method.addInstructions(0, RETURN_FALSE)
    }
}
