/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/privacy/PhotosPrivacyAndSecurityPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Privacy, Security, EXIF, Share Sanitizer & Double-Back patches

package app.zaxor.patches.photos.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PHOTOS_HOME_ACTIVITY_DESC
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

// ---------------------------------------------------------------------------
// 1. Biometric & PIN App Lock (Wave G Hardened — Immune to Master Pause & Safe Mode)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosBiometricAppLockPatch = patch(
    name = "Biometric & PIN app lock",
    description = "Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout, opaque veil, and Android 13+ Predictive Back trap.",
    default = false,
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
// 2. Privacy Recents Shield (Owned FLAG_SECURE on Activity + Dialogs)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosPrivacyRecentsShieldPatch = patch(
    name = "Privacy recents shield",
    description = "Blanks Google Photos thumbnails in Android Recents and prevents unauthorized captures using owned per-window FLAG_SECURE.",
    default = false,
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
// 3. EXIF & GPS Privacy Inspector & Lossless Scrubber Studio
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosExifPrivacyScrubberPatch = patch(
    name = "EXIF & GPS privacy scrubber",
    description = "Adds the EXIF Privacy Lab inside Photos X0R to inspect and losslessly strip GPS coordinates, camera metadata, XMP, IPTC, and post-EOI trailers from JPEG photos via Android SAF.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.EXIF_PRIVACY_SCRUBBER)
    }
}

// ---------------------------------------------------------------------------
// 4. Sanitize Shared Links (Intercepts Intent.createChooser call sites safely)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosSanitizeSharedLinksPatch = patch(
    name = "Sanitize shared links",
    description = "Automatically strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from outgoing share links when sharing from Google Photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.SANITIZE_SHARED_LINKS)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@any false
                    val r = insn.photosMethodRef() ?: return@any false
                    r.definingClass == "Landroid/content/Intent;" &&
                        r.name == "createChooser" &&
                        r.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Intent;"
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var sites = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val r = insn.photosMethodRef() ?: continue
                    if (r.definingClass != "Landroid/content/Intent;" || r.name != "createChooser") continue
                    if (r.parameterTypes.firstOrNull()?.toString() != "Landroid/content/Intent;") continue

                    val intentReg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> continue
                    }
                    m.addInstruction(
                        i,
                        "invoke-static/range { v$intentReg .. v$intentReg }, $HOOKS_CLASS->sanitizeOutgoingIntent(Landroid/content/Intent;)V",
                    )
                    sites++
                }
            }
        }
        if (sites == 0) {
            throw PatchException("Photos: Could not locate any Intent.createChooser share sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Double-Back Exit Guard (HomeActivity onBackPressed + API 33+ Predictive Back Proxy)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDoubleBackExitPatch = patch(
    name = "Double-back exit guard",
    description = "Requires pressing Back twice within 2 seconds on the Home gallery before exiting (supports Android 13+ Predictive Back).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DOUBLE_BACK_EXIT)

        var cursor: String? = PHOTOS_HOME_ACTIVITY_DESC
        while (cursor != null && cursor != "Landroid/app/Activity;" && cursor != "Ljava/lang/Object;") {
            val def = classDefByOrNull(cursor) ?: break
            val hasBack = def.methods.any {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (hasBack) {
                val mut = mutableClassDefBy(def.type).methods.single {
                    it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                }
                if (mut.photosLocalRegisterCount() >= 1) {
                    val orig = mut.getInstruction(0)
                    mut.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->shouldInterceptBackPress(Landroid/app/Activity;)Z
                            move-result v0
                            if-eqz v0, :zaxor_photos_allow_back
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_photos_allow_back", orig),
                    )
                }
                break
            }
            cursor = def.superclass
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Storage & Cache Diagnostics Cleaner
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosCacheDiagnosticsCleanerPatch = patch(
    name = "Storage & cache cleaner",
    description = "Adds an NIO symlink-safe cache analyzer and cleaner inside Photos X0R that clears temporary cache without ever touching user photos.",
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

// ---------------------------------------------------------------------------
// 7-8. Wave P Offline Photo Notes Vault & .nomedia Cache Shield
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosLocalPhotoNotesVaultPatch = patch(
    name = "Offline photo & album notes vault",
    description = "Adds a 100% offline, sanitized private caption & trip notes vault inside Photos X0R with zero cloud upload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.LOCAL_PHOTO_NOTES_VAULT)
    }
}

@Suppress("unused")
val photosNomediaFolderShieldPatch = patch(
    name = "Prevent temp cache gallery pollution (.nomedia)",
    description = "Maintains .nomedia markers inside Photos X0R external cache directories so temporary scrubbed thumbnails never duplicate in Gallery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.NOMEDIA_FOLDER_SHIELD)
    }
}
