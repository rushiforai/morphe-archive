package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablepackageinstallabortPatch = bytecodePatch(
    name = "Disable Package Install Abort",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/pm/PackageInstaller;",
            setOf("abort"),
        )
        if (patched > 0) logger.info("Disable Package Install Abort: neutralized $patched call(s)")
        else logger.warning("Disable Package Install Abort: no matching calls found. No changes applied.")
    }
}
