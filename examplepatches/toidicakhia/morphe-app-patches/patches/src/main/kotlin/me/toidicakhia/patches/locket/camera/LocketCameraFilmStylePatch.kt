/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Camera Styles: film looks graded into captures, fisheye preview warp.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FILM_STYLE = "Lme/toidicakhia/extension/locket/camera/LocketFilmStyle;"
private const val REVIEW_FILTER = "Lme/toidicakhia/extension/locket/camera/LocketReviewFilter;"
private const val PREVIEW_WARP = "Lme/toidicakhia/extension/locket/camera/LocketPreviewWarp;"

/** CameraX PreviewView.setImplementationMode(ImplementationMode). */
private object PreviewImplementationModeFingerprint : Fingerprint(
    definingClass = "Lpvb;",
    name = "setImplementationMode",
    parameters = listOf("Lmvb;"),
    returnType = "V",
)

@Suppress("unused")
val locketCameraFilmStylePatch = patch(
    name = "Camera Styles",
    description = "Adds film, digital, instant and specialty camera effects (including a " +
        "live Fisheye preview warp), picked from the small button in the preview's " +
        "bottom-left corner or Locket Extra. Preview framing on front/rear cameras " +
        "still needs on-device verification.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketCaptureBridgePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markCameraFilmStylePatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16).
            addInstruction(1, "invoke-static/range {p0 .. p0}, $FILM_STYLE->applyPreviewTint(Landroid/app/Activity;)V")
        }

        gradeScaledBitmapResult(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        gradeScaledBitmapResult(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer")

        // The constructor clears unused arguments first, so filter right before they are stored.
        LocketReviewImageInitFingerprint.matchSingle().method.apply {
            val superCall = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
            if (superCall < 0) throw PatchException("Review image constructor has no super call.")
            addInstructions(superCall + 1, """
                invoke-static/range {p1 .. p1}, $REVIEW_FILTER->picture(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                move-result-object p1
                invoke-static/range {p2 .. p2}, $REVIEW_FILTER->frame(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, Lw4c;
            """.trimIndent())
        }

        wrapPreviewSurfaceProvider(
            LocketPreviewProviderFetchFingerprint.matchSingle().method,
        )

        // Effects cannot reach the stock SurfaceView, so the live Fisheye and mono looks need a TextureView.
        PreviewImplementationModeFingerprint.matchSingle().method.addInstructions(0, """
            invoke-static/range {p1 .. p1}, $PREVIEW_WARP->previewMode(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p1
            check-cast p1, Lmvb;
        """.trimIndent())
    }
}

internal fun wrapPreviewSurfaceProvider(mutable: MutableMethod) {
    val body = mutable.instructions.toList()
    val fetchIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("getSurfaceProvider") == true
    } ?: throw PatchException("Could not locate the preview provider fetch.")
    val moveIndex = (fetchIndex + 1..minOf(body.lastIndex, fetchIndex + 3))
        .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate the preview provider result.")
    val previewRegister = extractArgRegister(body[fetchIndex], 0, "preview provider fetch")
    val providerRegister = (body[moveIndex] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Could not locate the preview provider result register.")
    val providerType = ((body[fetchIndex] as ReferenceInstruction).reference as MethodReference).returnType
    if (providerRegister == previewRegister + 1) {
        mutable.addInstructions(
            moveIndex + 1,
            """
                invoke-static/range {v$previewRegister .. v$providerRegister}, $PREVIEW_WARP->wrapPreviewSurfaceProvider(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$providerRegister
                check-cast v$providerRegister, $providerType
            """.trimIndent(),
        )
    } else if (previewRegister < 16 && providerRegister < 16) {
        val impl = mutable.implementation
            ?: throw PatchException("Preview provider fetch method has no mutable implementation.")
        mutable.addInstructions(
            moveIndex + 1,
            """
                move-result-object v$providerRegister
                check-cast v$providerRegister, $providerType
            """.trimIndent(),
        )
        impl.addInstruction(
            moveIndex + 1,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                2,
                previewRegister,
                providerRegister,
                0,
                0,
                0,
                ImmutableMethodReference(
                    PREVIEW_WARP,
                    "wrapPreviewSurfaceProvider",
                    listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                    "Ljava/lang/Object;",
                ),
            ),
        )
    } else {
        throw PatchException(
            "Cannot encode non-contiguous high registers v$previewRegister, v$providerRegister for preview provider wrap.",
        )
    }
}

private fun gradeScaledBitmapResult(mutable: MutableMethod, writerName: String) {
    val body = mutable.instructions.toList()
    val scaleIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap") == true
    } ?: throw PatchException("Could not locate the scaled-bitmap step in the $writerName.")
    val moveIndex = (scaleIndex + 1..minOf(body.lastIndex, scaleIndex + 3))
        .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate the scaled-bitmap result in the $writerName.")
    val register = (body[moveIndex] as OneRegisterInstruction).registerA
    mutable.addInstructions(
        moveIndex + 1,
        """
            invoke-static/range {v$register .. v$register}, $SETTINGS->applyCameraFilmStyle(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$register
        """.trimIndent(),
    )
}
