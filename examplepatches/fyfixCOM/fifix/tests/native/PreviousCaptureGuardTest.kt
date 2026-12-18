package app.fifix.diag

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

fun main() {
    val guard = PreviousCaptureGuard()
    var stored: String? = null
    val entered = CountDownLatch(1)
    val proceed = CountDownLatch(1)
    val first = guard.start()
    val result = java.util.concurrent.atomic.AtomicReference<Boolean?>(null)
    val worker = thread {
        entered.countDown()
        if (proceed.await(5, TimeUnit.SECONDS)) result.set(guard.commit(first, Runnable { stored = "old private diagnostic" }))
    }
    check(entered.await(5, TimeUnit.SECONDS))
    guard.cancelAndDelete(Runnable { stored = null })
    proceed.countDown(); worker.join(5000); check(!worker.isAlive)
    check(result.get() == false) { "cancelled or timed-out capture was not rejected" }
    check(stored == null) { "cancelled capture recreated the deleted file" }
    val older = guard.start(); val newer = guard.start()
    check(!guard.commit(older, Runnable { stored = "old" }))
    check(guard.commit(newer, Runnable { stored = "new" }))
    check(guard.readSnapshot(java.util.concurrent.Callable { stored }) == "new")
    guard.cancelAndDelete(Runnable { stored = null })
    check(guard.readSnapshot(java.util.concurrent.Callable { stored }) == null)
    val afterDelete = guard.start()
    check(guard.commit(afterDelete, Runnable { stored = "explicit recapture" }))
    check(stored == "explicit recapture")
    println("PASS: deletion cancels in-flight capture; latest wins; explicit recapture works")
}
