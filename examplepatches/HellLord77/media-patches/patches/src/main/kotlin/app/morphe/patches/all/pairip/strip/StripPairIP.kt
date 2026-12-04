package app.morphe.patches.all.pairip.strip

import app.morphe.patcher.patch.patch

@Suppress("unused")
fun stripPairIP() =
    patch(
        name = "Strip PairIP checks",
        description = "Strips Play Integrity API (pairip) client-side checks.",
        default = false,
    ) {
        execute {
            throw NotImplementedError()
        }
    }
