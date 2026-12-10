package app.morphe.patches.amnis

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

// Amnis - Torrent Player 1.0.18.
//
// O libtorrentmanager.so valida a integridade do proprio APK em
// Java_com_amnis_torrent_TorrentManager_start_1magnet_1link:
//
//   getPackageCodePath() -> ZipFile(apk).getEntry("classes.dex") -> getCrc()
//   ...
//   0x1cce84  movz  w8, #0xde46
//   0x1cce88  movk  w8, #0xaf42, lsl #16     ; w8 = 0xaf42de46 (CRC do DEX original)
//   0x1cce8c  cmp   x25, x8                  ; x25 = CRC do DEX instalado
//   0x1cce90  b.ne  #0x1ccec4                ; DEX alterado -> struct do torrent zerada
//
// Quando o CRC nao bate, o codigo segue para 0x1ccec4 e grava um Torrent nativo
// com ponteiros nulos. O Java continua achando o torrent "valido" (fqPointer != 0),
// mas o primeiro getter nativo (get_save_directory) derrefencia null e o app fecha
// com SIGSEGV em fault addr 0x8.
//
// Qualquer patch de bytecode altera o classes.dex e dispara isso (inclusive os
// patches de anuncios). Aqui o desvio condicional e trocado por NOP, entao o
// caminho valido (0x1cce94) sempre roda. Mexe apenas no .so, nunca no DEX.
private val integrityCheck = byteArrayOf(
    0xC8.toByte(), 0xC8.toByte(), 0x9B.toByte(), 0x52.toByte(), // movz w8, #0xde46
    0x48.toByte(), 0xE8.toByte(), 0xB5.toByte(), 0x72.toByte(), // movk w8, #0xaf42, lsl #16
    0x3F.toByte(), 0x03.toByte(), 0x08.toByte(), 0xEB.toByte(), // cmp  x25, x8
    0xA1.toByte(), 0x01.toByte(), 0x00.toByte(), 0x54.toByte(), // b.ne #0x1ccec4
)

private val NOP = byteArrayOf(0x1F.toByte(), 0x20.toByte(), 0x03.toByte(), 0xD5.toByte())

private fun ByteArray.findUnique(pattern: ByteArray): Int {
    var found = -1
    var i = 0
    while (i <= size - pattern.size) {
        var match = true
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) {
                match = false
                break
            }
        }
        if (match) {
            if (found != -1) throw PatchException("Amnis: signature is not unique.")
            found = i
        }
        i++
    }
    return found
}

// Sem `name`: dependência interna de "Enable Premium". Esconde da seleção mas mantém o
// comportamento (AGENTS.md, "Patch selection").
@Suppress("unused")
val amnisFixTorrentNativePatch = rawResourcePatch {
    compatibleWith(AMNIS_COMPATIBILITY)
    execute {
        val lib = get("lib/arm64-v8a/libtorrentmanager.so")
            ?: throw PatchException("Amnis: lib/arm64-v8a/libtorrentmanager.so not found.")
        val bytes = lib.readBytes()
        val match = bytes.findUnique(integrityCheck)
        if (match == -1) throw PatchException("Amnis: integrity check signature not found.")
        NOP.copyInto(bytes, match + 12)
        lib.writeBytes(bytes)
    }
}
