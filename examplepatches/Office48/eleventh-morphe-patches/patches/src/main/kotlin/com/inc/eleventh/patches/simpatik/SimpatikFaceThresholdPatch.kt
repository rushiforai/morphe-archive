package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21ih
import com.inc.eleventh.patches.shared.Constants

private const val PRESENSI_TYPE =
    "Lid/rafly/simpatikmobile/Activity/PresensiActivity;"

// FIX: const/high16 menyimpan nilai 32-bit penuh, bukan 16-bit.
private const val ORIGINAL_60F_BITS = 0x42700000

val simpatikFaceThresholdPatch = bytecodePatch(
    name = "Face Detection Threshold",
    description = "Override threshold deteksi wajah pada PresensiActivity.",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)

    val thresholdOption = stringOption(
        key = "threshold",
        default = "30",
        title = "Face Threshold",
        description = "Nilai threshold deteksi wajah (float, contoh: 30 atau 30.0).",
        required = true,
        validator = { it?.toFloatOrNull() != null }
    )

    execute {
        val rawThreshold = thresholdOption.value
            ?: throw PatchException("Nilai threshold tidak diisi.")

        val thresholdF = rawThreshold.toFloatOrNull()
            ?: throw PatchException("Nilai threshold tidak valid: '$rawThreshold'")

        val thresholdBits = java.lang.Float.floatToRawIntBits(thresholdF)
        val thresholdHex = "0x" + thresholdBits.toUInt().toString(16).padStart(8, '0')

        // ── 1) getFlexibleThreshold()F ───────────────────────────────────
        runCatching {
            val clazz = mutableClassDefBy(PRESENSI_TYPE)
            val method = clazz.methods.firstOrNull {
                it.name == "getFlexibleThreshold" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "F"
            } ?: error("Method getFlexibleThreshold()F tidak ditemukan")

            val impl = method.implementation
                ?: error("getFlexibleThreshold()F tidak punya body")

            // FIX: gunakan removeInstructions extension, bukan instructions.clear()
            method.removeInstructions(0, impl.instructions.size)

            method.addInstructions(
                0,
                """
                const v0, $thresholdHex
                return v0
                """
            )
            println("[FaceThreshold] getFlexibleThreshold()F → return ${thresholdF}f")
        }.onFailure { e ->
            // Tampilkan class exception juga agar tidak hanya "null".
            println("[FaceThreshold] GAGAL getFlexibleThreshold: ${e::class.simpleName}: ${e.message}")
        }

        // ── 2) useDefaultThreshold()V ───────────────────────────────────
        runCatching {
            val clazz = mutableClassDefBy(PRESENSI_TYPE)
            val method = clazz.methods.firstOrNull {
                it.name == "useDefaultThreshold" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            } ?: error("Method useDefaultThreshold()V tidak ditemukan")

            val impl = method.implementation
                ?: error("useDefaultThreshold()V tidak punya body")

            // FIX: bandingkan dengan 32-bit penuh (0x42700000), bukan 0x4270.
            val idx = impl.instructions.indexOfFirst { insn ->
                insn is BuilderInstruction21ih &&
                    insn.opcode == Opcode.CONST_HIGH16 &&
                    insn.narrowLiteral == ORIGINAL_60F_BITS
            }
            if (idx < 0) {
                error("Literal const/high16 0x42700000 (60.0f) tidak ditemukan")
            }

            method.replaceInstruction(idx, "const v0, $thresholdHex")
            println("[FaceThreshold] useDefaultThreshold()V: 60.0f → ${thresholdF}f")
        }.onFailure { e ->
            println("[FaceThreshold] GAGAL useDefaultThreshold: ${e::class.simpleName}: ${e.message}")
        }

        println("[FaceThreshold] fetchDynamicThreshold()V tidak di-patch (by design).")
    }
}
