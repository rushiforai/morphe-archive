/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsApexExpansionPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room KazeXor Google Maps 6-Suite Apex Expansion

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_COCKPIT
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_DISPLAY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_SYSTEM
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureDeviceCertificationGuardInstalled
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLocationManagerHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsMaterial3ThemeBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsTtsSpeechBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.maps.shared.mapsEl
import org.w3c.dom.Element

@Suppress("unused")
val mapsNavLayoutAndPoiDiscoveryPatch = patch(
    name = "Collapsed Search, Elevated Nav Controls & Full POI Discovery",
    description = "Starts Maps with the bottom search sheet collapsed, elevates right-side navigation controls, hides Assistant triggers, keeps 3D buildings & all POI icons visible, and adds Label chips & review badges.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("navLayoutPolishPatched", "mapPoiDiscoveryPatched")
    }
}

@Suppress("unused")
val mapsVehicleAvatarHybridFreeformPatch = patch(
    name = "Universal Nav Vehicle Avatar, Hybrid Theme & Freeform Status",
    description = "Unlocks Smooth Arrow, Coupe, Moto GP & Ditto avatars across all travel modes with tunnel rhythm pulse, Hybrid Dark-Menu/Light-Map theme, Floating Freeform window, battery icon, and speed-limit sign.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsMaterial3ThemeBridged()
        markMapsPatched("vehicleAvatarPatched", "hybridAndStatusPatched")
    }
}

@Suppress("unused")
val mapsMediaPanelAccountVaultPatch = patch(
    name = "Native Media Panel, Morphe YTM, Account Vault & Send to Car",
    description = "Unlocks Morphe/ReVanced YouTube Music & third-party media visibility with a closable Live Now-Playing card, deeply trims Google account sheet bloat, adds Account Switcher, Map Data Vault, and Send-to-Car.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val queriesNodes = root.getElementsByTagName("queries")
            val queriesEl: Element = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                manifest.createElement("queries").also { root.appendChild(it) }
            }
            val existingPkgs = mutableSetOf<String>()
            val pkgNodes = queriesEl.getElementsByTagName("package")
            for (i in 0 until pkgNodes.length) {
                val el = pkgNodes.item(i) as? Element ?: continue
                existingPkgs += el.getAttribute("android:name")
            }
            val mediaPkgs = listOf(
                "app.morphe.android.apps.youtube.music",
                "app.revanced.android.apps.youtube.music",
                "com.spotify.music",
                "com.apple.android.music",
                "com.aspiro.tidal",
                "com.maxmpz.audioplayer",
            )
            for (pkg in mediaPkgs) {
                if (pkg !in existingPkgs) {
                    queriesEl.appendChild(manifest.mapsEl("package", "android:name" to pkg))
                }
            }
        }
        markMapsPatched("universalMediaPanelPatched", "accountVaultPatched")
    }
}

@Suppress("unused")
val mapsPermissionTrimmerAndLegacyBackportPatch = patch(
    name = "Manifest Permission Trimmer & Android 9/10 Cert Backport",
    description = "Opt-in static Manifest trimmer removing non-essential Ad-ID/activity-recognition permissions, GPS Position Priority, standalone Play Protect Uncertified bypass, and Android 9/10 (minSdk 28) backport.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsLocationManagerHooked()
        ensureDeviceCertificationGuardInstalled()
        val trimPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
            "android.permission.ACTIVITY_RECOGNITION",
        )
        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in trimPermissions) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
            val usesSdkNodes = manifest.getElementsByTagName("uses-sdk")
            if (usesSdkNodes.length > 0) {
                val sdkEl = usesSdkNodes.item(0) as? Element
                val curMin = sdkEl?.getAttribute("android:minSdkVersion")?.toIntOrNull() ?: 29
                if (sdkEl != null && curMin > 28) {
                    sdkEl.setAttribute("android:minSdkVersion", "28")
                }
            }
        }
        markMapsPatched("permissionPriorityPatched", "legacyCertBackportPatched")
    }
}

@Suppress("unused")
val mapsOnlineCamerasAndElevenLabsVoicePatch = patch(
    name = "Live Online Speed Cameras (OSM/Blitzer) & ElevenLabs AI Voice",
    description = "Fetches nearby OpenStreetMap Overpass fixed speed/red-light cameras & Blitzer feeds into the radar and bridges native TextToSpeech.speak to BYOK ElevenLabs neural navigation voices with MP3 caching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsTtsSpeechBridged()
        markMapsPatched("onlineCameraFeedsPatched", "elevenLabsVoicePatched")
    }
}

@Suppress("unused")
val mapsAndroidAutoC5BydAutomotivePatch = patch(
    name = "Android Auto Two-Wheeler, C5 Display & BYD DiLink EV Suite",
    description = "Declares Car App Library metadata, unlocks Two-Wheeler & all travel modes on Android Auto, broadcasts live Turn-by-Turn to C5 displays, tracks Auto-Catcher stats, and embeds BYD EV range, GPS anti-flicker & nav voice volume.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsLocationManagerHooked()
        ensureMapsTtsSpeechBridged()
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element ?: return@use
            val metas = app.getElementsByTagName("meta-data")
            var hasCarApiLevel = false
            for (i in 0 until metas.length) {
                val m = metas.item(i) as? Element ?: continue
                if (m.getAttribute("android:name") == "androidx.car.app.minCarApiLevel") {
                    hasCarApiLevel = true
                    break
                }
            }
            if (!hasCarApiLevel) {
                app.appendChild(
                    manifest.mapsEl(
                        "meta-data",
                        "android:name" to "androidx.car.app.minCarApiLevel",
                        "android:value" to "1",
                    ),
                )
            }
        }
        markMapsPatched("c5AndAutoCatcherPatched", "androidAutoProPatched", "bydAutomotivePatched")
    }
}
