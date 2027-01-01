package app.voidhack.patches.applemusic.fixes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusic710Compatibility
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch

private object SearchHistorySongEquals : Fingerprint(
    definingClass = "Lcom/apple/android/music/mediaapi/models/Song;",
    name = "equals",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/apple/android/music/mediaapi/models/MediaEntity;",
            name = "getPersistentId",
            returnType = "Ljava/lang/Long;",
        ),
    ),
)

@Suppress("unused")
val searchHistoryDownloadIconPatch = appleMusicBytecodePatch(
    name = "Fix search history download icon flicker",
    description = "Keeps the downloaded icon stable for songs in Recently Searched.",
) {
    category("Fixes")

    compatibleWith(appleMusic710Compatibility)

    execute {
        val equals = SearchHistorySongEquals.method
        // Compose rebinds the search row if a song without a library ID compares unequal to itself.
        equals.addInstructionsWithLabels(
            0,
            """
                if-ne p0, p1, :compare_metadata
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("compare_metadata", equals.getInstruction(0)),
        )
    }
}
