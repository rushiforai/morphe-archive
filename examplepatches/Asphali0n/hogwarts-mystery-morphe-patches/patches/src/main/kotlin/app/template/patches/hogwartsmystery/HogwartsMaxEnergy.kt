package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val maximumHogwartsEnergy = hogwartsPatch(
    name = "Maximum energy",
    description = "Experimental. Sets the maximum energy to a number you choose, from 1 with no upper limit. Energy already owned above it is kept.",
) {
    val maximum = intOption(
        key = "maximum",
        default = 100,
        values = mapOf("No limit" to Int.MAX_VALUE),
        title = "Maximum energy",
        description = "Whole number from 1. \"No limit\" is 2147483647, the largest number this option can hold.",
        required = true,
    ) { it != null && it >= 1 }

    execute {
        // The added code ends with the maximum, a little-endian integer.
        val maximumBytes = "%08x".format(Integer.reverseBytes(maximum.value!!))

        // EnergyPool::calculateNewMax is the only routine that computes the maximum. native/max_energy.S replaces
        // its start and stores the chosen number instead of the base maximum plus bonuses.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(
                    0x02a9e65c,
                    "ff4303d1e83b00fdfd7b08a9fa6709a9f85f0aa9f6570ba9f44f0ca9fd03029155d03bd514a00491" +
                        "f30300aaa81640f9",
                    "f37bbfa9f30300aa87807494e903002a29050091c80000182a0108ca682a04a9692a00f9f37bc1a8" +
                        "c0035fd6" +
                        maximumBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(
                    0x029db860,
                    "554889e54157415641554154534881ec880000004889fb64488b042528000000488945d0488b4720" +
                        "48894750",
                    "534889fbe8b772f10189c048ffc08b0d14000000488943504831c848894b40488943485bc3cccccc" +
                        maximumBytes,
                ),
            ),
        )
    }
}
