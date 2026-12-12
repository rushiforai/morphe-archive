package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablepackageuninstallPatch = bytecodePatch(
    name = "Disable Package Uninstall",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/pm/PackageInstaller;",
            setOf("uninstall"),
        )
        if (patched > 0) logger.info("Disable Package Uninstall: neutralized $patched call(s)")
        else logger.warning("Disable Package Uninstall: no matching calls found. No changes applied.")
    }
}
