package io.github.forsigh.waze

import java.util.logging.Logger

/**
 * Progress lines for the patcher log.
 *
 * Morphe Manager turns the patcher's System.out and System.err into yellow `[WARN] [STDIO]` lines
 * ("nothing is meant to be printed"). A message sent through java.util.logging reaches the same
 * log as the normal white `[INFO]` lines the patcher's own messages use, so patch progress reads
 * as information instead of warnings.
 */
private val patchLogger: Logger = Logger.getLogger("Forsigh Waze Patches")

internal fun patchLog(message: Any?) {
    patchLogger.info(message?.toString() ?: "null")
}
