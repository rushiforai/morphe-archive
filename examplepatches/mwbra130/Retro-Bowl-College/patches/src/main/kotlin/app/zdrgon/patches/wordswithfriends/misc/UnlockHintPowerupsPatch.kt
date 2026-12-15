package app.zdrgon.patches.wordswithfriends.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.wordswithfriends.shared.Constants.COMPATIBILITY_WORDS_WITH_FRIENDS

private class Gate(val label: String, val signature: ByteArray)

private val RETURN_TRUE = byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

private val GATES = listOf(
        Gate(
            "HindSightManager.get_isTimedHindsightActiveForCurrentGame",
            byteArrayOf(
            0xFE.toByte(), 0x4F, 0xBF.toByte(), 0xA9.toByte(), 0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(),
            0x00, 0x44, 0x40, 0xF9.toByte(), 0x60, 0x03, 0x00, 0xB4.toByte(),
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), 0xAE.toByte(), 0xD9.toByte(), 0x08, 0x94.toByte(),
            0x60, 0x02, 0x00, 0x37, 0xE0.toByte(), 0x03, 0x13, 0xAA.toByte(),
            ),
        ),
        Gate(
            "HindSightManager.get_isTimedHindsightActive",
            byteArrayOf(
            0xFE.toByte(), 0x4F, 0xBF.toByte(), 0xA9.toByte(), 0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(),
            0x00, 0x44, 0x40, 0xF9.toByte(), 0x00, 0x03, 0x00, 0xB4.toByte(),
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), 0x48, 0xD9.toByte(), 0x08, 0x94.toByte(),
            0x60, 0x00, 0x00, 0x36, 0xE0.toByte(), 0x03, 0x1F, 0x2A,
            ),
        ),
        Gate(
            "WordRadarManager.get_isTimedWordRadarActiveForCurrentGame",
            byteArrayOf(
            0xFE.toByte(), 0x4F, 0xBF.toByte(), 0xA9.toByte(), 0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(),
            0x00, 0x48, 0x40, 0xF9.toByte(), 0x40, 0x02, 0x00, 0xB4.toByte(),
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), 0x3F, 0xDC.toByte(), 0x07, 0x94.toByte(),
            0x40, 0x01, 0x00, 0x37, 0xE0.toByte(), 0x03, 0x13, 0xAA.toByte(),
            ),
        ),
        Gate(
            "WordRadarManager.get_isTimedWordRadarActive",
            byteArrayOf(
            0xFE.toByte(), 0x4F, 0xBF.toByte(), 0xA9.toByte(), 0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(),
            0x00, 0x48, 0x40, 0xF9.toByte(), 0xE0.toByte(), 0x01, 0x00, 0xB4.toByte(),
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), 0x20, 0xDB.toByte(), 0x07, 0x94.toByte(),
            0x60, 0x00, 0x00, 0x36, 0xE0.toByte(), 0x03, 0x1F, 0x2A,
            ),
        ),
        Gate(
            "WordClueManager.get_isTimedWordClueActive",
            byteArrayOf(
            0xFE.toByte(), 0x4F, 0xBF.toByte(), 0xA9.toByte(), 0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(),
            0x00, 0x54, 0x40, 0xF9.toByte(), 0xC0.toByte(), 0x02, 0x00, 0xB4.toByte(),
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), 0xD8.toByte(), 0x1D, 0x08, 0x94.toByte(),
            0x60, 0x00, 0x00, 0x36, 0xE0.toByte(), 0x03, 0x1F, 0x2A,
            ),
        ),
        Gate(
            "WordDiceWordClueManager.get_isTimedWordClueActive",
            byteArrayOf(
            0xFE.toByte(), 0x4F, 0xBF.toByte(), 0xA9.toByte(), 0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(),
            0xDA.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x97.toByte(), 0x20, 0x03, 0x00, 0xB4.toByte(),
            0x68, 0x3A, 0x40, 0xF9.toByte(), 0x08, 0x03, 0x00, 0xB4.toByte(),
            0x08, 0x31, 0x40, 0xF9.toByte(), 0xC8.toByte(), 0x02, 0x00, 0xB4.toByte(),
            ),
        ),
)

@Suppress("unused")
val unlockHintPowerupsPatch = rawResourcePatch(
    name = "Unlock hint power-ups",
    description = "Word Clue hints, Word Radar (heat map) and Hindsight always act as if " +
        "their timed versions are active, so the aids can be used without owning them. " +
        "Does not grant coins, store items, Swap+ or any other power-up, and does not " +
        "change your account inventory. Words With Friends 2 64.00.02 only.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WORDS_WITH_FRIENDS)

    execute {
        val soFile = get("lib/arm64-v8a/libil2cpp.so", true)
        val bytes = soFile.readBytes()

        fun findAll(pattern: ByteArray): List<Int> {
            val hits = mutableListOf<Int>()
            var i = 0
            while (i <= bytes.size - pattern.size) {
                var match = true
                var j = 0
                while (j < pattern.size) {
                    if (bytes[i + j] != pattern[j]) {
                        match = false
                        break
                    }
                    j++
                }
                if (match) hits.add(i)
                i++
            }
            return hits
        }

        val sites = GATES.map { gate ->
            val hits = findAll(gate.signature)
            if (hits.size != 1) {
                throw PatchException(
                    "Unlock hint power-ups: expected 1 match for ${gate.label} " +
                        "in lib/arm64-v8a/libil2cpp.so, found ${hits.size}. " +
                        "This patch only supports Words With Friends 2 64.00.02. Aborting safely."
                )
            }
            gate.label to hits[0]
        }

        for ((label, offset) in sites) {
            RETURN_TRUE.copyInto(bytes, offset)
            println("Unlock hint power-ups: pinned $label at libil2cpp.so offset $offset")
        }

        soFile.writeBytes(bytes)
    }
}
