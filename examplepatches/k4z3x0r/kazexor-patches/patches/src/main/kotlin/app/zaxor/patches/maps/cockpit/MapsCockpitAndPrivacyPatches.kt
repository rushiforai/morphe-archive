/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsCockpitAndPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Clean-Room KazeXor Flagship Suites for Google Maps Cockpit, Display, Navigation & Privacy

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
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

@Suppress("unused")
val mapsLiveCockpitHudSuitePatch = patch(
    name = "Live GPS Cockpit HUD, Altitude/Slope & Speed Limit Suite",
    description = "[4 Features] • Real-Time Floating GPS Speed & Compass HUD (km/h & mph) • EMA-Smoothed Altitude, Road Grade % & Steep Mountain Pass Warning (>= 8%) • Configurable Personal Speed Limit Alert • Driving Fatigue & Break Reminder Guard",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("liveHudPatched", "speedLimitAlertPatched", "drivingGuardPatched")
    }
}

@Suppress("unused")
val mapsFuelRangeTripStudioSuitePatch = patch(
    name = "Fuel/EV Range Guardian, Trip Computer & Split-Fare Studio",
    description = "[3 Features] • 100% Offline Trip Computer (Haversine Distance, Moving Time, Avg/Max Speed, Fuel/EV Cost in VND/USD/EUR) • Fuel Tank & EV Battery Range Reserve Guardian (-15% Safety Buffer & GREEN/AMBER/RED Pit-Stop Alert) • Toll & Split-Fare Receipt Calculator (1–20 Riders) + 6-Item Pre-Drive Safety Checklist",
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
val mapsParkedCarCompassSosSuitePatch = patch(
    name = "Parked-Car Saver, Compass Radar & Emergency SOS Suite",
    description = "[3 Features] • 100% Offline Parking Spot Saver & Parking Meter Countdown Timer • Live Sensor-Driven Digital Compass & Straight-Line Parked-Car Radar • 1-Tap Emergency SOS GPS Location & Shareable Card",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("parkingSpotPatched", "compassRadarPatched", "emergencySosPatched")
    }
}

@Suppress("unused")
val mapsOfflineGpxNotesVaultSuitePatch = patch(
    name = "Offline GPX Recorder, Waypoint Importer & Notes Vault",
    description = "[4 Features] • 100% Offline GPX Trip Recorder & Coordinate Conversion Toolkit • Offline GPX Waypoint Importer with Direct Route Launch • On-Device Quick Waypoint Notes Vault (Pin/Fuel/Parking/Hazard/Favorite) • Local Offline Route & Stop Notes Vault",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched(
            "gpxRecorderPatched",
            "gpxWaypointImporterPatched",
            "quickNotesPatched",
            "offlineTripNotesPatched",
        )
    }
}

@Suppress("unused")
val mapsCockpitDisplayThermalLabSuitePatch = patch(
    name = "Cockpit Display, 120Hz Refresh, Night-Vision & Thermal Lab",
    description = "[11 Features] • Unlock Max 120Hz/144Hz Display Mode • Keep Screen Awake • Brightness Boost & Scheduled Auto Night Dimmer • Cockpit Night-Vision Tint & Tunnel Auto-Dimmer • Touch-Passthrough Night OLED HUD Comfort Veil • WCAG AAA High-Contrast Turn Cards • Orientation Lock & Immersive Mode • Custom UI Font Scale & DPI • Battery Thermal Shield & Nav Frame Pacing Governor • Battery-Saver GPS Accuracy Pill • Mute Map UI Haptics",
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
        markMapsPatched(
            "highRefreshPatched",
            "keepAwakePatched",
            "screenComfortPatched",
            "autoNightDimmerPatched",
            "cockpitNightVisionPatched",
            "nightDashboardDimmerPatched",
            "highContrastTurnCardsPatched",
            "displayControlPatched",
            "fontScalePatched",
            "customDensityPatched",
            "thermalShieldPatched",
            "navThermalGovernorPatched",
            "batterySaverGpsNoticePatched",
            "disableHapticsPatched",
        )
    }
}

@Suppress("unused")
val mapsNavWindowPipAudioSuitePatch = patch(
    name = "Navigation Window, PiP, Live-Update & Audio/TTS Pro",
    description = "[6 Features] • Live Toggleable Picture-in-Picture (PiP) Guard • Suppress Live Update Ongoing Notification • Navigation Audio Channel Router • TTS Warmup & Synthesized Speech Enhancement • System TTS Engine Option (Sherpa-ONNX / Samsung TTS) • Double-Back to Exit Protection on MapsActivity",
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
            ),
        )
        hookMapsActivityOnBackPressed()
        markMapsPatched(
            "pipPatched",
            "noLiveUpdatePatched",
            "navAudioRoutingPatched",
            "ttsEnhancePatched",
            "doubleBackExitPatched",
        )
    }
}

@Suppress("unused")
val mapsPrivacyVaultCleanShareSuitePatch = patch(
    name = "Privacy Vault: Biometric App Lock, Recents Shield & Clean Share",
    description = "[5 Features] • Fail-Closed Biometric & PIN App Lock (AuroraBackGuard API 33–38) • Recents Thumbnail & Screenshot Privacy Shield • Tracking-Free Shared Maps Link Sanitizer (strips g_st, g_ep, utm_*, fbclid) • Short Maps Link Expander • Open External Map Links Toolkit",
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
            ),
        )
        markMapsPatched(
            "appLockPatched",
            "privacyShieldPatched",
            "cleanSharePatched",
            "shortLinkExpandPatched",
            "externalLinksPatched",
        )
    }
}

@Suppress("unused")
val mapsVirtualGpsShieldSuitePatch = patch(
    name = "Virtual GPS Mask & Location Privacy Jitter Shield",
    description = "[2 Features] • Live Configurable Virtual GPS Coordinates & Privacy Jitter Radius (50m–5km) • Clean-Room LocationManager.getLastKnownLocation Hook & Live HUD Transform",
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
                    ownerClass = "Landroid/location/LocationManager;",
                    methodName = "getLastKnownLocation",
                    parameterTypes = listOf("Ljava/lang/String;"),
                    returnType = "Landroid/location/Location;",
                    staticBridge = "$RUNTIME_CLASS->interceptLastKnownLocation(Landroid/location/LocationManager;Ljava/lang/String;)Landroid/location/Location;",
                ),
            ),
        )
        markMapsPatched("virtualLocationPatched")
    }
}

@Suppress("unused")
val mapsVietmapCompanionSuitePatch = patch(
    name = "VietMap Live & WYN Non-Root Alert Widget Companion",
    description = "[2 Features] • 100% Non-Root AppWidgetHost Companion Bridge Reading VIETMAP LIVE / WYN Speed-Camera & Speed-Limit Alerts onto Live GPS HUD • Scoped <queries> Package Visibility (Zero QUERY_ALL_PACKAGES)",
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
    description = "[4 Features] • Clean-Room Play Store Installer Source Spoof (API 29–38 getInstallerPackageName & getInstallSourceInfo) • In-App Update Prompt Guard • Strips AD_ID & Advertising Telemetry Permissions From Manifest • Optional Strict Non-Account Permission Strip Profile",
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

@Suppress("unused")
val mapsLocalPlacesVaultSuitePatch = patch(
    name = "Local Saved Places Vault, Home/Work & Diacritic Search",
    description = "[4 Features] • 100% On-Device Saved Places Vault (Home/Work/Favorites/Custom, Zero Cloud) • 1-Tap Home & Work Instant Route Launch • Vietnamese Diacritic-Insensitive Instant Place Search • KML/GPX/GeoJSON/Takeout Importer & Opt-In Local Visit Timeline with GPX Export",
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
    description = "[4 Features] • 100% Offline OSM Speed Camera & ALPR/Flock Radar (JSON/CSV/GPX Import, up to 10,000 Nodes) • Spherical Forward Heading-Cone Filter (±45°) Preventing Opposite-Lane False Alarms • Waze-Style Speeding & Camera Approach Chime with Cooldown Hysteresis • Opt-In Clean-Room External Road-Alert Broadcast Bridge",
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

private val mapsAaTemplateOnlyOption = booleanOption(
    key = "androidAutoTemplateOnly",
    default = false,
    title = "Android Auto template-only head-unit mode",
    description = "Optional: restricts Android Auto metadata strictly to navigation template mode for head units that misclassify legacy projection intents.",
    required = false,
)

@Suppress("unused")
val mapsOledPowerMediaRegionSuitePatch = patch(
    name = "OLED Driving Power-Saver, Media Strip & Region/Proxy Lab",
    description = "[5 Features] • 1-Tap Minimal True-Black #000000 OLED Driving Power-Saver Cockpit • Zero-Permission Compact Now-Playing Media Strip (Spotify, YT Music, Poweramp, Zing MP3, TIDAL) • Live ISO-2 Map Region / Locale Override • Per-App Java HTTP/SOCKS5 Proxy Router with Loopback Bypass • Optional Android Auto Template-Only Head-Unit Mode",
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
                ?: throw PatchException("Maps X0R OLED Power-Saver: missing <application> element.")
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
                        "android:label" to "Maps X0R OLED Power-Saver",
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
        markMapsPatched("oledPowerSaverPatched", "floatingMediaStripPatched", "regionProxyPatched")
    }
}

@Suppress("unused")
val mapsWindshieldHudQuickSheetSuitePatch = patch(
    name = "Windshield HUD Mirror Projection & Quick Cockpit Sheet",
    description = "[2 Features] • Pure-#000000 OLED Horizontally Mirrored Windshield Projection HUD (EMA-Smoothed Speed, Speed-Limit Color Shift, Compass, Road Grade %, Radar & 4 Night-Vision Palettes) • Floating X0R Pill Long-Press 1-Tap Quick Cockpit Action Sheet",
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

@Suppress("unused")
val mapsGForceLeanSprintImpactSuitePatch = patch(
    name = "G-Force Friction Circle, Lean-Angle, Sprint & Impact Guard",
    description = "[4 Features] • Live Hardware Accelerometer G-Force Vector & Custom Canvas Friction Circle • Motorbike/Car Lean-Angle Meter with 1-Tap Mount Zero Calibration • Driving Smoothness Eco-Score (0–100) & GPS 0–60/0–100 km/h Sprint Stopwatch • >= 2.8g Severe Impact Auto-SOS 15s Countdown Guard",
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
    description = "[2 Features] • 100% Offline Multi-Stop Route Optimizer (Nearest-Neighbor + 2-Opt Solver up to 25 Stops, Open Path or Round-Trip Loop, Distance Saved Metrics, Multi-Leg Maps Launcher & GPX 1.1 Export) • Offline Proximity Geo-Fence & Commuter Arrival Wake-Up Alarm (Up to 10 Zones, PCM Siren, Vibration & TTS Voice Callout)",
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
    description = "[3 Features] • Multi-Constellation GNSS Live Monitor (GPS/GLONASS/Galileo/BeiDou/QZSS/NavIC + Dual-Freq L5/E5a Detection) & Vector Polar Skyplot Radar • Anti-Spoofing & Jamming Anomaly Heuristic Detector • Tunnel Dead-Reckoning Distance & Position Predictor During GPS Dropouts",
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
