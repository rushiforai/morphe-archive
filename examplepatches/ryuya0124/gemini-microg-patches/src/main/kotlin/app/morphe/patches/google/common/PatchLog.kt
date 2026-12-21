package app.morphe.patches.google.common

import java.util.logging.Logger

// Manager routes stdout to warnings. Its patcher session forwards JUL levels directly.
internal val patchLogger: Logger = Logger.getLogger("app.morphe.patches.google")
