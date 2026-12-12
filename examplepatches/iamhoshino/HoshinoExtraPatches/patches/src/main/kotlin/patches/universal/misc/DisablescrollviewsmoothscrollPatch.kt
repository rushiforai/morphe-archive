package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablescrollviewsmoothscrollPatch = bytecodePatch(
    name = "Disable Scroll View Smooth Scroll",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/widget/ScrollView;",
            setOf("smoothScrollTo", "fullScroll"),
        )
        if (patched > 0) logger.info("Disable Scroll View Smooth Scroll: neutralized $patched call(s)")
        else logger.warning("Disable Scroll View Smooth Scroll: no matching calls found. No changes applied.")
    }
}
