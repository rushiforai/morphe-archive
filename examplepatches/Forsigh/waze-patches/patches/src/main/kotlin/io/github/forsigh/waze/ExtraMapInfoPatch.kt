package io.github.forsigh.waze

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Extra map info (opt-in).
 *
 * Two display switches that Waze hides behind plain Boolean configs with no Settings entry:
 *
 *   MAP_ICONS_SHOW_COMPASS - keeps the compass on the map instead of only while turning. Waze 5.29
 *     shows it only when this is on AND MAP_ICONS_SHOW_ON_SCREEN_ON_TAP is off (that one is Waze's
 *     own "Show compass" switch in Map display, inverted), so the option forces both.
 *   ROUTING_SHOW_TOLL_PRICE - shows the toll cost on route alternatives
 *
 * Both default ON when the row is selected; turning one off leaves Waze's own behaviour.
 */
@Suppress("unused")
val extraMapInfoPatch = bytecodePatch(
    name = "Extra map info",
    description = "Adds switches for the compass and for toll prices on routes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Privacy & Updates")

    dependsOn(configOverridesPatch)

    val compass by booleanOption(
        "compass", true,
        title = "Always show compass",
        description = "Keeps the compass on the phone map (Waze has no compass on Android Auto). Stock: hidden.",
    )

    val tolls by booleanOption(
        "tolls", true,
        title = "Toll price on route",
        description = "Shows what the toll costs on each route. Stock: hidden.",
    )

    execute {
        if (compass == true) {
            markPresent("extra-map-info")
            recordBoolean("emi", true, "CONFIG_VALUE_MAP_ICONS_SHOW_COMPASS")
            recordBoolean("emi", false, "CONFIG_VALUE_MAP_ICONS_SHOW_ON_SCREEN_ON_TAP")
        }
        if (tolls == true) {
            markPresent("extra-map-info-tolls")
            recordBoolean("emt", true, "CONFIG_VALUE_ROUTING_SHOW_TOLL_PRICE")
        }
        patchLog("extraMapInfoPatch: compass = ${if (compass == true) "on" else "stock"}, tolls = ${if (tolls == true) "on" else "stock"}")
    }
}
