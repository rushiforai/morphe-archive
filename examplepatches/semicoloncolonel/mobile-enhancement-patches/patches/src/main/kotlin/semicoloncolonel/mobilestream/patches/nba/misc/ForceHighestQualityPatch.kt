package semicoloncolonel.mobilestream.patches.nba.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.nba.shared.Constants

// NBA 1.4.2 plays video through MediaKind's MKPlayer, which wraps Bitmovin's
// player. Bitmovin's adaptive selector keeps a single client-side ceiling,
// AdaptationConfig.maxSelectableVideoBitrate, whose default is Integer.MAX_VALUE
// ("no cap"). The app never caps it when the player is built: the initial
// MKAdaptationConfiguration leaves it at Integer.MAX_VALUE.
//
// Instead the app lowers it at runtime. MediakindPlayerWrapper (com.nba.video.q)
// calls MKPlayer.setMaxSelectableVideoBitrate with a finite value drawn from the
// user's Video Quality setting (SettingsVideoQualityActivity) and from
// DynamicBitrateManager, which trims the ceiling to the measured connection.
// That one value is the only video-quality throttle the app applies: there is no
// app-set resolution or height cap, and the IMA/ExoPlayer path (used for some
// ad-stitched VOD) uses Media3's uncapped track-selection defaults.
//
// Every one of those paths flows through this one MKPlayer forwarder, which
// hands the value to the underlying Bitmovin player. Overwriting its argument
// with Integer.MAX_VALUE before it forwards reports "no cap" to Bitmovin, so the
// adaptive selector may pick the highest rendition the server already delivers
// instead of one bounded by the quality setting or the bandwidth estimate.
//
// This lifts only the client's own selection ceiling. The renditions come from
// the server's manifest, and Widevine, HDCP, League Pass entitlement, and
// blackout rules are all enforced elsewhere and stay intact; a looser client
// ceiling cannot reach a rendition the server did not send.
internal object SetMaxSelectableVideoBitrateFingerprint : Fingerprint(
    definingClass = "Lcom/mediakind/mkplayer/MKPlayer;",
    name = "setMaxSelectableVideoBitrate",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays the highest quality your device and plan allow, instead of lowering it to match " +
        "the Video Quality setting or the measured connection speed. Turn it off if videos buffer.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // p1 is the requested ceiling; Integer.MAX_VALUE is Bitmovin's "no cap".
        SetMaxSelectableVideoBitrateFingerprint.method.addInstructions(
            0,
            "const p1, 0x7fffffff",
        )
    }
}
