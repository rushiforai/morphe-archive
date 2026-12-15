@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package app.bettercord.diag

import android.content.Context
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.graphics.drawable.LayerDrawable
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import org.json.JSONObject
import java.io.File
import java.util.WeakHashMap
import java.util.Collections

/**
 * Eliminates GIF scrolling jank in ChatListView (#27): pauses animated GIF/WebP drawables during
 * RecyclerView fast flings (SCROLL_STATE_SETTLING = 2) and resumes only animations paused by ScrollPerf on IDLE (0).
 * Tracks state per RecyclerView and clears on detach so stale flings never freeze animations globally.
 */
object ScrollPerf {
    private const val PREFS = "bettercord-settings.json"
    private const val MAX_PREFS = 4 * 1024 * 1024

    @Volatile private var app: Context? = null
    @Volatile private var cachedEnabled = false
    @Volatile private var lastCheckMs = 0L
    @Volatile private var lastMtime = -1L
    private val configLock = Any()
    private val flingingViews: MutableMap<Any, Boolean> = Collections.synchronizedMap(WeakHashMap())
    private val attachedViews: MutableMap<View, Boolean> = Collections.synchronizedMap(WeakHashMap())
    private val pausedDrawables: MutableMap<Drawable, Boolean> = Collections.synchronizedMap(WeakHashMap())

    @JvmStatic
    fun init(context: Context?) {
        if (app == null && context != null) {
            app = context.applicationContext ?: context
        }
    }

    private fun isEnabled(): Boolean {
        val now = SystemClock.uptimeMillis()
        if (now - lastCheckMs < 1500L) return cachedEnabled
        synchronized(configLock) {
            val now2 = SystemClock.uptimeMillis()
            if (now2 - lastCheckMs < 1500L) return cachedEnabled
            lastCheckMs = now2
            return try {
                val c = app ?: return false
                if (File(File(c.filesDir, "bettercord-files"), "safe-mode.flag").isFile) {
                    cachedEnabled = false
                    return false
                }
                val file = File(c.filesDir, PREFS)
                if (!file.isFile || file.length() > MAX_PREFS) {
                    cachedEnabled = false
                    return false
                }
                val mtime = file.lastModified()
                if (mtime == lastMtime) return cachedEnabled
                lastMtime = mtime
                val text = String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8)
                @Suppress("CAST_NEVER_SUCCEEDS")
                val raw = text as java.lang.String
                if (raw.indexOf("\"performanceBoost\"") < 0) {
                    cachedEnabled = false
                    return false
                }
                val json = JSONObject(text)
                val on = !json.optBoolean("masterPause", false) && json.optBoolean("performanceBoost", false) && json.optBoolean("perfPauseScrollGifs", true)
                cachedEnabled = on
                on
            } catch (_: Throwable) {
                cachedEnabled = false
                false
            }
        }
    }

    @JvmStatic
    fun shouldAutoPlay(original: Boolean): Boolean {
        if (!original || !isEnabled()) return original
        return flingingViews.isEmpty()
    }

    @JvmStatic
    fun onScrollStateChanged(recyclerView: Any?, state: Int) {
        if (recyclerView == null) return
        if (!isEnabled()) {
            flingingViews.remove(recyclerView)
            return
        }
        val shouldPause = state == 1 || state == 2 // SCROLL_STATE_DRAGGING or SCROLL_STATE_SETTLING
        if (recyclerView is View && attachedViews.put(recyclerView, java.lang.Boolean.TRUE) == null) {
            recyclerView.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {}
                override fun onViewDetachedFromWindow(v: View) {
                    flingingViews.remove(v)
                    attachedViews.remove(v)
                }
            })
        }
        val wasPaused = flingingViews.containsKey(recyclerView)
        if (shouldPause == wasPaused) return
        if (shouldPause) flingingViews.put(recyclerView, java.lang.Boolean.TRUE)
        else flingingViews.remove(recyclerView)
        if (recyclerView is ViewGroup) {
            try {
                toggleAnimations(recyclerView, !shouldPause, 0)
            } catch (_: Throwable) { }
        }
    }

    private fun toggleAnimations(group: ViewGroup, play: Boolean, depth: Int) {
        if (depth > 12) return
        val count = group.childCount
        var i = 0
        while (i < count) {
            val child: View = group.getChildAt(i)
            if (child is ImageView) {
                val d = child.drawable
                if (d != null) toggleDrawable(d, play, 0)
            } else if (child is ViewGroup) {
                toggleAnimations(child, play, depth + 1)
            }
            i++
        }
    }

    private fun toggleDrawable(d: Drawable, play: Boolean, depth: Int) {
        if (depth > 6) return
        if (d is Animatable) {
            try {
                if (play) {
                    if (pausedDrawables.remove(d) != null) d.start()
                } else if (d.isRunning) {
                    pausedDrawables.put(d, java.lang.Boolean.TRUE)
                    d.stop()
                }
            } catch (_: Throwable) { }
        }
        if (d is DrawableWrapper) {
            val inner = d.drawable
            if (inner != null && inner !== d) toggleDrawable(inner, play, depth + 1)
        }
        if (d is LayerDrawable) {
            val layers = d.numberOfLayers
            var li = 0
            while (li < layers) {
                val layer = d.getDrawable(li)
                if (layer != null && layer !== d) toggleDrawable(layer, play, depth + 1)
                li++
            }
        }
        val cur = d.current
        if (cur !== d) toggleDrawable(cur, play, depth + 1)
    }
}
