// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraAionPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.rawResourcePatch

private const val GCA_LIB = "lib/arm64-v8a/libgcastartup.so"

/**
 * Costruttore di aion::AionContext in libgcastartup.so (11.3.038):
 *   cmp w0, #0 / cset w8, eq / orn w9, w8, w20 / strb w8, [x19] / tbz w9, #0, <CHECK fallito>
 * Se lib_aion_buffer.so (libreria dei buffer dei Pixel) non si carica e il contesto è "obbligatorio",
 * il tbz salta al CHECK che chiude l'app. Sostituendo il tbz con un nop il contesto resta
 * semplicemente non valido e la libreria usa i suoi percorsi software.
 */
private val AION_CTOR_SIGNATURE = byteArrayOf(
    0x1f, 0x00, 0x00, 0x71, // cmp w0, #0
    0xe8.toByte(), 0x17, 0x9f.toByte(), 0x1a, // cset w8, eq
    0x09, 0x01, 0x34, 0x2a, // orn w9, w8, w20
    0x68, 0x02, 0x00, 0x39, // strb w8, [x19]
    0xa9.toByte(), 0x00, 0x00, 0x36, // tbz w9, #0, +0x14
    0xf4.toByte(), 0x4f, 0x42, 0xa9.toByte(), // ldp x20, x19, [sp, #0x20]
)
private const val TBZ_OFFSET = 16
private val NOP = byteArrayOf(0x1f, 0x20, 0x03, 0xd5.toByte())

private fun ByteArray.indexOf(pattern: ByteArray): List<Int> {
    val hits = mutableListOf<Int>()
    var i = 0
    while (i <= size - pattern.size) {
        var match = true
        for (j in pattern.indices) if (this[i + j] != pattern[j]) { match = false; break }
        if (match) hits += i
        i += 4 // istruzioni ARM64 allineate a 4 byte
    }
    return hits
}

@Suppress("unused")
val pixelCameraAionPatch = rawResourcePatch(
    description = "Evita la chiusura all'avvio \"aion_context ... Check failed: valid_\" sui telefoni non Pixel: " +
        "senza la libreria dei buffer dei Pixel (lib_aion_buffer.so) la fotocamera continua invece di fermarsi. " +
        "Modifica libgcastartup.so (solo arm64).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        val lib = get(GCA_LIB)
        check(lib.exists()) { "$GCA_LIB non trovato: serve l'APK con le librerie arm64." }

        val bytes = lib.readBytes()
        val hits = bytes.indexOf(AION_CTOR_SIGNATURE)
        check(hits.size == 1) { "Controllo Aion non trovato in questa versione (${hits.size} corrispondenze)." }

        NOP.copyInto(bytes, hits.single() + TBZ_OFFSET)
        lib.writeBytes(bytes)
    }
}
