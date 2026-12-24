package app.morphe.extension.shared.patches

private const val MAX_CAUSE_DEPTH = 32

// Photos' obfuscated names for its MDD classes.
private const val MDD_EXCEPTION_CLASS = "bvrh"
private val MDD_FRAME_CLASSES = setOf("bvra", "bvru", "bvrl", "bvrh")
private val MDD_THREAD_MARKERS = listOf("MDD", "ptz-rcs")

/** Whether an uncaught throwable comes from Photos' model download machinery. */
internal fun isMddOrModelException(threadName: String, throwable: Throwable): Boolean {
    if (MDD_THREAD_MARKERS.any(threadName::contains)) {
        return true
    }
    return generateSequence(throwable) { it.cause }
        .take(MAX_CAUSE_DEPTH)
        .any { cause ->
            cause.javaClass.name.contains(MDD_EXCEPTION_CLASS) ||
                cause.stackTrace.orEmpty().any { it.className in MDD_FRAME_CLASSES }
        }
}
