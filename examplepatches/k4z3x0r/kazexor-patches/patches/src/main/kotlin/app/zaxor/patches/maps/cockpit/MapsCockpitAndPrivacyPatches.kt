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
    name = "Live GPS Cockpit HUD, Speed Alert & Fatigue Guard",
    description = "Floating real-time GPS speedometer & heading HUD (km/h or mph) with EMA-smoothed altitude, road grade %, personal speed-limit warnings, and long-drive fatigue break reminders.",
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
    name = "Offline Parked-Car Saver, Meter & Digital Compass Radar",
    description = "Saves your exact parked vehicle GPS pin 100% offline with parking-meter countdown alerts and a sensor-driven magnetic compass & bearing/distance radar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("parkingSpotPatched", "compassRadarPatched")
    }
}

@Suppress("unused")
val mapsOfflineGpxRecorderImporterPatch = patch(
    name = "Offline GPX Recorder, Importer & Waypoint Notes Vault",
    description = "Records GPS tracks to GPX 1.1 offline, imports external GPX waypoints, and stores private categorized waypoint & route stop notes completely offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("gpxRecorderPatched", "gpxWaypointImporterPatched", "quickNotesPatched", "offlineTripNotesPatched")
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
            for (pkg in listOf("vn.vietmap.live", "com.vietmap.live", "vn.vietmap.vietmaplive", "com.wyn.vietmap")) {
                if (pkg !in existing) {
                    queries.appendChild(manifest.mapsEl("package", "android:name" to pkg))
                }
            }
            // Android 15–17 / MagicOS requires an explicit APPWIDGET_UPDATE <intent> query
            // so AppWidgetManager.getInstalledProvidersForPackage() returns companion widgets.
            val hasWidgetIntentQuery = (0 until queries.childNodes.length)
                .mapNotNull { queries.childNodes.item(it) as? Element }
                .filter { it.tagName == "intent" }
                .any { intentEl ->
                    val actions = intentEl.getElementsByTagName("action")
                    (0 until actions.length).any { idx ->
                        (actions.item(idx) as? Element)?.getAttribute("android:name") == "android.appwidget.action.APPWIDGET_UPDATE"
                    }
                }
            if (!hasWidgetIntentQuery) {
                val intentEl = manifest.createElement("intent")
                intentEl.appendChild(manifest.mapsEl("action", "android:name" to "android.appwidget.action.APPWIDGET_UPDATE"))
                queries.appendChild(intentEl)
            }
        }
        markMapsPatched("vietMapAlertsPatched")
    }
}

@Suppress("unused")
val mapsLocalPlacesVaultSuitePatch = patch(
    name = "Local Saved Places Vault, Multi-Stop Optimizer & Arrival Alarm",
    description = "100% on-device Saved Places Vault (Home/Work/Favorites), Vietnamese diacritic search, 25-stop TSP 2-Opt route optimizer, and offline proximity arrival wake alarm.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("localPlacesVaultPatched", "routeOptimizerAlarmPatched")
    }
}

@Suppress("unused")
val mapsGForceLeanSprintImpactSuitePatch = patch(
    name = "G-Force Telemetry, Impact Guard & 1-Tap Emergency SOS",
    description = "Live accelerometer G-Force Friction Circle, lean-angle meter, 0–100 km/h sprint stopwatch, >= 2.8g impact auto-SOS, and instant shareable Emergency SOS GPS card.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("gForceTelemetryPatched", "emergencySosPatched")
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
    name = "120Hz Refresh Rate, Keep Awake & Cockpit Night-Vision",
    description = "Unlocks 120Hz/144Hz panning smoothness, keeps display awake while driving, and adds scheduled night dimmer, cockpit red/amber tint, tunnel auto-dimmer, and OLED glare veil.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched(
            "highRefreshPatched",
            "keepAwakePatched",
            "screenComfortPatched",
            "autoNightDimmerPatched",
            "cockpitNightVisionPatched",
            "nightDashboardDimmerPatched",
        )
    }
}

@Suppress("unused")
val mapsHighContrastOrientationImmersivePatch = patch(
    name = "High-Contrast Turn Cards, Orientation & Font/DPI Tuner",
    description = "Boosts turn-by-turn card contrast to WCAG AAA, locks orientation & fullscreen immersive mode, and fine-tunes Maps font scale & display DPI density.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("highContrastTurnCardsPatched", "displayControlPatched", "fontScalePatched", "customDensityPatched")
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
        MapsPatchKernel.ensureMapsSurveyActivityGuarded()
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
    name = "Crisp Rectangular Card Corners & Blue Pin Reticle",
    description = "Converts overly rounded material cards into crisp 3dp rectangular surfaces and adds an optional Blue Pin precision center reticle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("rectangleShapesPatched", "bluePinPatched")
    }
}

@Suppress("unused")
val mapsWazeLiveAlertsAndFlockDetourPatch = patch(
    name = "Offline Speed Camera Radar, Waze Alerts & Flock Detour",
    description = "Offline OSM speed-camera & ALPR radar with ±45° heading-cone filter and speeding chime, Waze-format live community alerts, and Flock camera corridor detours.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("speedCameraRadarPatched", "communityAlertsPatched")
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
    description = "Adds open car-host manifest metadata and BYD/AAOS EV telemetry. Note: official Android Auto navigation projection requires Google's original Maps signing key on non-root devices; re-signed/cloned builds are limited to phone navigation & C5/BYD telemetry.",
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
