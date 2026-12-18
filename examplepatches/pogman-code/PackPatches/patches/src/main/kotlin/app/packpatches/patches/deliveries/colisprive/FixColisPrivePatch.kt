package app.packpatches.patches.deliveries.colisprive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES

@Suppress("unused")
val fixColisPrivePatch = patch(
    name = "Fix Colis Privé tracking",
    description = "Fixes the tracking of Colis Privé parcels, whose history the app no longer reads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        // The page parameter is above v15, out of reach of a non-range invoke.
        ColisPriveParseFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, Lapp/packpatches/extension/deliveries/ColisPrivePatch;->detailPage(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """
        )
    }
}
