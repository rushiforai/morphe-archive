package tw.pamogug.runner

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tw.pamogug.core.ApkInfo
import tw.pamogug.core.PatchInfo
import tw.pamogug.core.PatchRunner
import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.core.SupportedMaps
import tw.pamogug.engine.revisionOf
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Patches in [PatcherService], a process of its own. Create one per app process and keep it.
 *
 * A run goes on without the app: a new instance finds one that is still going on, or how it ended.
 * [inspect], [patches] and [supported] read files and may take a second or two.
 */
class AndroidPatchRunner(context: Context) : PatchRunner {
    private val context = context.applicationContext
    private val files = RunFiles(this.context)
    private val current = MutableStateFlow<PatchState>(PatchState.Idle)
    override val state: StateFlow<PatchState> = current.asStateFlow()

    /** Why the last run failed, for more than its message; null unless [state] is [PatchState.Failed]. */
    @Volatile var failure: PatchFailure? = null
        private set

    override val log: File get() = files.latestLog

    /** Megabytes of heap to withhold from the next run. Only debug builds heed it. */
    internal var ballast = 0

    private val worker = Executors.newSingleThreadScheduledExecutor { Thread(it, "patch-runner").apply { isDaemon = true } }
    private val main = Handler(Looper.getMainLooper())

    // The following only on the main thread.
    private var connection: Connection? = null
    private var cancelWanted = false

    private val engine by lazy { BundledPatches.engine() }
    private val bundle by lazy { BundledPatches(this.context, files.bundles).file() }
    private val bundled by lazy { engine.patches(bundle) }
    private val builds by lazy { engine.supported(bundle) }
    private val marked by lazy { revisionOf(bundle) }

    init {
        worker.execute { restore() }
    }

    override fun inspect(apk: File): ApkInfo = engine.inspect(apk)

    override fun patches(): List<PatchInfo> = bundled

    /** The Maps builds the patches in this app were written for. */
    fun supported(): List<SupportedMaps> = builds

    /** What a Maps patched now would be marked with. */
    fun revision(): String = marked

    /** What [start] would refuse [apk] for, or null. */
    fun problemOf(apk: File): InputProblem? {
        val info = try {
            inspect(apk)
        } catch (_: Exception) {
            return InputProblem.Unreadable
        }
        MapsInput.problemOf(info, supported())?.let { return it }
        val abis = android.os.Build.SUPPORTED_64_BIT_ABIS.toList()
        return if (MapsInput.abiFor(apk, abis) == null) InputProblem.MissingParts(abis.first()) else null
    }

    override fun start(input: File, patches: Set<String>?) {
        while (true) {
            val before = current.value
            if (before is PatchState.Running) return
            if (current.compareAndSet(before, PatchState.Running(PatchStep.LOADING))) break
        }
        failure = null
        worker.execute { launch(input, patches) }
    }

    override fun cancel() {
        main.post {
            if (current.value !is PatchState.Running) return@post
            cancelWanted = true
            connection?.cancel()
        }
    }

    private fun launch(input: File, patches: Set<String>?) {
        // The process of the last run may still be ending, or a run may go on that this instance has not found yet.
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
        while (files.isRunning()) {
            val run = files.read()
            if (run?.status == RunRecord.Status.RUNNING) return connect(run)
            if (System.nanoTime() > deadline) return finish(PatchFailure.NOT_STARTED)
            Thread.sleep(50)
        }
        try {
            val run = RunRecord(UUID.randomUUID().toString(), RunRecord.Status.RUNNING)
            files.write(run)
            files.cleanUp()
            context.getSystemService(NotificationManager::class.java).cancel(PatcherService.NOTIFICATION_END)
            context.startForegroundService(
                Intent(context, PatcherService::class.java).setAction(PatcherService.ACTION_RUN)
                    .putExtra(PatcherService.EXTRA_ID, run.id)
                    .putExtra(PatcherService.EXTRA_INPUT, input.absolutePath)
                    .putExtra(PatcherService.EXTRA_PATCHES, patches?.let { ArrayList(it) })
                    .putExtra(PatcherService.EXTRA_BALLAST, ballast),
            )
            connect(run)
        } catch (_: Exception) {
            // ForegroundServiceStartNotAllowedException if the app is not on the screen, or a full disk.
            files.forget()
            finish(PatchFailure.NOT_STARTED)
        }
    }

    /** What an earlier instance, in an app process that is gone, left behind. */
    private fun restore() {
        val run = files.read() ?: return
        if (current.value != PatchState.Idle) return
        if (run.status == RunRecord.Status.RUNNING && files.isRunning()) {
            if (current.compareAndSet(PatchState.Idle, PatchState.Running(PatchStep.LOADING))) connect(run)
            return
        }
        val (state, failure) = settle(run)
        if (current.compareAndSet(PatchState.Idle, state)) this.failure = failure
    }

    private fun connect(run: RunRecord) {
        main.post {
            val new = Connection(run.id)
            connection = new
            // Without creating it: a service that has ended is not to be started again by this. The flag keeps
            // the process off the slow cores that background work is confined to.
            val bound = context.bindService(Intent(context, PatcherService::class.java), new, Context.BIND_IMPORTANT)
            if (!bound) new.gone()
            // Never connected: Android dropped the start, or the run was over before.
            main.postDelayed({ if (connection === new && !new.connected) new.gone() }, TimeUnit.SECONDS.toMillis(30))
        }
    }

    private inner class Connection(private val id: String) : ServiceConnection {
        private var service: Messenger? = null
        val connected get() = service != null

        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            if (connection !== this) return
            service = Messenger(binder)
            send(PatcherService.MESSAGE_HELLO)
            if (cancelWanted) cancel()
        }

        fun cancel() = send(PatcherService.MESSAGE_CANCEL)

        private fun send(what: Int) {
            val message = Message.obtain(null, what)
            message.replyTo = Messenger(Handler(Looper.getMainLooper()) { receive(it); true })
            try {
                service?.send(message)
            } catch (_: RemoteException) {
                // The process is gone, which onServiceDisconnected tells as well.
            }
        }

        private fun receive(message: Message) {
            if (connection !== this || message.what != PatcherService.MESSAGE_STATE) return
            val data = message.data
            current.value = PatchState.Running(
                PatchStep.valueOf(requireNotNull(data.getString(PatcherService.KEY_STEP))),
                data.getString(PatcherService.KEY_PATCH),
                data.getInt(PatcherService.KEY_DONE),
                data.getInt(PatcherService.KEY_TOTAL),
            )
        }

        override fun onServiceDisconnected(name: ComponentName) = gone()
        override fun onNullBinding(name: ComponentName) = gone()

        /** The process ended, whichever way. */
        fun gone() {
            if (connection !== this) return
            connection = null
            val cancelled = cancelWanted
            cancelWanted = false
            runCatching { context.unbindService(this) }
            worker.execute { conclude(id, cancelled) }
        }
    }

    private fun conclude(id: String, cancelled: Boolean) {
        // Binder tells of the end a moment before the kernel has let go of the lock.
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (files.isRunning() && System.nanoTime() < deadline) Thread.sleep(20)
        val run = files.read()?.takeIf { it.id == id }
        if (run == null || cancelled && run.status == RunRecord.Status.RUNNING) {
            files.forget()
            files.cleanUp()
            current.value = PatchState.Idle
            return
        }
        val (state, failure) = settle(run)
        this.failure = failure
        current.value = state
    }

    /** The state [run], whose process is gone, ended in. */
    private fun settle(run: RunRecord): Pair<PatchState, PatchFailure?> {
        files.cleanUp()
        val result = when (run.status) {
            RunRecord.Status.DONE ->
                return (if (files.output.isFile) PatchState.Done(files.output) else PatchState.Idle) to null
            RunRecord.Status.CANCELLED -> null
            RunRecord.Status.FAILED -> (run.failure ?: PatchFailure.CRASHED) to run.detail
            // It did not get to say how it ended.
            RunRecord.Status.RUNNING -> exitOf(run.pid) to emptyList()
        }
        // Told once; the log stays.
        files.forget()
        val (failure, detail) = result ?: return PatchState.Idle to null
        return PatchState.Failed(failure.message(context.resources, detail), failure.outOfMemory) to failure
    }

    private fun exitOf(pid: Int): PatchFailure {
        if (pid == 0) return PatchFailure.NOT_STARTED
        val manager = context.getSystemService(ActivityManager::class.java)
        // Android records the end a little after it happened.
        repeat(20) {
            val exit = manager.getHistoricalProcessExitReasons(context.packageName, pid, 1).firstOrNull()
            if (exit != null) return PatchFailure.ofExit(exit.reason, exit.status, ActivityManager.isLowMemoryKillReportSupported())
            Thread.sleep(100)
        }
        return PatchFailure.KILLED
    }

    private fun finish(failure: PatchFailure) {
        this.failure = failure
        current.value = PatchState.Failed(failure.message(context.resources, emptyList()), failure.outOfMemory)
    }
}
