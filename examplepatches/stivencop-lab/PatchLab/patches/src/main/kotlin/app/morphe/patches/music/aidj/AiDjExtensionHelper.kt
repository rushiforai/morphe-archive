package app.morphe.patches.music.aidj

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Base64

private const val RESOURCE_PREFIX = "/app/morphe/patches/music/aidj"

internal const val DJ_CORE_DESCRIPTOR = "Lapp/patchlab/music/aidj/DjCore;"
internal const val DJ_UI_DESCRIPTOR = "Lapp/patchlab/music/aidj/DjUiController;"
internal const val DJ_SETTINGS_DIALOG_DESCRIPTOR = "Lapp/patchlab/music/aidj/DjSettingsDialog;"

private object AiDjResourceAnchor

internal fun aiDjExtensionDex(): InputStream {
    val raw = AiDjResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/patchlab-aidj-ext.dex")
    if (raw != null) {
        val bytes = raw.use { it.readBytes() }
        check(bytes.isNotEmpty()) { "Bundled PatchLab AI DJ extension DEX is empty" }
        return ByteArrayInputStream(bytes)
    }
    val b64 = AiDjResourceAnchor::class.java.getResourceAsStream("$RESOURCE_PREFIX/patchlab-aidj-ext.dex.b64")
        ?: throw PatchException("Missing bundled PatchLab AI DJ extension DEX resource")
    val decoded = Base64.getMimeDecoder().decode(b64.use { it.readBytes() })
    check(decoded.isNotEmpty()) { "Decoded PatchLab AI DJ extension DEX is empty" }
    return ByteArrayInputStream(decoded)
}
