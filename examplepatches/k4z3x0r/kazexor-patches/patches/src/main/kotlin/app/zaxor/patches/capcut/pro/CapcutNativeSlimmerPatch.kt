package app.zaxor.patches.capcut.pro

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import app.zaxor.patches.capcut.shared.CapCutConstants
import java.util.Locale

private val CRASH_REPORTER_LIBS = setOf(
    "libapplovin-native-crash-reporter.so",
)

private val SPEECH_ENGINE_LIBS = setOf(
    "libspeechengine.so",
    "libspeechepg.so",
    "libspeechsdk.so",
)

private val EMPTY_STUB_BYTES = byteArrayOf()

@Suppress("unused")
val capcutNativeSlimmerPatch = rawResourcePatch(
    name = "Remove Unused Native Libraries",
    description = "Zeroes unused companion native libraries; disabling speech engines breaks voice features.",
    default = false,
) {
    compatibleWith(CapCutConstants.COMPATIBILITY_CAPCUT)

    val trimSpeechEngines by booleanOption(
        key = "trimSpeechEngines",
        default = false,
        title = "Trim Speech Engines (Breaks Voice Features)",
        description = "WARNING: Stripping speech recognition and synthesis engines (libspeechengine.so, libspeechepg.so, libspeechsdk.so) breaks voice effects, text-to-speech, and automatic captions.",
        required = false,
    )

    execute {
        val targetLibs = mutableSetOf<String>()
        targetLibs.addAll(CRASH_REPORTER_LIBS)
        if (trimSpeechEngines ?: false) {
            targetLibs.addAll(SPEECH_ENGINE_LIBS)
        }

        val candidateEntryNames = listApkEntries("lib/")
            .filter { !it.endsWith('/') }
            .filter { it.endsWith(".so", ignoreCase = true) }
            .filter { it.substringAfterLast('/').lowercase() in targetLibs }

        if (candidateEntryNames.isEmpty()) {
            println("[CapCut Native Slimmer] No candidate native libraries found in lib/ - skipping.")
            return@execute
        }

        var savedBytes = 0L
        val strippedLibs = mutableListOf<String>()

        for (entryName in candidateEntryNames) {
            val file = get(entryName)
            val originalSize = file.length()
            if (originalSize > 0) {
                file.writeBytes(EMPTY_STUB_BYTES)
                savedBytes += originalSize
                strippedLibs.add(entryName)
            }
        }

        if (strippedLibs.isEmpty()) {
            println("[CapCut Native Slimmer] Target native libraries were already zeroed.")
            return@execute
        }

        val totalSavedMb = String.format(Locale.US, "%.2f", savedBytes.toDouble() / (1024 * 1024))
        println("[CapCut Native Slimmer] Stripped ${strippedLibs.size} companion native libraries (${strippedLibs.joinToString(", ")}) -> Saved $totalSavedMb MB")
    }
}


