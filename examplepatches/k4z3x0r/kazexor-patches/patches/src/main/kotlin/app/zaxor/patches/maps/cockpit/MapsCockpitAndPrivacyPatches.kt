/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsCockpitAndPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 31 Modular Clean-Room KazeXor Patches for Google Maps Cockpit, Display, Navigation & Privacy (37 total with Hub + 5 System)

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_COCKPIT
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_DISPLAY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsConstants.OLED_POWER_SAVER_ACTIVITY_NAME
import app.zaxor.patches.maps.shared.MapsConstants.RUNTIME_CLASS
import app.zaxor.patches.maps.shared.MapsPatchKernel
import app.zaxor.patches.maps.shared.MapsPatchKernel.VirtualCallRedirect
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.hookMapsActivityOnBackPressed
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.maps.shared.mapsEl
import org.w3c.dom.Element

// =========================================================================
// 1. LIVE COCKPIT HUD, TELEMETRY & DRIVER ASSISTANCE (15)
// =========================================================================

@Suppress("unused")
val mapsLiveCockpitHudPatch = patch(
    name = "Live GPS Cockpit HUD & Altitude/Slope Meter",
    description = "Floating real-time GPS speedometer & heading HUD (km/h or mph) with EMA-smoothed altitude, road grade %, and steep mountain pass warnings (>= 8%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("liveHudPatched")
    }
}

@Suppress("unused")
val mapsSpeedLimitDrivingGuardPatch = patch(
    name = "Personal Speed Limit Alert & Driving Fatigue Guard",
    description = "Adds configurable personal speed-limit visual/audio warnings and long-drive fatigue break reminder prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("speedLimitAlertPatched", "drivingGuardPatched")
    }
}

@Suppress("unused")
val mapsFuelRangeTripStudioSuitePatch = patch(
    name = "Fuel/EV Range Guardian, Trip Computer & Split-Fare Studio",
    description = "100% offline Haversine Trip Computer (VND/USD/EUR fuel & EV costs), Fuel/EV Range Reserve Guardian (-15% buffer), Toll & Split-Fare Receipt Calculator (1–20 riders), and 6-item pre-drive checklist.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("tripComputerPatched")
    }
}

@Suppress("unused")
val mapsParkedCarSaverPatch = patch(
    name = "Offline Parked-Car Saver & Meter Countdown",
    description = "Saves your exact parked vehicle GPS pin 100% offline with optional parking-meter expiration countdown alerts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("parkingSpotPatched")
    }
}

@Suppress("unused")
val mapsDigitalCompassRadarPatch = patch(
    name = "Live Digital Compass & Parked-Car Radar",
    description = "Sensor-driven digital magnetic compass and straight-line distance/bearing radar pointing directly back to your saved parking spot.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("compassRadarPatched")
    }
}

@Suppress("unused")
val mapsEmergencySosCardPatch = patch(
    name = "1-Tap Emergency SOS GPS Location Card",
    description = "Displays an instant shareable Emergency SOS card with live GPS coordinates, accuracy, and 1-tap emergency message export.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("emergencySosPatched")
    }
}

@Suppress("unused")
val mapsOfflineGpxRecorderImporterPatch = patch(
    name = "Offline GPX Trip Recorder & Waypoint Importer",
    description = "Records GPS tracks to standard GPX 1.1 files offline with a coordinate converter toolkit and imports external GPX waypoints for direct route launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("gpxRecorderPatched", "gpxWaypointImporterPatched")
    }
}

@Suppress("unused")
val mapsOfflineWaypointNotesVaultPatch = patch(
    name = "On-Device Waypoint Notes & Offline Trip Notes Vault",
    description = "Stores private categorized waypoint notes (Pin/Fuel/Parking/Hazard/Favorite) and route stop checklists completely offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("quickNotesPatched", "offlineTripNotesPatched")
    }
}

@Suppress("unused")
val mapsVietmapCompanionSuitePatch = patch(
    name = "VietMap Live & WYN Non-Root Alert Widget Companion",
    description = "100% non-root AppWidgetHost companion bridge reading VIETMAP LIVE / WYN speed-camera & speed-limit alerts onto the Live GPS HUD with scoped <queries> visibility.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val queriesNodes = root.getElementsByTagName("queries")
            val queries = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                manifest.createElement("queries").also { root.appendChild(it) }
            }
            val existing = (0 until queries.childNodes.length)
                .mapNotNull { queries.childNodes.item(it) as? Element }
                .filter { it.tagName == "package" }
                .map { it.getAttribute("android:name") }
                .toSet()
            for (pkg in listOf("vn.vietmap.live", "com.vietmap.live", "com.wyn.vietmap")) {
                if (pkg !in existing) {
                    queries.appendChild(manifest.mapsEl("package", "android:name" to pkg))
                }
            }
        }
        markMapsPatched("vietMapAlertsPatched")
    }
}

@Suppress("unused")
val mapsLocalPlacesVaultSuitePatch = patch(
    name = "Local Saved Places Vault, Home/Work & Diacritic Search",
    description = "100% on-device Saved Places Vault (Home/Work/Favorites), Vietnamese diacritic-insensitive instant search, KML/GPX/GeoJSON/Takeout importer, and opt-in local visit timeline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("localPlacesVaultPatched")
    }
}

@Suppress("unused")
val mapsSpeedCameraRadarSuitePatch = patch(
    name = "Offline Speed Camera Radar, ALPR & Multi-Alert Chime",
    description = "Offline OSM Speed Camera & ALPR radar (JSON/CSV/GPX up to 10,000 nodes), spherical ±45° heading-cone filter, Waze-style approach chimes, and external road-alert bridge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("speedCameraRadarPatched")
    }
}

@Suppress("unused")
val mapsGForceLeanSprintImpactSuitePatch = patch(
    name = "G-Force Friction Circle, Lean-Angle, Sprint & Impact Guard",
    description = "Live accelerometer G-Force Friction Circle, motorbike/car lean-angle meter with mount calibration, Eco smoothness score, 0–60/0–100 km/h sprint stopwatch, and >= 2.8g impact auto-SOS countdown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("gForceTelemetryPatched")
    }
}

@Suppress("unused")
val mapsRouteOptimizerGeoAlarmSuitePatch = patch(
    name = "Offline Multi-Stop Route Optimizer (TSP 2-Opt) & Arrival Alarm",
    description = "Offline TSP 2-Opt route optimizer (up to 25 stops in < 2ms, open/loop, GPX 1.1 export) plus offline proximity geo-fence commuter arrival wake alarm (PCM siren + vibration + TTS).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("routeOptimizerAlarmPatched")
    }
}

@Suppress("unused")
val mapsGnssSkyplotTunnelDrSuitePatch = patch(
    name = "GNSS Satellite Skyplot Radar, Anti-Spoof & Tunnel Dead-Reckoning",
    description = "Multi-constellation GNSS polar skyplot radar (GPS/GLONASS/Galileo/BeiDou + Dual-Freq L5), anti-spoofing/jamming detector, and tunnel dead-reckoning distance estimator.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("gnssSkyplotPatched")
    }
}

// =========================================================================
// 2. DISPLAY, NIGHT-VISION, THERMAL, PIP & NAVIGATION AUDIO (13)
// =========================================================================

@Suppress("unused")
val mapsHighRefreshKeepAwakePatch = patch(
    name = "120Hz Refresh Rate Lock & Keep Screen Awake",
    description = "Unlocks maximum 120Hz/144Hz map panning smoothness and keeps the display awake while mounted on bikes or car dashboards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("highRefreshPatched", "keepAwakePatched")
    }
}

@Suppress("unused")
val mapsCockpitNightVisionDimmerPatch = patch(
    name = "Cockpit Night-Vision, Auto Dimmer & OLED Comfort Veil",
    description = "Adds scheduled auto night dimming, cockpit night-vision red/amber tint, tunnel auto-dimmer, brightness boost, and a touch-passthrough OLED glare veil.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched(
            "screenComfortPatched",
            "autoNightDimmerPatched",
            "cockpitNightVisionPatched",
            "nightDashboardDimmerPatched",
        )
    }
}

@Suppress("unused")
val mapsHighContrastOrientationImmersivePatch = patch(
    name = "High-Contrast Turn Cards & Orientation/Immersive Lock",
    description = "Boosts turn-by-turn navigation card contrast to WCAG AAA under direct sunlight and adds screen orientation lock & fullscreen immersive mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("highContrastTurnCardsPatched", "displayControlPatched")
    }
}

@Suppress("unused")
val mapsFontScaleDpiTunerPatch = patch(
    name = "Custom Map UI Font Scale & DPI Density Tuner",
    description = "Fine-tunes Google Maps typography scaling and display DPI density independently of system settings for larger dashboard readability.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("fontScalePatched", "customDensityPatched")
    }
}

@Suppress("unused")
val mapsBatteryThermalGovernorPatch = patch(
    name = "Battery Thermal Shield, Nav Governor & GPS Saver Pill",
    description = "Monitors battery temperature during navigation, warns and gently dims above threshold, paces thermal frames, and notifies on Battery-Saver GPS throttling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("thermalShieldPatched", "navThermalGovernorPatched", "batterySaverGpsNoticePatched")
    }
}

@Suppress("unused")
val mapsDisableHapticsPatch = patch(
    name = "Mute Map Touch & Navigation UI Haptics",
    description = "Optionally mutes map pinch, pin-drop, and navigation touch haptic feedback vibrations across Google Maps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/view/View;",
                    methodName = "performHapticFeedback",
                    parameterTypes = listOf("I"),
                    returnType = "Z",
                    staticBridge = "$RUNTIME_CLASS->interceptPerformHapticFeedback(Landroid/view/View;I)Z",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/view/View;",
                    methodName = "performHapticFeedback",
                    parameterTypes = listOf("I", "I"),
                    returnType = "Z",
                    staticBridge = "$RUNTIME_CLASS->interceptPerformHapticFeedback2(Landroid/view/View;II)Z",
                ),
            ),
        )
        markMapsPatched("disableHapticsPatched")
    }
}

@Suppress("unused")
val mapsPipLiveUpdateGuardPatch = patch(
    name = "Picture-in-Picture (PiP) Guard & Live-Update Suppressor",
    description = "Lets you toggle automatic Picture-in-Picture window entry live and optionally suppresses persistent Live Update navigation notifications.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/app/Activity;",
                    methodName = "enterPictureInPictureMode",
                    parameterTypes = emptyList(),
                    returnType = "V",
                    staticBridge = "$RUNTIME_CLASS->interceptEnterPip(Landroid/app/Activity;)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/app/Activity;",
                    methodName = "enterPictureInPictureMode",
                    parameterTypes = listOf("Landroid/app/PictureInPictureParams;"),
                    returnType = "Z",
                    staticBridge = "$RUNTIME_CLASS->interceptEnterPipParams(Landroid/app/Activity;Landroid/app/PictureInPictureParams;)Z",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/app/NotificationManager;",
                    methodName = "notify",
                    parameterTypes = listOf("I", "Landroid/app/Notification;"),
                    returnType = "V",
                    staticBridge = "Lapp/zaxor/extension/maps/MapsLiveUpdateControl;->interceptNotify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/app/NotificationManager;",
                    methodName = "notify",
                    parameterTypes = listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;"),
                    returnType = "V",
                    staticBridge = "Lapp/zaxor/extension/maps/MapsLiveUpdateControl;->interceptNotifyTag(Landroid/app/NotificationManager;Ljava/lang/String;ILandroid/app/Notification;)V",
                ),
            ),
        )
        markMapsPatched("pipPatched", "noLiveUpdatePatched")
    }
}

@Suppress("unused")
val mapsNavAudioRoutingTtsProPatch = patch(
    name = "Navigation Audio Channel Router & System TTS Pro",
    description = "Routes turn-by-turn guidance audio cleanly to car head-units (including BYD/Bluetooth HFP), warms up TTS, and supports System TTS engines (Sherpa-ONNX / Samsung).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/media/MediaPlayer;",
                    methodName = "setAudioStreamType",
                    parameterTypes = listOf("I"),
                    returnType = "V",
                    staticBridge = "Lapp/zaxor/extension/maps/MapsAudioRouting;->setAudioStreamType(Landroid/media/MediaPlayer;I)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/media/MediaPlayer;",
                    methodName = "setAudioAttributes",
                    parameterTypes = listOf("Landroid/media/AudioAttributes;"),
                    returnType = "V",
                    staticBridge = "Lapp/zaxor/extension/maps/MapsAudioRouting;->setAudioAttributes(Landroid/media/MediaPlayer;Landroid/media/AudioAttributes;)V",
                ),
            ),
        )
        markMapsPatched("navAudioRoutingPatched", "ttsEnhancePatched")
    }
}

@Suppress("unused")
val mapsDoubleBackExitGuardPatch = patch(
    name = "Double-Back to Exit Navigation Guard",
    description = "Requires pressing Back twice on MapsActivity so accidental back gestures never abort active navigation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        hookMapsActivityOnBackPressed()
        markMapsPatched("doubleBackExitPatched")
    }
}

private val mapsAaTemplateOnlyOption = booleanOption(
    key = "androidAutoTemplateOnly",
    default = false,
    title = "Android Auto template-only head-unit mode",
    description = "Optional: restricts Android Auto metadata strictly to navigation template mode for head units that misclassify legacy projection intents.",
    required = false,
)

@Suppress("unused")
val mapsOledPowerSaverCockpitPatch = patch(
    name = "True-Black OLED Driving Power-Saver Cockpit",
    description = "Adds a 1-tap minimal true-black #000000 OLED driving cockpit screen to slash display battery drain plus optional Android Auto template-only head-unit mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)
    mapsAaTemplateOnlyOption()

    execute {
        ensureMapsLifecycleHooked()
        val aaTemplateOnly = mapsAaTemplateOnlyOption.value == true
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps Aurora OLED Power-Saver: missing <application> element.")
            val activities = application.getElementsByTagName("activity")
            var exists = false
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == OLED_POWER_SAVER_ACTIVITY_NAME) {
                    exists = true
                    break
                }
            }
            if (!exists) {
                application.appendChild(
                    manifest.mapsEl(
                        "activity",
                        "android:name" to OLED_POWER_SAVER_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Maps Aurora OLED Power-Saver",
                        "android:theme" to "@android:style/Theme.DeviceDefault.NoActionBar.Fullscreen",
                        "android:configChanges" to "orientation|screenSize|smallestScreenSize|screenLayout|uiMode|density",
                    ),
                )
            }
            if (aaTemplateOnly) {
                val services = application.getElementsByTagName("service")
                for (i in 0 until services.length) {
                    val svc = services.item(i) as? Element ?: continue
                    val filters = svc.getElementsByTagName("intent-filter")
                    for (j in filters.length - 1 downTo 0) {
                        val f = filters.item(j) as? Element ?: continue
                        val actions = f.getElementsByTagName("action")
                        var hasLegacyProj = false
                        for (k in 0 until actions.length) {
                            val act = (actions.item(k) as? Element)?.getAttribute("android:name").orEmpty()
                            if (act == "com.google.android.gms.car.PROJECTION" || act == "android.intent.action.CAR_PROJECTION") {
                                hasLegacyProj = true
                                break
                            }
                        }
                        if (hasLegacyProj) {
                            f.parentNode?.removeChild(f)
                        }
                    }
                }
            }
        }
        markMapsPatched("oledPowerSaverPatched")
    }
}

@Suppress("unused")
val mapsFloatingMediaStripPatch = patch(
    name = "Zero-Permission Now-Playing Floating Media Strip",
    description = "Shows a compact touch-friendly now-playing music strip inside Maps for Spotify, YT Music, Poweramp, Zing MP3, and TIDAL with zero extra permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("floatingMediaStripPatched")
    }
}

@Suppress("unused")
val mapsRegionOverrideProxyPatch = patch(
    name = "Map Region Override & Per-App HTTP/SOCKS5 Proxy Router",
    description = "Overrides ISO-2 map region/locale live and routes Maps network connections through a per-app Java HTTP/SOCKS5 proxy with automatic loopback bypass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("regionProxyPatched")
    }
}

@Suppress("unused")
val mapsWindshieldHudQuickSheetSuitePatch = patch(
    name = "Windshield HUD Mirror Projection & Quick Cockpit Sheet",
    description = "Pure-#000000 OLED horizontally mirrored windshield HUD (EMA speed, speed-limit color shift, compass, road grade %, 4 night palettes) + long-press Quick Cockpit Sheet.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("windshieldHudPatched")
    }
}

// =========================================================================
// 3. PRIVACY VAULT, CLEAN SHARE, VIRTUAL GPS & TELEMETRY HYGIENE (4)
// =========================================================================

@Suppress("unused")
val mapsBiometricLockRecentsShieldPatch = patch(
    name = "Biometric App Lock & Recents Privacy Shield",
    description = "Protects Google Maps with fail-closed Biometric/PIN lock (AuroraBackGuard API 33–38) and blanks previews in Android Recents.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("appLockPatched", "privacyShieldPatched")
    }
}

@Suppress("unused")
val mapsCleanShareLinksExpanderPatch = patch(
    name = "Tracking-Free Clean Share, Link Expander & External Maps",
    description = "Strips g_st, g_ep, utm_*, and fbclid tracking tags from shared Maps links, expands short maps.app.goo.gl URLs, and adds an external map link toolkit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/Intent;",
                    methodName = "putExtra",
                    parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
                    returnType = "Landroid/content/Intent;",
                    staticBridge = "$RUNTIME_CLASS->interceptIntentPutExtraString(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/Intent;",
                    methodName = "putExtra",
                    parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;"),
                    returnType = "Landroid/content/Intent;",
                    staticBridge = "$RUNTIME_CLASS->interceptIntentPutExtraCharSequence(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;",
                ),
            ),
        )
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            var mapsAct: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val n = el.getAttribute("android:name")
                if (n == "com.google.android.maps.MapsActivity" || n.endsWith(".MapsActivity")) {
                    mapsAct = el
                    break
                }
            }
            if (mapsAct != null) {
                val externalHosts = listOf(
                    "maps.apple.com",
                    "beta.maps.apple.com",
                    "openstreetmap.org",
                    "www.openstreetmap.org",
                    "m.openstreetmap.org",
                    "waze.com",
                    "www.waze.com",
                    "ul.waze.com",
                    "plus.codes",
                    "www.plus.codes",
                )
                val existingXml = mapsAct.textContent ?: ""
                val existingHosts = mutableSetOf<String>()
                val dataNodes = mapsAct.getElementsByTagName("data")
                for (i in 0 until dataNodes.length) {
                    val h = (dataNodes.item(i) as? Element)?.getAttribute("android:host")
                    if (!h.isNullOrBlank()) existingHosts += h.lowercase()
                }
                val missing = externalHosts.filter { it !in existingHosts }
                if (missing.isNotEmpty() && !existingXml.contains("maps.apple.com")) {
                    val filter = doc.createElement("intent-filter")
                    filter.appendChild(doc.createElement("action").apply {
                        setAttribute("android:name", "android.intent.action.VIEW")
                    })
                    filter.appendChild(doc.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.DEFAULT")
                    })
                    filter.appendChild(doc.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.BROWSABLE")
                    })
                    filter.appendChild(doc.createElement("data").apply {
                        setAttribute("android:scheme", "https")
                    })
                    filter.appendChild(doc.createElement("data").apply {
                        setAttribute("android:scheme", "http")
                    })
                    for (host in missing) {
                        filter.appendChild(doc.createElement("data").apply {
                            setAttribute("android:host", host)
                        })
                    }
                    mapsAct.appendChild(filter)
                }
            }
        }
        markMapsPatched("cleanSharePatched", "shortLinkExpandPatched", "externalLinksPatched")
    }
}

@Suppress("unused")
val mapsVirtualGpsShieldSuitePatch = patch(
    name = "Virtual GPS Mask & Location Privacy Jitter Shield",
    description = "Live configurable virtual GPS coordinates and privacy jitter radius (50m–5km) via clean-room LocationManager.getLastKnownLocation bridge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.ensureMapsLocationManagerHooked()
        markMapsPatched("virtualLocationPatched")
    }
}

private val mapsPrivacyPermProfileOption = stringOption(
    key = "permissionProfile",
    default = "standard",
    values = mapOf(
        "Standard Ad-ID & Telemetry Hygiene" to "standard",
        "Strict Non-Account Permission Strip (Offline/No-Mic/No-Background)" to "strict_offline",
    ),
    title = "Manifest permission hygiene profile",
    description = "Standard strips advertising IDs only; Strict also removes background location, activity recognition, contacts, and push permissions for non-account installs.",
    required = true,
) { it in setOf("standard", "strict_offline") }

@Suppress("unused")
val mapsUpdateSpoofTelemetryHygieneSuitePatch = patch(
    name = "Update Prompt Guard, Play Installer Spoof & Telemetry Hygiene",
    description = "Spoofs Play Store installer source (API 29–38), suppresses forced update & survey nags, and strips AD_ID & advertising telemetry permissions (with optional strict offline profile).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)
    mapsPrivacyPermProfileOption()

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/pm/PackageManager;",
                    methodName = "getInstallerPackageName",
                    parameterTypes = listOf("Ljava/lang/String;"),
                    returnType = "Ljava/lang/String;",
                    staticBridge = "$RUNTIME_CLASS->interceptInstallerPackageName(Landroid/content/pm/PackageManager;Ljava/lang/String;)Ljava/lang/String;",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/pm/PackageManager;",
                    methodName = "getInstallSourceInfo",
                    parameterTypes = listOf("Ljava/lang/String;"),
                    returnType = "Landroid/content/pm/InstallSourceInfo;",
                    staticBridge = "$RUNTIME_CLASS->interceptInstallSourceInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;",
                ),
            ),
        )
        val strictOffline = mapsPrivacyPermProfileOption.value == "strict_offline"
        document("AndroidManifest.xml").use { manifest ->
            val stripPerms = mutableSetOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
            )
            if (strictOffline) {
                stripPerms.addAll(
                    listOf(
                        "android.permission.ACCESS_BACKGROUND_LOCATION",
                        "android.permission.ACTIVITY_RECOGNITION",
                        "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
                        "android.permission.READ_CONTACTS",
                        "android.permission.GET_ACCOUNTS",
                        "com.google.android.c2dm.permission.RECEIVE",
                    ),
                )
            }
            val perms = manifest.getElementsByTagName("uses-permission")
            for (i in perms.length - 1 downTo 0) {
                val el = perms.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in stripPerms) {
                    el.parentNode?.removeChild(el)
                }
            }
        }
        markMapsPatched("installerSpoofPatched", "updateBypassPatched", "disableSurveysPatched")
    }
}

// =========================================================================
// 5. CLEAN-ROOM UI DECLUTTER, THEME, COMMUNITY ALERTS, CAR HOST & DEEP PRIVACY (11)
// =========================================================================

@Suppress("unused")
val mapsNavZoomControlsPatch = patch(
    name = "Multi-Touch Navigation Zoom Controls (+/-)",
    description = "Adds a clean-room floating +/- zoom cluster synthesizing smooth two-finger pinch gestures across all Google Maps versions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("navZoomControlsPatched")
    }
}

@Suppress("unused")
val mapsDeclutterUiAndDebugExportPatch = patch(
    name = "Ad, Ask Maps & Sign-In Prompt Declutter + Debug Export",
    description = "Cleanly hides sponsored ad cards, Ask Maps promo chips, sign-in nags, and redundant account items, plus 1-tap runtime diagnostic snapshot export.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("declutterUiPatched")
    }
}

@Suppress("unused")
val mapsAmoledAndMonoPowerThemePatch = patch(
    name = "AMOLED Black, Light Map & Mono Power-Saving Filter",
    description = "True-black #000000 AMOLED with live Material 3 dynamic surface remapping (geo_sys/gm3/m3 tokens + OLED system bars), forced light map day mode, or monochrome 2D power-saving OLED dim filter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.ensureMapsMaterial3ThemeBridged()
        markMapsPatched("amoledThemePatched")
    }
}

@Suppress("unused")
val mapsRectangleShapesPatch = patch(
    name = "Crisp Rectangular Card Corners",
    description = "Converts overly rounded material cards and overlays into crisp 3dp rectangular surfaces.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("rectangleShapesPatched")
    }
}

@Suppress("unused")
val mapsBluePinReticlePatch = patch(
    name = "Blue Pin Precision Center Reticle",
    description = "Displays an optional crisp Blue Pin precision reticle at the center of the map viewport.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("bluePinPatched")
    }
}

@Suppress("unused")
val mapsWazeLiveAlertsAndFlockDetourPatch = patch(
    name = "Waze-Format Live Alerts & Flock Camera Detour",
    description = "Fetches & parses Waze-compatible live community alerts (police, hazards, jams) and computes corridor detour routes avoiding Flock/ALPR cameras.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("communityAlertsPatched")
    }
}

@Suppress("unused")
val mapsOfflineMapCacheGuardPatch = patch(
    name = "Offline Map Cache Expiry Guard",
    description = "Better Offline Maps: lifts max selectable offline download area (12x larger region box, up to ~1.5M km²), recursively refreshes local offline tile/database caches, and extends OfflineManifest SQLite expiration timestamps (+10 years).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.ensureMapsOfflineLimitsUnlocked()
        markMapsPatched("offlineMapGuardPatched")
    }
}

@Suppress("unused")
val mapsAnyCarHostAndEvTelemetryPatch = patch(
    name = "Any Android Auto / Open Car Host & EV Telemetry",
    description = "Unlocks Android Auto & open-source Car Host manifest metadata for Clone & non-GMS builds and reads BYD/AAOS EV battery telemetry.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null) {
                val metas = app.getElementsByTagName("meta-data")
                var hasCarApp = false
                for (i in 0 until metas.length) {
                    val m = metas.item(i) as? Element ?: continue
                    if (m.getAttribute("android:name") == "com.google.android.gms.car.application") {
                        hasCarApp = true
                        break
                    }
                }
                if (!hasCarApp) {
                    val autoDesc = resourceFile("res/xml/zaxor_automotive_app_desc.xml")
                    autoDesc.parentFile?.mkdirs()
                    autoDesc.writeText(
                        """
                        <?xml version="1.0" encoding="utf-8"?>
                        <automotiveApp>
                            <uses name="navigation" />
                        </automotiveApp>
                        """.trimIndent() + "\n",
                    )
                    app.appendChild(
                        manifest.mapsEl(
                            "meta-data",
                            "android:name" to "com.google.android.gms.car.application",
                            "android:resource" to "@xml/zaxor_automotive_app_desc",
                        ),
                    )
                }
            }
        }
        markMapsPatched("carHostEvPatched")
    }
}

@Suppress("unused")
val mapsThirdPartyAlertBroadcastPatch = patch(
    name = "Third-Party Speed & Camera Alert Receiver",
    description = "Registers a clean-room broadcast receiver so external speed-camera and navigation apps can display live alerts inside Maps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("thirdPartyAlertPatched")
    }
}

@Suppress("unused")
val mapsDeepTelemetryBlockerPatch = patch(
    name = "Deep Outbound Telemetry & Analytics Blocker",
    description = "Drops outbound Clearcut, Firebase logging, Crashlytics, and App Measurement requests cleanly at the HTTP connection layer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.ensureMapsApiIdentityBridged()
        markMapsPatched("deepTelemetryPatched")
    }
}

@Suppress("unused")
val mapsLocationProviderSwitcherPatch = patch(
    name = "Hardware GPS-Only / Network Location Switcher",
    description = "Lets you switch LocationManager between Auto, pure Hardware GPS-only (no Wi-Fi/Cell tracking), and Network-only modes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.ensureMapsLocationManagerHooked()
        markMapsPatched("locationProviderPatched")
    }
}
