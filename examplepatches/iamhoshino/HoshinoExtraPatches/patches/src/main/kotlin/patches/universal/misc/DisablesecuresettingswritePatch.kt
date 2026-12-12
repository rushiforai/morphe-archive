package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablesecuresettingswritePatch = bytecodePatch(
    name = "Disable Secure Settings Write",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/provider/Settings\$Secure;",
            setOf("putInt", "putString"),
        )
        if (patched > 0) logger.info("Disable Secure Settings Write: neutralized $patched call(s)")
        else logger.warning("Disable Secure Settings Write: no matching calls found. No changes applied.")
    }
}
