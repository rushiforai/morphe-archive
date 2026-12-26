/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ImproveCameraQualityPatch.kt
// Kotlin / Morphe Patcher 2.x / Pro In-App Camera Capture Quality Engine

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Camera2/CameraX capture request builder applying {@code CaptureRequest.JPEG_QUALITY}. */
private object Camera2JpegQualityFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Landroid/hardware/camera2/CaptureRequest;",
            name = "JPEG_ORIENTATION",
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Landroid/hardware/camera2/CaptureRequest;",
            name = "JPEG_QUALITY",
        ),
        methodCall(
            definingClass = "Ljava/lang/Byte;",
            name = "valueOf",
            parameters = listOf("B"),
            returnType = "Ljava/lang/Byte;",
        ),
    ),
)

/** Zalo global photo & in-app camera JPEG quality JSON config parser. */
private object PhotoQualityJsonConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("chat_normal_jpeg_quality"),
        string("chat_hd_jpeg_quality"),
        string("photo_hd_from_camera"),
    ),
)

internal val improveCameraQualityPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.IMPROVE_CAMERA_CAPTURE_QUALITY)

        // 1. Camera2 / CameraX hardware JPEG_QUALITY override (95% High / 100% Pro Lossless).
        check(Camera2JpegQualityFingerprint.matchAll(1..1).size == 1)
        val camMethod = Camera2JpegQualityFingerprint.method
        val camInsns = checkNotNull(camMethod.implementation).instructions.toList()
        val jpegFieldIdx = camInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.SGET_OBJECT &&
                ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == "Landroid/hardware/camera2/CaptureRequest;" && it.name == "JPEG_QUALITY"
                } == true
        }
        check(jpegFieldIdx >= 0) { "CaptureRequest.JPEG_QUALITY not found in camera capture method" }

        val intValIdx = ((jpegFieldIdx + 1) until minOf(camInsns.size - 1, jpegFieldIdx + 24)).firstOrNull { idx ->
            val ins = camInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ref != null &&
                ref.definingClass == "Ljava/lang/Number;" &&
                ref.name == "intValue" &&
                camInsns[idx + 1].opcode == Opcode.MOVE_RESULT
        } ?: error("Expected Number.intValue() + move-result after CaptureRequest.JPEG_QUALITY")

        val qualityReg = (camInsns[intValIdx + 1] as OneRegisterInstruction).registerA
        val narrow = camInsns[intValIdx + 2] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        val box = camInsns[intValIdx + 3] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        check(narrow.opcode == Opcode.INT_TO_BYTE && narrow.registerA == qualityReg && narrow.registerB == qualityReg &&
            box.opcode == Opcode.INVOKE_STATIC && box.registerCount == 1 && box.registerC == qualityReg &&
            (box as ReferenceInstruction).reference.toString() == "Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;")
        camMethod.addInstructions(
            intValIdx + 2,
            """
                invoke-static/range {v$qualityReg .. v$qualityReg}, $CAMERA_QUALITY_ENGINE->overrideCaptureJpegQuality(I)I
                move-result v$qualityReg
            """.trimIndent(),
        )

        // 2. Global photo & in-app camera JPEG quality config parser upgrade.
        check(PhotoQualityJsonConfigFingerprint.matchAll(1..1).size == 1)
        val cfgMethod = PhotoQualityJsonConfigFingerprint.method
        val jsonParam = if (com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(cfgMethod.accessFlags)) "p0" else "p1"
        val jsonRegister = checkNotNull(cfgMethod.implementation).registerCount - 1
        check(jsonRegister in 0..255) { "Camera config parameter cannot hold move-result-object" }
        cfgMethod.addInstructions(
            0,
            """
                invoke-static/range {$jsonParam .. $jsonParam}, $CAMERA_QUALITY_ENGINE->upgradeQualityConfigJson(Ljava/lang/String;)Ljava/lang/String;
                move-result-object $jsonParam
            """.trimIndent(),
        )

        registerHooks(PatchId.IMPROVE_CAMERA_CAPTURE_QUALITY, camMethod, cfgMethod)
        attachZaxorSettings("attachImproveCameraQuality")
    }
}
