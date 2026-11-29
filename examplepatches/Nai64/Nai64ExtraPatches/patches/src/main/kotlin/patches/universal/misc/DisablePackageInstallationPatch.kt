package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablePackageInstallationPatch = bytecodePatch(
    name = "Disable Package Installation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/pm/PackageInstaller;",
            setOf("install"),
        )
        if (patched > 0) logger.info("Disable Package Installation: neutralized $patched call(s)")
        else logger.warning("Disable Package Installation: no matching calls found. No changes applied.")
    }
}
