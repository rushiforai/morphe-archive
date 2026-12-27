package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch

private val NATIVE_LIBRARIES = listOf(
    "libc++_shared.so",
    "libggml.so",
    "libggml-base.so",
    "libggml-cpu.so",
    "libtranscribe.so",
    "libgboard_transcribe.so",
)

internal val voiceNativeLibsPatch = resourcePatch(
    description = "Bundle stripped arm64-v8a transcribe.cpp native libraries for GigaAM-Dev.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize { copyVoiceNativeLibs(this) }
}

private fun copyVoiceNativeLibs(context: ResourcePatchContext) = with(context) {
    val cl = object {}.javaClass.classLoader
    NATIVE_LIBRARIES.forEach { name ->
        val bytes = cl.getResourceAsStream("voice/lib/arm64-v8a/$name")
            ?.use { it.readBytes() }
            ?: error("GboardVoice native library voice/lib/arm64-v8a/$name not found")
        this["lib/arm64-v8a/$name"].writeBytes(bytes)
    }
}