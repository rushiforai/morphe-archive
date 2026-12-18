package app.fifix.diag

/** Orders explicit capture and delete requests without holding a lock during OS/logcat collection. */
internal class PreviousCaptureGuard {
    private var generation = 0L

    @Synchronized fun start(): Long = ++generation

    @Synchronized fun commit(ticket: Long, write: Runnable): Boolean {
        if (ticket != generation) return false
        write.run()
        return true
    }

    /** Invalidates all in-flight captures before deleting; a later explicit capture can start normally. */
    @Synchronized fun cancelAndDelete(delete: Runnable) {
        generation++
        delete.run()
    }

    @Synchronized fun <T> readSnapshot(read: java.util.concurrent.Callable<T>): T = read.call()
}
