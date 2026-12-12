package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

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
val searchHistoryDownloadIconPatch = bytecodePatch(
    name = "Fix search history download icon flicker",
    description = "Keeps the downloaded icon stable for songs in Recently Searched.",
) {
    compatibleWith(
        Compatibility(
            name = checkNotNull(appleMusicCompatibility.name),
            packageName = checkNotNull(appleMusicCompatibility.packageName),
            apkFileType = appleMusicCompatibility.apkFileType,
            appIconColor = appleMusicCompatibility.appIconColor,
            targets = listOf(AppTarget(version = APPLE_MUSIC_710_BETA, versionCode = 1629)),
        ),
    )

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
