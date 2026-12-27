package tw.pamogug.runner

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.ServiceInfo
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import android.util.DisplayMetrics
import tw.pamogug.core.DeviceSpec
import tw.pamogug.core.PatchListener
import tw.pamogug.core.PatchRequest
import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.engine.KeyException
import java.io.File
import java.io.IOException
import java.nio.channels.FileLock
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.math.max

/**
 * The patch process. It takes one run, writes how that ended to [RunFiles], and ends; every run gets a
 * fresh heap that way, and ending the process is the one reliable way to stop the patcher half way.
 */
class PatcherService : Service() {
    private val files by lazy { RunFiles(this) }
    private val notifications by lazy { getSystemService(NotificationManager::class.java) }
    private val main = Handler(Looper.getMainLooper())
    private val ended = AtomicBoolean()
    private var client: Messenger? = null
    private var lock: FileLock? = null
    private var run: RunRecord? = null
    private var state = PatchState.Running(PatchStep.LOADING)
    @Volatile private var log: RunLog? = null
    @Volatile private var spaceNeeded = 0L
    /** Takes heap away from a run, in debug builds, to test how much one needs and what happens without. */
    @Volatile private var ballast: List<ByteArray> = emptyList()

    override fun onCreate() {
        super.onCreate()
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.runner_channel), NotificationManager.IMPORTANCE_LOW),
        )
        startForeground(NOTIFICATION, progressNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> cancel()
            ACTION_RUN -> if (run == null) begin(intent)
            else -> if (run == null) stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun begin(intent: Intent) {
        val waiting = files.read()
        // Not the run the app is waiting for: it gave up on this one, or a run is going on elsewhere.
        if (waiting == null || waiting.id != intent.getStringExtra(EXTRA_ID) || waiting.status != RunRecord.Status.RUNNING) return stopSelf()
        lock = files.tryLock() ?: return stopSelf()
        val started = waiting.copy(pid = Process.myPid())
        run = started
        files.write(started)

        val log = RunLog(files.newLog()).also { log = it }
        log.captureLibraries()
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            // A thread of the patcher. Android would show a crash dialog where the app shows the failure.
            end(failed(e))
        }
        val input = File(requireNotNull(intent.getStringExtra(EXTRA_INPUT)))
        val patches = intent.getStringArrayListExtra(EXTRA_PATCHES)?.toSet()
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
            ballast = List(intent.getIntExtra(EXTRA_BALLAST, 0)) { ByteArray(MB.toInt()) }
        thread(name = "patch") {
            end(
                try {
                    patch(log, input, patches)
                    started.copy(status = RunRecord.Status.DONE)
                } catch (e: Throwable) {
                    failed(e)
                },
            )
        }
    }

    private fun patch(log: RunLog, input: File, patches: Set<String>?) {
        val heap = HeapWatch(log)
        log.line("${packageName} ${packageManager.getPackageInfo(packageName, 0).versionName}, pid ${Process.myPid()}")
        log.line("${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (${Build.VERSION.SDK_INT}), ${Build.SUPPORTED_ABIS.joinToString()}")
        files.cleanUp()

        val bundled = BundledPatches(this, files.bundles)
        val bundle = bundled.file()
        bundled.prune(bundle)
        val engine = BundledPatches.engine()

        val supported = engine.supported(bundle)
        val info = try {
            engine.inspect(input)
        } catch (e: Exception) {
            throw PatchFailureException(PatchFailure.UNREADABLE, cause = e)
        }
        log.line("Maps ${info.versionName} (${info.versionCode}), split ${info.split}, ${input.length() / MB} MB")
        MapsInput.problemOf(info, supported)?.let { fail(it) }
        val abis = Build.SUPPORTED_64_BIT_ABIS.toList()
        val abi = MapsInput.abiFor(input, abis) ?: fail(InputProblem.MissingParts(abis.first()))

        spaceNeeded = input.length() * SPACE_FACTOR
        if (filesDir.usableSpace < spaceNeeded) throw PatchFailureException(PatchFailure.NO_SPACE)

        val keys = KeyStorage(files.keys)
        val key = try {
            keys.ensure()
        } catch (e: KeyException) {
            throw PatchFailureException(PatchFailure.KEY_DAMAGED, cause = e)
        }
        log.hide(key.password)
        keys.prune()

        val request = PatchRequest(input, bundle, files.output, files.work, key, deviceSpec(abi), patches)
        log.line("Patches: ${patches?.sorted()?.joinToString() ?: "default"}; $abi, ${request.device?.densityDpi} dpi")
        engine.run(
            request,
            object : PatchListener {
                override fun step(step: PatchStep) {
                    heap.report()
                    log.line("== $step")
                    progress(PatchState.Running(step))
                }
                override fun patch(name: String, done: Int, total: Int) = progress(PatchState.Running(PatchStep.PATCHING, name, done, total))
                override fun log(message: String) = log.line(message)
            },
        )
        heap.report()
        log.line("Done, ${files.output.length() / MB} MB")
    }

    private fun fail(problem: InputProblem): Nothing =
        PatchFailure.of(problem).let { (failure, detail) -> throw PatchFailureException(failure, detail) }

    private fun deviceSpec(abi: String): DeviceSpec {
        val system = Resources.getSystem().configuration.locales
        return DeviceSpec(listOf(abi), (0 until system.size()).map { system[it].toLanguageTag() }, DisplayMetrics.DENSITY_DEVICE_STABLE)
    }

    private fun failed(e: Throwable): RunRecord {
        log?.error(e)
        var (failure, detail) = describe(e)
        if (failure == PatchFailure.NO_SPACE) detail = listOf((max(spaceNeeded - filesDir.usableSpace, 0) / MB + 1).toString())
        return requireNotNull(run).copy(status = RunRecord.Status.FAILED, failure = failure, detail = detail)
    }

    private fun progress(running: PatchState.Running) {
        main.post {
            if (ended.get()) return@post
            state = running
            notifications.notify(NOTIFICATION, progressNotification())
            tell()
        }
    }

    private fun tell() {
        val message = Message.obtain(null, MESSAGE_STATE).apply {
            data = Bundle().apply {
                putString(KEY_STEP, state.step.name)
                putString(KEY_PATCH, state.patch)
                putInt(KEY_DONE, state.done)
                putInt(KEY_TOTAL, state.total)
            }
        }
        try {
            client?.send(message)
        } catch (_: RemoteException) {
            client = null
        }
    }

    /** Ends the run and the process. The app learns of it by the process being gone, and reads the record. */
    private fun end(result: RunRecord) {
        if (!ended.compareAndSet(false, true)) return
        try {
            files.write(result)
        } catch (_: IOException) {
            // The disk is full. A run that failed is done with its scratch space; if even that does not help,
            // the app reads the end from Android's own records.
            files.work.deleteRecursively()
            runCatching { files.write(result) }
        }
        // After a cancel this process may still be writing its output. The app deletes that once it is gone.
        when (result.status) {
            RunRecord.Status.DONE -> notifyEnd(R.string.runner_done)
            RunRecord.Status.FAILED -> notifyEnd(R.string.runner_failed)
            else -> stopForeground(STOP_FOREGROUND_REMOVE)
        }
        // Before the process ends, or Android might start the service again.
        stopSelf()
        main.post { Process.killProcess(Process.myPid()) }
    }

    private fun cancel() {
        val current = run ?: return stopSelf()
        log?.line("Cancelled")
        end(current.copy(status = RunRecord.Status.CANCELLED))
    }

    private fun notifyEnd(text: Int) {
        stopForeground(STOP_FOREGROUND_REMOVE)
        notifications.notify(
            NOTIFICATION_END,
            Notification.Builder(this, CHANNEL).setSmallIcon(R.drawable.runner_patch).setContentTitle(getString(text))
                .setContentIntent(openApp()).setAutoCancel(true).build(),
        )
    }

    private fun progressNotification(): Notification {
        val running = state
        val text = when (running.step) {
            PatchStep.LOADING -> getString(R.string.runner_loading)
            PatchStep.MERGING -> getString(R.string.runner_merging)
            PatchStep.PATCHING -> getString(R.string.runner_patching, running.done, running.total)
            PatchStep.WRITING -> getString(R.string.runner_writing)
            PatchStep.SIGNING -> getString(R.string.runner_signing)
        }
        val cancel = PendingIntent.getService(this, 0, Intent(this, PatcherService::class.java).setAction(ACTION_CANCEL), PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.runner_patch)
            .setContentTitle(getString(R.string.runner_running))
            .setContentText(text)
            .setProgress(PatchStep.entries.size, running.step.ordinal, false)
            .setContentIntent(openApp())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(Notification.Action.Builder(null, getString(R.string.runner_cancel), cancel).build())
            .build()
    }

    private fun openApp(): PendingIntent? = packageManager.getLaunchIntentForPackage(packageName)
        ?.let { PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE) }

    /** Android 15 and later give this type of service six hours a day. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        run?.let { end(it.copy(status = RunRecord.Status.FAILED, failure = PatchFailure.KILLED)) } ?: stopSelf()
    }

    override fun onBind(intent: Intent): IBinder = Messenger(
        Handler(Looper.getMainLooper()) { message ->
            when (message.what) {
                MESSAGE_HELLO -> { client = message.replyTo; tell() }
                MESSAGE_CANCEL -> cancel()
            }
            true
        },
    ).binder

    /** Logs how much of the heap a run takes, which decides on which phones it can work. */
    private class HeapWatch(private val log: RunLog) {
        private val runtime = Runtime.getRuntime()
        @Volatile private var peak = 0L

        init {
            thread(isDaemon = true, name = "heap") {
                while (true) {
                    peak = max(peak, runtime.totalMemory() - runtime.freeMemory())
                    Thread.sleep(100)
                }
            }
        }

        fun report() {
            val process = runCatching { File("/proc/self/status").readLines().first { it.startsWith("VmHWM") }.filter(Char::isDigit).toLong() / 1024 }
            log.line("Heap: peak ${peak / MB} of ${runtime.maxMemory() / MB} MB; process: peak ${process.getOrNull()} MB")
        }
    }

    internal companion object {
        const val ACTION_RUN = "tw.pamogug.runner.RUN"
        const val ACTION_CANCEL = "tw.pamogug.runner.CANCEL"
        const val EXTRA_ID = "id"
        const val EXTRA_INPUT = "input"
        const val EXTRA_PATCHES = "patches"
        const val EXTRA_BALLAST = "ballast"

        const val MESSAGE_HELLO = 1
        const val MESSAGE_CANCEL = 2
        const val MESSAGE_STATE = 3
        const val KEY_STEP = "step"
        const val KEY_PATCH = "patch"
        const val KEY_DONE = "done"
        const val KEY_TOTAL = "total"

        const val NOTIFICATION_END = 7302
        private const val NOTIFICATION = 7301
        private const val CHANNEL = "patching"
        private const val MB = 1024 * 1024L

        /** How much a run needs in terms of the input: the merged, the unsigned and the patched APK, and unpacked parts. */
        private const val SPACE_FACTOR = 5L

        fun describe(e: Throwable): Pair<PatchFailure, List<String>> {
            val chain = generateSequence(e) { it.cause }.take(20).toList()
            chain.firstNotNullOfOrNull { it as? PatchFailureException }?.let { return it.failure to it.detail }
            if (chain.any { it is OutOfMemoryError }) return PatchFailure.HEAP_FULL to emptyList()
            if (chain.any { it is IOException && "ENOSPC" in it.message.orEmpty() }) return PatchFailure.NO_SPACE to emptyList()
            // The outer one names the patch, the inner one the reason.
            val text = listOf(chain.first(), chain.last()).distinct().joinToString(": ") { it.message ?: it.javaClass.simpleName }
            return PatchFailure.PATCH_ERROR to listOf(text)
        }
    }
}
