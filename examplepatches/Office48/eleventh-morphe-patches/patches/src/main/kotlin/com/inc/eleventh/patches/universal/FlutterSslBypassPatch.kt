package com.inc.eleventh.patches.universal

import app.morphe.patcher.patch.rawResourcePatch
import java.io.File
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile


private data class PatternWithRet(val hexPattern: String, val retVal: Int)

private val ANDROID_PATTERNS: Map<String, List<PatternWithRet>> = mapOf(
    "arm64" to listOf(
        PatternWithRet("F. 0F 1C F8 F. 5. 01 A9 F. 5. 02 A9 F. .. 03 A9 .. .. .. .. 68 1A 40 F9", 0),
        PatternWithRet("F. 43 01 D1 FE 67 01 A9 F8 5F 02 A9 F6 57 03 A9 F4 4F 04 A9 13 00 40 F9 F4 03 00 AA 68 1A 40 F9", 0),
        PatternWithRet("FF 43 01 D1 FE 67 01 A9 .. .. 06 94 .. 7. 06 94 68 1A 40 F9 15 15 41 F9 B5 00 00 B4 B6 4A 40 F9", 0),
        PatternWithRet("F. 0F 1C F8 F. .. 0. .. .. .. .. .9 .. .. 0. .. 68 1A 40 F9 15 .. 4. F9 B5 00 00 B4 B6 46 40 F9", 0),
        PatternWithRet("FE 0F 1C F8 ?? ?? ?? 9? 13 00 40 F9 F4 03 00 AA 68 1A 40 F9 15 E9 40 F9 ?? ?? ?? B4 96 02 44 F9", 0),
        PatternWithRet("FF .3 01 D1 F. .. 01 A9 .. .. .. 94 .. .. .. 52 48 00 00 39 1A 50 40 F9 DA 02 00 B4 48 03 40 F9", 1),
        PatternWithRet("FF C3 01 D1 FD 7B 01 A9 ?? ?? ?? 9? 08 C0 46 39 ?? ?? ?? 34 F4 03 1F 2A E0 03 14 2A ?? ?? ?? 9? FD 7B 41 A9", 1)
    ),
    "arm" to listOf(
        PatternWithRet("2D E9 F. 4. D0 F8 00 80 81 46 D8 F8 18 00 D0 F8", 0)
    ),
    "x64" to listOf(
        PatternWithRet("55 41 57 41 56 41 55 41 54 53 50 49 89 fe 48 8b 1f 48 8b 43 30 4c 8b b8 d0 01 00 00 4d 85 ff 74 12 4d 8b a7 90 00 00 00 4d 85 e4 74 4a 49 8b 04 24 eb 46", 0),
        PatternWithRet("55 41 57 41 56 41 55 41 54 53 50 49 89 f. 4. 8b .. 4. 8b 4. 30 4c 8b .. .. 0. 00 00 4d 85 .. 74 1. 4d 8b", 0),
        PatternWithRet("55 41 57 41 56 41 55 41 54 53 48 83 EC 18 49 89 FF 48 8B 1F 48 8B 43 30 4C 8B A0 28 02 00 00 4D 85 E4 74", 0),
        PatternWithRet("55 41 57 41 56 41 55 41 54 53 48 83 EC 18 49 89 FE 4C 8B 27 49 8B 44 24 30 48 8B 98 D0 01 00 00 48 85 DB", 0),
        PatternWithRet("55 41 57 41 56 41 55 41 54 53 48 83 EC 38 C6 02 50 48 8B AF A. 00 00 00 48 85 ED 74 7. 48 83 7D 00 00 74", 1)
    ),
    "x86" to listOf(
        PatternWithRet("55 89 E5 53 57 56 83 E4 F0 83 EC 20 E8 00 00 00 00 5B 81 C3 2B 79 66 00 8B 7D 08 8B 17 8B 42 18 8B 80 88 01", 0)
    )
)

private fun normalizeArch(abiDir: String): String? = when {
    abiDir.contains("arm64") -> "arm64"
    abiDir.contains("armeabi") -> "arm"
    abiDir.contains("x86_64") -> "x64"
    abiDir.contains("x86") -> "x86"
    else -> null
}

private fun parsePattern(hexPattern: String): Pair<ByteArray, ByteArray> {
    val tokens = hexPattern.split(Regex("\\s+")).filter { it.isNotEmpty() }
    val pattern = ByteArray(tokens.size)
    val mask = ByteArray(tokens.size)
    tokens.forEachIndexed { i, tok ->
        if (tok.contains('.') || tok.contains('?')) {
            pattern[i] = 0
            mask[i] = 0
        } else {
            pattern[i] = tok.toInt(16).toByte()
            mask[i] = 0xFF.toByte()
        }
    }
    return pattern to mask
}

private fun ByteArray.findAllPattern(pattern: ByteArray, mask: ByteArray): List<Int> {
    val out = ArrayList<Int>()
    if (pattern.isEmpty() || pattern.size > this.size) return out
    outer@ for (i in 0..(this.size - pattern.size)) {
        for (j in pattern.indices) {
            if (mask[j] == 0.toByte()) continue
            if (this[i + j] != pattern[j]) continue@outer
        }
        out.add(i)
    }
    return out
}

private fun retReturnFalse(arch: String): ByteArray = when (arch) {
    "arm64" -> byteArrayOf(
        0x00, 0x00, 0x80.toByte(), 0xD2.toByte(), // mov x0, #0
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte()   // ret
    )
    "arm" -> byteArrayOf(
        0x00, 0x20, // movs r0, #0
        0x70, 0x47  // bx lr
    )
    "x64", "x86" -> byteArrayOf(
        0x31, 0xC0.toByte(), // xor eax, eax
        0xC3.toByte()        // ret
    )
    else -> error("Arch tidak didukung: $arch")
}

private fun retReturnTrue(arch: String): ByteArray = when (arch) {
    "arm64" -> byteArrayOf(
        0x20, 0x00, 0x80.toByte(), 0xD2.toByte(), // mov x0, #1
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte()   // ret
    )
    "arm" -> byteArrayOf(
        0x01, 0x20, // movs r0, #1
        0x70, 0x47  // bx lr
    )
    "x64", "x86" -> byteArrayOf(
        0xB8.toByte(), 0x01, 0x00, 0x00, 0x00, // mov eax, 1
        0xC3.toByte()                           // ret
    )
    else -> error("Arch tidak didukung: $arch")
}

private fun findRetOffsetArm64(bytes: ByteArray, start: Int, limit: Int = 4096): Int {
    val ret = byteArrayOf(0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())
    val end = minOf(start + limit, bytes.size - ret.size)
    for (i in start..end) {
        if (bytes[i] == ret[0] && bytes[i + 1] == ret[1] && bytes[i + 2] == ret[2] && bytes[i + 3] == ret[3]) return i
    }
    return -1
}

private fun findRetOffsetX64(bytes: ByteArray, start: Int, limit: Int = 512): Int {
    val end = minOf(start + limit, bytes.size)
    for (i in start until end) if (bytes[i] == 0xC3.toByte()) return i
    return -1
}

private fun findRetOffsetArm(bytes: ByteArray, start: Int, limit: Int = 2048): Int {
    val end = minOf(start + limit, bytes.size - 1)
    for (i in start..end) if (bytes[i] == 0x70.toByte() && bytes[i + 1] == 0x47.toByte()) return i
    return -1
}

private fun applyPatchBeforeRet(bytes: ByteArray, retOff: Int, arch: String, patch: ByteArray): Boolean {
    return when (arch) {
        "arm64" -> {
            if (retOff < 4) return false
            System.arraycopy(patch.copyOfRange(0, 4), 0, bytes, retOff - 4, 4)
            true
        }
        "arm" -> {
            if (retOff < 2) return false
            System.arraycopy(patch.copyOfRange(0, 2), 0, bytes, retOff - 2, 2)
            true
        }
        "x64", "x86" -> {
            val body = patch.copyOfRange(0, patch.size - 1)
            if (retOff < body.size) return false
            System.arraycopy(body, 0, bytes, retOff - body.size, body.size)
            true
        }
        else -> false
    }
}

private fun processAbi(libFile: File, arch: String): Boolean {
    if (!libFile.exists()) {
        println("[FlutterSslBypass] file tidak ada: ${libFile.absolutePath}")
        return false
    }
    println("[FlutterSslBypass] memproses ${libFile.absolutePath} arch=$arch size=${libFile.length()}")

    val bytes = libFile.readBytes()
    val patterns = ANDROID_PATTERNS[arch]
    if (patterns == null) {
        println("[FlutterSslBypass] tidak ada pattern untuk arch=$arch")
        return false
    }
    println("[FlutterSslBypass] jumlah pattern untuk $arch: ${patterns.size}")

    var hits = 0
    var modified = false

    for (p in patterns) {
        val (pat, mask) = parsePattern(p.hexPattern)
        val offsets = bytes.findAllPattern(pat, mask)
        if (offsets.isEmpty()) {
            println("[FlutterSslBypass] pattern tidak ditemukan (ret=${p.retVal})")
            continue
        }
        for (off in offsets) {
            val patch = if (p.retVal == 1) retReturnTrue(arch) else retReturnFalse(arch)
            if (off + patch.size > bytes.size) {
                println("[FlutterSslBypass] offset 0x${off.toString(16)} melebihi batas file")
                continue
            }
            // Timpa prolog fungsi dengan 'mov x0, #N; ret'
            System.arraycopy(patch, 0, bytes, off, patch.size)
            hits++
            modified = true
            println("[FlutterSslBypass] patch ret=${p.retVal} @ 0x${off.toString(16)}")
        }
    }

    if (modified) {
        libFile.writeBytes(bytes)
        println("[FlutterSslBypass] total $hits patch diterapkan ke ${libFile.absolutePath}")
    } else {
        println("[FlutterSslBypass] tidak ada patch diterapkan ke ${libFile.absolutePath} (arch=$arch)")
    }
    return modified
}

@Suppress("unused")
val flutterSslBypassPatch = rawResourcePatch(
    name = "Flutter SSL Bypass",
    description = "Patch libflutter.so untuk bypass SSL verification " +
        "(ssl_verify_peer_cert & session_verify_cert_chain). " +
        "Hanya aktif kalau APK mengandung libflutter.so.",
    default = false
) {
    execute {
    // 1) Temukan semua libflutter.so yang benar-benar ada di APK
    val allLibs = listApkEntries("lib/")
    println("[FlutterSslBypass] semua entry lib/: $allLibs")

    val flutterLibs = allLibs.filter { it.endsWith("/libflutter.so") }
    if (flutterLibs.isEmpty()) {
        println("[FlutterSslBypass] Tidak ada libflutter.so di APK. " +
            "Entry lib/ yang ada: $allLibs")
        return@execute
    }

    var patchedAny = false

    for (libPath in flutterLibs) {
        val abiDir = libPath.substringBeforeLast("/")
        val arch = normalizeArch(abiDir)
        if (arch == null) {
            println("[FlutterSslBypass] Arch tidak dikenali untuk $libPath, skip")
            continue
        }

        // 2) Stage file native library lewat resourceFile (bukan get)
        val libFile = try {
            resourceFile(libPath) // decode = false → raw bytes
        } catch (e: Exception) {
            println("[FlutterSslBypass] resourceFile($libPath) gagal: " +
                "${e::class.simpleName}: ${e.message}")
            continue
        }

        println("[FlutterSslBypass] resourceFile($libPath) → " +
            "${libFile.absolutePath} exists=${libFile.exists()} len=${libFile.length()}")

        if (!libFile.exists()) {
            println("[FlutterSslBypass] File masih belum ter-stage, skip $libPath")
            continue
        }

        if (processAbi(libFile, arch)) {
            patchedAny = true
        }
    }

    if (!patchedAny) {
        println("[FlutterSslBypass] Tidak ada libflutter.so yang dipatch. " +
            "Pastikan pattern cocok dengan versi Flutter di APK ini.")
    }
}
}