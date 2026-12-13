/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/OriginalPhotoQualityPatch.kt
// Kotlin / Morphe Patcher 2.7 / Send photos at original JPEG quality without Meta downscaling

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_TRANSCODER
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val DECODE_FILE_REF = "Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;"
private const val PHOTO_QUALITY_CLASS = "Lcom/facebook/messaging/media/photoquality/PhotoQuality;"

@Suppress("unused")
val originalPhotoQualityPatch = bytecodePatch(
    name = "Lossless original-quality photo uploader",
    description = "Sends photos at maximum Ultra-HD quality (lossless JPEG passthrough + 98% anti-drop encoding for PNG/WebP/HEIC/4K, disabling UIT v1/v2 & Jarvis quality throttling and raising PhotoQuality floor to 4096px). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ORIGINAL_PHOTO_QUALITY)

        val transcoder = mutableClassDefByOrNull(MEDIA_TRANSCODER)
            ?: throw PatchException("Messenger originalPhotoQuality: Missing $MEDIA_TRANSCODER")

        var hooked = 0

        for (method in transcoder.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) continue
            val params = method.parameterTypes.map { it.toString() }

            // 1) getTranscodeConfig() -> disable ENABLE_UIT_TRANSCODING so Java transcoder runs
            if (method.name == "getTranscodeConfig" && params.isEmpty() && method.returnType == "Ljava/util/Map;" &&
                "ENABLE_UIT_TRANSCODING" in method.stringConstants()
            ) {
                val code = method.implementation!!.instructions.toList()
                val retIdx = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                if (retIdx >= 0) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    method.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$reg .. v$reg}, $MEDIA_CLASS->transcodeConfig(Ljava/util/Map;)V",
                    )
                    method.addInstructions(retIdx + 1, "return-object v$reg")
                    hooked++
                }
            }

            // 2) decodeBitmap(String, D, D)Bitmap -> preserve full HD dimensions & safe sample decode
            if (method.name == "decodeBitmap" && params == listOf("Ljava/lang/String;", "D", "D") &&
                method.returnType == "Landroid/graphics/Bitmap;"
            ) {
                val code = method.implementation!!.instructions.toList()
                val decodeAt = code.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() == DECODE_FILE_REF
                }
                if (decodeAt >= 0) {
                    val pathReg = code[decodeAt].invokeRegisters().singleOrNull()
                    if (pathReg != null) {
                        method.replaceInstruction(
                            decodeAt,
                            "invoke-static/range {v$pathReg .. v$pathReg}, $MEDIA_CLASS->decodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;",
                        )
                    }
                }
                method.addInstructions(
                    0,
                    """
                        invoke-static/range {p1 .. p5}, $MEDIA_CLASS->decodeWidth(Ljava/lang/String;DD)D
                        move-result-wide p2
                        invoke-static/range {p1 .. p5}, $MEDIA_CLASS->decodeHeight(Ljava/lang/String;DD)D
                        move-result-wide p4
                    """.trimIndent(),
                )
                hooked++
            }

            // 3) transcodeImage(String, D, D, String, Map)[B
            if (method.name == "transcodeImage" &&
                params == listOf("Ljava/lang/String;", "D", "D", "Ljava/lang/String;", "Ljava/util/Map;") &&
                method.returnType == "[B" && method.localRegisterCount() >= 1
            ) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {p1 .. p7}, $MEDIA_CLASS->syncPhoto(Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;)[B
                        move-result-object v0
                        if-eqz v0, :stock_sync_photo
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("stock_sync_photo", method.getInstruction(0)),
                )
                hooked++
            }

            // 4) transcodeImageAsync(String, D, D, String, Map, TranscodeImageCompletionCallback)V
            if (method.name == "transcodeImageAsync" &&
                params == listOf(
                    "Ljava/lang/String;",
                    "D",
                    "D",
                    "Ljava/lang/String;",
                    "Ljava/util/Map;",
                    "Lcom/facebook/msys/mci/TranscodeImageCompletionCallback;",
                ) && method.returnType == "V" && method.localRegisterCount() >= 1
            ) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {p1 .. p8}, $MEDIA_CLASS->asyncPhoto(Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :stock_async_photo
                        return-void
                    """.trimIndent(),
                    ExternalLabel("stock_async_photo", method.getInstruction(0)),
                )
                hooked++
            }

            // 5) getImageTranscodeQuality(Bitmap, Map)I -> lift fallback Java JPEG quality to 98
            if (method.name == "getImageTranscodeQuality" &&
                params == listOf("Landroid/graphics/Bitmap;", "Ljava/util/Map;") &&
                method.returnType == "I"
            ) {
                val code = method.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()
                for (retIdx in retIndices) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    method.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$reg .. v$reg}, $MEDIA_CLASS->imageTranscodeQuality(I)I",
                    )
                    method.addInstructions(
                        retIdx + 1,
                        """
                            move-result v$reg
                            return v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        // 5b) processImageTranscodeExtraConfig (static or instance Map parser with TARGET_IMAGE_SIZE_LIMIT + IS_HD):
        //     lift TARGET_IMAGE_SIZE_LIMIT to 8192 and force IS_HD=true for non-preview images.
        for (method in transcoder.methods) {
            if (method.implementation == null) continue
            val params = method.parameterTypes.map { it.toString() }
            if (params == listOf("Ljava/util/Map;")) {
                val strings = method.stringConstants()
                if ("TARGET_IMAGE_SIZE_LIMIT" in strings && "IS_HD" in strings) {
                    val mapParam = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
                    method.addInstructions(
                        0,
                        "invoke-static {$mapParam}, $MEDIA_CLASS->boostPhotoTranscodeExtras(Ljava/util/Map;)V",
                    )
                    hooked++
                }
            }
        }

        // 6) PhotoQuality.<init>(I)V -> raise Messenger's resolution cap floor to 4096px (4K HD)
        mutableClassDefByOrNull(PHOTO_QUALITY_CLASS)?.methods
            ?.firstOrNull {
                AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("I") &&
                    it.implementation != null
            }?.let { ctor ->
                ctor.addInstructions(
                    0,
                    """
                        invoke-static {p1}, $MEDIA_CLASS->photoQualityFloor(I)I
                        move-result p1
                    """.trimIndent(),
                )
                hooked++
            }

        if (hooked == 0) {
            throw PatchException("Messenger originalPhotoQuality: No DefaultMediaTranscoder photo methods matched")
        }
    }
}
