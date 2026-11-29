package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disablejobcancellationPatch = bytecodePatch(
    name = "Disable Job Cancellation",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/job/JobScheduler;",
            setOf("cancel", "cancelAll"),
        )
        if (patched > 0) logger.info("Disable Job Cancellation: neutralized $patched call(s)")
        else logger.warning("Disable Job Cancellation: no matching calls found. No changes applied.")
    }
}
