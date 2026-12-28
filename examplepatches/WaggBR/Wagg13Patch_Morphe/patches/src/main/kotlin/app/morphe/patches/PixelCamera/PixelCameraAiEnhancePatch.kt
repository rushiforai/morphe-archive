// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraAiEnhancePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AI = "Lapp/morphe/extension/pixelcamera/AiEnhance;"
private const val RES = "/pixelcamera/ai/"

/** Copia nell'APK il modello AI (assets) e le librerie LiteRT (lib/arm64-v8a). */
private val aiFilesPatch = rawResourcePatch {
    execute {
        fun copy(resource: String, target: String) {
            val bytes = object {}.javaClass.getResourceAsStream(RES + resource)?.use { it.readBytes() }
                ?: throw IllegalStateException("Risorsa $resource mancante nel pacchetto delle patch.")
            val file = get(target)
            file.parentFile?.mkdirs()
            file.writeBytes(bytes)
        }
        copy("enhance.tflite", "assets/euthopiar/enhance.tflite")
        copy("zoom.tflite", "assets/euthopiar/zoom.tflite")
        // LiteRT 2.x: runtime, ponte Java e acceleratore GPU nella cartella delle librerie dell'app.
        copy("libLiteRt.so", "lib/arm64-v8a/libLiteRt.so")
        copy("liblitert_jni.so", "lib/arm64-v8a/liblitert_jni.so")
        copy("libLiteRtClGlAccelerator.so", "lib/arm64-v8a/libLiteRtClGlAccelerator.so")
        // NPU Qualcomm: copiate a runtime in una cartella privata insieme alle librerie QNN del telefono.
        copy("libLiteRtDispatch_Qualcomm.so", "assets/euthopiar/npu/libLiteRtDispatch_Qualcomm.so")
        copy("libLiteRtCompilerPlugin_Qualcomm.so", "assets/euthopiar/npu/libLiteRtCompilerPlugin_Qualcomm.so")
    }
}

/** La NPU passa da libcdsprpc.so (FastRPC verso il DSP): con targetSdk 31+ va dichiarata nel manifest. */
private val aiNpuManifestPatch = resourcePatch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            val existing = application.elements("uses-native-library")
                .firstOrNull { it.attribute("android:name") == "libcdsprpc.so" }
            if (existing != null) {
                existing.setAttribute("android:required", "false")
            } else {
                application.appendChild("uses-native-library") {
                    setAttribute("android:name", "libcdsprpc.so")
                    setAttribute("android:required", "false")
                }
            }
        }
    }
}

@Suppress("unused")
val pixelCameraAiEnhancePatch = patch(
    description = "Dopo HDR+ passa la foto a una rete neurale (Real-ESRGAN compatta, BSD-3) sulla GPU, che toglie il " +
        "rumore residuo e rende più netti i bordi (sulla NPU Hexagon, o GPU/CPU se la NPU non va); poi la mescola con l'originale e sovrascrive la foto. Con lo zoom " +
        "digitale da 3x in su ricostruisce i dettagli del ritaglio (zoom AI). Allunga " +
        "l'elaborazione di qualche secondo (l'anello di \"Processing animation\" aspetta anche l'AI). Le foto " +
        "migliorate perdono Ultra HDR e Motion Photo. Serve l'installazione normale.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    dependsOn(aiFilesPatch, aiNpuManifestPatch)
    extendWith("extensions/extension.mpe")

    val strength by intOption(
        key = "strength",
        default = 50,
        values = mapOf("Leggera" to 30, "Media" to 50, "Forte" to 75, "Massima" to 100),
        title = "Forza del miglioramento AI",
        description = "Quanto del risultato AI mescolare con la foto di HDR+, da 1 a 100.",
    )

    val accelerator by intOption(
        key = "accelerator",
        default = 0,
        values = mapOf("NPU Hexagon (più veloce)" to 0, "GPU Adreno" to 1, "CPU" to 2),
        title = "Acceleratore AI",
        description = "Dove far girare l'AI. Se l'acceleratore scelto non funziona si passa da solo al successivo " +
            "(NPU -> GPU -> CPU). La NPU usa le librerie Qualcomm QNN già presenti nel telefono.",
    )

    execute {
        val accel = (accelerator ?: 0).coerceIn(0, 2)
        mutableClassDefBy("Lapp/morphe/extension/pixelcamera/AiRunner;").methods.single { it.name == "defaultPreferred" }
            .replaceInstruction(0, "const/4 v0, 0x$accel")
        val value = (strength ?: 50).coerceIn(1, 100)
        mutableClassDefBy(AI).methods.single { it.name == "defaultStrength" }
            .replaceInstruction(0, "const/16 v0, $value")

        // A ogni scatto (prima di Gcam_StartShotCapture) si avvia l'osservatore delle foto salvate.
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (classDef.methods.any { m -> m.startsShot() }) owners += classDef.type
        }
        check(owners.isNotEmpty()) { "Avvio dello scatto HDR+ non trovato." }
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.startsShot() }.forEach { method ->
                val idx = method.implementation!!.instructions.indexOfFirst { it.isStartShot() }
                method.addInstruction(idx, "invoke-static {}, $AI->onShot()V")
            }
        }
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isStartShot(): Boolean {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == "Lcom/google/googlex/gcam/GcamModuleJNI;" && ref.name == "Gcam_StartShotCapture"
}

private fun com.android.tools.smali.dexlib2.iface.Method.startsShot() =
    implementation?.instructions?.any { it.isStartShot() } == true
