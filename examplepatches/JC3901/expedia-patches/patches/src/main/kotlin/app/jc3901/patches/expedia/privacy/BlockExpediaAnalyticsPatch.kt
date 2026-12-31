package app.jc3901.patches.expedia.privacy

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.methodsOf
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val KEY = "block_expedia_analytics"

@Suppress("unused")
val blockExpediaAnalyticsPatch = bytecodePatch(
    name = "Block Expedia analytics",
    description = "Stops Expedia's own analytics: the clickstream events the app sends to Expedia for every " +
            "screen, search, tap and listing you see, and its remote logs. Block tracking covers the third-party " +
            "trackers; this covers Expedia's own. Can be switched off in Patch settings.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting(KEY)

        // Every clickstream event the app records goes through this publisher, which caches
        // and uploads it. Drop each event before it is cached. The single-event overloads pass
        // their event on to the list overloads, so those two catch everything.
        methodsOf("Lcom/eg/clickstream/CachedEventPublisher;", "publish")
            .filter { it.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;" }
            .also { if (it.size != 2) throw PatchException("Expected two list publish methods, found ${it.size}") }
            .forEach { it.returnEarlyIfOn(KEY) }

        // The remote logger (expedia.com/m/api/v1/logs): every log call ends in its manager's
        // ingestLog, which stores the log for upload.
        methodsOf("Lcom/expedia/android/foundation/remotelogger/internal/RemoteLoggerManager;", "ingestLog")
            .forEach { it.returnEarlyIfOn(KEY) }
    }
}
