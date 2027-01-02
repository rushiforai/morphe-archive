package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext

internal val GIGAAM_NATIVE_LIBRARIES = listOf(
    "libc++_shared.so",
    "libggml.so",
    "libggml-base.so",
    "libggml-cpu.so",
    "libtranscribe.so",
    "libgboard_transcribe.so",
)

internal val TINYASR_NATIVE_LIBRARIES = listOf(
    "libgboard_tinyasr.so",
)

internal val BUILTIN_TTS_NATIVE_LIBRARIES = listOf(
    "libonnxruntime.so",
    "libsherpa-onnx-c-api.so",
    "libsherpa-onnx-cxx-api.so",
    "libsherpa-onnx-jni.so",
    "libsilero_ort_jni.so",
    "libespeak_jni.so",
)

internal enum class OfflineEngineSelection(
    val id: String,
    val libraries: List<String>,
    val hasGigaAm: Boolean,
    val hasTinyAsr: Boolean,
) {
    ALL(
        id = "all",
        libraries = GIGAAM_NATIVE_LIBRARIES + TINYASR_NATIVE_LIBRARIES + BUILTIN_TTS_NATIVE_LIBRARIES,
        hasGigaAm = true,
        hasTinyAsr = true,
    ),
    GIGAAM(
        id = "gigaam",
        libraries = GIGAAM_NATIVE_LIBRARIES + BUILTIN_TTS_NATIVE_LIBRARIES,
        hasGigaAm = true,
        hasTinyAsr = false,
    ),
    TINYASR(
        id = "tinyasr",
        libraries = TINYASR_NATIVE_LIBRARIES + BUILTIN_TTS_NATIVE_LIBRARIES,
        hasGigaAm = false,
        hasTinyAsr = true,
    ),
    NONE(
        id = "none",
        libraries = emptyList(),
        hasGigaAm = false,
        hasTinyAsr = false,
    );

    companion object {
        fun fromOptionOrNull(raw: String?): OfflineEngineSelection? {
            val normalized = raw?.trim()?.lowercase() ?: return null
            return entries.firstOrNull { it.id == normalized }
        }
    }
}

internal fun applyVoiceNativeLibs(
    context: ResourcePatchContext,
    selection: OfflineEngineSelection,
) = with(context) {
    if (selection.libraries.isNotEmpty()) {
        val cl = VoiceConstants::class.java.classLoader
        selection.libraries.forEach { name ->
            val bytes = cl.getResourceAsStream("voice/lib/arm64-v8a/$name")
                ?.use { it.readBytes() }
                ?: error("GboardVoice native library voice/lib/arm64-v8a/$name not found")
            this["lib/arm64-v8a/$name"].writeBytes(bytes)
        }
        document("AndroidManifest.xml").use { document ->
            val application = document.documentElement.childElements("application").firstOrNull()
                ?: error("Could not find application element in AndroidManifest.xml")
            application.setAndroidAttribute("extractNativeLibs", "true")
        }
    }
    if (selection.hasGigaAm) {
        applyFeatureMarker(this, VoiceConstants.FEATURE_ENGINE_GIGAAM)
    }
    if (selection.hasTinyAsr) {
        applyFeatureMarker(this, VoiceConstants.FEATURE_ENGINE_TINYASR)
    }
}
