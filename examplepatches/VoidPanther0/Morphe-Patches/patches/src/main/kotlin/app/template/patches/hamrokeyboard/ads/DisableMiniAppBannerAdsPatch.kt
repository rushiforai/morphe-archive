package app.template.patches.hamrokeyboard.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val disableMiniAppBannerAdsPatch = patch(
    name = "Disable MiniApp browser banner ads",
    description = "Forces the MiniAppBrowser banner-ad disable flag to true so the ad " +
        "container stays hidden. Server-side subscription state is unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        MiniAppBannerAdGateFingerprint.method.addInstructions(
            0,
            """
            sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            return-object t0
            """.trimIndent(),
        )
    }
}