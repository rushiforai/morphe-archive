package app.morphe.extension.shared

import android.app.Activity
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import app.morphe.extension.shared.diagnostics.DiagnosticsDialog
import app.morphe.extension.shared.diagnostics.SessionLogManager
import app.morphe.extension.shared.patches.toolkit.ExportQueueDialog
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog
import app.morphe.extension.shared.patches.toolkit.QueuePrompt
import app.morphe.extension.shared.ui.Dialogs
import java.util.concurrent.atomic.AtomicBoolean

/**
 * What happens once the first activity is known: launcher shortcuts, their action, crash prompt.
 */
internal object StartupActions {
    private const val ACTION_EXTRA = "morphe_action"
    private const val LAUNCH_ACTION_DELAY_MS = 350L
    private const val CRASH_PROMPT_DELAY_MS = 1_500L

    private val shortcutsRegistered = AtomicBoolean(false)
    private val crashChecked = AtomicBoolean(false)

    fun onActivitySet(activity: Activity) {
        checkLastSessionCrash(activity)
        registerShortcuts(activity)
        handleLaunchAction(activity)
    }

    private fun registerShortcuts(activity: Activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return
        }
        if (!activity.javaClass.name.endsWith("HomeActivity")) {
            return
        }
        if (shortcutsRegistered.getAndSet(true)) {
            return
        }
        runCatching {
                val manager = activity.getSystemService(ShortcutManager::class.java)
                val launch = activity.packageManager.getLaunchIntentForPackage(activity.packageName)
                if (manager != null && launch != null) {
                    manager.setDynamicShortcuts(
                        LaunchAction.entries.map { shortcut(activity, launch, it) }
                    )
                }
            }
            .onFailure { Logger.printInfo { "Launcher shortcuts failed: $it" } }
    }

    private fun shortcut(activity: Activity, launch: Intent, action: LaunchAction): ShortcutInfo {
        val intent =
            Intent(launch)
                .setAction(Intent.ACTION_VIEW)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(ACTION_EXTRA, action.extra)
        val builder =
            ShortcutInfo.Builder(activity, action.shortcutId)
                .setShortLabel(action.shortLabel)
                .setLongLabel(action.longLabel)
                .setIntent(intent)
        val icon = activity.applicationInfo.icon
        if (icon != 0) {
            builder.setIcon(Icon.createWithResource(activity, icon))
        }
        return builder.build()
    }

    private fun handleLaunchAction(activity: Activity) {
        val intent = activity.intent ?: return
        val extra = intent.getStringExtra(ACTION_EXTRA) ?: return
        intent.removeExtra(ACTION_EXTRA)
        val prompt = QueuePrompt.fromExtra(intent.getStringExtra(QueuePrompt.EXTRA))
        intent.removeExtra(QueuePrompt.EXTRA)
        val action = LaunchAction.fromExtra(extra) ?: return
        Utils.runOnMainThreadDelayed(
            {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    when (action) {
                        LaunchAction.OPEN_TOOLKIT -> NativeToolkitDialog.show(activity)
                        LaunchAction.OPEN_QUEUE -> ExportQueueDialog.show(activity, prompt)
                    }
                }
            },
            LAUNCH_ACTION_DELAY_MS,
        )
    }

    private fun checkLastSessionCrash(activity: Activity) {
        if (crashChecked.getAndSet(true)) {
            return
        }
        // The session log lives on disk, so it is read off the main thread.
        Utils.runOnBackgroundThread {
            lastSessionCrash()?.let { crash ->
                Utils.runOnMainThreadDelayed(
                    { showCrashRecovery(activity, crash) },
                    CRASH_PROMPT_DELAY_MS,
                )
            }
        }
    }

    private fun lastSessionCrash(): LastSessionCrash? =
        runCatching {
                if (SessionLogManager.didLastSessionCrash()) {
                    LastSessionCrash(SessionLogManager.getLastCrashSummary())
                } else {
                    null
                }
            }
            .onFailure { Logger.printInfo { "Could not read the last session: $it" } }
            .getOrNull()

    private fun showCrashRecovery(activity: Activity, crash: LastSessionCrash) {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        runCatching {
                Dialogs.builder(activity)
                    .setTitle("Crash recovery")
                    .setMessage(crashRecoveryMessage(crash.summary))
                    .setNegativeButton("Dismiss", null)
                    .setPositiveButton("View & export") { _, _ ->
                        DiagnosticsDialog.show(activity)
                    }
                    .show()
            }
            .onFailure {
                Toast.makeText(
                        activity,
                        "Photos recovered from a crash. Check Diagnostics in Settings.",
                        Toast.LENGTH_LONG,
                    )
                    .show()
            }
    }
}

internal data class LastSessionCrash(val summary: String?)

internal enum class LaunchAction(
    val extra: String,
    val shortcutId: String,
    val shortLabel: String,
    val longLabel: String,
) {
    OPEN_TOOLKIT(
        "open_toolkit",
        "morphe_open_toolkit",
        "Free up storage",
        "Free up Google storage",
    ),
    OPEN_QUEUE("open_queue", "morphe_open_queue", "Export queue", "Open the export queue");

    companion object {
        fun fromExtra(extra: String): LaunchAction? = entries.firstOrNull { it.extra == extra }
    }
}

internal fun crashRecoveryMessage(summary: String?): String = buildString {
    append("Google Photos recovered from a crash in the previous session.")
    if (!summary.isNullOrEmpty()) {
        append("\n\n").append(summary)
    }
    append("\n\nWould you like to inspect or export the crash log?")
}
