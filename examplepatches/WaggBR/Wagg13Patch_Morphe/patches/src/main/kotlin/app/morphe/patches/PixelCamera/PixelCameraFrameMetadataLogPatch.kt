// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraFrameMetadataLogPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FRAME_METADATA = "Lcom/google/googlex/gcam/FrameMetadata;"
private const val LOGGER = "Lapp/morphe/extension/pixelcamera/FrameMetadataLog;"

@Suppress("unused")
val pixelCameraFrameMetadataLogPatch = patch(
    description = "Diagnostica: scrive nel log (tag EuthopiarFrame) i dati di esposizione che HDR+ riceve per ogni " +
        "fotogramma (tempo di esposizione, guadagni, sensore). Serve a capire perché l'esposizione esce sbagliata.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        // Metodi (non astratti) dell'app che costruiscono un FrameMetadata e lo restituiscono:
        // prima di ogni return, il FrameMetadata passa dal logger (che non lo modifica).
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/google/googlex/") || classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (classDef.methods.any { it.returnType == FRAME_METADATA && it.implementation != null }) owners += classDef.type
        }
        check(owners.isNotEmpty()) { "Costruzione dei metadati dei fotogrammi non trovata." }

        owners.forEach { type ->
            mutableClassDefBy(type).methods
                .filter { it.returnType == FRAME_METADATA && it.implementation != null && it.accessFlags and AccessFlags.ABSTRACT.value == 0 }
                .forEach { method ->
                    method.implementation!!.instructions.withIndex()
                        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                        .map { it.index to (it.value as OneRegisterInstruction).registerA }
                        .reversed()
                        .forEach { (index, reg) ->
                            method.addInstruction(index, "invoke-static/range { v$reg .. v$reg }, $LOGGER->log(Ljava/lang/Object;)V")
                        }
                }
        }
    }
}
