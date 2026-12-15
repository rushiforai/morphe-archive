@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "DEPRECATION")

package app.bettercord.diag

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import java.io.File

/**
 * Isolated trampoline Activity (:bettercord_restart process) implementing the ProcessPhoenix relaunch flow.
 * Running in its own foreground process prevents Android 10-16 Background Activity Launch (BAL) blocks
 * and avoids killing the target process before ActivityTaskManager finishes delivering the relaunch Intent.
 */
class RestartActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetPid = intent?.getIntExtra(EXTRA_TARGET_PID, -1) ?: -1
        val pkg = intent?.getStringExtra(EXTRA_PACKAGE) ?: packageName
        val cls = intent?.getStringExtra(EXTRA_COMPONENT)

        val launch = try {
            if (cls != null && cls.length > 0) {
                Intent.makeRestartActivityTask(ComponentName(pkg, cls))
            } else {
                val base = packageManager.getLaunchIntentForPackage(pkg)
                val comp = base?.component
                if (comp != null) Intent.makeRestartActivityTask(comp) else base
            }
        } catch (_: Throwable) {
            packageManager.getLaunchIntentForPackage(pkg)
        }
        launch?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

        Thread(object : Runnable {
            override fun run() {
                if (targetPid > 0 && targetPid != Process.myPid()) {
                    try { Process.killProcess(targetPid) } catch (_: Throwable) { }
                    var waited = 0
                    val procDir = File("/proc/" + targetPid)
                    while (waited < 1200 && procDir.exists()) {
                        try { Thread.sleep(40L) } catch (_: Throwable) { break }
                        waited += 40
                    }
                }
                try { Thread.sleep(140L) } catch (_: Throwable) { }
                Handler(Looper.getMainLooper()).post(object : Runnable {
                    override fun run() {
                        try {
                            if (launch != null) {
                                startActivity(launch)
                                overridePendingTransition(0, 0)
                            }
                        } catch (_: Throwable) { }
                        try { finishAndRemoveTask() } catch (_: Throwable) {
                            try { finish() } catch (_: Throwable) { }
                        }
                        try { overridePendingTransition(0, 0) } catch (_: Throwable) { }
                        Handler(Looper.getMainLooper()).postDelayed(object : Runnable {
                            override fun run() {
                                try { Process.killProcess(Process.myPid()) } catch (_: Throwable) { }
                            }
                        }, 240L)
                    }
                })
            }
        }, "bettercord-trampoline").start()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Ignore Back while trampoline relaunches Discord.
    }

    companion object {
        const val EXTRA_TARGET_PID = "bc_target_pid"
        const val EXTRA_PACKAGE = "bc_pkg"
        const val EXTRA_COMPONENT = "bc_cls"
    }
}
