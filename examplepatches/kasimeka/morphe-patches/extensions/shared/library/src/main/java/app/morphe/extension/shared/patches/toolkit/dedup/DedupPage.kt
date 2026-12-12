package app.morphe.extension.shared.patches.toolkit.dedup

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.PhotosTasks
import app.morphe.extension.shared.patches.toolkit.StorageScanner
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.Purpose
import app.morphe.extension.shared.patches.toolkit.source.Source
import app.morphe.extension.shared.patches.toolkit.source.Sources
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/** Explicit state machine for the Find duplicates session. */
internal sealed interface ScanState {
    data object Idle : ScanState

    data class Scanning(val done: Int, val total: Int) : ScanState

    data class Done(
        val groups: List<List<MediaItem>>,
        val plan: DedupPlan,
        val compared: Int,
        val totalAvailable: Int,
        val stale: Boolean = false,
    ) : ScanState
}

/**
 * Process-lived state for Find duplicates so leaving and returning to the page preserves running
 * scans and completed results instead of cancelling and starting over.
 */
internal class DedupSession(private val io: ExecutorService) {
    private val main = Handler(Looper.getMainLooper())
    private val scans = AtomicInteger()
    val trashing = AtomicBoolean()

    private var accountId: Int = -1
    var source: Source = Source.Everything
        private set

    var state: ScanState = ScanState.Idle
        private set

    private var listener: ((ScanState) -> Unit)? = null

    fun ensureAccount(account: AccountInfo) {
        if (accountId != account.accountId) {
            accountId = account.accountId
            scans.incrementAndGet()
            source = Source.Everything
            state = ScanState.Idle
        }
    }

    fun attach(onState: (ScanState) -> Unit) {
        listener = onState
        onState(state)
    }

    fun detach() {
        listener = null
    }

    fun setSource(picked: Source) {
        source = picked
        markStale()
    }

    fun markStale() {
        val current = state
        if (current is ScanState.Done && !current.stale) {
            publish(current.copy(stale = true))
        }
    }

    /** Re-ranks each already-found group under [keep] without rescanning. */
    fun reapplyKeep(keep: KeepRule) {
        val current = state
        if (current is ScanState.Done) {
            publish(current.copy(plan = DedupPlan.from(current.groups, keep)))
        }
    }

    fun cancelScan() {
        scans.incrementAndGet()
        publish(ScanState.Idle)
    }

    fun startScan(context: Context, account: AccountInfo, settings: DedupSettings) {
        val appContext = context.applicationContext
        val seq = scans.incrementAndGet()
        val comparing = source
        publish(ScanState.Scanning(done = 0, total = 0))

        io.execute {
            val result =
                runCatching {
                        val photos = Sources.itemsFor(account, comparing, Purpose.DEDUP)
                        val outcome =
                            SimilarityScan.scan(
                                context = appContext,
                                account = account,
                                found = photos,
                                threshold = settings.threshold,
                                limit = settings.limit,
                                isCancelled = { seq != scans.get() },
                                onProgress = { done, total ->
                                    main.post {
                                        if (seq == scans.get()) {
                                            publish(ScanState.Scanning(done, total))
                                        }
                                    }
                                },
                            )
                        outcome to DedupPlan.from(outcome.groups, settings.keep)
                    }
                    .onFailure { Logger.printException({ "Duplicate scan failed" }, it) }
                    .getOrNull()

            main.post {
                if (seq != scans.get()) return@post
                if (result == null) {
                    publish(ScanState.Idle)
                    Toast.makeText(appContext, "Duplicate scan failed", Toast.LENGTH_SHORT).show()
                } else {
                    val (outcome, plan) = result
                    publish(
                        if (outcome.cancelled) {
                            ScanState.Idle
                        } else {
                            ScanState.Done(
                                outcome.groups,
                                plan,
                                outcome.compared,
                                outcome.totalAvailable,
                            )
                        }
                    )
                }
            }
        }
    }

    fun trash(context: Context, account: AccountInfo, plan: DedupPlan, settings: DedupSettings) {
        if (!trashing.compareAndSet(false, true)) {
            return
        }
        val appContext = context.applicationContext
        publish(state)
        io.execute {
            val message =
                runCatching { trashPresent(appContext, account, plan) }
                    .onFailure { Logger.printException({ "Trashing duplicates failed" }, it) }
                    .getOrElse { "Could not trash duplicates: ${it.message}" }
            main.post {
                trashing.set(false)
                Toast.makeText(appContext, message, Toast.LENGTH_LONG).show()
                startScan(appContext, account, settings)
            }
        }
    }

    // The library is read again right before trashing: a kept copy trashed or removed since the
    // scan leaves its group untouched.
    private fun trashPresent(context: Context, account: AccountInfo, plan: DedupPlan): String {
        val keys =
            plan.groups.flatMap { group -> group.duplicates + group.kept }.map { it.dedupKey }
        val doomed = plan.toTrash(Sources.present(account, keys))
        if (doomed.isEmpty()) {
            return "Nothing trashed: the photos changed since the scan"
        }
        val trashed = StorageScanner.trashOriginals(context, account.accountId, doomed)
        StorageScanner.triggerOnlineSync(context, account.accountId)
        PhotosTasks.notifyUiChanges(context, account.accountId)
        return DedupText.trashed(trashed.size, doomed.size)
    }

    private fun publish(next: ScanState) {
        state = next
        listener?.invoke(next)
    }
}

/** Opens the Find duplicates page, and clears the cached hashes on explicit reset. */
internal object DedupPage {
    private const val WORKERS = 2
    private val threads = AtomicInteger()

    private val workers: ExecutorService =
        Executors.newFixedThreadPool(WORKERS) { task ->
            Thread(task, "DedupWorker-${threads.incrementAndGet()}").apply {
                priority = Thread.NORM_PRIORITY - 1
            }
        }

    private val session = DedupSession(workers)

    // Opening the page touches Photos' database and views; any failure is reported, not thrown.
    @Suppress("TooGenericExceptionCaught")
    @JvmStatic
    fun show(activity: Activity?) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            return
        }
        activity.runOnUiThread {
            try {
                val account = StorageScanner.getActiveAccount(activity)
                if (account == null) {
                    Toast.makeText(activity, "No Google account found", Toast.LENGTH_SHORT).show()
                } else {
                    session.ensureAccount(account)
                    DedupScreen(activity, workers, account, session).show()
                }
            } catch (t: Throwable) {
                Logger.printException({ "Error showing ${DedupScreen.TITLE}" }, t)
                Toast.makeText(activity, "Could not open: ${t.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    @JvmStatic
    fun clearCache() {
        SimilarityScan.clearCache()
    }
}
