package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableaccessibilityeventsendPatch = bytecodePatch(
    name = "Disable Accessibility Event Send",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/accessibility/AccessibilityManager;",
            setOf("sendAccessibilityEvent"),
        )
        if (patched > 0) logger.info("Disable Accessibility Event Send: neutralized $patched call(s)")
        else logger.warning("Disable Accessibility Event Send: no matching calls found. No changes applied.")
    }
}
