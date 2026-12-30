package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind
import java.io.File
import java.util.concurrent.ConcurrentHashMap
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

    /**
     * Asks Photos to give [target]'s copy what it lacks of the original: [missing]. True when
     * Photos accepted it, which its database shows only after a sync.
     */
    fun carryOver(target: OffloadTarget, missing: LibraryState): Boolean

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

    /** Whether uploads may be asked for on the current connection. */
    fun uploadsAllowed(): WifiOnly.Uploads = WifiOnly.Uploads.GO

    /** Whether Photos can reach its server at all. */
    fun online(): Boolean = true

    /** Makes Photos look at the export folder again. */
    fun rescanFolder()

    /** One line per entry saying what Photos' database holds about its upload; for the log. */
    fun uploadDetail(entries: List<Entry>): List<String> = emptyList()

    fun ledgerChanged()

    fun stopRequested(): Boolean

    /** The queue's saved phase; Safe Offload holds while it is paused or cancelled. */
    fun phase(): SessionPhase

    fun scheduleRecheck(delayMs: Long, deadlineMs: Long) = Unit

    /** Checks again once the phone is on Wi-Fi, and not before. */
    fun recheckOnWifi() = Unit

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

    // Items a batch is working on right now, which another pass must not pick up as well, and the
    // thread of the pass that holds each. One put back in line can be taken over by another pass
    // while the first still waits on the rest of its batch; it must then leave the item alone.
    private val inCommit = HashMap<Entry, Thread>()

    // When an item's favourite, archive or albums may be asked for again.
    private val nextCarryMs = ConcurrentHashMap<String, Long>()
    private val refreshRunning = AtomicBoolean()
    private val recheckStartedAtMs = AtomicLong(0L)
    private val topUpRunning = AtomicBoolean()
    private val topUpAgain = AtomicBoolean()
    private val lastLocalSummary = AtomicReference("")

    // Items whose trash Photos accepted but did not show within the settle time.
    private val trashUnseen: MutableSet<String> = ConcurrentHashMap.newKeySet()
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
            inCommit.clear()
        }
        trashUnseen.clear()
        nextCarryMs.clear()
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
        val full =
            synchronized(lock) {
                // In one step: a check that adopts what waits could list the entry in between, and
                // one listed twice fails every check after it.
                entry.awaitReupload()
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
        val summary = gateway.localOriginalSummary(entries.takeLast(LOGGED_LOCAL))
        if (summary.isNotEmpty() && summary != lastLocalSummary.getAndSet(summary)) {
            Logger.printInfo { summary }
        }
    }

    private fun adopt(entries: List<Entry>) {
        entries.filter { it.kind() == Kind.VERIFYING && it !in waiting }.forEach(waiting::add)
        entries
            .filter { it.kind() == Kind.TRASHING || it.kind() == Kind.CARRYING }
            .filter { it !in pendingTrash && it !in inCommit }
            .forEach(pendingTrash::add)
    }

    private fun scheduleNext() {
        val uploading = waitingCount()
        val pending = synchronized(lock) { waiting.size + carrying.size + pendingTrash.size }
        val onlyUploadsLeft = uploading > 0 && uploading == pending
        if (onlyUploadsLeft && mayRun() && gateway.uploadsAllowed() != WifiOnly.Uploads.GO) {
            // Nothing can change before then, so the time spent waiting does not count either.
            recheckStartedAtMs.set(0L)
            gateway.recheckOnWifi()
            return
        }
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
        // A request stays open while its file uploads, so an old one is not a stuck one: it is never
        // withdrawn for its age, which would cancel a long upload or one still in Photos' line.
        val window =
            when (gateway.uploadsAllowed()) {
                WifiOnly.Uploads.GO -> UPLOAD_WINDOW
                WifiOnly.Uploads.WAIT -> return
                WifiOnly.Uploads.TAKE_BACK -> 0
            }
        val plan = SafeOffloadPolicy.uploadPlan(gateway.uploadStates(uploadingKeys()), window)
        gateway.withdrawUploads(plan.withdraw)
        gateway.startUploads(plan.start)
        // The connection may have changed since it was looked at above.
        val tooLate = gateway.uploadsAllowed() == WifiOnly.Uploads.TAKE_BACK
        if (tooLate && plan.start.isNotEmpty()) {
            gateway.withdrawUploads(plan.start)
        }
    }

    private fun uploadingKeys(): List<String> =
        gateway.entries().filter { it.kind() == Kind.VERIFYING }.mapNotNull { it.reuploadKey() }

    /**
     * Takes every open upload back from Photos, also while the queue is paused or cancelled: Photos
     * goes on with them then. A later pass on Wi-Fi asks for them again.
     */
    fun takeBackUploads() {
        val keys = uploadingKeys()
        if (keys.isEmpty()) {
            return
        }
        val open = SafeOffloadPolicy.uploadPlan(gateway.uploadStates(keys), 0).withdraw
        gateway.withdrawUploads(open)
        Logger.printInfo {
            "Wi-Fi only: took back ${open.size} uploads, ${keys.size} wait for Wi-Fi"
        }
    }

    /** After [takeBackUploads], back on Wi-Fi. */
    fun askAgain() {
        if (refreshRunning.get()) {
            // A check still running, such as one waiting for a trash, makes refresh() do nothing.
            topUpUploads()
        }
        refresh()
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
            val snapshot =
                synchronized(lock) {
                    // One that moved on has nothing left to wait for, and nothing to look up.
                    waiting.removeAll { it.kind() != Kind.VERIFYING }
                    ArrayList(waiting)
                }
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
        if (verified.isEmpty() && !deadlinePassed) {
            gateway.rescanFolder()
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
        val summary =
            "waiting=${snapshot.size}, confirmed in cloud=${verified.size}, uploads=$uploads"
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
        return mayWait && !gateway.stopRequested() && sleepWhileWaiting(VERIFY_INTERVAL_MS)
    }

    // Ends early once nothing is waited on or a stop is asked, so a new run need not wait for this
    // one to wake up.
    private fun sleepWhileWaiting(millis: Long): Boolean {
        val until = System.currentTimeMillis() + millis
        var left = millis
        while (left > 0L && waitingCount() > 0 && !gateway.stopRequested()) {
            if (!sleep(minOf(left, WAKE_CHECK_MS))) return false
            left = until - System.currentTimeMillis()
        }
        return true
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
                batch.forEach { inCommit[it] = Thread.currentThread() }
                batch
            }
        }

    private fun commit(batch: List<Entry>): Boolean =
        try {
            commitHeld(batch)
        } finally {
            synchronized(lock) { batch.filter(::isMine).forEach(inCommit::remove) }
        }

    private fun commitHeld(batch: List<Entry>): Boolean {
        // Photos' database is read right before the trash, so an original or a copy deleted by hand
        // settles its item instead; a batch it could not be read for goes back to the queue.
        val seen = gateway.observe(batch.map(Entry::target))
        batch.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
        settleLateTrash(batch)
        // A trash an earlier run sent and never saw applied is sent again once observed.
        batch.filter { it.kind() == Kind.TRASHING }.forEach(Entry::trashUnconfirmed)
        val lacking = batch.filter { it.kind() == Kind.CARRYING }
        val cleared = owned(batch.filter { it.kind() == Kind.CLEARED })
        requeue(owned(batch.filter { it.kind() == Kind.CONFIRMED }))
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
        // After the trash, as it can wait a while; what it clears is read again before its trash.
        carry(owned(lacking))
        requeue(owned(lacking.filter { it.kind() == Kind.CLEARED }))
        hold(owned(lacking.filter { it.kind() == Kind.CARRYING }))
        gateway.ledgerChanged()
        topUpUploads()
        return committed
    }

    // Its cloud original left the library after this app asked for that, only later than waited for.
    private fun settleLateTrash(batch: List<Entry>) {
        // A trash sent before a restart settles straight to trashed, without passing through sent().
        val late =
            batch.filter {
                it.kind() == Kind.TRASHED ||
                    it.kind() == Kind.ORIGINAL_GONE && it.itemKey in trashUnseen
            }
        if (late.isEmpty()) {
            return
        }
        late.forEach { trashUnseen.remove(it.itemKey) }
        Logger.printInfo { "Trash of ${late.size} originals confirmed late" }
        late.forEach(gateway::trashLocalOriginal)
        logLocalOriginals(late)
    }

    private fun restoreToLocalFolders(cleared: List<Entry>) {
        for (entry in cleared) {
            gateway.restoreToLocalFolder(entry)?.let(entry::copyMoved)
        }
    }

    private fun sent(cleared: List<Entry>, accepted: Map<String, OriginalRow>): Boolean {
        val (taken, refused) = cleared.partition { it.item.dedupKey in accepted }
        refused.forEach(Entry::trashRejected)
        requeue(owned(refused))
        taken.forEach { it.trashAccepted(accepted.getValue(it.item.dedupKey)) }
        // Saved before the wait: if Photos is closed during it, the next start still knows that
        // this app sent them, and sees to their local originals.
        gateway.ledgerChanged()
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
        missing.forEach { trashUnseen.add(it.itemKey) }
        requeue(owned(missing))
        logLocalOriginals(taken)
        return refused.isEmpty() && missing.isEmpty()
    }

    // Photos shows an accepted favourite, archive or album only after its next sync, which can take
    // minutes. So a request is given time to show, with a sync asked for, before it counts as
    // failed and is made again; passes in between, such as opening the queue, only look.
    private fun carry(entries: List<Entry>) {
        // Offline nothing can show, and asking would only use up the attempts.
        if (entries.isEmpty() || !mayRun() || !gateway.online()) {
            return
        }
        val now = System.currentTimeMillis()
        val due = entries.filter { now >= (nextCarryMs[it.itemKey] ?: 0L) }
        due.forEach { it.carryTried(CARRY_ATTEMPTS) }
        val asking = due.filter { it.kind() == Kind.CARRYING }
        val refused = asking.filterNot { gateway.carryOver(it.target(), it.missing) }
        val asked = System.currentTimeMillis()
        asking.forEach { entry ->
            nextCarryMs[entry.itemKey] =
                asked + if (entry in refused) CARRY_RETRY_MS else CARRY_WAIT_MS
        }
        gateway.ledgerChanged()
        val waitingToShow = entries.filter { it.kind() == Kind.CARRYING && it !in refused }
        val unseen = uncarriedAfterSettling(waitingToShow)
        gateway.ledgerChanged()
        Logger.printInfo {
            "Carry pass of ${entries.size}: asked for ${asking.size}, refused ${refused.size}; " +
                "${waitingToShow.size - unseen.size} now show it in Photos' database, " +
                "${unseen.size} not yet, " +
                "given up ${entries.count { it.kind() == Kind.NOT_CARRIED }}"
        }
    }

    private fun uncarriedAfterSettling(entries: List<Entry>): List<Entry> {
        var unseen = entries
        val until = System.currentTimeMillis() + settleMs
        var nextSync = 0L
        while (unseen.isNotEmpty()) {
            val now = System.currentTimeMillis()
            if (now >= nextSync) {
                gateway.syncNow()
                nextSync = now + CARRY_SYNC_MS
            }
            val seen = gateway.observe(unseen.map(Entry::target))
            unseen.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
            unseen = unseen.filter { it.kind() == Kind.CARRYING }
            val mayWait = unseen.isNotEmpty() && System.currentTimeMillis() < until && mayRun()
            if (!mayWait || owned(unseen).isEmpty() || gateway.stopRequested() || !sleep(pollMs)) {
                break
            }
        }
        return unseen
    }

    // The entries this commit still holds: a new run or a cleared queue takes them all away.
    private fun owned(entries: List<Entry>): List<Entry> =
        synchronized(lock) { entries.filter(::isMine) }

    private fun isMine(entry: Entry): Boolean = inCommit[entry] === Thread.currentThread()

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
        while (shouldWaitForTrash(owned(missing).isNotEmpty(), deadline)) {
            missing = settle(missing)
        }
        return missing
    }

    private fun settle(trashing: List<Entry>): List<Entry> {
        val seen = gateway.observe(trashing.map(Entry::target))
        trashing.forEach { entry -> seen[entry.target()]?.let(entry::observed) }
        val (missing, settled) = trashing.partition { it.kind() == Kind.TRASHING }
        // Only an original Photos' database shows trashed has its local file touched, and at once:
        // the rest of the batch can take a while.
        settled.filter { it.kind() == Kind.TRASHED }.forEach(gateway::trashLocalOriginal)
        return missing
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
        const val CARRY_ATTEMPTS = 5

        // How long an accepted request may take to show, and how soon a refused one is made again.
        private const val CARRY_WAIT_MS = 5L * 60L * 1000L
        private const val CARRY_RETRY_MS = 30_000L
        private const val CARRY_SYNC_MS = 30_000L
        private const val LOGGED_KEYS = 5
        private const val LOGGED_DETAIL = 6
        private const val LOGGED_LOCAL = 50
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
        private const val WAKE_CHECK_MS = 500L
        private const val VERIFY_TIMEOUT_MS = 2 * MILLIS_PER_HOUR
        private const val BACKGROUND_INTERVAL_MS = 2 * MILLIS_PER_MINUTE
        private const val BACKGROUND_MAX_MS = 24 * MILLIS_PER_HOUR
    }
}
