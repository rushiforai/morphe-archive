package app.names.patches.meteofrance.pairip

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.util.inputStreamFromBundledResource

internal val NativeLibsPatch = patch(
    name = "PairIP Native Libraries",
    description = "Replaces libpairipcore.so with a no-op stub.",
    default = false,
) {
    execute {
        val pairipLib = resourceFile("lib/arm64-v8a/libpairipcore.so")

        val stubStream = inputStreamFromBundledResource("pairip", "libpairipcore_stub.so")
            ?: throw IllegalStateException(
                "libpairipcore_stub.so not found. Place it at " +
                    "src/main/resources/pairip/libpairipcore_stub.so."
            )

        stubStream.use { input ->
            pairipLib.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
