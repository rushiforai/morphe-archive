/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosStabilityFixes.kt
// Handles three cases where stock Photos closes on an exception it could recover from.

package app.zaxor.patches.photos.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsString
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import app.zaxor.patches.photos.shared.photosSingleMatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val photosStabilityFixesPatch = patch(
    name = "Fix wallpaper & permission crashes",
    description = "[3 Features] • Opens Photos' own cropper when the system wallpaper cropper rejects a picture • Ignores a second permission prompt while one is still on screen instead of closing the app • Creates the missing backup notification channel before a new install starts its first backup",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FIX_SET_WALLPAPER_CRASH)
        markPhotosFeatureApplied(PhotosFeatureId.FIX_PERMISSION_OVERLAP_CRASH)
        markPhotosFeatureApplied(PhotosFeatureId.FIX_BACKUP_NOTIFICATION_CRASH)

        // WallpaperManager throws when no launcher or system cropper accepts the Uri. Photos 8.4 already catches
        // IllegalArgumentException and opens its own cropper, so there the bridge only adds the other runtime
        // failures (such as SecurityException) to that same fallback, by returning null.
        val redirected = PhotosPatchKernel.redirectVirtualCallsToStatic(
            listOf(
                PhotosPatchKernel.VirtualCallRedirect(
                    superClass = "Landroid/app/WallpaperManager;",
                    methodName = "getCropAndSetWallpaperIntent",
                    parameterTypes = listOf("Landroid/net/Uri;"),
                    returnType = "Landroid/content/Intent;",
                    staticBridge = "$HOOKS_CLASS->cropAndSetWallpaperIntent(Landroid/app/WallpaperManager;Landroid/net/Uri;)Landroid/content/Intent;",
                ),
            ),
        )
        if (redirected == 0) {
            throw PatchException("Photos: getCropAndSetWallpaperIntent call not found.")
        }

        // The user-started backup job builds its notification without the helper that creates the channels, so a
        // backup that runs before the start-up task has made them is rejected by Android 14 and later.
        val jobNotifications = PhotosPatchKernel.redirectVirtualCallsToStatic(
            listOf(
                PhotosPatchKernel.VirtualCallRedirect(
                    superClass = "Landroid/app/job/JobService;",
                    methodName = "setNotification",
                    parameterTypes = listOf("Landroid/app/job/JobParameters;", "I", "Landroid/app/Notification;", "I"),
                    returnType = "V",
                    staticBridge = "$HOOKS_CLASS->setBackupJobNotification(Landroid/app/job/JobService;Landroid/app/job/JobParameters;ILandroid/app/Notification;I)V",
                ),
            ),
        )
        if (jobNotifications == 0) {
            throw PatchException("Photos: backup job notification call not found.")
        }

        hookWallpaperStart()
        hookOverlappingPermissionRequest()
    }
}

/** Photos opens its wallpaper screen by class name; the bridge falls back when that screen is missing. */
private fun hookWallpaperStart() {
    val screen = "com.google.android.apps.photos.setwallpaper.SetWallpaperActivity"
    fun starts(method: Method) = method.implementation!!.instructions.withIndex().filter { (_, insn) ->
        val ref = insn.photosMethodRef()
        insn.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/content/Context;" &&
            ref.name == "startActivity" && ref.parameterTypes.size == 1
    }.map { it.index }
    val hit = photosSingleMatch(
        photosMethodsUsing(setOf(screen))[screen].orEmpty().filter { starts(it.method).size == 1 },
        "wallpaper launcher",
    )
    val method = photosMutable(hit)
    val index = starts(method).single()
    val call = method.getInstruction<FiveRegisterInstruction>(index)
    method.replaceInstruction(
        index,
        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
            "$HOOKS_CLASS->startSetWallpaper(Landroid/content/Context;Landroid/content/Intent;)V",
    )
}

/**
 * The permission dispatcher keeps in-flight requests in a SparseArray and throws when a second one
 * arrives. The hook sits between the size() read and the branch that throws, so the normal path runs
 * the same instructions as before.
 */
private fun hookOverlappingPermissionRequest() {
    val prefix = "Cannot request permissions "
    val hit = photosSingleMatch(
        photosMethodsUsing(setOf(prefix))[prefix].orEmpty()
            .filter { it.method.returnType == "V" && it.method.photosContainsString(" when already requested ") },
        "permission dispatcher",
    )
    val method = photosMutable(hit)
    val code = method.implementation!!.instructions.toList()
    val sizeCall = code.indexOfFirst {
        val ref = it.photosMethodRef()
        ref?.definingClass == "Landroid/util/SparseArray;" && ref.name == "size"
    }
    if (sizeCall < 0 || code[sizeCall + 1].opcode != Opcode.MOVE_RESULT || code[sizeCall + 2].opcode != Opcode.IF_GTZ) {
        throw PatchException("Photos: permission dispatcher no longer checks pending requests as expected.")
    }
    val count = (code[sizeCall + 1] as OneRegisterInstruction).registerA
    method.addInstructionsWithLabels(
        sizeCall + 2,
        """
            invoke-static/range { v$count .. v$count }, $HOOKS_CLASS->pendingPermissionCount(I)I
            move-result v$count
            if-gez v$count, :zaxor_photos_permission_continue
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_photos_permission_continue", method.getInstruction(sizeCall + 2)),
    )
}
