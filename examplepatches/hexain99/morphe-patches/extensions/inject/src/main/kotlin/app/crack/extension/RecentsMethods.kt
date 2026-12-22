package app.crack.extension

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.WindowManager
import java.util.Collections
import java.util.WeakHashMap

/**
 * Blanks the app's screen in the Recents list while still allowing screenshots.
 *
 * While a script asks for it, each activity gets `FLAG_SECURE` when it pauses, before Android
 * takes the picture Recents shows, and loses it again when it resumes. The flag is on only while
 * the app is in the background, so screenshots of the app itself keep working. A flag the activity
 * had already set is left alone.
 */
internal object RecentsMethods {
    @Volatile
    private var hide = false
    private var listening = false

    /** Activities this class secured. Touched only on the main thread, where lifecycle callbacks run. */
    private val secured: MutableSet<Activity> = Collections.newSetFromMap(WeakHashMap())

    @Synchronized
    fun setHide(hide: Boolean) {
        this.hide = hide
        val application = ScriptLoader.context as? Application
        if (!listening && application != null) {
            application.registerActivityLifecycleCallbacks(Callbacks)
            listening = true
        }
    }

    private object Callbacks : Application.ActivityLifecycleCallbacks {
        override fun onActivityPaused(activity: Activity) {
            if (!hide) return
            val window = activity.window
            if (window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0) return
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            secured.add(activity)
        }

        override fun onActivityResumed(activity: Activity) {
            if (secured.remove(activity)) activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        }

        override fun onActivityStarted(activity: Activity) {
        }

        override fun onActivityStopped(activity: Activity) {
        }

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
        }

        override fun onActivityDestroyed(activity: Activity) {
            secured.remove(activity)
        }
    }
}
