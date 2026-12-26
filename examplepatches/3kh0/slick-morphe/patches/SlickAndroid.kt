package slick.android

import app.morphe.patcher.patch.bytecodePatch

internal val slickFeatures =
    listOf(
        silentTyping,
        customFont,
        appearance,
        pronouns,
        localTime,
        nicknames,
        copyMessage,
        copyReacted,
        characterCounter,
        clearUrls,
        messageLogger,
        lastSeen,
        whoReacted,
        anonymousUploads,
        cacheCleaner,
        featureFlags,
        blankEmoji,
        noiseSuppression,
        blockTelemetry,
    )

val slickAndroid =
    bytecodePatch(
        name = "Slick Android",
        description = "All Slick features, including telemetry blocking. Select this alone. Use only one Slick source.",
        default = true,
    ) {
        compatibleWith(SLACK)
        dependsOn(
            selectionGuard(),
            *slickFeatures.flatMap { it.dependencies - expertSelection }.toTypedArray(),
        )
    }
