// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraOpenClPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.rawResourcePatch
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val GCA_LIB = "lib/arm64-v8a/libgcastartup.so"

private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }

/**
 * Funzione che elenca le piattaforme OpenCL (11.3.038):
 *   mov x1, xzr / mov x19, x8 / ldr x9, [x23] / blr x9 / cbnz w0, <errore> / ldr w22, [sp,#0x2c] / cbz w22, <0 piattaforme>
 * x9 è clGetPlatformIDs. Viene letto direttamente, senza passare dal caricamento "pigro" di OpenCL:
 * se nessuno l'ha ancora caricato vale 0 e "blr x9" salta all'indirizzo 0 (SIGSEGV).
 */
private val CALL_SITE = bytes(
    0xe1, 0x03, 0x1f, 0xaa, // mov x1, xzr
    0xf3, 0x03, 0x08, 0xaa, // mov x19, x8
    0xe9, 0x02, 0x40, 0xf9, // ldr x9, [x23]
    0x20, 0x01, 0x3f, 0xd6, // blr x9
    0x20, 0x03, 0x00, 0x35, // cbnz w0, +0x64
    0xf6, 0x2f, 0x40, 0xb9, // ldr w22, [sp, #0x2c]
    0x56, 0x06, 0x00, 0x34, // cbz w22, +0xc8
)
private const val BLR_OFFSET = 12
private const val CBZ_OFFSET = 24

/** Funzione che carica OpenCL una sola volta (dlopen libOpenCL.so + simboli) e dice se c'è riuscita. */
private val LAZY_INIT = bytes(
    0xfe, 0x0f, 0x1f, 0xf8, // str x30, [sp, #-0x10]!
    0x68, 0x9e, 0x02, 0xb0, // adrp x8, ...
    0x08, 0x21, 0x38, 0x91, // add x8, x8, #0xe08
    0x09, 0xfd, 0xdf, 0x08, // ldarb w9, [x8]
    0x68, 0x9e, 0x02, 0xb0, // adrp x8, ...
    0x89, 0x00, 0x00, 0x36, // tbz w9, #0, +0x10
)

/** Padding morto (udf #0) dopo una chiamata che non ritorna: qui va il codice aggiunto. */
private val CAVE_BEFORE = bytes(
    0x60, 0x00, 0x00, 0x35, // cbnz w0, +0xc
    0xfe, 0x07, 0x41, 0xf8, // ldr x30, [sp], #0x10
    0xc0, 0x03, 0x5f, 0xd6, // ret
)
private const val CAVE_SIZE = 56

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

private fun branch(opcode: Int, from: Int, to: Int) = opcode or (((to - from) shr 2) and 0x3ffffff)

@Suppress("unused")
val pixelCameraOpenClPatch = rawResourcePatch(
    description = "Carica OpenCL (GPU Adreno) quando la fotocamera lo usa prima di averlo inizializzato, così l'elaborazione " +
        "può usare la GPU. Se OpenCL non è proprio disponibile, la fotocamera continua senza invece di chiudersi " +
        "(SIGSEGV a indirizzo 0). Modifica libgcastartup.so (solo arm64). Richiede l'installazione normale, non montata.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        val lib = get(GCA_LIB)
        check(lib.exists()) { "$GCA_LIB non trovato: serve l'APK con le librerie arm64." }
        val data = lib.readBytes()
        val buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)

        val site = data.findAligned(CALL_SITE).singleOrNull()
            ?: throw IllegalStateException("Chiamata OpenCL non trovata in questa versione.")
        val init = data.findAligned(LAZY_INIT).singleOrNull()
            ?: throw IllegalStateException("Caricamento di OpenCL non trovato in questa versione.")
        val caves = data.findAligned(CAVE_BEFORE).map { it + CAVE_BEFORE.size + 4 } // dopo il "bl" che non ritorna
            .filter { c -> c + CAVE_SIZE <= data.size && (c until c + CAVE_SIZE).all { data[it] == 0.toByte() } }
        val cave = caves.singleOrNull() ?: throw IllegalStateException("Spazio per il codice OpenCL non trovato (${caves.size}).")

        val call = site + BLR_OFFSET
        val cbz = buf.getInt(site + CBZ_OFFSET)
        val noPlatforms = site + CBZ_OFFSET + (((cbz shr 5) and 0x7ffff) shl 13 shr 11)

        // x9 = clGetPlatformIDs, x23 = suo indirizzo, x0/x1/x2 = argomenti già pronti.
        val code = intArrayOf(
            0xb4000049.toInt(), //      cbz  x9, init
            0xd61f0120.toInt(), //      br   x9                    (già caricato: come prima)
            0xa9be7bfd.toInt(), // init: stp x29, x30, [sp, #-0x20]!
            0xf9000be2.toInt(), //      str  x2, [sp, #0x10]
            branch(0x94000000.toInt(), cave + 16, init), // bl <carica OpenCL>
            0xf9400be2.toInt(), //      ldr  x2, [sp, #0x10]
            0xa8c27bfd.toInt(), //      ldp  x29, x30, [sp], #0x20
            0xf94002e9.toInt(), //      ldr  x9, [x23]
            0xb4000089.toInt(), //      cbz  x9, nope
            0x2a1f03e0, //              mov  w0, wzr
            0xaa1f03e1.toInt(), //      mov  x1, xzr
            0xd61f0120.toInt(), //      br   x9
            branch(0x14000000, cave + 48, noPlatforms), // nope: b <0 piattaforme, prosegue senza GPU>
        )
        code.forEachIndexed { i, insn -> buf.putInt(cave + i * 4, insn) }
        buf.putInt(call, branch(0x94000000.toInt(), call, cave))

        lib.writeBytes(data)
    }
}
