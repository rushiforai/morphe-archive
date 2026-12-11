/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/privacy/PhotosPrivacyAndSecurityPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean Share + Auto-EXIF/GPS Guard & App Lock + Recents Privacy Shield

package app.zaxor.patches.photos.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CLEAN_SHARE_PROVIDER_NAME
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.PACKAGE_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosEl
import org.w3c.dom.Element

// ---------------------------------------------------------------------------
// 1. Clean Share & EXIF Privacy Guard (Auto-Scrub EXIF/GPS on Share + SAF Lab + Link Sanitizer)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosCleanSharePrivacyPatch = patch(
    name = "Clean share & EXIF privacy guard",
    description = "[3 Features] • Lossless Auto-Scrub GPS/EXIF/XMP/IPTC & Motion trailers on JPEG Share (preserves Orientation & ICC via owned PhotosCleanShareProvider) • Tracking Param Link Stripper (utm_*, fbclid, gclid, si, igsh) • Manual SAF EXIF Privacy Lab",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.AUTO_SCRUB_EXIF_ON_SHARE)
        markPhotosFeatureApplied(PhotosFeatureId.EXIF_PRIVACY_SCRUBBER)
        markPhotosFeatureApplied(PhotosFeatureId.SANITIZE_SHARED_LINKS)

        // Register owned non-exported read-only ContentProvider for clean-shared JPEGs (Clone-order safe)
        document("AndroidManifest.xml").use { manifest ->
            val rootPkg = manifest.documentElement.getAttribute("package").ifBlank { PACKAGE_NAME }
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Photos: AndroidManifest.xml missing <application> element.")
            val providers = application.getElementsByTagName("provider")
            var exists = false
            for (i in 0 until providers.length) {
                val el = providers.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == CLEAN_SHARE_PROVIDER_NAME) {
                    exists = true
                    break
                }
            }
            if (!exists) {
                application.appendChild(
                    manifest.photosEl(
                        "provider",
                        "android:name" to CLEAN_SHARE_PROVIDER_NAME,
                        "android:authorities" to "$rootPkg.zaxor.cleanshare",
                        "android:exported" to "false",
                        "android:grantUriPermissions" to "true",
                    ),
                )
            }
        }

        val sites = PhotosPatchKernel.bindStaticCallFirstArgObserver(
            targetClass = "Landroid/content/Intent;",
            targetMethodName = "createChooser",
            firstParamType = "Landroid/content/Intent;",
            observerClass = HOOKS_CLASS,
            observerMethod = "sanitizeOutgoingIntent",
        )
        if (sites == 0) {
            throw PatchException("Photos: Could not locate any Intent.createChooser share sites.")
        }

        val uploadGeoSites = PhotosPatchKernel.bindUploadGeoUriInterceptor(
            hookClass = HOOKS_CLASS,
            hookMethod = "prepareGeoStampedUploadUri",
        )
        if (uploadGeoSites == 0) {
            throw PatchException("Photos: Could not locate cloud Uploader constructor for Auto-Geo Upload Interceptor.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. App Lock & Recents Privacy Shield (Wave G Hardened — Immune to Master Pause & Safe Mode)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosAppLockPrivacyShieldPatch = patch(
    name = "App lock & recents privacy shield",
    description = "[2 Features] • Fail-Closed BiometricPrompt (BIOMETRIC_STRONG) + Salted PBKDF2-100k PIN Lock (exponential lockout, opaque veil, Predictive Back trap) • Independent per-window FLAG_SECURE Recents Thumbnail Blanking",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.BIOMETRIC_APP_LOCK)
        markPhotosFeatureApplied(PhotosFeatureId.PRIVACY_RECENTS_SHIELD)
        markPhotosFeatureApplied(PhotosFeatureId.SAFE_DELETE_CLOUD_GUARD)
    }
}
