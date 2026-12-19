package app.dabrogost.patches.twitch.privacy

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private val ANALYTICS_VOID_METHODS = setOf(
    "start",
    "notifyEnterForeground",
    "notifyExitForeground",
    "notifyUxActive",
    "notifyUxInactive",
    "notifyViewEvent",
    "notifyHiddenEvent",
    "notifyDistributedContentViewEvent",
    "flushOfflineCache",
)

private val STREAMING_VOID_METHODS = setOf(
    "createPlaybackSession",
    "loopPlaybackSession",
    "setMetadata",
    "startFromAsset",
    "startFromDvrWindowOffset",
    "startFromPosition",
)

@Suppress("unused")
val disableComscorePatch = bytecodePatch(
    name = "Disable Comscore measurement",
    description = "Disables the Comscore audience and streaming analytics SDK and blocks Comscore measurement network beacons.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        enableGqlFilterFlag("isDisableComscoreEnabled")

        var patchedCount = 0

        // 1. Disable com.comscore.Analytics initialization, event notifications, and cache flushes.
        val analyticsClass = mutableClassDefByOrNull("Lcom/comscore/Analytics;")
            ?: throw PatchException("com.comscore.Analytics class not found")
        analyticsClass.methods
            .filter { m ->
                m.implementation != null &&
                    m.returnType == "V" &&
                    m.name in ANALYTICS_VOID_METHODS
            }
            .forEach { method ->
                replaceMethodBody(
                    targetClass = analyticsClass,
                    method = method,
                    localsCount = 0,
                    smaliBody = "return-void",
                )
                patchedCount++
            }

        // 2. Report Comscore configuration as disabled.
        val configClass = mutableClassDefByOrNull("Lcom/comscore/Configuration;")
        configClass?.methods
            ?.firstOrNull { it.implementation != null && it.name == "isEnabled" && it.returnType == "Z" }
            ?.let { method ->
                replaceMethodBody(
                    targetClass = configClass,
                    method = method,
                    localsCount = 1,
                    smaliBody = """
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                )
                patchedCount++
            }

        // 3. Disable com.comscore.streaming.StreamingAnalytics playback measurement events.
        val streamingClass = mutableClassDefByOrNull("Lcom/comscore/streaming/StreamingAnalytics;")
        streamingClass?.methods
            ?.filter { m ->
                m.implementation != null &&
                    m.returnType == "V" &&
                    !m.name.endsWith("Native") &&
                    (m.name in STREAMING_VOID_METHODS || m.name.startsWith("notify"))
            }
            ?.forEach { method ->
                replaceMethodBody(
                    targetClass = streamingClass,
                    method = method,
                    localsCount = 0,
                    smaliBody = "return-void",
                )
                patchedCount++
            }

        if (patchedCount == 0) {
            throw PatchException("Failed to patch any Comscore measurement methods")
        }
    }
}
