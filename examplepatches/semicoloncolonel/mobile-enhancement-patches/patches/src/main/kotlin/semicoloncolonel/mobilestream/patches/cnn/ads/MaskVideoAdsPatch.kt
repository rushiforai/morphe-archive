package semicoloncolonel.mobilestream.patches.cnn.ads

import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

// CNN's on-demand clips play through the bolt (Discovery) player, which stitches
// its pre-roll into the stream on the server, so the ad cannot be removed the way
// the banner and sponsored-content ads are. Skip ads turns off the turner TOP
// player's own ad loader, but the clips use the bolt player, which draws its own
// "Ad" overlay rather than the app's VideoAdState, so the TOP hook never touches
// them.
//
// The app's ad analytics mark the break instead. Each omniture tracker's a()
// method is the shared event-bus entry, called for every playback event, so it
// opens with an instance-of guard and only acts when the event is its own kind.
// AdobeAnalyticsMediaAdStartedTracker acts on an AdStartedTrack (the start of a
// break) and AdobeAnalyticsMediaAdEndedTracker on an AdEndedTrack (its end). The
// cover is driven from inside those guards, so it follows the break and nothing
// else. The player's overlay reports itself through setState on every playback,
// which is where the extension learns which view to sit the cover on, so it
// follows the clip inline or full screen. Both the bolt overlay (clips) and the
// legacy overlay carry the same setState, so each is hooked.

private const val OVERLAYS = "Lcom/cnn/mobile/android/phone/features/media/ui/video/overlays/"
private const val OVERLAY_STATE = "${OVERLAYS}state/VideoOverlayState;"
private const val TRACKERS = "Lcom/cnn/mobile/android/phone/features/media/analytics/trackers/omniture/"
private const val TRACKS = "Lcom/cnn/mobile/android/phone/features/media/analytics/tracks/ads/"
private const val AD_STARTED_TRACK = "${TRACKS}AdStartedTrack;"
private const val AD_ENDED_TRACK = "${TRACKS}AdEndedTrack;"
private const val MASK = "Lsemicoloncolonel/mobilestream/extension/cnn/BoltAdMask;"

private class SetStateFingerprint(overlay: String) : Fingerprint(
    definingClass = "${OVERLAYS}views/$overlay;",
    name = "setState",
    returnType = "V",
    parameters = listOf(OVERLAY_STATE),
)

// The ad-start and ad-end analytics trackers, matched by the key each one writes.
internal object AdStartedFingerprint : Fingerprint(
    definingClass = "${TRACKERS}AdobeAnalyticsMediaAdStartedTracker;",
    returnType = "V",
    strings = listOf("adblockstart"),
)

internal object AdEndedFingerprint : Fingerprint(
    definingClass = "${TRACKERS}AdobeAnalyticsMediaAdEndedTracker;",
    returnType = "V",
    strings = listOf("adblockcomplete"),
)

// Part of skipAdsPatch: runs only when its "maskVideoAds" option is on.
internal val maskVideoAdsPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(skipAdsPatch, "maskVideoAds")) return@execute

        // The overlay view is p0; /range handles any register.
        listOf("BoltUIVideoOverlay", "UIVideoOverlay").forEach {
            SetStateFingerprint(it).method.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $MASK->anchor(Landroid/view/View;)V",
            )
        }

        // a(event) runs for every playback event; the event is the break's start
        // only when it is an AdStartedTrack, so the cover is shown inside that
        // same guard. v0 is free at method entry (the body overwrites it).
        AdStartedFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    instance-of v0, p1, $AD_STARTED_TRACK
                    if-eqz v0, :skip
                    invoke-static { }, $MASK->onAdStart()V
                """,
                ExternalLabel("skip", getInstruction(0)),
            )
        }

        // Likewise, hide the cover only on the AdEndedTrack that ends the break.
        AdEndedFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    instance-of v0, p1, $AD_ENDED_TRACK
                    if-eqz v0, :skip
                    invoke-static { }, $MASK->onAdEnd()V
                """,
                ExternalLabel("skip", getInstruction(0)),
            )
        }
    }
}
