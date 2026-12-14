package app.morphe.patches.youtubetv.core

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Base64

private const val RESOURCE_PREFIX = "/app/morphe/patches/youtubetv"

internal const val TV_RUNTIME_DESCRIPTOR = "Lapp/patchlab/youtubetv/PatchLabTvRuntime;"
internal const val TV_PREFS_DESCRIPTOR = "Lapp/patchlab/youtubetv/PatchLabTvPrefs;"

private object YouTubeTvResourceAnchor

internal fun youTubeTvExtensionDex(): InputStream {
    val raw = YouTubeTvResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/patchlab-youtubetv-ext.dex")
    if (raw != null) {
        val bytes = raw.use { it.readBytes() }
        check(bytes.isNotEmpty()) { "Bundled PatchLab YouTube TV extension DEX is empty" }
        return ByteArrayInputStream(bytes)
    }
    val b64 = YouTubeTvResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/patchlab-youtubetv-ext.dex.b64")
        ?: throw PatchException("Missing bundled PatchLab YouTube TV extension DEX resource")
    val decoded = Base64.getMimeDecoder().decode(b64.use { it.readBytes() })
    check(decoded.isNotEmpty()) { "Decoded PatchLab YouTube TV extension DEX is empty" }
    return ByteArrayInputStream(decoded)
}
