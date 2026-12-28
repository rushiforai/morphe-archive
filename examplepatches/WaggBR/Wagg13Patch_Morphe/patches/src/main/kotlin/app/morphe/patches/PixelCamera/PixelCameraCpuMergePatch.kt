// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraCpuMergePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.rawResourcePatch

private const val GCA_LIB = "lib/arm64-v8a/libgcastartup.so"

/**
 * Scelta del processore di fusione dei fotogrammi in libgcastartup.so (11.3.038):
 *   ldr w8, [x19, #0x78] / cbz w8 / cmp w8, #2 / b.ls <GPU> / cmp w8, #3 / b.eq <SpatialMergeCpu>
 * La fusione su GPU (OpenCL) fallisce sui buffer ion di Qualcomm ("Failed to create a Buffer View of ion buffer")
 * e HDR+ ripiega su un solo fotogramma. Sostituendo il ldr con un salto diretto alla creazione di
 * SpatialMergeCpu, tutti i fotogrammi del burst vengono uniti sulla CPU.
 */
private val SELECT_SIGNATURE = byteArrayOf(
    0x68, 0x7a, 0x40, 0xb9.toByte(), // ldr w8, [x19, #0x78]
    0xc8.toByte(), 0x00, 0x00, 0x34, // cbz w8, +0x18
    0x1f, 0x09, 0x00, 0x71, // cmp w8, #2
    0xc9.toByte(), 0x05, 0x00, 0x54, // b.ls +0xb8
    0x1f, 0x0d, 0x00, 0x71, // cmp w8, #3
    0x40, 0x11, 0x00, 0x54, // b.eq +0x228
)
// b +0x23c: dal ldr alla destinazione del b.eq (che sta 0x14 byte più avanti e salta di 0x228).
private val BRANCH_TO_CPU = byteArrayOf(0x8f.toByte(), 0x00, 0x00, 0x14)

private fun ByteArray.indexOf(pattern: ByteArray): List<Int> {
    val hits = mutableListOf<Int>()
    var i = 0
    while (i <= size - pattern.size) {
        var match = true
        for (j in pattern.indices) if (this[i + j] != pattern[j]) { match = false; break }
        if (match) hits += i
        i += 4
    }
    return hits
}

@Suppress("unused")
val pixelCameraCpuMergePatch = rawResourcePatch(
    description = "Unisce i fotogrammi di HDR+ sulla CPU. Sui telefoni Qualcomm la fusione su GPU fallisce e HDR+ " +
        "usa un solo fotogramma, con foto impastate e senza dettagli. Modifica libgcastartup.so (solo arm64): " +
        "serve l'installazione normale, non montata.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        val lib = get(GCA_LIB)
        check(lib.exists()) { "$GCA_LIB non trovato: serve l'APK con le librerie arm64." }

        val bytes = lib.readBytes()
        val hits = bytes.indexOf(SELECT_SIGNATURE)
        check(hits.size == 1) { "Scelta della fusione non trovata in questa versione (${hits.size} corrispondenze)." }

        BRANCH_TO_CPU.copyInto(bytes, hits.single())
        lib.writeBytes(bytes)
    }
}
