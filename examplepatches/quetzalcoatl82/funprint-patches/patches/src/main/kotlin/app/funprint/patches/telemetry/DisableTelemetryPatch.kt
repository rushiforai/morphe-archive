package app.funprint.patches.telemetry

import app.funprint.patches.shared.FUNPRINT_COMPATIBILITY
import app.funprint.patches.shared.patchWwwFiles
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private val REPORT = Regex(
    """(?:\([A-Za-z_$][\w$]*\.default\|\|[A-Za-z_$][\w$]*\)\.mixin\([A-Za-z_$][\w$]*\),)?""" +
        """uni\.report=function\([^)]*\)\{[A-Za-z_$][\w$]*\.sendEvent\([^)]*\)\}"""
)
private val ERROR_LOG = Regex("""(upload_error_log:function\([^)]*\)\{)(?!return;)""")

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disattiva telemetria",
    description = "Blocca le statistiche DCloud, uni.report e l'invio dei log di errore. Vale per ogni bundle JS dell'app, anche quelli delle pagine.",
    default = true,
) {
    compatibleWith(FUNPRINT_COMPATIBILITY)

    execute {
        var reports = 0
        var logs = 0
        var hosts = 0
        patchWwwFiles(setOf(".js")) { _, text ->
            var updated = text.replace("tongji.dcloud.io", "0.0.0.0")
            hosts += text.split("tongji.dcloud.io").size - 1
            updated = REPORT.replace(updated) {
                reports++
                "uni.report=function(){}"
            }
            updated = ERROR_LOG.replace(updated) {
                logs++
                it.groupValues[1] + "return;"
            }
            updated
        }
        if (hosts == 0 && reports == 0 && logs == 0) {
            throw PatchException(
                "Telemetria non trovata. tongji.dcloud.io, uni.report e upload_error_log non ci sono più in questa versione."
            )
        }
    }
}
