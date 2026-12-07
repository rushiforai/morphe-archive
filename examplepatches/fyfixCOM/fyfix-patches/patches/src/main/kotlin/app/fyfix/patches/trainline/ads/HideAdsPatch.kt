/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.trainline.ads

import app.fyfix.patches.trainline.shared.Constants.COMPATIBILITY_TRAINLINE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val ADVERT_STATE_HIDDEN =
    "Lcom/thetrainline/ads/google_ad/advert_component/AdvertState\$Hidden;"

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the adverts shown between search results.",
) {
    compatibleWith(COMPATIBILITY_TRAINLINE)

    execute {
        AdvertContentFingerprint.method.addInstructions(
            0,
            "sget-object p3, $ADVERT_STATE_HIDDEN->a:$ADVERT_STATE_HIDDEN",
        )
    }
}
