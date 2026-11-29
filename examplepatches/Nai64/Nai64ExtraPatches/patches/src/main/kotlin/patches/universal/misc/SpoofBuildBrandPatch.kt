package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger

@Suppress("unused")
val spoofBuildBrandPatch = bytecodePatch(
    name = "Spoof Build Brand",
    default = false,
) {
    category("Spoof")
    val spoofValue by stringOption(
        key = "spoofBuildBrand",
        title = "Brand",
        default = "generic",
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val value = (spoofValue ?: "generic").trim().ifEmpty { "generic" }
        val patched = foldStaticStringField(
            "Landroid/os/Build;",
            mapOf("BRAND" to value),
        )
        if (patched > 0) logger.info("Spoof Build Brand: replaced $patched field read(s)")
        else logger.warning("Spoof Build Brand: no Build.BRAND reads found. No changes applied.")
    }
}
