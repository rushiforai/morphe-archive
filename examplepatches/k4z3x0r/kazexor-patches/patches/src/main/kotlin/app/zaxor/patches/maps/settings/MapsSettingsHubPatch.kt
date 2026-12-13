/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/settings/MapsSettingsHubPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-Room Base Maps X0R Aurora v5.1 Hub & Android 18 Guard

package app.zaxor.patches.maps.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_SETTINGS
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.maps.shared.MapsPatchKernel.applyMapsDefault
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsApiIdentityBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensurePlayServicesSelfCheckBypassed
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.maps.shared.mapsEl
import app.zaxor.patches.maps.system.MapsDynamiteCertificatesFix
import org.w3c.dom.Element

private val mapsDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default Hub language",
    description = "Initial language for the Maps Aurora Aurora v5.1 Control Hub (248 locales / 17 RTL switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val mapsAuroraHubSuitePatch = patch(
    name = "Maps Aurora Control Hub & Android 18 Guard",
    description = "[9 Features] • 100% Clean-Room Application Lifecycle Bootstrap (Zero Obfuscated Anchors) • Clean-Room Maps API Identity Bridge (X-Android-Package/X-Android-Cert & Self-Cert Digest) & Play Services Check Guard • Android 15–18 Beta Edge-to-Edge, PendingIntent & Receiver Guard • Aurora X0R v5.1 Spatial Glass Hub (248 Locales / 17 RTL) • Draggable Floating X0R Hub Pill & zaxor-maps://settings Deep Link • 1-Tap Smart Scenarios & Undo • 1-Tap Safe Mode & Crash Flight Recorder • Portable .kxprof & SAF JSON Backup • Opt-In X0R Update Radar & PII-Redacted Diagnostics",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    mapsDefaultLanguageOption()

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsApiIdentityBridged()
        ensurePlayServicesSelfCheckBypassed()
        MapsDynamiteCertificatesFix.ensureGoogleCertificatesDynamiteCrashGuarded()
        app.zaxor.patches.maps.shared.MapsPatchKernel.hookMapsActivityOnNewIntent()
        applyMapsDefault("maps_language", mapsDefaultLanguageOption.value ?: "auto")
        markMapsPatched("auroraHubPatched", "floatingPillPatched", "drivingProfilesPatched")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps Aurora: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var mainMapsEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.google.android.maps.MapsActivity") {
                    mainMapsEl = el
                } else if (mainMapsEl == null && (name == "MapsActivity" || name.endsWith(".MapsActivity"))) {
                    mainMapsEl = el
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.mapsEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Maps Aurora",
                        "android:theme" to "@android:style/Theme.DeviceDefault.NoActionBar",
                        "android:configChanges" to "orientation|screenSize|smallestScreenSize|screenLayout|uiMode|density",
                    ),
                )
            }

            // Internal deep link zaxor-maps://settings (non-BROWSABLE, AppLock-gated in MapsX0RRuntime).
            if (mainMapsEl != null) {
                val hasFilter = (0 until mainMapsEl.childNodes.length).any { idx ->
                    val n = mainMapsEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-maps"
                    }
                }
                if (!hasFilter) {
                    val filter = manifest.createElement("intent-filter")
                    filter.appendChild(manifest.mapsEl("action", "android:name" to "android.intent.action.VIEW"))
                    filter.appendChild(manifest.mapsEl("category", "android:name" to "android.intent.category.DEFAULT"))
                    filter.appendChild(
                        manifest.mapsEl(
                            "data",
                            "android:scheme" to "zaxor-maps",
                            "android:host" to "settings",
                        ),
                    )
                    mainMapsEl.appendChild(filter)
                }
            }
        }
    }
}
