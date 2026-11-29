package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableglobalsettingswritePatch = bytecodePatch(
    name = "Disable Global Settings Write",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/provider/Settings\$Global;",
            setOf("putInt", "putString"),
        )
        if (patched > 0) logger.info("Disable Global Settings Write: neutralized $patched call(s)")
        else logger.warning("Disable Global Settings Write: no matching calls found. No changes applied.")
    }
}
