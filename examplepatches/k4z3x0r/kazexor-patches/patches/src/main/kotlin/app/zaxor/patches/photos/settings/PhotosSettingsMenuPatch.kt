/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/settings/PhotosSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Photos X0R Aurora Hub + Pill + CrashGuard + Storage Hygiene & Cache Cleaner

package app.zaxor.patches.photos.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SETTINGS
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.ensurePhotosLifecycleHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosEl
import app.zaxor.patches.photos.system.PhotosLockedFolderFix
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
    description = "Initial language for the Photos Aurora in-app Aurora v5.1 control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val photosSettingsMenuPatch = patch(
    name = "Photos Aurora Settings Hub",
    description = "[28 Quick Studios] • Aurora v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios & Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) & Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic & CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor & Stitcher • Takeout JSON->EXIF & GPS Home-Leak Auditor • .nomedia Shield & Batch Renamer • Motion & Ultra HDR Lab • Batch EXIF Date Fixer & Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC->JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run & MicroG Health Monitor",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    photosDefaultLanguageOption()

    execute {
        ensurePhotosLifecycleHooked()
        PhotosLockedFolderFix.ensureLockedFolderEligible()
        applyPhotosDefault("photos_language", photosDefaultLanguageOption.value ?: "auto")

        // Built-in core utilities owned directly by Photos X0R Hub
        markPhotosFeatureApplied(PhotosFeatureId.FLOATING_SETTINGS_PILL)
        markPhotosFeatureApplied(PhotosFeatureId.CRASH_HANDLER_LOGS)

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
                        "android:label" to "Photos Aurora",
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

@Suppress("unused")
val photosStorageHygieneCleanerPatch = patch(
    name = "Storage hygiene, duplicate & heavy-video cleaner",
    description = "Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar & corrupt sweeper, heavy video finder (>= 100 MB), aging screenshot auto-expire, swipe cleaner, and Android 11+ reversible System Trash.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.STORAGE_HYGIENE_CLEANER)
    }
}

@Suppress("unused")
val photosCacheDiagnosticsCleanerPatch = patch(
    name = "Storage cache cleaner & .nomedia shield",
    description = "Inspects and safely clears temporary Photos caches with automatic external .nomedia protection and low-RAM thumbnail trim without touching local photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CACHE_DIAGNOSTICS_CLEANER)
    }
}
