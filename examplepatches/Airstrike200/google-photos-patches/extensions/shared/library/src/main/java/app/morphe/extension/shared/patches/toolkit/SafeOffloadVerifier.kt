package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/** The trash half of what Safe Offload needs from Photos. */
internal interface TrashGateway {
    /**
     * Asks Photos to move the originals to the cloud trash; each item it accepted, by dedup key,
     * with the cloud row the request went by.
     */
    fun trash(items: List<StorageScanner.MediaItem>): Map<String, OriginalRow>

    /** Asks Photos to sync with the server now. */
    fun syncNow()

    /** What is known about each target; one Photos' database could not be read for is left out. */
    fun observe(targets: Collection<OffloadTarget>): Map<OffloadTarget, TargetObservation>

    /** Asks Photos to give [target]'s copy what it lacks of the original: [missing]. */
    fun carryOver(target: OffloadTarget, missing: LibraryState)

    /**
     * Moves [entry]'s exported copy back to its original local folder if it existed locally before
     * export; returns the new file when moved, or null to keep it in the export directory.
     */
    fun restoreToLocalFolder(entry: Entry): File? = null

    /**
     * Once [entry]'s cloud original is confirmed trashed, moves the local file its copy was made
     * from to Android's trash, when the user asked for that and it is safe to; logs what it did.
     */
    fun trashLocalOriginal(entry: Entry) = Unit

    /** Where the local originals of [entries] stand, as one line for the log; empty when none. */
    fun localOriginalSummary(entries: List<Entry>): String = ""
}

/**
 * What Safe Offload needs from Photos and the ledger; the engine supplies the real one, tests a
 * fake.
 */
internal interface OffloadGateway : TrashGateway {
    fun entries(): List<Entry>

    /** Every key gets a state; a key Photos has no row for is NOT_QUEUED. */
    fun uploadStates(keys: Collection<String>): Map<String, UploadState>

    /** The keys whose re-upload is an active cloud item with no storage charged. */
    fun verifiedWithoutQuota(keys: Collection<String>): Set<String>

    fun startUploads(keys: Collection<String>)

    fun withdrawUploads(keys: Collection<String>)

    /** Makes Photos re-read the files of [entries], which were rewritten in place. */
    fun rescanFiles(entries: Collection<Entry>)

    /** One line per entry saying what Photos' database holds about its upload; for the log. */
    fun uploadDetail(entries: List<Entry>): List<String> = emptyList()

    fun ledgerChanged()

    fun stopRequested(): Boolean

    /** The queue's saved phase; Safe Offload holds while it is paused or cancelled. */
    fun phase(): SessionPhase

    fun scheduleRecheck(delayMs: Long, deadlineMs: Long) = Unit

    fun cancelRecheck() = Unit
}

/**
 * Safe Offload's second half: watches the re-uploads of exported copies and, only once a copy is
 * confirmed in the cloud with no storage charged and shows the original's favourite, archive and
 * albums, trashes its original, in batches. A copy that lacks them is given them through Photos'
 * own tasks, at most [CARRY_ATTEMPTS] times, before its original is kept for good. Right before
 * each check and each batch it reads Photos' database again, so an original or a copy the user
 * deleted by hand settles the item instead of being trashed or waited on. It also keeps
 * [UPLOAD_WINDOW] upload requests outstanding while copies wait to upload, topping the window up
 * whenever a copy is saved, confirmed or trashed.
 */
internal class SafeOffloadVerifier
@JvmOverloads
constructor(
    private val gateway: OffloadGateway,
    private val settleMs: Long = TRASH_SETTLE_MS,
    private val pollMs: Long = TRASH_POLL_MS,
) {
    private val lock = Any()
    private val waiting = ArrayList<Entry>()
    private val pendingTrash = ArrayList<Entry>()

    // Copies still being given their original's state, held until the next pass.
    private val carrying = ArrayList<Entry>()
    private val refreshRunning = AtomicBoolean()
    private val recheckStartedAtMs = AtomicLong(0L)
    private val topUpRunning = AtomicBoolean()
    private val topUpAgain = AtomicBoolean()
    private val lastLocalSummary = AtomicReference("")
    private val staleRequests = StaleRequests()
    private val lastDetailMs = AtomicLong(0L)

    fun waitingCount(): Int = synchronized(lock) { waiting.size }

    /**
     * Drops every item being watched or queued for the trash; their saved states stay as they are.
     */
    fun forget() {
        synchronized(lock) {
            waiting.clear()
            pendingTrash.clear()
            carrying.clear()
        }
        staleRequests.clear()
        stopSchedule()
    }

    fun stopSchedule() {
        recheckStartedAtMs.set(0L)
        gateway.cancelRecheck()
    }

    /**
     * Starts watching a freshly saved copy. When enough are waiting to fill a batch, confirms them
     * and trashes what is confirmed; returns true in that case.
     */
    fun enqueue(entry: Entry): Boolean {
        entry.awaitReupload()
        val full =
            synchronized(lock) {
                waiting.add(entry)
                waiting.size >= BATCH_SIZE
            }
        if (full && mayRun()) {
            confirmWaiting(finalPass = false)
            flush(finalFlush = false)
        }
        topUpUploads()
        return full
    }

    /** Watches items whose check or trash had not finished before an earlier stop. */
    fun resume(entries: List<Entry>) {
        synchronized(lock) { adopt(entries) }
    }

    /** One periodic pass: confirm what has landed and trash it. */
    fun tick() {
        if (!mayRun()) {
            return
        }
        confirmWaiting(finalPass = false)
        flush(finalFlush = true)
    }

    /** After a Resume: one pass now, then schedule background checks until re-uploads land. */
    fun restart() {
        if (!mayRun()) {
            stopSchedule()
            return
        }
        recheckStartedAtMs.set(0L)
        tick()
        scheduleNext()
    }

    /** The end of a run: wait for the remaining re-uploads, up to a timeout or a stop. */
    fun finish() {
        if (!mayRun()) {
            stopSchedule()
            return
        }
        confirmWaiting(finalPass = true)
        flush(finalFlush = true)
        scheduleNext()
    }

    /**
     * Re-reads the queue: checks again that trashed originals are still out of the library, asks
     * Photos for the uploads still missing, then checks what has landed.
     */
    fun refresh() {
        if (!mayRun()) {
            stopSchedule()
            return
        }
        if (!refreshRunning.compareAndSet(false, true)) {
            return
        }
        try {
            recheckTrashed()
            topUpUploads()
            synchronized(lock) { adopt(gateway.entries()) }
            confirmWaiting(finalPass = false)
            flush(finalFlush = true)
            scheduleNext()
        } finally {
            refreshRunning.set(false)
        }
    }

    // An original counted trashed can be back in the library: on weaker evidence from an older
    // build, or a trash Photos undid. Such items go back to the trash queue.
    private fun recheckTrashed() {
        val trashed = gateway.entries().filter { it.kind() == Kind.TRASHED }
        if (trashed.isEmpty()) {
            return
        }
        val originals =
            trashed.chunked(RECHECK_BATCH).flatMap { chunk ->
                val seen = gateway.observe(chunk.map(Entry::target))
                chunk.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
                seen.values.map { it.original }
            }
        val active = trashed.filter { it.kind() == Kind.CLEARED || it.kind() == Kind.CARRYING }
        val copyDeleted = trashed.count { it.kind() == Kind.COPY_DELETED }
        Logger.printInfo {
            "Re-checked ${trashed.size} trashed items: ${active.size} originals still active, " +
                "requeued; $copyDeleted with their copy deleted, kept; originals in Photos' " +
                "trash: ${originals.count { it == OriginalPresence.TRASHED }}, gone from " +
                "Photos' database: ${originals.count { it == OriginalPresence.GONE }}"
        }
        requeue(active)
        if (active.isNotEmpty() || copyDeleted > 0) {
            gateway.ledgerChanged()
        }
        logLocalOriginals(trashed)
    }

    // One line per change, so a local original that Photos or the user moved to Android's trash
    // later shows up with the time it was first seen.
    private fun logLocalOriginals(entries: List<Entry>) {
        val summary = gateway.localOriginalSummary(entries)
        if (summary.isNotEmpty() && summary != lastLocalSummary.getAndSet(summary)) {
            Logger.printInfo { summary }
        }
    }

    private fun adopt(entries: List<Entry>) {
        entries.filter { it.kind() == Kind.VERIFYING && it !in waiting }.forEach(waiting::add)
        entries
            .filter { it.kind() == Kind.TRASHING || it.kind() == Kind.CARRYING }
            .filter { it !in pendingTrash }
            .forEach(pendingTrash::add)
    }

    private fun scheduleNext() {
        val pending = synchronized(lock) { waiting.size + carrying.size + pendingTrash.size }
        val now = System.currentTimeMillis()
        val startedAt =
            if (pending > 0 && mayRun()) {
                recheckStartedAtMs.updateAndGet { if (it == 0L) now else it }
            } else {
                0L
            }
        val elapsed = if (startedAt == 0L) 0L else maxOf(0L, now - startedAt)
        when (
            val plan =
                SafeOffloadPolicy.recheckSchedule(
                    gateway.phase(),
                    pending,
                    elapsed,
                    BACKGROUND_MAX_MS,
                    BACKGROUND_INTERVAL_MS,
                )
        ) {
            SafeOffloadPolicy.RecheckSchedule.Stop -> {
                recheckStartedAtMs.set(0L)
                gateway.cancelRecheck()
            }
            is SafeOffloadPolicy.RecheckSchedule.After ->
                gateway.scheduleRecheck(plan.delayMs, plan.deadlineMs)
        }
    }

    private fun topUpUploads() {
        // A call that arrives while a top-up runs makes it run once more, instead of reading
        // Photos' upload tables in parallel.
        topUpAgain.set(true)
        while (topUpAgain.get() && topUpRunning.compareAndSet(false, true)) {
            try {
                while (topUpAgain.getAndSet(false) && mayRun()) {
                    requestUploadsWithinWindow()
                }
            } finally {
                topUpRunning.set(false)
            }
        }
    }

    private fun requestUploadsWithinWindow() {
        val entries = gateway.entries().filter { it.kind() == Kind.VERIFYING }
        val states = gateway.uploadStates(entries.mapNotNull { it.reuploadKey() })
        // A request Photos has not turned into an upload for a while is withdrawn here and made
        // again by the next pass, which sees it as not queued.
        val stale = staleRequests.due(states, System.currentTimeMillis())
        val plan = SafeOffloadPolicy.uploadPlan(states, UPLOAD_WINDOW, stale)
        if (stale.isNotEmpty()) {
            val late = entries.filter { it.reuploadKey() in stale }
            Logger.printInfo {
                "Photos did not start ${stale.size} requested uploads within " +
                    "${StaleRequests.STALE_AFTER_MS / MILLIS_PER_MINUTE} minutes; asking again: " +
                    late.take(LOGGED_KEYS).joinToString(prefix = "[", postfix = "]") {
                        it.sanitizedFilename
                    }
            }
            logDetail(late)
            staleRequests.withdrawn(stale)
        }
        gateway.withdrawUploads(plan.withdraw)
        gateway.startUploads(plan.start)
    }

    private fun logDetail(entries: List<Entry>) {
        gateway.uploadDetail(entries.take(LOGGED_DETAIL)).forEach { line ->
            Logger.printInfo { line }
        }
        if (entries.size > LOGGED_DETAIL) {
            Logger.printInfo { "Upload detail: ${entries.size - LOGGED_DETAIL} more not shown" }
        }
    }

    private fun confirmWaiting(finalPass: Boolean) {
        val deadline = System.currentTimeMillis() + VERIFY_TIMEOUT_MS
        while (true) {
            val snapshot = synchronized(lock) { ArrayList(waiting) }
            if (snapshot.isEmpty() || !mayRun()) return
            val deadlinePassed = System.currentTimeMillis() >= deadline
            val stillWaiting = confirmSnapshot(snapshot, deadlinePassed)
            if (!shouldWaitAgain(finalPass, stillWaiting, deadlinePassed)) return
        }
    }

    private fun confirmSnapshot(snapshot: List<Entry>, deadlinePassed: Boolean): Boolean {
        val seen = gateway.observe(snapshot.map(Entry::target))
        val settled =
            synchronized(lock) {
                // Only entries still waiting are this pass's to move; another pass may have taken
                // one.
                snapshot
                    .filter { it in waiting }
                    .onEach { entry -> seen[entry.target()]?.let(entry::observed) }
                    .filter { it.kind() != Kind.VERIFYING }
                    .onEach(waiting::remove)
            }
        if (settled.isNotEmpty()) {
            gateway.ledgerChanged()
        }
        val keys = snapshot.mapNotNull { it.reuploadKey() }
        val verified = gateway.verifiedWithoutQuota(keys)
        val states = gateway.uploadStates(keys)
        snapshot.forEach { it.uploadChecked(states[it.reuploadKey()] ?: UploadState.UNCHECKED) }
        logVerifyState(snapshot, states, verified)
        // Files Photos has no backup item for may not be indexed yet; a scan makes it notice them.
        val unindexed =
            snapshot.filter {
                it.reuploadKey() !in verified && states[it.reuploadKey()] in NOT_STARTED
            }
        if (unindexed.isNotEmpty() && !deadlinePassed) {
            gateway.rescanFiles(unindexed)
        }
        val stillWaiting = promoteConfirmed(snapshot, verified)
        topUpUploads()
        return stillWaiting
    }

    // Said once per change, so a long wait shows what it is waiting on without filling the log.
    @Volatile private var lastVerifySummary = ""

    private fun logVerifyState(
        snapshot: List<Entry>,
        states: Map<String, UploadState>,
        verified: Set<String>,
    ) {
        val uploads =
            snapshot
                .groupingBy { states[it.reuploadKey()] ?: UploadState.UNCHECKED }
                .eachCount()
        val stuck = staleRequests.stuck(states, System.currentTimeMillis()).size
        val unstarted =
            if (stuck > 0) ", still not started after ${StaleRequests.MAX_RETRIES} retries=$stuck"
            else ""
        val summary =
            "waiting=${snapshot.size}, confirmed in cloud=${verified.size}, uploads=$uploads" +
                unstarted
        if (summary != lastVerifySummary) {
            lastVerifySummary = summary
            Logger.printInfo { "Verify pass: $summary" }
        }
        logDetailEvery(snapshot.filter { states[it.reuploadKey()] in NOT_STARTED })
    }

    // What Photos knows about copies that are not uploading, now and then while they wait.
    private fun logDetailEvery(entries: List<Entry>) {
        if (entries.isEmpty()) {
            return
        }
        val now = System.currentTimeMillis()
        val last = lastDetailMs.get()
        if (now - last >= DETAIL_INTERVAL_MS && lastDetailMs.compareAndSet(last, now)) {
            logDetail(entries)
        }
    }

    private fun shouldWaitAgain(
        finalPass: Boolean,
        stillWaiting: Boolean,
        deadlinePassed: Boolean,
    ): Boolean {
        val mayWait = stillWaiting && finalPass && !deadlinePassed
        return mayWait && !gateway.stopRequested() && sleep(VERIFY_INTERVAL_MS)
    }

    private fun promoteConfirmed(snapshot: List<Entry>, verified: Set<String>): Boolean =
        synchronized(lock) {
            // Only the thread that takes an entry off the waiting list queues it for the trash.
            for (entry in snapshot) {
                val key = entry.reuploadKey()
                if (key == null || key !in verified || !waiting.remove(entry)) {
                    continue
                }
                entry.reuploadConfirmed()
                if (SafeOffloadPolicy.mayTrashOriginal(true, entry.item.dedupKey, key)) {
                    pendingTrash.add(entry)
                }
            }
            waiting.isNotEmpty()
        }

    private fun flush(finalFlush: Boolean) {
        // Chunks of at most the batch size; the first chunk Photos rejects ends the flush.
        synchronized(lock) {
            carrying.filterNot(pendingTrash::contains).forEach(pendingTrash::add)
            carrying.clear()
        }
        var committed = true
        while (committed && mayRun()) {
            val batch = nextBatch(finalFlush) ?: return
            committed = commit(batch)
        }
    }

    private fun nextBatch(finalFlush: Boolean): List<Entry>? =
        synchronized(lock) {
            val size = pendingTrash.size
            if (size == 0 || !finalFlush && size < BATCH_SIZE) {
                null
            } else {
                val head = pendingTrash.subList(0, minOf(size, BATCH_SIZE))
                val batch = ArrayList(head)
                head.clear()
                batch
            }
        }

    private fun commit(batch: List<Entry>): Boolean {
        // Photos' database is read right before the trash, so an original or a copy deleted by hand
        // settles its item instead; a batch it could not be read for goes back to the queue.
        val seen = gateway.observe(batch.map(Entry::target))
        batch.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
        // A trash an earlier run sent and never saw applied is sent again once observed.
        batch.filter { it.kind() == Kind.TRASHING }.forEach(Entry::trashUnconfirmed)
        carry(batch.filter { it.kind() == Kind.CARRYING })
        val (cleared, rest) = batch.partition { it.kind() == Kind.CLEARED }
        requeue(rest.filter { it.kind() == Kind.CONFIRMED })
        hold(rest.filter { it.kind() == Kind.CARRYING })
        // A pause or cancel that came while the batch was being read keeps it from the trash.
        val committed =
            when {
                cleared.isEmpty() -> {
                    seen.isNotEmpty()
                }
                mayRun() -> {
                    restoreToLocalFolders(cleared)
                    sent(cleared, gateway.trash(cleared.map { it.item }))
                }
                else -> {
                    requeue(cleared)
                    false
                }
            }
        gateway.ledgerChanged()
        topUpUploads()
        return committed
    }

    private fun restoreToLocalFolders(cleared: List<Entry>) {
        for (entry in cleared) {
            gateway.restoreToLocalFolder(entry)?.let(entry::copyMoved)
        }
    }

    private fun sent(cleared: List<Entry>, accepted: Map<String, OriginalRow>): Boolean {
        val (taken, refused) = cleared.partition { it.item.dedupKey in accepted }
        refused.forEach(Entry::trashRejected)
        requeue(refused)
        taken.forEach { it.trashAccepted(accepted.getValue(it.item.dedupKey)) }
        val missing = untrashedAfterSettling(taken)
        Logger.printInfo {
            "Trash batch of ${cleared.size} accepted for ${taken.size}: " +
                "${taken.size - missing.size} shown trashed in Photos' database, " +
                "${missing.size} not yet " +
                missing.take(LOGGED_KEYS).joinToString(prefix = "[", postfix = "]") {
                    it.item.dedupKey
                }
        }
        missing.forEach(Entry::trashUnconfirmed)
        requeue(missing)
        // Only an original Photos' database shows trashed has its local file touched.
        taken.filterNot(missing::contains).forEach(gateway::trashLocalOriginal)
        logLocalOriginals(taken)
        return refused.isEmpty() && missing.isEmpty()
    }

    // Each try is counted before Photos is asked, then the copy is read again; one still lacking
    // something waits for a later pass.
    private fun carry(entries: List<Entry>) {
        if (entries.isEmpty() || !mayRun()) {
            return
        }
        entries.forEach { it.carryTried(CARRY_ATTEMPTS) }
        val trying = entries.filter { it.kind() == Kind.CARRYING }
        trying.forEach { gateway.carryOver(it.target(), it.missing) }
        val seen = gateway.observe(trying.map(Entry::target))
        trying.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
        gateway.ledgerChanged()
    }

    private fun hold(entries: List<Entry>) {
        if (entries.isEmpty()) {
            return
        }
        synchronized(lock) { entries.filterNot(carrying::contains).forEach(carrying::add) }
        scheduleNext()
    }

    private fun requeue(entries: List<Entry>) {
        synchronized(lock) { entries.filterNot(pendingTrash::contains).forEach(pendingTrash::add) }
    }

    private fun shouldWaitForTrash(missing: Boolean, deadline: Long): Boolean {
        val mayWait = missing && System.currentTimeMillis() < deadline
        return mayWait && !gateway.stopRequested() && sleep(pollMs)
    }

    private fun untrashedAfterSettling(trashing: List<Entry>): List<Entry> {
        gateway.syncNow()
        val deadline = System.currentTimeMillis() + settleMs
        var missing = settle(trashing)
        while (shouldWaitForTrash(missing.isNotEmpty(), deadline)) {
            missing = settle(missing)
        }
        return missing
    }

    private fun settle(trashing: List<Entry>): List<Entry> {
        val seen = gateway.observe(trashing.map(Entry::target))
        trashing.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
        return trashing.filter { it.kind() == Kind.TRASHING }
    }

    private fun mayRun(): Boolean = SessionPhase.offloadMayRun(gateway.phase())

    private fun sleep(millis: Long): Boolean =
        try {
            Thread.sleep(millis)
            true
        } catch (ignored: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        }

    companion object {
        const val BATCH_SIZE = 50

        /** How many times Photos is asked to give a copy its original's state before giving up. */
        const val CARRY_ATTEMPTS = 3
        private const val LOGGED_KEYS = 5
        private const val LOGGED_DETAIL = 6
        private const val DETAIL_INTERVAL_MS = 5L * 60L * 1000L
        private val NOT_STARTED =
            setOf(
                UploadState.UNCHECKED,
                UploadState.NOT_QUEUED,
                UploadState.REQUESTED,
                UploadState.FAILED,
            )
        const val UPLOAD_WINDOW = 20
        const val RECHECK_BATCH = 200
        const val TRASH_SETTLE_MS = 90_000L
        const val TRASH_POLL_MS = 10_000L
        private const val MILLIS_PER_MINUTE = 60_000L
        private const val MILLIS_PER_HOUR = 60 * MILLIS_PER_MINUTE
        private const val VERIFY_INTERVAL_MS = 30_000L
        private const val VERIFY_TIMEOUT_MS = 2 * MILLIS_PER_HOUR
        private const val BACKGROUND_INTERVAL_MS = 2 * MILLIS_PER_MINUTE
        private const val BACKGROUND_MAX_MS = 24 * MILLIS_PER_HOUR
    }
}
