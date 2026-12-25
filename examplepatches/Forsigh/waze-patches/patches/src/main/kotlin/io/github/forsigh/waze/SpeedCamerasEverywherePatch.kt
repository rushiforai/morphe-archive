package io.github.forsigh.waze

import app.morphe.patcher.patch.bytecodePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Speed cameras everywhere (new row, ours).
 *
 * Two non-conflicting halves behind ONE Forsigh Patches switch (Alerts section, starts off, restart):
 *  1. Config keys it OWNS exclusively (none of these keys is written by any other patch in the
 *     bundle, verified against all record* calls and bare key strings; so no two panel switches
 *     share a cfg_<KEY> flag and Enable police & enforcement alerts / Cameras & hazards never fight it):
 *       - DANGER_ZONE_ENABLED (false -> true: Waze's client danger-zone layer, routing/dt.i + native store)
 *       - DANGER_ZONE_ALERTS_ENABLED (pinned on against server rollbacks).
 *     Left alone on purpose: the red-light, stop-sign, speed+red-light and danger-zone switches of Waze's
 *     own alert settings are on by default, and forcing them turned back on what the driver had turned
 *     off; AVERAGE_SPEED_CAMERA_SPEEDOMETER_ENABLED swaps Waze's speedometer for another design
 *     everywhere, on which the size options of Speedometer & limit sign have no effect.
 *     ENFORCEMENT_ALERTS and POLICE are deliberately NOT touched here - they belong to "Enable police
 *     & enforcement alerts" ("enf") and remain switchable on their own.
 *  2. Our existing Radarbot external camera feed: this row turns it on (Radars.externalSupplyChanged),
 *     and the Speed cameras switch, which shows the feed's real state, can still stop it. That brings Radarbot's exact fixed/red-light camera positions
 *     (map icons, phone card + beep, Android Auto car card via our radarbotPatch dependency) to
 *     countries such as France where Waze's servers only send DANGER_ZONE items instead of CAMERA.
 *
 * Limit honesty: client flags cannot turn a server-side DANGER_ZONE item back into a Waze CAMERA item;
 * exact positions come from the external Radarbot feed half, not from Waze's servers. Warn users in
 * the description/README that camera warnings are restricted in some countries.
 *
 * PROVENANCE: cross-checked against bearinmindcat/morphe-patches v2.10.6 (GPLv3, SpeedCamerasEverywhere
 * row used only the two enf-owned keys; our row deliberately does NOT duplicate those two and adds
 * its own key ownership and Radarbot bridge). Emitted via our ConfigOps/ConfigGate. See CREDITS.md.
 */
@Suppress("unused")
val speedCamerasEverywherePatch = bytecodePatch(
    name = "Speed cameras everywhere",
    description = "Turns on Waze's danger-zone layer and runs our Speed cameras feed for exact camera pins and alerts where Waze only sends zones. Switch in Forsigh Patches (starts off; check local law).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Map & Alerts")

    // radarbotPatch brings forsighSettingsPatch, mapOverlayPatch and the car-card / route hooks; all
    // target Waze 5.30.0.0 only (COMPATIBILITY_WAZE).
    dependsOn(configOverridesPatch, radarbotPatch)

    execute {
        markPresent("speed-cameras-everywhere")
        recordBoolean(
            "sce", true,
            "CONFIG_VALUE_DANGER_ZONE_ENABLED",
            "CONFIG_VALUE_DANGER_ZONE_ALERTS_ENABLED",
        )
        patchLog("speedCamerasEverywherePatch: 2 unowned danger-zone keys recorded (starts off in Forsigh Patches)")
    }
}
