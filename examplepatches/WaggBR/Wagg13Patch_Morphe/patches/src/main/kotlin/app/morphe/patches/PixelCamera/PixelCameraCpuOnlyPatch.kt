// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraCpuOnlyPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val JNI = "Lcom/google/googlex/gcam/GcamModuleJNI;"
private const val INIT_PARAMS = "Lcom/google/googlex/gcam/InitParams;"

// Valore SWIG di kCpu nell'enum delle unità di calcolo (kInvalid=0, kCpu=1, kHexagon, kGxp, kGpu, kGpuGxp).
private const val K_CPU = 1

// Valore SWIG di kSpatialMergeCpu (kSabre=1, kSpatialMerge=2, kSpatialMergeCpu=3).
private const val K_SPATIAL_MERGE_CPU = 3

/** Fasi AI della pipeline HDR+ che sui Pixel girano sugli acceleratori Google (TPU/GXP). */
private val ML_STAGES = listOf(
    "almond_enabled",
    "finish_chess_enabled",
    "finish_edamame_enabled",
    "finish_kepler_gan_enabled",
    "finish_lancet_enabled",
    "finish_ml_walnut_enabled",
    "finish_mst_based_contrast_enhancement_enabled",
    "finish_pecan_enabled",
    "finish_pecan_light_model_enabled",
    "finish_pecan_pie_enabled",
    "finish_pecan_v2_enabled",
    "finish_tomte_grain_enabled",
    "portrait_brightening_enabled",
)

/** Sempre spente: richiedono la TPU o un'esecuzione in parallelo pensata per i chip Google. */
private val ALWAYS_OFF = listOf("almond_use_tpu", "simultaneous_merge_and_finish")

private fun Instruction.initParamsSetter(): MethodReference? {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != JNI || !ref.name.startsWith("InitParams_") || !ref.name.endsWith("_set")) return null
    val params = ref.parameterTypes.map(CharSequence::toString)
    return ref.takeIf { params.size == 3 && params[0] == "J" && params[1] == INIT_PARAMS }
}

private fun Method.callsAllowUnknownDevices() = implementation?.instructions
    ?.any { it.initParamsSetter()?.name == "InitParams_allow_unknown_devices_set" } == true

/** Registri (long basso, InitParams, valore) di una chiamata InitParams_*_set. */
private fun Instruction.setterRegisters(): Triple<Int, Int, Int> = when (this) {
    is FiveRegisterInstruction -> {
        check(registerCount == 4) { "Chiamata InitParams inattesa ($registerCount registri)." }
        check(registerD == registerC + 1) { "Registri del puntatore InitParams non consecutivi." }
        Triple(registerC, registerE, registerF)
    }
    is RegisterRangeInstruction -> Triple(startRegister, startRegister + 2, startRegister + 3)
    else -> throw IllegalStateException("Chiamata InitParams in un formato inatteso.")
}

@Suppress("unused")
val pixelCameraCpuOnlyPatch = patch(
    description = "Fa elaborare HDR+ sulla CPU invece che sui chip Google (TPU/GXP), assenti sugli altri telefoni. " +
        "Con l'opzione \"Fasi AI\" spenta disattiva anche le fasi AI (foto più semplici ma più stabili).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    val aiStages by booleanOption(
        key = "aiStages",
        default = true,
        title = "Fasi AI (sperimentale)",
        description = "Lascia attive le fasi AI di HDR+ (riduzione rumore, nitidezza, grana, contrasto), che provano a girare sulla GPU " +
            "invece che sulla TPU dei Pixel. Disattiva se la fotocamera si blocca durante lo scatto.",
    )

    execute {
        // 1. Il costruttore che prepara gli InitParams di HDR+ (lo stesso di "Pixel Camera compatibility (Samsung S25 Ultra)").
        var owner: String? = null
        classDefForEach { classDef ->
            if (owner == null && classDef.methods.any { it.callsAllowUnknownDevices() }) owner = classDef.type
        }
        val type = owner ?: throw IllegalStateException("Impostazioni di HDR+ non trovate in questa versione.")
        val method = mutableClassDefBy(type).methods.single { it.callsAllowUnknownDevices() }

        // 2. Ultima impostazione booleana del costruttore: subito dopo aggiungiamo le nostre,
        //    riusando i registri che contengono già il puntatore e l'oggetto InitParams.
        val instructions = method.implementation!!.instructions.toList()
        val lastIndex = instructions.indices.last { i ->
            instructions[i].initParamsSetter()?.parameterTypes?.get(2)?.toString() == "Z"
        }
        val (ptr, params, value) = instructions[lastIndex].setterRegisters()
        check(ptr + 1 != value && ptr != value && params != value) { "Registri di InitParams sovrapposti." }

        val wide = ptr > 15 || params > 15 || value > 15
        fun invoke(name: String, type: String): String {
            val sig = "$JNI->InitParams_${name}_set(J${INIT_PARAMS}$type)V"
            return if (wide) {
                // Forma "range": servono 4 registri consecutivi, che ha solo una chiamata già in forma range.
                check(params == ptr + 2 && value == ptr + 3) { "Registri di InitParams non consecutivi." }
                "invoke-static/range { v$ptr .. v$value }, $sig"
            } else {
                "invoke-static { v$ptr, v${ptr + 1}, v$params, v$value }, $sig"
            }
        }
        fun const(v: Int) = if (value <= 15) "const/4 v$value, 0x$v" else "const/16 v$value, 0x$v"

        val smali = buildString {
            // Fine e anteprima elaborate sulla CPU.
            appendLine(const(K_CPU))
            appendLine(invoke("execute_finish_on", "I"))
            appendLine(invoke("execute_postview_on", "I"))
            // Unione dei fotogrammi sulla CPU: quella su GPU (OpenCL) fallisce sui buffer ion di Qualcomm
            // ("Failed to create a Buffer View of ion buffer") e HDR+ ripiega su un solo fotogramma.
            appendLine(const(K_SPATIAL_MERGE_CPU))
            appendLine(invoke("spatial_merge_processor_type", "I"))
            appendLine(const(1))
            // Il registro vale 1 (= true): se l'unione dei fotogrammi sulla GPU fallisce, HDR+ la rifà sulla CPU.
            appendLine(invoke("spatial_merge_processor_error_fallback", "Z"))
            // Fasi AI spente.
            appendLine(const(0))
            ALWAYS_OFF.forEach { appendLine(invoke(it, "Z")) }
            if (aiStages == false) ML_STAGES.forEach { appendLine(invoke(it, "Z")) }
        }
        method.addInstructions(lastIndex + 1, smali)
    }
}
