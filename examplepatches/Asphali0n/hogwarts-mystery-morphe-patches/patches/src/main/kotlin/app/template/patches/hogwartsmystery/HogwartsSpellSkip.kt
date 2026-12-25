package app.template.patches.hogwartsmystery

@Suppress("unused")
val immediateHogwartsSpellSkip = hogwartsPatch(
    name = "Immediate spell skip",
    description = "Experimental. Shows the game's skip button as soon as a spell has to be traced, without the usual wait. Skipping counts as a successful trace.",
) {
    execute {
        editPotterLibraries(immediateSpellSkip)
    }
}

// One call of GestureCheckVC::onPreEventsFinished is redirected to code compiled from native/spell_skip.c,
// which shows the button once the tracing area exists. The timer that used to show it no longer does.
// The code takes the place of duDebugDrawTileCacheLayerRegions, a debug routine nothing refers to.
internal val immediateSpellSkip = PotterEdits(
    arm64 = listOf(
        PotterEdit(0x02cdd9b0, "60276c94", "24bd6794"),
        PotterEdit(0x02ce4658, "520c6c14", "c0035fd6"),
        PotterEdit(
            0x046cce40,
            "ff0303d1ee1300fded33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9" +
                "f44f0ba9fd830191360040f9f30301aaf40300aae11f8052",
            "fe57bea948ac40f9f44f01a9f30302aaf40301aaf50300aa880000b4e00313aa21008052933a9897" +
                "e10314aae20313aae00315aaf44f41a9fe57c2a82d6a0414",
        ),
    ),
    x64 = listOf(
        PotterEdit(0x02c4a3f1, "e87a15cd01", "e82ae4ba01"),
        PotterEdit(0x02c51739, "e9", "c3"),
        PotterEdit(
            0x047f8820,
            "554889e54157415641554154534883ec58f30f114dc8f30f1145d44989f54989fe488b1e0fb64330" +
                "488945b8440fb663318b7b10ffc7beff",
            "41574156534889d34989f64989ff4883ba5801000000740d4889dfbe01000000e8cbf944fe4c89ff" +
                "4c89f64889da5b415e415fe918311200",
        ),
    ),
)
