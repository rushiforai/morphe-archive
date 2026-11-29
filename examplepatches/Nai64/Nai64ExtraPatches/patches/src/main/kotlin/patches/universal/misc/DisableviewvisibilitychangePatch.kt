package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableviewvisibilitychangePatch = bytecodePatch(
    name = "Disable View Visibility Change",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/View;",
            setOf("setVisibility"),
        )
        if (patched > 0) logger.info("Disable View Visibility Change: neutralized $patched call(s)")
        else logger.warning("Disable View Visibility Change: no matching calls found. No changes applied.")
    }
}
