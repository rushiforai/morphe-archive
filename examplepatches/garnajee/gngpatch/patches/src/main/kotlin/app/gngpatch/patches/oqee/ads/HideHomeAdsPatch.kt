package app.gngpatch.patches.oqee.ads

import app.gngpatch.patches.oqee.shared.Constants.COMPATIBILITY_OQEE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideHomeAdsPatch = patch(
    name = "Hide home ads",
    description = "Hides the ads shown on the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OQEE)

    execute {
        // Null is what the app already gets when the response has no ads.
        HomeAdResponseGetAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return-object p0
            """,
        )
    }
}
