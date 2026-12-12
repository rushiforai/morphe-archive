package app.morphe.extension.shared.patches.toolkit

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import app.morphe.extension.shared.Logger
import java.util.concurrent.Executors

/**
 * Runs one Safe Offload re-upload/trash check when woken by [JobScheduler], letting Android freeze
 * or reclaim Photos between checks with no wake lock held.
 */
class SafeOffloadJobService : JobService() {
    private val worker = Executors.newSingleThreadExecutor { task ->
        Thread(task, "MorpheOffloadJob").apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY - 1
        }
    }

    override fun onStartJob(params: JobParameters): Boolean {
        worker.execute {
            try {
                MediaExportEngine.getInstance(applicationContext).verifyPendingUploads()
            } catch (expected: Exception) {
                Logger.printException({ "Safe Offload scheduled check failed" }, expected)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = true

    override fun onDestroy() {
        super.onDestroy()
        worker.shutdownNow()
    }

    companion object {
        private const val JOB_ID = 0x4D5059

        @JvmStatic
        fun schedule(context: Context, delayMs: Long, deadlineMs: Long) {
            val app = context.applicationContext
            val scheduler = app.getSystemService(JobScheduler::class.java) ?: return
            val info =
                JobInfo.Builder(JOB_ID, ComponentName(app, SafeOffloadJobService::class.java))
                    .setMinimumLatency(delayMs)
                    .setOverrideDeadline(deadlineMs)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(false)
                    .build()
            runCatching { scheduler.schedule(info) }
                .onFailure {
                    Logger.printException({ "Could not schedule Safe Offload check" }, it)
                }
        }

        @JvmStatic
        fun cancel(context: Context) {
            val scheduler =
                context.applicationContext.getSystemService(JobScheduler::class.java) ?: return
            runCatching { scheduler.cancel(JOB_ID) }
                .onFailure { Logger.printException({ "Could not cancel Safe Offload check" }, it) }
        }
    }
}
