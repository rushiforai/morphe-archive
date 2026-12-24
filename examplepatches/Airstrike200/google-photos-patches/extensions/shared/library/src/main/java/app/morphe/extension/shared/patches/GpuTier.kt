package app.morphe.extension.shared.patches

import android.hardware.HardwareBuffer
import android.os.Build
import androidx.annotation.RequiresApi
import app.morphe.extension.shared.Logger
import java.util.Locale

/**
 * Detects GPUs that cannot allocate HardwareBuffer.R_8 with USAGE_GPU_SAMPLED_IMAGE. Budget GPUs
 * such as the Adreno 610/612 crash in libnative.so on Photos' GPU models; the CPU models run
 * cleanly there.
 */
internal object GpuTier {
    val gpuClass: GpuClass by lazy { detect() }

    private fun detect(): GpuClass {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !canAllocateR8()) {
            Logger.printInfo { "PhotosModelSeeder: R_8 GPU buffers unsupported. Low-tier GPU." }
            return GpuClass.LOW_TIER
        }
        val board = Build.BOARD.orEmpty().lowercase(Locale.ROOT)
        val hardware = Build.HARDWARE.orEmpty().lowercase(Locale.ROOT)
        val soc =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Build.SOC_MODEL.orEmpty().lowercase(Locale.ROOT)
            } else {
                null
            }
        val matched =
            lowTierSocKeyword(listOfNotNull(board, hardware, soc)) ?: return GpuClass.CAPABLE
        Logger.printInfo {
            "PhotosModelSeeder: Low-tier SoC matched '$matched' " +
                "(board=$board, hardware=$hardware, soc=$soc). Low-tier GPU."
        }
        return GpuClass.LOW_TIER
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun canAllocateR8(): Boolean =
        runCatching {
                // R_8 (API 33) is a compile-time constant, inlined into older API levels.
                @Suppress("InlinedApi") val format = HardwareBuffer.R_8
                val usage = HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE
                HardwareBuffer.isSupported(1, 1, format, 1, usage) &&
                    HardwareBuffer.create(1, 1, format, 1, usage).let { buffer ->
                        buffer.close()
                        true
                    }
            }
            .onFailure { Logger.printInfo { "PhotosModelSeeder: R_8 GPU buffer test failed: $it" } }
            .getOrDefault(false)
}
