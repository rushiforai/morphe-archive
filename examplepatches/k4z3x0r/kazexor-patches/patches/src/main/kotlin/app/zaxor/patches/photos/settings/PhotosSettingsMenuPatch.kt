/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/settings/PhotosSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Photos X0R Aurora Hub + Deep Link + Dynamic Shortcut

package app.zaxor.patches.photos.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SETTINGS
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.ensurePhotosLifecycleHooked
import app.zaxor.patches.photos.shared.photosEl
import org.w3c.dom.Element

private val photosDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Photos X0R in-app Aurora X0R v2 control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val photosSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the bilingual (Vietnamese/English) 'Photos X0R' Aurora X0R v2 control hub accessible via the floating X0R pill, launcher shortcut, and zaxor-photos://settings deep link with live ON/OFF switches, search, Quick Profiles, EXIF Privacy Lab, MicroG-RE Guide, Cache Cleaner, Diagnostics, and JSON Backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    photosDefaultLanguageOption()

    execute {
        ensurePhotosLifecycleHooked()
        applyPhotosDefault("photos_language", photosDefaultLanguageOption.value ?: "auto")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Photos: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var homeActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.google.android.apps.photos.home.HomeActivity" || name == ".home.HomeActivity") {
                    homeActivityEl = el
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.photosEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Photos X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            // Internal deep link zaxor-photos://settings (non-BROWSABLE, AppLock-gated in PhotosRuntime).
            if (homeActivityEl != null) {
                val hasFilter = (0 until homeActivityEl.childNodes.length).any { idx ->
                    val n = homeActivityEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-photos"
                    }
                }
                if (!hasFilter) {
                    homeActivityEl.appendChild(
                        manifest.photosEl(
                            "intent-filter",
                            children = listOf(
                                manifest.photosEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.photosEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.photosEl(
                                    "data",
                                    "android:scheme" to "zaxor-photos",
                                    "android:host" to "settings",
                                ),
                            ),
                        ),
                    )
                }
            }
        }
    }
}
