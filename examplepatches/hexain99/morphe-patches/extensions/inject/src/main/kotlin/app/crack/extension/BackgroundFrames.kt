package app.crack.extension

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Choreographer
import com.facebook.react.internal.ChoreographerProvider
import com.facebook.react.modules.core.ReactChoreographer

/**
 * The frames React Native runs JavaScript timers on, which go on while [BackgroundService] keeps the
 * app running.
 *
 * React Native fires every timer from a frame callback, `setTimeout(0)` included, and `fetch` hands
 * its response over in one. From Android 15 QPR2 on, a phone may send apps no frames while the screen
 * is off, and Samsung's One UI is reported to send none to an app in the background, so a task there
 * would get no answer until the user returns. While [keepRunning] is on, a callback whose frame does
 * not arrive runs without it.
 */
internal object BackgroundFrames : ChoreographerProvider, ChoreographerProvider.Choreographer {
    /** How often a missing frame is looked for. */
    private const val CHECK_INTERVAL_MS = 100L

    /** How long a frame may take to arrive: several times as long as on any screen. */
    private const val LATE_MS = 50L

    private val main = Handler(Looper.getMainLooper())

    /** The callback waiting for a frame, and since when. React Native posts only one at a time. Guarded by this object. */
    private var waiting: Choreographer.FrameCallback? = null
    private var waitingSince = 0L

    /** Android's frames, on the main thread. */
    private lateinit var frames: Choreographer

    private val onFrame = Choreographer.FrameCallback { run(it) }

    private val check = object : Runnable {
        override fun run() {
            val late = synchronized(BackgroundFrames) {
                waiting != null && SystemClock.uptimeMillis() - waitingSince >= LATE_MS
            }
            if (late) {
                frames.removeFrameCallback(onFrame)
                run(System.nanoTime())
            }
            main.postDelayed(this, CHECK_INTERVAL_MS)
        }
    }

    /** Has React Native take its frames from here. The first provider it is given stays, so this runs before React Native starts. */
    fun install() = ReactChoreographer.initialize(this)

    /** Whether frames go on when Android sends none. Called on the main thread. */
    fun keepRunning(on: Boolean) {
        main.removeCallbacks(check)
        if (on) main.post(check)
    }

    /** Called by React Native on the main thread, before it posts anything. */
    override fun getChoreographer(): ChoreographerProvider.Choreographer {
        frames = Choreographer.getInstance()
        return this
    }

    override fun postFrameCallback(callback: Choreographer.FrameCallback): Unit = synchronized(this) {
        waiting = callback
        waitingSince = SystemClock.uptimeMillis()
        frames.postFrameCallback(onFrame)
    }

    override fun removeFrameCallback(callback: Choreographer.FrameCallback): Unit = synchronized(this) {
        waiting = null
        frames.removeFrameCallback(onFrame)
    }

    private fun run(frameTimeNanos: Long) {
        val callback = synchronized(this) { waiting.also { waiting = null } }
        callback?.doFrame(frameTimeNanos)
    }
}
