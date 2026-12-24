package app.morphe.extension.shared.patches.toolkit

import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import java.util.function.BooleanSupplier
import kotlin.concurrent.withLock

/**
 * The export's two lanes of waiting items, large and small, and how many items workers hold. Every
 * worker takes large items first. The run is over for a worker once both lanes are empty and no
 * worker holds an item, because a held item may still be put back.
 */
internal class LaneQueue(private val stopped: BooleanSupplier) {
    /** What a worker gets when it asks for work. */
    sealed interface Taken {
        class Item(@JvmField val entry: ExportSessionLedger.Entry) : Taken

        /** Stopped, or nothing is left anywhere. */
        object Finished : Taken
    }

    private val lock = ReentrantLock()
    private val changed = lock.newCondition()
    private val large = ArrayDeque<ExportSessionLedger.Entry>()
    private val small = ArrayDeque<ExportSessionLedger.Entry>()
    private var held = 0

    fun load(
        largeItems: Collection<ExportSessionLedger.Entry>,
        smallItems: Collection<ExportSessionLedger.Entry>,
    ) = lock.withLock {
        large.clear()
        small.clear()
        large.addAll(largeItems)
        small.addAll(smallItems)
    }

    fun largeCount(): Int = lock.withLock { large.size }

    fun smallCount(): Int = lock.withLock { small.size }

    fun isEmpty(): Boolean = lock.withLock { large.isEmpty() && small.isEmpty() }

    /** The next item, waiting while other workers hold items that may come back. */
    fun take(): Taken = lock.withLock {
        var taken: Taken? = null
        while (taken == null) {
            taken = next()
            if (taken == null && !await()) {
                taken = Taken.Finished
            }
        }
        taken
    }

    /** A worker finished with the item it took. */
    fun release() = lock.withLock {
        held--
        changed.signalAll()
    }

    /** Puts an item back at the front of its lane, to be tried next. */
    fun retryFirst(entry: ExportSessionLedger.Entry) = lock.withLock { lane(entry).addFirst(entry) }

    /** Puts an item back at the end of its lane, behind everything else. */
    fun retryLast(entry: ExportSessionLedger.Entry) = lock.withLock { lane(entry).addLast(entry) }

    /** Wakes every waiting worker, to notice a stop. */
    fun wake() = lock.withLock { changed.signalAll() }

    private fun next(): Taken? {
        val drained = large.isEmpty() && small.isEmpty() && held == 0
        val entry = poll()
        return when {
            stopped.asBoolean -> {
                Taken.Finished
            }
            entry != null -> {
                held++
                Taken.Item(entry)
            }
            drained -> {
                changed.signalAll()
                Taken.Finished
            }
            else -> {
                null
            }
        }
    }

    private fun await(): Boolean =
        try {
            changed.await(WAIT_MS, TimeUnit.MILLISECONDS)
            true
        } catch (expected: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        }

    private fun poll(): ExportSessionLedger.Entry? {
        if (stopped.asBoolean) {
            return null
        }
        return large.removeFirstOrNull() ?: small.removeFirstOrNull()
    }

    private fun lane(entry: ExportSessionLedger.Entry) = if (entry.isLarge) large else small

    private companion object {
        const val WAIT_MS = 500L
    }
}
