package dev.vortexnode.sbrowserx.patches.appearance

import app.morphe.patcher.patch.resourcePatch
import dev.vortexnode.sbrowserx.shared.BinaryPatchUtils
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import java.io.RandomAccessFile

/**
 * Unique 64-byte ARM64 prologue + entry body of blink::DarkModeImageClassifier::Classify
 * in Samsung Internet's libterrace.so (arm64-v8a).
 *
 * Both paint-side (DarkModeFilter::ApplyFilterToImage) and raster-side
 * (GpuImageDecodeCache -> DarkModeFilter::GenerateImageFilter) call this single function.
 */
private val CLASSIFY_SIGNATURE_HEX =
    "3f2303d5ff8306d1ea9300fde923136d" +
        "fd7b14a9fc6f15a9fa6716a9f85f17a9" +
        "f65718a9f44f19a9fd03059148244169" +
        "4a2c406908010acb29010bcb2a0108aa"

/**
 * ARM64 replacement (8 bytes, overwriting paciasp + sub sp):
 *   mov w0, #0   (00 00 80 52) -> DarkModeResult::kDoNotApplyFilter
 *   ret          (c0 03 5f d6)
 * Preserves PAC integrity since paciasp is never executed.
 */
private val RETURN_DO_NOT_INVERT_ARM64 = byteArrayOf(
    0x00.toByte(), 0x00.toByte(), 0x80.toByte(), 0x52.toByte(),
    0xC0.toByte(), 0x03.toByte(), 0x5F.toByte(), 0xD6.toByte(),
)

/**
 * Unique 24-byte ARM64 sequence in blink::WebViewImpl::ApplyWebPreferences (0x5ca3644..0x5ca365c)
 * right before calling blink::Settings::SetForceDarkModeEnabled (0x6298554, which sets bit 48 of
 * [Settings + 0x1bc] = [Settings + 0x1c2] bit 0 and triggers Page::SettingsChanged(0x12, 0x0, 0x10)).
 *
 * At offset +4 (0x5ca3648):
 *   ORIGINAL: ldrb w1, [x19, #0x48d]  (61 36 52 39) -> WebPreferences.force_dark_mode_enabled
 *   PATCHED:  ldrb w1, [x19, #0x4a0]  (61 82 52 39) -> WebPreferences.night_mode_enabled
 *
 * Wires Samsung's live setNightMode(true/false) directly into Blink's native CIELAB AutoDarkMode
 * while force_dark_behavior=2 keeps Samsung's VAX hue-shifting shader completely disabled.
 */
// 31.0.2.62 (0x5ca2260) and 31.0.2.41 (0x5ca3644) differ only in adrp x9 offset byte (+8).
private val APPLY_WEB_PREFS_SET_FORCE_DARK_SIGS_HEX = listOf(
    "6832523961365239898002f00801005228813539bfd31794",
    "6832523961365239698002d00801005228813539bfd31794",
)

private val LDRB_W1_NIGHT_MODE_ENABLED_ARM64 = byteArrayOf(
    0x61.toByte(), 0x82.toByte(), 0x52.toByte(), 0x39.toByte(),
)

internal val nativeDarkModeIconGuardPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_SBROWSER)

    execute {
        val libFile = get("lib/arm64-v8a/libterrace.so")
        if (!libFile.exists() || libFile.length() == 0L) {
            return@execute
        }

        val classifySig = BinaryPatchUtils.hexToBytes(CLASSIFY_SIGNATURE_HEX)
        val applyPrefsSigs = APPLY_WEB_PREFS_SET_FORCE_DARK_SIGS_HEX.map(BinaryPatchUtils::hexToBytes)
        val allPatterns = listOf(classifySig) + applyPrefsSigs
        RandomAccessFile(libFile, "rw").use { raf ->
            val allHits = BinaryPatchUtils.findAllPatternsStreaming(raf, allPatterns)
            val hits1 = allHits[0]
            if (hits1.size == 1) {
                raf.seek(hits1[0])
                raf.write(RETURN_DO_NOT_INVERT_ARM64)
            } else {
                error("DarkModeImageClassifier::Classify signature mismatch in libterrace.so (${hits1.size} matches)")
            }

            val hits2 = allHits.drop(1).flatten()
            if (hits2.size == 1) {
                raf.seek(hits2[0] + 4L)
                raf.write(LDRB_W1_NIGHT_MODE_ENABLED_ARM64)
            } else {
                error("ApplyWebPreferences SetForceDarkModeEnabled signature mismatch in libterrace.so (${hits2.size} matches)")
            }
        }
    }
}
