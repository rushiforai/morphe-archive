package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablepopupwindowshowPatch = bytecodePatch(
    name = "Disable Popup Window Show",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/widget/PopupWindow;",
            setOf("showAtLocation", "showAsDropDown"),
        )
        if (patched > 0) logger.info("Disable Popup Window Show: neutralized $patched call(s)")
        else logger.warning("Disable Popup Window Show: no matching calls found. No changes applied.")
    }
}
