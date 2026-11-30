/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.dopaminetv

import app.fakh.patches.dopaminetv.shared.Constants.COMPATIBILITY_DOPAMINETV
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.rawResourcePatch

/**
 * `ua3.b` (kept name, singleton `ua3.a`) is the app's Java anti-tamper scan: it checks its signing
 * certificate against hardcoded digests and reports a patched build as repackaged, alongside
 * Frida, debugger, proxy, packet-sniffer, VPN and emulator probes. A non-null result shows
 * "SecurityWarningScreen" and aborts playlist sync with "Keamanan: ...".
 *
 * `libdopamine_core.so` runs a second native integrity check before returning the default server
 * URL, init/sync paths, and HMAC/AES signing keys: when the APK signature fails,
 * `nativeDefaultServerUrl` falls back to `http://127.0.0.1/api/v1/channels` ("Server Tidak
 * Terjangkau") and the signing key is XOR-corrupted. Both checks are stubbed to report a valid
 * build.
 */
private val integrityFingerprint = Fingerprint(
    definingClass = "Lua3;",
    name = "b",
    strings = listOf("Integritas aplikasi tidak valid (Terdeteksi Repackaging atau Modifikasi APK)."),
)

private val exposureFingerprint = Fingerprint(
    strings = listOf("development_settings_enabled", "adb_enabled", "adb_wifi_enabled"),
)

private data class NativeTarget(
    val path: String,
    val prologue: ByteArray,
    val returnTrue: ByteArray,
)

private val NATIVE_TARGETS = listOf(
    NativeTarget(
        path = "lib/arm64-v8a/libdopamine_core.so",
        prologue = hex("fd7bbaa9fc6f01a9fa6702a9f85f03a9f65704a9f44f05a9fd030091ff030ad159d03bd5281740f9a8831ff8211800b4"),
        // mov w0, #1; ret
        returnTrue = hex("20008052c0035fd6"),
    ),
    NativeTarget(
        path = "lib/armeabi-v7a/libdopamine_core.so",
        prologue = hex("f0b503af2de9000fadf5157d8146dff888080029784400680068949000f03781"),
        // movs r0, #1; bx lr (Thumb-2)
        returnTrue = hex("01207047"),
    ),
)

private fun hex(s: String): ByteArray = ByteArray(s.length / 2) { i ->
    s.substring(i * 2, i * 2 + 2).toInt(16).toByte()
}

private fun findUnique(haystack: ByteArray, needle: ByteArray): Int {
    var found = -1
    val limit = haystack.size - needle.size
    outer@ for (i in 0..limit) {
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) continue@outer
        }
        if (found != -1) return -2
        found = i
    }
    return found
}

private val nativeIntegrityCheckPatch = rawResourcePatch {
    execute {
        var patched = 0
        for (target in NATIVE_TARGETS) {
            val file = get(target.path)
            if (!file.exists()) continue
            val bytes = file.readBytes()
            val offset = findUnique(bytes, target.prologue)
            if (offset < 0) {
                throw PatchException("DopamineTV: native integrity check not found in ${target.path} (code=$offset).")
            }
            target.returnTrue.copyInto(bytes, destinationOffset = offset)
            file.writeBytes(bytes)
            patched++
        }
        if (patched == 0) {
            throw PatchException("DopamineTV: libdopamine_core.so not found in APK.")
        }
    }
}

@Suppress("unused")
val disableIntegrityCheckPatch = patch(
    name = "Disable integrity check",
    description = "Skips the app's anti-tamper scan (signing certificate, Frida, debugger, proxy, " +
        "packet sniffer, VPN and emulator probes), so a patched build opens normally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOPAMINETV)
    category("Privacy")
    dependsOn(nativeIntegrityCheckPatch)

    execute {
        integrityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        exposureFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """,
        )
    }
}
