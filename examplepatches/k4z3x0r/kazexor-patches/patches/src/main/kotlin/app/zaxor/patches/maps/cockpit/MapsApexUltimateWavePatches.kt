/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsApexUltimateWavePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room KazeXor Google Maps 4-Suite Apex Ultimate Wave (21 Exclusive Features)

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.patch
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_COCKPIT
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_DISPLAY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsTelephonyRegionBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched

@Suppress("unused")
val mapsTimelineRegionAndCanvasPatch = patch(
    name = "Timeline Region, Ultra-Clean Canvas & Smart Auto-Recenter",
    description = "Non-root TelephonyManager SIM/network country spoof unlocking Timeline & speed limits, full-bleed map canvas hiding bottom bar/chips/Live View AR, and timed Smart Auto-Recenter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsTelephonyRegionBridged()
        markMapsPatched("timelineRegionUnlockerPatched", "ultraCleanCanvasPatched")
    }
}

@Suppress("unused")
val mapsJoystickEphemeralRainLockPatch = patch(
    name = "Floating GPS Joystick, Ephemeral Privacy & Rain Touch Lock",
    description = "Adds an on-screen N/S/E/W Virtual GPS Joystick, 1-tap Ephemeral Privacy auto-purge on exit, 2-second Rain & Glove Touch Lock shield, Volume-Key zoom, and stationary OLED auto-dim.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("joystickAndEphemeralPatched", "gloveLockHardwarePatched")
    }
}

@Suppress("unused")
val mapsSectionControlWeatherSunGlarePatch = patch(
    name = "Average Speed Section Control, Weather & Sun-Glare Compass",
    description = "Highway average-speed zone tracker with remaining safe-speed guidance, target-arrival countdown, zero-key Open-Meteo live weather pill, and offline solar azimuth sun-glare compass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("sectionControlPatched", "weatherAndSunGlarePatched")
    }
}

@Suppress("unused")
val mapsObdOdometerSurveyToolkitPatch = patch(
    name = "Universal OBD-II Telemetry, Odometer & Pro Survey Toolkit",
    description = "Decodes ELM327 OBD-II PIDs (RPM/Coolant/Fuel), tracks GPS odometer maintenance & Toll/Fuel expenses, converts WGS84 to VN-2000/UTM/DMS, measures polygon area, and encodes Convoy codes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("obdVehicleLedgerPatched", "surveyFieldToolkitPatched")
    }
}
