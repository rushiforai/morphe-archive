package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockFirebaseAnalyticsPatch = bytecodePatch(
    name = "Block Firebase Analytics Events",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(FirebaseInitializeFingerprint)) count++
        if (safeEarlyReturnFingerprint(FirebaseAnalyticsLogEventFingerprint)) count++
        if (safeEarlyReturnFingerprint(FirebaseCrashlyticsInitFingerprint)) count++
        if (count > 0) logger.info("Block Firebase Analytics: neutralized $count method(s)")
        else logger.warning("Block Firebase Analytics: no matching methods found. No changes applied.")
    }
}
