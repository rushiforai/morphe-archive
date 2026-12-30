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
import java.net.SocketException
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

        /** The run began, or stopped, waiting for Wi-Fi. */
        fun onHeld(held: Boolean) = Unit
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
    private val prefs = OffloadPrefs(appContext)
    private val holdLock = Any()
    private var heldNow = false

    // How many times "Wi-Fi only" stopped the downloads.
    private val holds = AtomicInteger()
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
                if (!waitForWifi()) {
                    throw IOException(STOPPED_WAITING)
                }
                if (
                    auth == DownloadAuth.USUAL &&
                        System.currentTimeMillis() - lastTokenFetchMs > TOKEN_REFRESH_MS
                ) {
                    refreshAuthToken(false)
                } else if (auth == DownloadAuth.REFRESHED) {
                    refreshAuthToken(true)
                }
                // Getting a token can take a moment, and Wi-Fi may be gone by now.
                if (!waitForWifi()) {
                    throw IOException(STOPPED_WAITING)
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

            // The connection is given up rather than kept waiting: it may be on mobile data, and
            // the next one, opened on Wi-Fi, goes on from the same byte.
            override fun checkConnection() {
                if (!mayDownload()) {
                    throw SocketException(LEFT_WIFI)
                }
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
                (wifiNote() ?: EngineState.statusNote(engineState.get())).orEmpty(),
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
            dropOpenUploads()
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
                    dropOpenUploads()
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
            guarded("Safe Offload check") { verifier.refresh() }
        }
    }

    /**
     * The phone is not on Wi-Fi: downloads stop by themselves in [waitForWifi]; [takeBack] says
     * whether Photos' open uploads would be spending mobile data. Returns whether any copy still
     * has to upload.
     */
    fun connectionHeld(takeBack: Boolean): Boolean {
        val uploading = safeOffload() && uploadingKeys().isNotEmpty()
        if (EngineState.runsLoop(engineState.get()) || uploading) {
            announceHold()
        }
        if (uploading && takeBack) {
            verifier.takeBackUploads()
        }
        return uploading
    }

    /**
     * Wi-Fi is back, or no longer asked for: uploads that were taken back are asked for again. On
     * its own thread, as the check that follows can wait on Photos for minutes.
     */
    fun connectionFree() {
        announceHold()
        if (safeOffload() && uploadingKeys().isNotEmpty()) {
            Logger.printInfo { "Wi-Fi only: asking for the waiting uploads again" }
            inBackground("MorpheWifiBack") { verifier.askAgain() }
        }
    }

    private fun inBackground(name: String, work: () -> Unit) {
        Thread({ guarded(name, work) }, name).start()
    }

    // An error on a thread of its own would close Photos; the next check starts afresh.
    private fun guarded(what: String, work: () -> Unit) {
        runCatching(work).onFailure { Logger.printException({ "$what failed" }, it) }
    }

    private fun uploadingKeys(): List<String> =
        ledger
            .getAllEntriesCopy()
            .filter { it.kind() == ItemStateMachine.Kind.VERIFYING }
            .mapNotNull { it.reuploadKey() }

    private fun mayDownload(): Boolean =
        WifiOnly.mayDownload(prefs.wifiOnly(), WifiGuard.link(appContext))

    /**
     * Holds the calling worker while "Wi-Fi only" keeps it off the network. False when it must not
     * go on: the run was asked to stop, or the wait was cut short.
     */
    private fun waitForWifi(): Boolean {
        var free = mayDownload()
        if (free) {
            return true
        }
        announceHold()
        while (!free && !stopRequested() && sleepQuietly(WIFI_POLL_MS)) {
            free = mayDownload()
        }
        announceHold()
        return free && !stopRequested()
    }

    // Said once for each change, by whichever worker or callback notices it first, and in order.
    private fun announceHold() {
        val changed =
            synchronized(holdLock) {
                val held = !mayDownload()
                val change = heldNow != held
                heldNow = held
                if (change) {
                    if (held) {
                        holds.incrementAndGet()
                    }
                    Logger.printInfo {
                        "Wi-Fi only: ${if (held) "waiting" else "going on"}, the phone is " +
                            WifiGuard.link(appContext).description
                    }
                    listeners.forEach { runCatching { it.onHeld(held) } }
                }
                change
            }
        if (changed) {
            notifyProgress()
        }
    }

    private fun wifiNote(): String? =
        when (ledger.phase) {
            SessionPhase.Running,
            SessionPhase.Completed -> WifiOnly.note(prefs.wifiOnly(), WifiGuard.link(appContext))
            SessionPhase.Idle,
            is SessionPhase.Paused,
            SessionPhase.Cancelled -> null
        }

    // Once the queue forgets them, nothing could take these uploads back on mobile data.
    private fun dropOpenUploads() {
        val account = ledger.account
        val keys = uploadingKeys()
        if (account == null || keys.isEmpty() || !prefs.wifiOnly()) {
            return
        }
        inBackground("MorpheDropUploads") { UnwatchedUploads.drop(appContext, account, keys) }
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
        // The service that started this run has not heard of a wait that began before it.
        synchronized(holdLock) { heldNow = false }
        announceHold()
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
        plan.unsent.forEach { it.awaitReupload() }
        verifier.resume(plan.verifying + plan.unsent)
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
        // The wait below can take hours with nothing to save it, and an item last saved as still to
        // copy would be copied again if Photos were closed meanwhile.
        ledger.save(true)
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
                guarded("Safe Offload pass") { verifier.tick() }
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
        var taken = nextItem()
        while (taken is LaneQueue.Taken.Item) {
            try {
                processEntry(taken.entry)
            } finally {
                queue.release()
            }
            taken = nextItem()
        }
    }

    // With nothing left to take, the run goes on to its uploads instead of waiting here.
    private fun nextItem(): LaneQueue.Taken {
        if (!queue.isEmpty()) {
            waitForWifi()
        }
        return queue.take()
    }

    private fun processEntry(entry: ExportSessionLedger.Entry) {
        entry.start()
        ledger.markDirty()
        val account = ledger.account
        val stageFile = ledger.getStageFile(entry)
        val holdsBefore = holds.get()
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
            if (safeOffload() && RunPlan.mayReupload(entry, committedBytes)) {
                account?.let { handOffForReupload(it, entry) }
            }
        } catch (expected: Exception) {
            if (stopRequested()) {
                putBack(entry, stageFile)
            } else {
                val leftWifi = holds.get() != holdsBefore || !mayDownload()
                handleEntryFailure(entry, stageFile, expected, leftWifi)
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
        leftWifi: Boolean,
    ) {
        // Losing Wi-Fi can end a download with any error, and is not the item's fault.
        val transient = leftWifi || NetworkErrors.isTransient(error)
        val dropped = transient && !leftWifi
        if (dropped && consecutiveTimeouts.incrementAndGet() >= DROPS_BEFORE_WAITING) {
            waitUntilConnectivityRestored()
        }
        if (stopRequested()) {
            // A pause or cancel that ended the wait above: the item goes on where it was after a
            // Resume, and did not fail.
            putBack(entry, stageFile)
            return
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
        private const val WIFI_POLL_MS = 500L
        private const val STOPPED_WAITING = "Stopped while waiting for Wi-Fi"
        private const val LEFT_WIFI = "Left Wi-Fi"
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
