package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofRadioVersionPatch = bytecodePatch(
    name = "Spoof Radio Version",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofRadioVersion",
        title = "Radio version",
        default = "unknown",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "unknown").trim().ifEmpty { "unknown" }
        val patched = foldBuildGetRadioVersion(value)
        if (patched > 0) logger.info("Spoof Radio Version: replaced $patched call(s)")
        else logger.warning("Spoof Radio Version: no radio version reads found. No changes applied.")
    }
}
