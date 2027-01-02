/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/privacy/PhotosPrivacyAndSecurityPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Modular Clean Share, EXIF/GPS Scrubber, Link Sanitizer, Biometric Lock, Recents Shield & Safe Delete

package app.zaxor.patches.photos.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.photos.feed.wirePhotosOptionalBooleanSupplier
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CLEAN_SHARE_PROVIDER_NAME
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.PACKAGE_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosMethodHit
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.ensurePhotosShareSanitizerHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosEl
import app.zaxor.patches.photos.shared.photosMutable
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

// ---------------------------------------------------------------------------
// 1. Clean Share & EXIF Privacy Guard (Auto-Scrub EXIF/GPS on Share + SAF Lab + Auto-Geo Uploader)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosCleanSharePrivacyPatch = patch(
    name = "Clean share, EXIF scrub, link sanitizer & profiles",
    description = "Losslessly auto-scrubs GPS/EXIF/XMP/IPTC & Motion trailers on JPEG Share, strips utm_*/fbclid/gclid/igsh tracking params from shared links, adds 1-tap Share Profiles (Original/Privacy/Compact/Copyright), and bridges Auto-Geo upload stamping.",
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
        markPhotosFeatureApplied(PhotosFeatureId.QUICK_SHARE_PROFILES)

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

        ensurePhotosShareSanitizerHooked()
        // Photos added from inside the system share sheet never pass through the sanitizer above.
        wirePhotosOptionalBooleanSupplier("debug.photos.native_sharesheet_sharousel", "SHARE_CAROUSEL_OFF_SUPPLIER")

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
// 2. Biometric & PBKDF2 PIN App Lock (Immune to Master Pause & Safe Mode)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosBiometricAppLockPatch = patch(
    name = "Biometric & PBKDF2 PIN app lock",
    description = "Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.BIOMETRIC_APP_LOCK)
    }
}

// ---------------------------------------------------------------------------
// 4. Recents Thumbnail & Capture Privacy Shield
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosRecentsPrivacyShieldPatch = patch(
    name = "Recents thumbnail & capture privacy shield",
    description = "Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PRIVACY_RECENTS_SHIELD)
    }
}

// ---------------------------------------------------------------------------
// 5. Safe Delete & Cloud-Sync 2-Tap Warning Guard
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosSafeDeleteCloudGuardPatch = bytecodePatch(
    name = "Safe Delete & Cloud-Sync 2-tap warning guard",
    description = "Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.SAFE_DELETE_CLOUD_GUARD)
        hookSkipTrashConfirmation()
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hookSkipTrashConfirmation() {
    classDefForEach { cls ->
        for (m in cls.methods) {
            if (m.returnType != "V" || m.parameters.size != 6) continue
            if (m.parameters[2].type != "Z" || m.parameters[3].type != "Z" ||
                m.parameters[4].type != "Z" || m.parameters[5].type != "Z"
            ) continue
            val insns = m.implementation?.instructions ?: continue
            var hasAllTrash = false
            var hasInterstitial = false
            for (insn in insns) {
                val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                if (str.endsWith("AllMoveToTrashConfirmation")) hasAllTrash = true
                if (str == "trash_interstitial") hasInterstitial = true
            }
            if (hasAllTrash && hasInterstitial) {
                val mut = photosMutable(PhotosMethodHit(cls, m))
                mut.addInstructions(
                    0,
                    """
                        invoke-static {p3}, $HOOKS_CLASS->shouldSkipTrashConfirmation(Z)Z
                        move-result p3
                    """.trimIndent(),
                )
            }
        }
    }
    markPhotosFeatureApplied(PhotosFeatureId.SKIP_TRASH_CONFIRMATION)
}
