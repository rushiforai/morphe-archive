package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableActivityStartPatch = bytecodePatch(
    name = "Disable Activity Start",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/content/Context;",
            setOf("startActivity", "startActivityForResult"),
        )
        if (patched > 0) logger.info("Disable Activity Start: neutralized $patched call(s)")
        else logger.warning("Disable Activity Start: no matching calls found. No changes applied.")
    }
}
