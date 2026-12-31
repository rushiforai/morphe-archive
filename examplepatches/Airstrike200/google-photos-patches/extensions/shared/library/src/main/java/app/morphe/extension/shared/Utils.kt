package app.morphe.extension.shared

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.widget.Toast
import app.morphe.extension.shared.diagnostics.SessionLogManager
import app.morphe.extension.shared.patches.DeviceSpoofHelper
import app.morphe.extension.shared.patches.GmsCoreSupportPatch
import app.morphe.extension.shared.patches.NotificationChannelHelper
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.PhenotypeSeedData
import app.morphe.extension.shared.patches.PushTokens
import app.morphe.extension.shared.patches.toolkit.WifiGuard
import java.lang.ref.WeakReference
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * The app context, the current activity, threads and toasts. Patches hook [setContext] and rewrite
 * [getPatchesReleaseVersion].
 */
// Every public function is a static entry point other files call by name.
@Suppress("TooManyFunctions")
object Utils {
    private const val TABLET_MIN_WIDTH_DP = 600
    private const val BACKGROUND_THREADS = 8
    private const val BACKGROUND_QUEUE_CAPACITY = 256
    private const val IDLE_THREAD_KEEP_ALIVE_SECONDS = 10L
    private const val UNKNOWN = "Unknown"

    @Volatile private var context: Context? = null

    @Volatile private var activityRef = WeakReference<Activity>(null)

    private val versionNameOnce: String by lazy {
        runCatching { packageInfo().versionName }
            .onFailure { Logger.printException({ "Failed to get package info" }, it) }
            .getOrNull()
            .orEmpty()
            .ifEmpty { UNKNOWN }
    }

    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    // A full queue runs the task on the caller, the main thread included: waiting for a slot there
    // risks an ANR and dropping loses work, so a rare slow main-thread task is the lesser cost.
    private val backgroundThreadPool =
        ThreadPoolExecutor(
                BACKGROUND_THREADS,
                BACKGROUND_THREADS,
                IDLE_THREAD_KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS,
                ArrayBlockingQueue(BACKGROUND_QUEUE_CAPACITY),
                { runnable -> Thread(runnable).apply { priority = Thread.MAX_PRIORITY } },
                ThreadPoolExecutor.CallerRunsPolicy(),
            )
            .apply { allowCoreThreadTimeOut(true) }

    /** The manifest version of the patches used. The patch rewrites the body. */
    @Suppress("FunctionOnlyReturningConstant") // A patch replaces the body.
    @JvmStatic
    fun getPatchesReleaseVersion(): String = ""

    /** The app's version name, such as 7.40.0, or "Unknown". */
    @JvmStatic fun getAppVersionName(): String = versionNameOnce

    /** Injection point: patches pass the application or main activity context. */
    @JvmStatic
    fun setContext(appContext: Context) {
        Logger.printInfo { "Set context: $appContext" }
        context = appContext
        runCatching { SessionLogManager.initialize(appContext) }
            .onFailure { Logger.printInfo { "Session log failed to start: $it" } }
        if (appContext is Activity) {
            setActivity(appContext)
        }
        DeviceSpoofHelper.init(appContext)
        seedPhenotypeEarly(appContext)
        runCatching { PushTokens.resetIfMicroGChanged(appContext) }
            .onFailure { Logger.printInfo { "Push token reset failed: $it" } }
        runCatching { NotificationChannelHelper.ensureChannels(appContext) }
            .onFailure { Logger.printInfo { "ensureNotificationChannels failed: $it" } }
        runCatching { WifiGuard.start(appContext) }
            .onFailure { Logger.printInfo { "Wi-Fi guard failed to start: $it" } }
    }

    /** The context, logging an error when no hook has set it yet. */
    @JvmStatic
    fun getContext(): Context? {
        val current = context
        if (current == null) {
            Logger.printException { "Context is not set by extension hook, returning null" }
        }
        return current
    }

    @JvmStatic fun getContextOrNull(): Context? = context

    @JvmStatic fun getActivity(): Activity? = activityRef.get()

    @JvmStatic
    fun isTablet(): Boolean =
        context?.let { it.resources.configuration.smallestScreenWidthDp >= TABLET_MIN_WIDTH_DP }
            ?: false

    /** The system dark mode. */
    @JvmStatic
    fun isDarkModeEnabled(): Boolean {
        val nightMode =
            Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightMode == Configuration.UI_MODE_NIGHT_YES
    }

    @JvmStatic
    fun runOnBackgroundThread(task: Runnable) {
        backgroundThreadPool.execute(task)
    }

    /** Runs on the main thread later and logs anything the runnable throws. */
    @JvmStatic
    fun runOnMainThread(runnable: Runnable) {
        runOnMainThreadDelayed(runnable, 0)
    }

    /** Runs on the main thread after [delayMillis] and logs anything the runnable throws. */
    @JvmStatic
    fun runOnMainThreadDelayed(runnable: Runnable, delayMillis: Long) {
        mainHandler.postDelayed(
            {
                runCatching { runnable.run() }
                    .onFailure {
                        Logger.printException(
                            { "${runnable.javaClass.simpleName}: ${it.message}" },
                            it,
                        )
                    }
            },
            delayMillis,
        )
    }

    /** Safe to call from any thread. */
    @JvmStatic
    fun showToastShort(messageToToast: String) {
        showToast(messageToToast, ToastLength.SHORT)
    }

    /** Safe to call from any thread. */
    @JvmStatic
    fun showToastLong(messageToToast: String) {
        showToast(messageToToast, ToastLength.LONG)
    }

    /** Shows [dialog] unless [activity] is going away. Call on the main thread. */
    @JvmStatic
    @JvmOverloads
    fun showDialog(
        activity: Activity,
        dialog: Dialog,
        isCancelable: Boolean = true,
        onStartAction: DialogFragmentOnStartAction? = null,
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        dialog.setCancelable(isCancelable)
        if (onStartAction != null) {
            dialog.setOnShowListener { onStartAction.onStart(dialog) }
        }
        dialog.show()
    }

    @JvmStatic
    fun openLink(url: String) {
        runCatching {
                val intent =
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                Logger.printInfo { "Opening link with external browser: $intent" }
                checkNotNull(getContext()).startActivity(intent)
            }
            .onFailure { Logger.printException({ "openLink failure" }, it) }
    }

    @JvmStatic
    fun restartApp(context: Context) {
        val packageName = context.packageName
        val launch =
            checkNotNull(context.packageManager.getLaunchIntentForPackage(packageName)) {
                "No launch intent for $packageName"
            }
        // setPackage: required for implicit-looking intents from API 34.
        val restart = Intent.makeRestartActivityTask(launch.component).setPackage(packageName)
        context.startActivity(restart)
        // Kill at once, before the main looper can start HomeActivity inside the old process;
        // otherwise the system sees the new HomeActivity die without saved state and drops the
        // task.
        Process.killProcess(Process.myPid())
    }

    private fun setActivity(activity: Activity) {
        Logger.printInfo { "Set activity: $activity" }
        activityRef = WeakReference(activity)
        StartupActions.onActivitySet(activity)
    }

    private fun seedPhenotypeEarly(context: Context) {
        if (!PhenotypeFlagManager.isPatchIncluded() && !GmsCoreSupportPatch.isPatchIncluded()) {
            return
        }
        runCatching { PhenotypeSeedData.ensureSeeded(context) }
            .onFailure { Logger.printInfo { "seedPhenotypeEarly: PhenotypeSeedData failed: $it" } }
    }

    @Suppress("DEPRECATION") // The int-flags overload is the only one below API 33.
    private fun packageInfo(): PackageInfo {
        val current = checkNotNull(getContext())
        val manager = current.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            manager.getPackageInfo(current.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            manager.getPackageInfo(current.packageName, 0)
        }
    }

    private fun showToast(messageToToast: String, length: ToastLength) {
        val show = Runnable {
            val current = context
            if (current == null) {
                Logger.printException { "Cannot show toast (context is null): $messageToToast" }
            } else {
                Toast.makeText(current, messageToToast, length.duration).show()
            }
        }
        if (Looper.getMainLooper().isCurrentThread) {
            show.run()
        } else {
            runOnMainThread(show)
        }
    }

    /** Called with the dialog when [showDialog] shows it. */
    fun interface DialogFragmentOnStartAction {
        fun onStart(dialog: Dialog)
    }

    private enum class ToastLength(val duration: Int) {
        SHORT(Toast.LENGTH_SHORT),
        LONG(Toast.LENGTH_LONG),
    }
}
