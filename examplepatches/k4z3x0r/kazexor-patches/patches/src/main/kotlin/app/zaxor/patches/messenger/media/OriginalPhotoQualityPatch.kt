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

@Suppress("unused")
val originalPhotoQualityPatch = bytecodePatch(
    name = "Send photos at original quality",
    description = "Preserves full-resolution JPEG photo uploads (up to 20 MB) by disabling native UIT downscaling and passing original JPEG bytes through DefaultMediaTranscoder. [Toggle in Settings: Live]",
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
        }

        if (hooked == 0) {
            throw PatchException("Messenger originalPhotoQuality: No DefaultMediaTranscoder photo methods matched")
        }
    }
}
