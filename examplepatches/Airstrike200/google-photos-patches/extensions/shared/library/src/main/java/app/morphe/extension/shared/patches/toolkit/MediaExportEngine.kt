package app.morphe.extension.shared.patches.toolkit

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Environment
import android.os.StatFs
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.LocalCreationDownloader
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * The resumable export that runs in [ExportForegroundService], with [DOWNLOAD_CONNECTIONS]
 * downloads at once for the whole run. In Safe Offload, each published copy is handed to
 * [SafeOffloadVerifier] for re-upload and trash.
 */
internal class MediaExportEngine private constructor(context: Context) {
    /** Hears about progress while a run is going, and its end. */
    interface EngineListener {
        fun onProgressUpdated(snapshot: ExportSessionLedger.SessionSnapshot)

        fun onSessionFinished(snapshot: ExportSessionLedger.SessionSnapshot)
    }

    private val appContext: Context = context.applicationContext
    val ledger = ExportSessionLedger(appContext).apply { loadFromDisk() }
    private val verifier =
        SafeOffloadVerifier(EngineOffloadGateway(appContext, ledger) { stopRequested() })
    private val listeners = CopyOnWriteArrayList<EngineListener>()
    private val controlLock = Any()
    private val tokenLock = Any()
    private val syncLock = Any()
    private val queue = LaneQueue { stopRequested() }
    private val speedMeter = SpeedMeter()
    private val consecutiveTimeouts = AtomicInteger()
    private val sessionDownloadedDelta = AtomicLong()
    // Counts what the queue is set up for. A run that ends after a newer one was set up must not
    // write its own ending over it.
    private val sessions = AtomicInteger()
    private var lastForceUploadMs = 0L
    private var lastVerifyMs = 0L

    // Written only through EngineState.next. Not under controlLock: workers move it too, while a
    // caller holding that lock waits for them to stop.
    private val engineState = AtomicReference<EngineState>(EngineState.Idle)
    @Volatile private var authToken: String? = null
    @Volatile private var lastTokenFetchMs = 0L
    @Volatile private var currentSpeedMBs = 0.0
    @Volatile private var preferPreAuth = true

    private val downloadLink: DownloadLink =
        object : DownloadLink {
            override val stopRequested: Boolean
                get() = stopRequested()

            override val hasToken: Boolean
                get() = authToken != null

            override fun open(url: String, offset: Long, auth: DownloadAuth): MediaResponse {
                if (
                    auth == DownloadAuth.USUAL &&
                        System.currentTimeMillis() - lastTokenFetchMs > TOKEN_REFRESH_MS
                ) {
                    refreshAuthToken(false)
                } else if (auth == DownloadAuth.REFRESHED) {
                    refreshAuthToken(true)
                }
                val token = if (auth == DownloadAuth.NONE) null else authToken
                val preAuth =
                    auth == DownloadAuth.REFRESHED ||
                        auth == DownloadAuth.USUAL && preferPreAuth && !token.isNullOrEmpty()
                return HttpMediaResponse(TrustedGoogleMedia.open(url, token, offset, preAuth))
            }

            override fun dropPreAuth() {
                preferPreAuth = false
            }

            // Only the throttled item waits; the other connections keep downloading.
            override fun throttled(retryAfter: String?) {
                sleepQuietly(ThrottlePause.millis(retryAfter))
            }

            override fun succeeded() = Unit

            override fun received(bytes: Int) {
                sessionDownloadedDelta.addAndGet(bytes.toLong())
            }

            override fun steady() = consecutiveTimeouts.set(0)

            override fun pause(millis: Long) {
                sleepQuietly(millis)
            }
        }

    private val pipeline = ItemPipeline(appContext, ledger, downloadLink)

    val snapshot: ExportSessionLedger.SessionSnapshot
        get() =
            ledger.buildSnapshot(
                EngineState.statusNote(engineState.get()).orEmpty(),
                currentSpeedMBs,
            )

    fun addListener(listener: EngineListener?) {
        listener?.let(listeners::addIfAbsent)
    }

    fun removeListener(listener: EngineListener?) {
        listeners.remove(listener)
    }

    fun hasResumableOrActiveSession(): Boolean {
        val state = ledger.state
        val live =
            state == ExportSessionLedger.SessionState.RUNNING ||
                state == ExportSessionLedger.SessionState.PAUSED
        return live && snapshot.let { it.pendingCount + it.activeCount > 0 }
    }

    fun prepareNewSession(
        account: StorageScanner.AccountInfo?,
        items: List<StorageScanner.MediaItem>,
        deleteFromCloudAfter: Boolean,
    ) =
        synchronized(controlLock) {
            sessions.incrementAndGet()
            stopCurrentRunSync()
            verifier.forget()
            ledger.resetNewSession(
                account,
                items,
                ExportMode.forSession(deleteFromCloudAfter, account),
            )
            clearStop()
        }

    fun prepareResumeSession() =
        synchronized(controlLock) {
            if (ledger.state == ExportSessionLedger.SessionState.IDLE) {
                ledger.loadFromDisk()
            }
            if (ledger.state == ExportSessionLedger.SessionState.PAUSED) {
                sessions.incrementAndGet()
                ledger.phase = SessionPhase.Running
                clearStop()
                ledger.save(true)
            }
        }

    fun prepareRetryFailed(): Boolean =
        synchronized(controlLock) {
            sessions.incrementAndGet()
            stopCurrentRunSync()
            val count = ledger.prepareRetryFailed()
            clearStop()
            count > 0
        }

    /** Applies [control] when the queue offers it now; returns whether it did. */
    fun control(control: QueueControl): Boolean {
        val offered = control in QueueControls.available(snapshot)
        if (offered) {
            when (control) {
                QueueControl.PAUSE -> pauseSession(PAUSED_BY_USER)
                QueueControl.RESUME -> prepareResumeSession()
                QueueControl.CANCEL -> cancelSession()
            }
        }
        return offered
    }

    /**
     * Pauses the downloads and Safe Offload's checks and trash. The pause is saved, so it holds
     * across a restart until Resume.
     */
    fun pauseSession(reason: String) {
        synchronized(controlLock) {
            val live =
                EngineState.runsLoop(engineState.get()) ||
                    QueueControl.PAUSE in QueueControls.available(snapshot)
            if (!live) {
                return
            }
            fire(EngineState.Event.Pause(reason))
            ledger.phase = SessionPhase.Paused(reason)
            verifier.stopSchedule()
            ledger.save(true)
        }
        queue.wake()
        notifyProgress()
    }

    /**
     * Takes items out of the queue. Finished ones only (their original is trashed, or the item
     * ended with nothing left to do), or every item after stopping the run; items still waiting
     * for their trash are then no longer watched, so their originals stay where they are. Copies
     * already saved are never touched. Returns how many items went.
     */
    fun clearQueue(everything: Boolean): Int {
        val removed =
            synchronized(controlLock) {
                if (everything) {
                    sessions.incrementAndGet()
                    // Keeps a batch that is on its way to the trash from being sent.
                    ledger.phase = SessionPhase.Cancelled
                    stopCurrentRunSync()
                    verifier.forget()
                }
                val copyMode = ledger.mode == ExportMode.COPY
                val count =
                    ledger.removeEntries { entry ->
                        everything || QueueClearing.isFinished(entry.kind(), copyMode)
                    }
                if (everything) {
                    ledger.phase = SessionPhase.Idle
                    clearStop()
                }
                ledger.sweepUnusedStageFiles()
                ledger.save(true)
                count
            }
        Logger.printInfo {
            "Queue cleared: $removed items removed " +
                if (everything) "(everything)" else "(finished only)"
        }
        queue.wake()
        notifyProgress()
        return removed
    }

    private fun cancelSession() {
        // Items keep their states: saved copies stay, and nothing waiting for the trash is sent.
        synchronized(controlLock) {
            fire(EngineState.Event.Cancel)
            ledger.phase = SessionPhase.Cancelled
            verifier.forget()
            ledger.save(true)
        }
        queue.wake()
        notifyProgress()
    }

    /** Runs the session on the calling thread until it finishes, pauses or is cancelled. */
    fun executeBlocking(): ExportSessionLedger.SessionSnapshot {
        val before = engineState.getAndUpdate { EngineState.next(it, EngineState.Event.Start) }
        if (EngineState.runsLoop(before)) {
            return snapshot
        }
        val session = sessions.get()
        return try {
            run(session)
        } catch (expected: Exception) {
            Logger.printException({ "Export run failed" }, expected)
            finishSessionState(session)
        } finally {
            fire(EngineState.Event.LoopEnded)
        }
    }

    /**
     * Asks Photos to upload every stamped key not yet trashed, then checks which uploads landed.
     */
    fun verifyPendingUploads() {
        if (ledger.state == ExportSessionLedger.SessionState.IDLE) {
            ledger.loadFromDisk()
        }
        if (safeOffload()) {
            verifier.refresh()
        }
    }

    private fun fire(event: EngineState.Event) {
        engineState.updateAndGet { EngineState.next(it, event) }
    }

    private fun stopRequested(): Boolean = EngineState.stopRequested(engineState.get())

    private fun clearStop() = fire(EngineState.Event.ClearStop)

    private fun stopCurrentRunSync() {
        if (!EngineState.runsLoop(engineState.get())) {
            return
        }
        fire(EngineState.Event.Replace)
        queue.wake()
        val deadline = System.currentTimeMillis() + STOP_WAIT_MS
        while (
            EngineState.runsLoop(engineState.get()) &&
                System.currentTimeMillis() < deadline &&
                sleepQuietly(STOP_POLL_MS)
        ) {
            // Waiting for the workers to notice the stop.
        }
    }

    private fun run(session: Int): ExportSessionLedger.SessionSnapshot {
        Logger.printInfo {
            "Export run starting: entries=${ledger.getAllEntriesCopy().size} " +
                "mode=${ledger.mode}"
        }
        ledger.phase = SessionPhase.Running
        if (safeOffload()) {
            BackupFolderEnforcer.keepOutOfAutoBackup(appContext)
        }
        sessionDownloadedDelta.set(0L)
        consecutiveTimeouts.set(0)
        preferPreAuth = true
        speedMeter.reset()
        currentSpeedMBs = 0.0

        val plan = RunPlan.forEntries(ledger.getAllEntriesCopy(), safeOffload())
        plan.interrupted.forEach { it.requeue() }
        queue.load(plan.large, plan.small)
        verifier.resume(plan.verifying)
        Logger.printInfo {
            "Export run queued: large=${queue.largeCount()} small=${queue.smallCount()} " +
                "awaitingVerify=${verifier.waitingCount()}"
        }
        if (queue.isEmpty()) {
            // Nothing to download, as on a Resume with only Safe Offload work left: restart it.
            if (safeOffload()) {
                verifier.restart()
            }
            return finishSessionState(session)
        }

        refreshAuthToken(false)
        val ticker = Thread(::tick, "MorpheExportTicker").apply { start() }
        val workers = List(DOWNLOAD_CONNECTIONS) { Thread(::runWorker, "MorpheExport-$it") }
        workers.forEach(Thread::start)
        workers.forEach { runCatching { it.join() } }
        fire(EngineState.Event.LoopEnded)
        runCatching {
            ticker.interrupt()
            ticker.join(TICKER_JOIN_MS)
        }
        // Wait for the remaining re-uploads and trash what is confirmed before writing final
        // status.
        if (safeOffload()) {
            verifier.finish()
        }
        return finishSessionState(session)
    }

    private fun tick() {
        while (
            engineState.get().let { EngineState.runsLoop(it) && !EngineState.stopRequested(it) }
        ) {
            currentSpeedMBs =
                speedMeter.add(System.currentTimeMillis(), sessionDownloadedDelta.get())
            ledger.save(false)
            notifyProgress()
            val now = System.currentTimeMillis()
            if (safeOffload() && now - lastVerifyMs >= SAFE_OFFLOAD_VERIFY_INTERVAL_MS) {
                lastVerifyMs = now
                verifier.tick()
            }
            if (!sleepQuietly(TICK_MS)) {
                return
            }
        }
    }

    private fun finishSessionState(session: Int): ExportSessionLedger.SessionSnapshot {
        if (session != sessions.get()) {
            Logger.printInfo { "Export run ended after a newer one was set up" }
            return snapshot
        }
        val outcome = EngineState.outcome(engineState.get())
        when (outcome) {
            EngineState.Outcome.Completed -> Unit
            is EngineState.Outcome.Paused,
            EngineState.Outcome.Cancelled -> ledger.resetActiveToPendingForPause()
        }
        ledger.phase = outcome.phase
        ledger.save(true)
        when (outcome) {
            EngineState.Outcome.Completed,
            EngineState.Outcome.Cancelled -> ledger.sweepUnusedStageFiles()
            is EngineState.Outcome.Paused -> Unit
        }
        val snap = snapshot
        listeners.forEach { runCatching { it.onSessionFinished(snap) } }
        return snap
    }

    private fun runWorker() {
        var taken = queue.take()
        while (taken is LaneQueue.Taken.Item) {
            try {
                processEntry(taken.entry)
            } finally {
                queue.release()
            }
            taken = queue.take()
        }
    }

    private fun processEntry(entry: ExportSessionLedger.Entry) {
        entry.start()
        ledger.markDirty()
        val account = ledger.account
        val stageFile = ledger.getStageFile(entry)
        try {
            if (!ensureStageSpace(entry)) {
                pauseSession("Paused: Low device storage")
                entry.requeue()
                queue.retryFirst(entry)
                return
            }
            val staged = pipeline.stage(entry, stageFile, account)
            if (stopRequested()) {
                putBack(entry, stageFile)
                return
            }
            val copy = stagedCopy(entry, stageFile, account, staged)
            val committedBytes = pipeline.publish(entry, stageFile, copy)
            consecutiveTimeouts.set(0)
            fire(EngineState.Event.NetworkBack)
            ledger.markDirty()
            val reupload =
                safeOffload() &&
                    entry.awaitsReupload() &&
                    ItemPipelinePolicy.copyIsComplete(committedBytes, entry.item.sizeBytes)
            if (reupload) {
                account?.let { handOffForReupload(it, entry) }
            }
        } catch (expected: Exception) {
            if (stopRequested()) {
                putBack(entry, stageFile)
            } else {
                handleEntryFailure(entry, stageFile, expected)
            }
        }
    }

    @Throws(IOException::class)
    private fun stagedCopy(
        entry: ExportSessionLedger.Entry,
        stageFile: File,
        account: StorageScanner.AccountInfo?,
        staged: StageResult,
    ): StagedCopy {
        val copy =
            when (staged) {
                StageResult.Copied -> StagedCopy.ORIGINAL
                is StageResult.Missing ->
                    if (pipeline.stageThumbnail(entry, stageFile, account)) {
                        StagedCopy.THUMBNAIL
                    } else {
                        throw IOException(ItemPipelinePolicy.missingSourceMessage(staged.reason))
                    }
            }
        if (stageFile.length() == 0L) {
            throw IOException(ItemPipelinePolicy.missingSourceMessage(null))
        }
        return copy
    }

    private fun putBack(entry: ExportSessionLedger.Entry, stageFile: File) {
        entry.requeue(if (stageFile.exists()) stageFile.length() else entry.bytesDownloaded)
        queue.retryFirst(entry)
        ledger.markDirty()
    }

    private fun handOffForReupload(
        account: StorageScanner.AccountInfo,
        entry: ExportSessionLedger.Entry,
    ) {
        // The copy is already published, so a failure here must not reach the failure path: RETRY
        // and
        // FAIL have no transition from PUBLISHED, and the item would be exported again.
        // The verifier requests the upload itself, within its window of outstanding requests.
        runCatching {
                verifier.enqueue(entry)
                requestForceUpload(account)
            }
            .onFailure {
                entry.remark("Exported; re-upload not started: ${messageOf(it)}")
                Logger.printException(
                    { "Could not start the re-upload of ${entry.sanitizedFilename}" },
                    it,
                )
            }
    }

    private fun handleEntryFailure(
        entry: ExportSessionLedger.Entry,
        stageFile: File,
        error: Throwable,
    ) {
        val transient = NetworkErrors.isTransient(error)
        if (transient && consecutiveTimeouts.incrementAndGet() >= DROPS_BEFORE_WAITING) {
            waitUntilConnectivityRestored()
        }
        when (
            FailurePolicy.decide(transient, entry.retryCount, MAX_ITEM_RETRIES, stopRequested())
        ) {
            FailureAction.WAIT_FOR_CONNECTION -> {
                entry.waitForConnection(messageOf(error))
                queue.retryLast(entry)
            }
            FailureAction.RETRY -> {
                entry.retryAfter(messageOf(error), MAX_ITEM_RETRIES)
                queue.retryLast(entry)
            }
            FailureAction.FAIL -> {
                entry.fail(messageOf(error))
                stageFile.delete()
            }
        }
        ledger.markDirty()
    }

    private fun safeOffload(): Boolean = ledger.mode == ExportMode.SAFE_OFFLOAD

    private fun requestForceUpload(account: StorageScanner.AccountInfo) =
        synchronized(syncLock) {
            val now = System.currentTimeMillis()
            if (now - lastForceUploadMs >= SAFE_OFFLOAD_SYNC_INTERVAL_MS) {
                lastForceUploadMs = now
                StorageScanner.triggerOnlineSync(appContext, account.accountId)
            }
        }

    private fun refreshAuthToken(invalidateCurrent: Boolean) =
        synchronized(tokenLock) {
            runCatching {
                    val current = authToken
                    if (invalidateCurrent && current != null) {
                        LocalCreationDownloader.invalidateAuthToken(appContext, current)
                    }
                    authToken =
                        LocalCreationDownloader.getAuthToken(
                            appContext,
                            ledger.account?.accountName,
                        )
                    lastTokenFetchMs = System.currentTimeMillis()
                }
                .onFailure { Logger.printInfo { "Auth token refresh failed: ${it.message}" } }
        }

    private fun waitUntilConnectivityRestored() {
        fire(EngineState.Event.NetworkLost)
        notifyProgress()
        var restored = false
        while (!restored && sleepQuietly(CONNECTIVITY_POLL_MS) && !stopRequested()) {
            restored = isNetworkConnected(appContext) && canResolveHost()
        }
        if (restored) {
            consecutiveTimeouts.set(0)
            fire(EngineState.Event.NetworkBack)
            notifyProgress()
        }
    }

    private fun canResolveHost(): Boolean =
        runCatching { InetAddress.getByName(MEDIA_HOST) != null }.getOrDefault(false)

    private fun ensureStageSpace(entry: ExportSessionLedger.Entry): Boolean =
        runCatching {
                val stageFree = StatFs(ledger.getStageDir().path).availableBytes
                val pictures =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val exportFree =
                    pictures?.takeIf { it.exists() }?.let { StatFs(it.path).availableBytes }
                StagePolicy.hasRoom(
                    stageFree,
                    exportFree,
                    // StagePolicy takes 0 for an unknown size.
                    entry.expectedBytes ?: 0L,
                    entry.bytesDownloaded,
                )
            }
            .getOrDefault(true)

    private fun notifyProgress() {
        if (listeners.isEmpty()) {
            return
        }
        val snap = snapshot
        listeners.forEach { runCatching { it.onProgressUpdated(snap) } }
    }

    companion object {
        const val DOWNLOAD_CONNECTIONS = 20
        private const val MAX_ITEM_RETRIES = 3
        private const val DROPS_BEFORE_WAITING = 3
        private const val SAFE_OFFLOAD_VERIFY_INTERVAL_MS = 30_000L
        private const val SAFE_OFFLOAD_SYNC_INTERVAL_MS = 60_000L
        private const val TOKEN_REFRESH_MS = 45L * 60L * 1000L
        private const val STOP_WAIT_MS = 5000L
        private const val STOP_POLL_MS = 50L
        private const val TICK_MS = 750L
        private const val TICKER_JOIN_MS = 1000L
        private const val CONNECTIVITY_POLL_MS = 3000L
        private const val MEDIA_HOST = "lh3.googleusercontent.com"
        private const val PAUSED_BY_USER = "Paused by user"

        @Volatile private var instance: MediaExportEngine? = null

        @JvmStatic
        fun getInstance(context: Context): MediaExportEngine =
            instance
                ?: synchronized(this) {
                    instance ?: MediaExportEngine(context).also { instance = it }
                }

        @JvmStatic
        @SuppressLint("MissingPermission")
        fun isNetworkConnected(context: Context?): Boolean {
            val connectivity =
                context?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return true
            return runCatching {
                    val network = connectivity.activeNetwork
                    network != null &&
                        connectivity
                            .getNetworkCapabilities(network)
                            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                }
                .getOrDefault(true)
        }

        @JvmStatic
        @SuppressLint("MissingPermission")
        fun isMeteredConnection(context: Context?): Boolean =
            runCatching {
                    (context?.getSystemService(Context.CONNECTIVITY_SERVICE)
                            as? ConnectivityManager)
                        ?.isActiveNetworkMetered == true
                }
                .getOrDefault(false)

        private fun messageOf(error: Throwable?): String =
            error?.message?.takeIf { it.isNotEmpty() }
                ?: error?.javaClass?.simpleName
                ?: "Unknown error"

        private fun sleepQuietly(millis: Long): Boolean =
            // False when interrupted, so loops can stop waiting.
            try {
                Thread.sleep(millis)
                true
            } catch (expected: InterruptedException) {
                false
            }
    }
}
