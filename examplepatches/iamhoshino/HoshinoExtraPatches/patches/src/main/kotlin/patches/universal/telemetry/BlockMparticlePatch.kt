package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMparticlePatch = bytecodePatch(
    name = "Block mParticle Data Pipeline",
    description = "Neutralizes data pipeline calls so events never stream to warehouses.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/mparticle" to "mParticle"),
            setOf(
    "start", "init", "initializeSharedInstance", "register", "setup",
),
            setOf(
    "logEvent", "logScreenEvent", "logError", "logException", "logNetworkPerformance",
    "addEvent", "uploadEvents",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block mParticle: neutralized $count method(s)")
        else logger.warning("Block mParticle: no matching SDK methods found. No changes applied.")
    }
}
