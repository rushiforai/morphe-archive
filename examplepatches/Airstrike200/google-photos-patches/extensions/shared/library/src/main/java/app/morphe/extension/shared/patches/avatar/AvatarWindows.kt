package app.morphe.extension.shared.patches.avatar

import android.app.Activity
import android.os.SystemClock
import android.view.View
import app.morphe.extension.shared.Logger
import java.util.Collections
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicBoolean

/** Whether a window scan may be skipped when one ran moments ago. */
internal enum class ScanMode {
    FORCED,
    THROTTLED,
}

/**
 * Watches every window of the app (the account menu and the account chooser are their own windows)
 * and refreshes the avatars in each when it lays out or gains focus.
 */
internal object AvatarWindows {
    private const val SCAN_THROTTLE_MILLIS = 100L
    private const val LAYOUT_THROTTLE_MILLIS = 300L

    private val observedRoots: MutableSet<View> = Collections.newSetFromMap(WeakHashMap())
    private val isScanErrorLogged = AtomicBoolean()
    @Volatile private var lastScanUptime = 0L
    @Volatile private var lastLayoutUptime = 0L

    /** Hooks [root]'s layout and focus changes once, and refreshes it now. Main thread. */
    fun observe(activity: Activity, root: View) {
        if (!observedRoots.add(root)) return
        val observer = root.viewTreeObserver
        observer.addOnGlobalLayoutListener {
            val now = SystemClock.uptimeMillis()
            if (now - lastLayoutUptime >= LAYOUT_THROTTLE_MILLIS) {
                lastLayoutUptime = now
                AvatarSurfaces.refresh(activity, root)
                scanAll(activity, ScanMode.THROTTLED)
            }
        }
        observer.addOnWindowFocusChangeListener {
            AvatarSurfaces.refresh(activity, root)
            scanAll(activity, ScanMode.FORCED)
        }
        AvatarSurfaces.refresh(activity, root)
    }

    /** Refreshes the activity's decor view and every other window root of the app. Main thread. */
    fun scanAll(activity: Activity, mode: ScanMode) {
        if (activity.isFinishing || activity.isDestroyed) return
        val now = SystemClock.uptimeMillis()
        val isThrottled =
            when (mode) {
                ScanMode.FORCED -> false
                ScanMode.THROTTLED -> now - lastScanUptime < SCAN_THROTTLE_MILLIS
            }
        if (isThrottled) return
        lastScanUptime = now
        runCatching {
            activity.window?.peekDecorView()?.let { AvatarSurfaces.refresh(activity, it) }
        }
        runCatching {
                windowRoots().forEach { root ->
                    observe(activity, root)
                    AvatarSurfaces.refresh(activity, root)
                }
            }
            .onFailure { error ->
                if (isScanErrorLogged.compareAndSet(false, true)) {
                    Logger.printException(
                        { "Could not scan all window roots for avatar injection" },
                        error,
                    )
                }
            }
    }

    private fun windowRoots(): List<View> {
        // Dialogs and popups are not reachable from the activity; WindowManagerGlobal lists them.
        val globalClass = Class.forName("android.view.WindowManagerGlobal")
        val global = globalClass.getMethod("getInstance").invoke(null)
        val views = globalClass.getDeclaredField("mViews").apply { isAccessible = true }.get(global)
        return (views as? List<*>).orEmpty().filterIsInstance<View>()
    }
}
