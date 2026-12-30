package dev.nuril.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val WEBRTC_LIBRARY = "libjingle_peerconnection_so.so"

private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

private class NativePatch(
    val abi: String,
    val offset: Int,
    val expected: ByteArray,
    val replacement: ByteArray,
)

private val NATIVE_PATCHES = listOf(
    // arm64-v8a: UpdateNetworksContinually() calls UpdateNetworksOnce() (BL 0x53cfd8).
    // Replace the call with NOP so WebRTC stops polling getifaddrs every 2 seconds.
    NativePatch(
        abi = "arm64-v8a",
        offset = 0x53e2cc,
        expected = bytes(0x43, 0xfb, 0xff, 0x97),
        replacement = bytes(0x1f, 0x20, 0x03, 0xd5),
    ),
    // armeabi-v7a: the same BL UpdateNetworksOnce() call at 0x2fa9de, replaced with 2x NOP.
    NativePatch(
        abi = "armeabi-v7a",
        offset = 0x2fa9de,
        expected = bytes(0xff, 0xf7, 0x6f, 0xfb),
        replacement = bytes(0x00, 0xbf, 0x00, 0xbf),
    ),
)

private val COMPATIBILITY_PC_REMOTE_NETWORK = Compatibility(
    name = "PC Remote",
    packageName = "com.monect.portable",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1565C0,
    targets = listOf(
        AppTarget(version = "9.1.5"),
    ),
)

@Suppress("unused")
val fixNetworkStallPatch = patch(
    name = "Fix Remote Desktop network stalls",
    description = "Stops WebRTC's periodic 2-second network interface polling in " +
        "libjingle_peerconnection_so.so. On some Qualcomm devices getifaddrs blocks while " +
        "cnd holds rtnl_mutex, freezing Remote Desktop video for 1-2 seconds every few seconds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PC_REMOTE_NETWORK)

    execute {
        val entries = listApkEntries("lib/")
            .filter { it.endsWith("/$WEBRTC_LIBRARY") }
            .toSet()
        if (entries.isEmpty()) {
            throw PatchException(
                "No $WEBRTC_LIBRARY found in the APK; patch a merged APK that includes native libraries"
            )
        }

        var patched = 0
        for (nativePatch in NATIVE_PATCHES) {
            val entry = "lib/${nativePatch.abi}/$WEBRTC_LIBRARY"
            if (entry !in entries) continue

            val file = resourceFile(entry)
            val data = file.readBytes()
            val end = nativePatch.offset + nativePatch.expected.size
            if (data.size < end ||
                !data.copyOfRange(nativePatch.offset, end).contentEquals(nativePatch.expected)
            ) {
                throw PatchException("Unexpected $entry; the app may have changed")
            }

            nativePatch.replacement.copyInto(data, nativePatch.offset)
            file.writeBytes(data)
            patched++
        }

        if (patched == 0) {
            throw PatchException(
                "No supported $WEBRTC_LIBRARY architecture found; expected arm64-v8a or armeabi-v7a"
            )
        }
    }
}
