/*
 * Copyright (C) 2026 Melo
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package app.crimera.patches.instagram.misc.instants

import app.crimera.patches.instagram.misc.extension.sharedExtensionPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.INSTANTS_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val GALLERY_HELPER =
    "$INSTANTS_DESCRIPTOR/InstantsGalleryHelper;"

private const val CAMERA_VIEW_MODEL =
    "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel;"

private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"
private const val FILE_TYPE = "Ljava/io/File;"

private const val VIDEO_RECORDED_PREFIX =
    "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel\$onVideoRecorded\$"

private fun Method.instructionsOrNull(): List<Instruction>? =
    implementation?.instructions?.toList()

internal object InstagramActivityFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/base/activity/BaseFragmentActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object CameraViewModelFactoryFingerprint : Fingerprint(
    custom = { method, _ ->
        method.instructionsOrNull()?.any { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as ReferenceInstruction).reference as? TypeReference)?.type == CAMERA_VIEW_MODEL
        } == true
    },
)

internal object CameraClosedFingerprint : Fingerprint(
    definingClass = CAMERA_VIEW_MODEL,
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ ->
        method.instructionsOrNull()?.firstOrNull { instruction ->
            instruction.opcode == Opcode.INVOKE_SUPER &&
                (instruction as ReferenceInstruction).reference.let { reference ->
                    reference is MethodReference && reference.name == method.name &&
                        reference.definingClass != CAMERA_VIEW_MODEL
                }
        } != null
    },
)

internal object CapturedPhotoFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = List(8) { "Ljava/lang/Object;" },
    custom = { method, _ ->
        method.instructionsOrNull()?.any { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                (instruction as ReferenceInstruction).reference.let { reference ->
                    reference is MethodReference && reference.definingClass == CAMERA_VIEW_MODEL &&
                        reference.parameterTypes.map { it.toString() } == listOf(
                            "Landroid/content/Context;",
                            BITMAP_TYPE,
                            CAMERA_VIEW_MODEL,
                            "Ljava/lang/String;",
                        )
                }
        } == true
    },
)

internal object VideoRecordedFingerprint : Fingerprint(
    name = "<init>",
    custom = { method, classDef ->
        classDef.type.startsWith(VIDEO_RECORDED_PREFIX) &&
            classDef.type.count { it == '$' } == 2 &&
            method.parameterTypes.any { it.toString() == FILE_TYPE }
    },
)

@Suppress("unused")
val instantsGalleryUploadPatch = patch(
    name = "Upload instants from gallery",
    description = "Lets you share images and videos from your gallery as Instants.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {

        // Foreground activity.
        InstagramActivityFingerprint.method.addInstructions(
            0,
            """
            invoke-static {p0}, $GALLERY_HELPER->setActivity(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        // Camera opened.
        CameraViewModelFactoryFingerprint.method.addInstructions(
            0,
            """
            invoke-static {}, $GALLERY_HELPER->onCameraOpened()V
            """.trimIndent(),
        )

        // Camera closed.
        CameraClosedFingerprint.method.addInstructions(
            0,
            """
            invoke-static {}, $GALLERY_HELPER->onCameraClosed()V
            """.trimIndent(),
        )

        // Settings and resources.
        enableSettings("instantsGallery")

        copyResources(
            "instagram/settings",
            ResourceGroup("drawable", "piko_instants_gallery_icon.xml", "piko_instants_cancel_icon.xml"),
            ResourceGroup("anim", "melo_slide_up.xml", "melo_slide_down.xml"),
        )

        // Photo publish: swap in a staged image or hold a captured camera photo for confirmation.
        val captured = CapturedPhotoFingerprint.method
        val capturedInstructions = captured.implementation!!.instructions.toList()
        var castIndex = -1
        var bitmapRegister = -1
        for ((index, instruction) in capturedInstructions.withIndex()) {
            if (instruction.opcode != Opcode.CHECK_CAST) continue
            val type = (instruction as? ReferenceInstruction)?.reference as? TypeReference ?: continue
            if (type.type == BITMAP_TYPE) {
                castIndex = index
                bitmapRegister = (instruction as OneRegisterInstruction).registerA
                break
            }
        }
        if (castIndex < 0) throw PatchException("Instants upload: captured bitmap cast not found")

        captured.addInstructions(
            castIndex + 1,
            """
            invoke-static/range { v$bitmapRegister .. v$bitmapRegister }, $GALLERY_HELPER->processCaptured(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$bitmapRegister
            if-nez v$bitmapRegister, :melo_continue
            sget-object v$bitmapRegister, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
            return-object v$bitmapRegister
            :melo_continue
            nop
            """.trimIndent(),
        )

        // Video publish: swap the recorded file for the picked video.
        val video = VideoRecordedFingerprint.method
        val videoTypes = video.parameterTypes.map { it.toString() }
        val fileIndex = videoTypes.indexOf(FILE_TYPE)
        val sizeIndexes = videoTypes.withIndex()
            .filter { (index, type) -> index > fileIndex && type == "I" }
            .map { it.index }
        if (fileIndex < 0 || sizeIndexes.size < 2) {
            throw PatchException("Instants upload: unexpected video recorded constructor")
        }

        fun pRegisterOf(paramIndex: Int): String {
            var register = 1
            for (i in 0 until paramIndex) {
                register += if (videoTypes[i] == "J" || videoTypes[i] == "D") 2 else 1
            }
            return "p$register"
        }
        val fileRegister = pRegisterOf(fileIndex)
        val sizeA = pRegisterOf(sizeIndexes[0])
        val sizeB = pRegisterOf(sizeIndexes[1])
        video.addInstructions(
            0,
            """
            invoke-static { $fileRegister, $sizeA, $sizeB }, $GALLERY_HELPER->substituteVideo(Ljava/io/File;II)Ljava/io/File;
            move-result-object $fileRegister
            invoke-static { $sizeA }, $GALLERY_HELPER->videoSizeA(I)I
            move-result $sizeA
            invoke-static { $sizeB }, $GALLERY_HELPER->videoSizeB(I)I
            move-result $sizeB
            """.trimIndent(),
        )
    }
}
