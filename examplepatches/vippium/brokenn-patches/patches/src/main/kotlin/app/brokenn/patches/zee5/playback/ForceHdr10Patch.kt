package app.brokenn.patches.zee5.playback

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.returnBoxed
import app.brokenn.patches.zee5.shared.returnList
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

// Dolby device blacklist removal + forced HDR dynamic range list.
@Suppress("unused")
val forceHdr10Patch = bytecodePatch(
    name = "Force HDR10",
    description = "Enables HDR10, HDR10+ and Dolby Vision playback on compatible devices.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        listOf(
            Fingerprint(
                definingClass = "Lcom/zee5/usecase/playerConfig/j;",
                name = "isBlackListedDolbyDevice",
                parameters = listOf("Lkotlin/coroutines/Continuation;"),
                returnType = "Ljava/lang/Object;",
            ),
            Fingerprint(
                definingClass = "Lcom/zee5/usecase/playerConfig/j;",
                name = "isBlackListedDolbyVisionDevice",
                parameters = listOf("Lkotlin/coroutines/Continuation;"),
                returnType = "Ljava/lang/Object;",
            ),
        ).forEach { it.returnBoxed(false) }

        Fingerprint(
            definingClass = "Lcom/zee5/player/utils/h;",
            name = "getDynamicRanges",
            parameters = listOf("Lkotlin/coroutines/Continuation;"),
            returnType = "Ljava/lang/Object;",
        ).returnList("SDR", "HDR", "HLG", "HDR10+", "DolbyVision")
    }
}
