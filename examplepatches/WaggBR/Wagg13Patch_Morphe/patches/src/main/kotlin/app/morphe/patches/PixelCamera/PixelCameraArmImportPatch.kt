// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraArmImportPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.rawResourcePatch
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val GCA_LIB = "lib/arm64-v8a/libgcastartup.so"

private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }

/**
 * Chiamata che importa i fotogrammi della fotocamera (dma-buf) nella GPU con clImportMemoryARM (11.3.038):
 *   add x2, sp, #0x70 / add x3, sp, #0x94 / add x5, sp, #0x6c / ldr x8, [x8] / mov x1, x20 / mov x4, x21 /
 *   str q0, [sp, #0x70] / str xzr, [sp, #0x80] / blr x8 / ldr w8, [sp, #0x6c] / cbz w8, <ok>
 * clImportMemoryARM esiste solo sulle GPU ARM Mali: sulle Adreno il puntatore è nullo e "blr x8" fa crashare
 * MergeThread. Qui la chiamata viene saltata e l'errore impostato a CL_INVALID_OPERATION (-59): HDR+ prende
 * il suo percorso d'errore già esistente e, con "CPU-only HDR+", rifà l'unione dei fotogrammi sulla CPU.
 */
private val CALL_SITE = bytes(
    0xe2, 0xc3, 0x01, 0x91, // add x2, sp, #0x70
    0xe3, 0x53, 0x02, 0x91, // add x3, sp, #0x94
    0xe5, 0xb3, 0x01, 0x91, // add x5, sp, #0x6c
    0x08, 0x01, 0x40, 0xf9, // ldr x8, [x8]
    0xe1, 0x03, 0x14, 0xaa, // mov x1, x20
    0xe4, 0x03, 0x15, 0xaa, // mov x4, x21
    0xe0, 0x1f, 0x80, 0x3d, // str q0, [sp, #0x70]
    0xff, 0x43, 0x00, 0xf9, // str xzr, [sp, #0x80]
    0x00, 0x01, 0x3f, 0xd6, // blr x8
    0xe8, 0x6f, 0x40, 0xb9, // ldr w8, [sp, #0x6c]
    0xa8, 0x04, 0x00, 0x34, // cbz w8, +0x94
)
private const val LDR_OFFSET = 12
private const val BLR_OFFSET = 32
private const val MOV_W8_MINUS_59 = 0x12800748 // mov w8, #-59 (CL_INVALID_OPERATION)
private const val STR_W8_ERRCODE = 0xB9006FE8.toInt() // str w8, [sp, #0x6c]

private fun ByteArray.findAligned(pattern: ByteArray): List<Int> {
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
val pixelCameraArmImportPatch = rawResourcePatch(
    description = "Con OpenCL attivo, HDR+ prova a passare i fotogrammi alla GPU con una funzione che esiste solo sulle " +
        "GPU dei Pixel (clImportMemoryARM) e si chiude (crash in MergeThread). Questa patch la salta: l'unione dei " +
        "fotogrammi torna sulla CPU, il resto può usare la GPU. Modifica libgcastartup.so (solo arm64).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        val lib = get(GCA_LIB)
        check(lib.exists()) { "$GCA_LIB non trovato: serve l'APK con le librerie arm64." }
        val data = lib.readBytes()
        val site = data.findAligned(CALL_SITE).singleOrNull()
            ?: throw IllegalStateException("Importazione dei fotogrammi nella GPU non trovata in questa versione.")
        val buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(site + LDR_OFFSET, MOV_W8_MINUS_59) // al posto di "ldr x8, [x8]" (non serve più)
        buf.putInt(site + BLR_OFFSET, STR_W8_ERRCODE) // al posto di "blr x8"
        lib.writeBytes(data)
    }
}
