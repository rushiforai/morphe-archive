package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableClipboardReadPatch = bytecodePatch(
    name = "Disable Clipboard Read",
    default = false,
) {
    category("Force")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = foldObjectGetterToNull(
            "Landroid/content/ClipboardManager;",
            setOf("getPrimaryClip"),
            "Landroid/content/ClipData;",
        )
        if (patched > 0) logger.info("Disable Clipboard Read: applied $patched change(s)")
        else logger.warning("Disable Clipboard Read: no matching call sites found. No changes applied.")
    }
}
