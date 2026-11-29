package patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val disableJobSchedulingPatch = bytecodePatch(
    name = "Disable Job Scheduling",
    default = false,
) {
    category("Disable")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Landroid/app/job/JobScheduler;",
            setOf("schedule"),
        )
        if (patched > 0) logger.info("Disable Job Scheduling: neutralized $patched call(s)")
        else logger.warning("Disable Job Scheduling: no matching calls found. No changes applied.")
    }
}
