package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableinputmethodshowPatch = bytecodePatch(
    name = "Disable Input Method Show",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/view/inputmethod/InputMethodManager;",
            setOf("showSoftInput", "hideSoftInputFromWindow"),
        )
        if (patched > 0) logger.info("Disable Input Method Show: neutralized $patched call(s)")
        else logger.warning("Disable Input Method Show: no matching calls found. No changes applied.")
    }
}
