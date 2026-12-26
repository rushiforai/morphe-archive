package app.morphe.patches.youtube.settings

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Base64

internal const val PATCHLAB_PREFS_DESCRIPTOR = "Lapp/patchlab/settings/PatchLabPrefs;"
internal const val PATCHLAB_MENU_DESCRIPTOR = "Lapp/patchlab/settings/PatchLabMenu;"
internal const val PATCHLAB_BOOTSTRAP_DESCRIPTOR = "Lapp/patchlab/settings/PatchLabBootstrap;"

private const val RESOURCE_PREFIX = "/app/morphe/patches/youtube"

private object YouTubeExtensionResourceAnchor

/**
 * Loads the compiled native Android DEX extension built from `extensions/youtube/android/src/main/java`
 * via `extensions/youtube/build_extensions.sh`. Contains PatchLabPrefs (100% legacy-compatible),
 * redesigned 15-category native PatchLabMenu, RYD engine, Performance Engine, Advanced Player,
 * Advanced Audio Engine, Smart Feed, AI Video Assistant, and Crash Diagnostics.
 */
internal fun patchLabSettingsDex(): InputStream {
    val raw = YouTubeExtensionResourceAnchor::class.java
        .getResourceAsStream("$RESOURCE_PREFIX/patchlab-youtube-ext.dex")
    if (raw != null) {
        val bytes = raw.use { it.readBytes() }
        check(bytes.isNotEmpty()) { "Bundled PatchLab YouTube extension DEX is empty" }
        return ByteArrayInputStream(bytes)
    }
    val b64 = YouTubeExtensionResourceAnchor::class.java
        .getResourceAsStream("$RESOURCE_PREFIX/patchlab-youtube-ext.dex.b64")
        ?: throw PatchException("Missing bundled PatchLab YouTube extension DEX resource")
    val decoded = Base64.getMimeDecoder().decode(b64.use { it.readBytes() })
    check(decoded.isNotEmpty()) { "Decoded PatchLab YouTube extension DEX is empty" }
    return ByteArrayInputStream(decoded)
}
