package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablesettingswritePatch = bytecodePatch(
    name = "Disable Settings Write",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/provider/Settings\$System;",
            setOf("putInt", "putString", "putFloat", "putLong"),
        )
        if (patched > 0) logger.info("Disable Settings Write: neutralized $patched call(s)")
        else logger.warning("Disable Settings Write: no matching calls found. No changes applied.")
    }
}
