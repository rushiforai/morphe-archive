package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockDatadogPatch = bytecodePatch(
    name = "Block Datadog APM",
    description = "Neutralizes performance monitoring calls so traces never upload.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/datadog" to "Datadog"),
            setOf(
    "withApplicationToken", "startup", "start", "init", "initialize", "register", "setup",
    "recordMetric", "recordCustomMetric", "recordHandledException", "recordBreadcrumb",
    "noticeHttpTransaction", "noticeNetworkFailure", "applyUserPrivacyOptions",
),
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Datadog: neutralized $count method(s)")
        else logger.warning("Block Datadog: no matching SDK methods found. No changes applied.")
    }
}
