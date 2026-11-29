package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableviewanimationPatch = bytecodePatch(
    name = "Disable View Animation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/View;",
            setOf("startAnimation", "clearAnimation"),
        )
        if (patched > 0) logger.info("Disable View Animation: neutralized $patched call(s)")
        else logger.warning("Disable View Animation: no matching calls found. No changes applied.")
    }
}
