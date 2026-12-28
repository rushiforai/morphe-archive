package app.template.patches

import java.util.logging.Logger

// Manager treats standard output as warnings. Keep patch progress at INFO.
internal val patchLog: Logger = Logger.getLogger("Vogelkop")
