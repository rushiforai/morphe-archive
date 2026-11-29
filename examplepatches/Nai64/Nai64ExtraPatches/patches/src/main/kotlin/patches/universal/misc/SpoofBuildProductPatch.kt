package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildProductPatch = bytecodePatch(
    name = "Spoof Build Product",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildProduct",
        title = "Product",
        default = "generic",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "generic").trim().ifEmpty { "generic" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("PRODUCT" to value),
        )
        if (patched > 0) logger.info("Spoof Build Product: replaced $patched field read(s)")
        else logger.warning("Spoof Build Product: no Build.PRODUCT reads found. No changes applied.")
    }
}
