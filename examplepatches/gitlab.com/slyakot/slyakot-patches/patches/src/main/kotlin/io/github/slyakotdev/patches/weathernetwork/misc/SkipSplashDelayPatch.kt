package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK
import io.github.slyakotdev.patches.weathernetwork.shared.editHermesBundle8
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.readIntLe
import io.github.slyakotdev.patches.weathernetwork.shared.writeIntLe

/** Operand of the `LoadConstInt 1700` that sets SPLASH_MIN_DISPLAY_MS (Hermes function 34486). */
private const val SPLASH_MIN_DISPLAY_OFFSET_8 = 11_341_660

@Suppress("unused")
val skipSplashDelayPatch = patch(
    name = "Skip splash delay",
    description = "Opens The Weather Network 8.0.0.12544 as soon as it has loaded instead of always showing the " +
        "logo for at least 1.7 seconds. Works best with \"Remove ads\", because the splash screen otherwise " +
        "still waits for an ad. Does nothing on 7.18.1.11215.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(pairIpStripPatch)

    execute {
        if (isWeatherNetwork8()) {
            editHermesBundle8 { bytes ->
                check(readIntLe(bytes, SPLASH_MIN_DISPLAY_OFFSET_8) == 1700) {
                    "Unexpected splash duration in the Hermes bundle"
                }
                writeIntLe(bytes, SPLASH_MIN_DISPLAY_OFFSET_8, 0)
            }
        }
    }
}
