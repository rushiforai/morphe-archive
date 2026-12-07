package app.fyfix.patches.hidive.ads

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.DorisCreateExtensionFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * The Doris player asks DorisExtensionProvider for an ad extension whenever a
 * source is loaded. Returning the dummy extension means no ad extension is
 * ever attached, so no VAST request is made and no client side ad can play.
 */
@Suppress("unused")
val disableVideoAdsPatch = patch(
    name = "Disable video ads",
    description = "Stops the player from loading client side video ads (Google IMA pre-roll, " +
        "mid-roll and post-roll), so ad requests are never sent. Ads that the streaming " +
        "server stitches into the video stream itself cannot be removed by any on-device patch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        DorisCreateExtensionFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Lcom/diceplatform/doris/ExoDoris;->DUMMY_PLAYER_EXTENSION:Lcom/diceplatform/doris/extension/ExoDorisExtension;
                return-object t0
            """,
        )
    }
}
