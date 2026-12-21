package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.resourcePatch
import java.io.File

private val IOS_SOUND_FILES = listOf(
    "iOS/key.mp3",
    "iOS/back.mp3",
    "iOS/function.mp3",
)

@Suppress("unused")
val gboardIosSoundsPatch = resourcePatch(
    name = "iOS Keyboard Sounds",
    description = "Bundles the iOS keyboard sound pack (key, backspace, function) directly into Custom Key Sounds.",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)

    execute {
        val cl = VoiceConstants::class.java.classLoader
        for (relPath in IOS_SOUND_FILES) {
            val resPath = "iossounds/$relPath"
            val stream = cl.getResourceAsStream(resPath)
                ?: error("Missing bundled iOS sound resource: $resPath")
            val dest = File(get("assets"), "gboard_custom_key_sounds/$relPath")
            dest.parentFile?.mkdirs()
            stream.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}
