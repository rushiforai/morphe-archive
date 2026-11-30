package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMixpanelPatch = bytecodePatch(
    name = "Block Mixpanel Analytics",
    description = "Neutralizes analytics calls so usage events never reach the vendor.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        if (safeEarlyReturnFingerprint(MixpanelTrackFingerprint)) count++
        if (count > 0) logger.info("Block Mixpanel: neutralized $count method(s)")
        else logger.warning("Block Mixpanel: no matching methods found. No changes applied.")
    }
}
