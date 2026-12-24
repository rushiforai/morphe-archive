package semicoloncolonel.mobilestream.patches.iheartradio.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.iheartradio.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Mute ads (OPT-IN, default OFF).
//
// iHeartRadio's free custom and artist radio stations play audio ads between
// songs. Those ads are inserted by iHeartRadio's own ad player, so they cannot
// be skipped on the free tier, but their volume can be silenced the same way
// SiriusXM's "Mask live ad breaks" patch mutes a live ad: the ad still plays
// and still counts, it is simply inaudible.
//
// com.iheartradio.ads.core.custom.DefaultAdPlayer plays each custom-radio ad
// through its ICustomPlayer, and sets that player's volume from the private
// getVolume() (normally 0.75 or 1.0). play(), resume(), and unduckVolume() all
// read it, so forcing getVolume() to 0 silences the ad everywhere the app sets
// the ad volume. iHeartRadio's class names are not obfuscated, so the method
// is matched by its defining class and name.
//
// Not touched: the song audio, ad playback progress or completion reporting
// (so nothing looks tampered with server-side), live AM/FM radio ads that are
// part of the broadcast stream, and display or companion banners.
// ─────────────────────────────────────────────────────────────────────────────

private const val DEFAULT_AD_PLAYER = "Lcom/iheartradio/ads/core/custom/DefaultAdPlayer;"

internal object AdPlayerVolumeFingerprint : Fingerprint(
    definingClass = DEFAULT_AD_PLAYER,
    name = "getVolume",
    returnType = "F",
)

@Suppress("unused")
val muteAdsPatch = bytecodePatch(
    name = "Mute ads",
    description = "Silences the audio ads on free custom and artist radio stations. The ad still plays, with no sound.",
    default = false,
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = AdPlayerVolumeFingerprint.methodOrNull
            ?: throw PatchException("iHeartRadio: DefaultAdPlayer.getVolume() was not found")

        method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
