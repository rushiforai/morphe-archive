package app.bettercord.anim

import android.animation.Animator
import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.content.Context
import android.os.SystemClock
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.AnimationUtils
import org.json.JSONObject
import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files

/**
 * Native animation speed engine for Bettercord (#13).
 *
 * Scales duration-based native Android animations cleanly on hardware VSYNC without warping
 * Reanimated or React Native frame clocks (which caused view-removal ghosting when C++ UI
 * worklets, gesture handlers, and Choreographer frames drifted out of sync):
 * 1. Reanimated 4 C++ Reduced Motion (`NativeProxy.getIsReducedMotion` on `0x Instant`)
 * 2. Reanimated 4 CSS platform transitions (`DurationScale.effectiveScale`)
 * 3. Android `react-native-screens` fragment push/pop & FormSheet transitions
 * 4. Native Discord overlay `AnimatorInflater` modals (`getClosingAnimator` / window attach)
 *
 * Clamps scaled non-zero Android View/Animator durations to `>= 1L` ms so AndroidX
 * `FragmentManager` and Animator listeners always dispatch `onAnimationEnd` and detach exiting views.
 */
object AnimationSpeed {
    private const val PREFS = "bettercord-settings.json"
    private const val MAX_PREFS = 4L * 1024L * 1024L
    private const val POLL_MS = 400L

    private class SpeedState(val active: Boolean, val instant: Boolean, val scale: Float)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var lastCheckMs = 0L

    @Volatile
    private var lastModified = -1L

    @Volatile
    private var state = SpeedState(false, false, 1.0f)

    private val refreshLock = Any()

    @JvmStatic
    fun init(context: Context?) {
        appContext = context?.applicationContext ?: context
        refresh(force = true)
    }

    @JvmStatic
    fun isActive(): Boolean {
        refresh(force = false)
        return state.active
    }

    @JvmStatic
    fun isInstant(): Boolean {
        refresh(force = false)
        val s = state
        return s.active && s.instant
    }

    @JvmStatic
    fun getScale(): Float {
        refresh(force = false)
        return state.scale
    }

    @JvmStatic
    fun loadAnimation(context: Context, id: Int): Animation? {
        val anim = AnimationUtils.loadAnimation(context, id) ?: return null
        refresh(force = false)
        val s = state
        if (s.active) {
            val ok = try { scaleAnimation(anim, if (s.instant) 0f else s.scale); true } catch (_: Throwable) { false }
            if (!ok) return anim
        }
        return anim
    }

    @JvmStatic
    fun loadAnimator(context: Context, id: Int): Animator? {
        val anim = AnimatorInflater.loadAnimator(context, id) ?: return null
        return wrapAnimator(anim)
    }

    @JvmStatic
    fun wrapAnimator(anim: Animator?): Animator? {
        if (anim == null) return null
        refresh(force = false)
        val s = state
        if (s.active) {
            val ok = try { scaleAnimator(anim, if (s.instant) 0f else s.scale); true } catch (_: Throwable) { false }
            if (!ok) return anim
        }
        return anim
    }

    private fun scaleAnimation(anim: Animation, factor: Float) {
        val d = anim.duration
        if (d > 0L) {
            val scaled = (d.toFloat() * factor).toLong()
            // Never set 0L: AndroidX FragmentManager leaks exiting views if end callbacks skip a frame.
            anim.duration = if (scaled > 1L) scaled else 1L
        }
        val offset = anim.startOffset
        if (offset > 0L) {
            val scaled = (offset.toFloat() * factor).toLong()
            anim.startOffset = if (scaled > 0L) scaled else 0L
        }
        if (anim is AnimationSet) {
            val list = anim.animations ?: return
            for (i in 0 until list.size) {
                val child = list[i]
                if (child != null) scaleAnimation(child, factor)
            }
        }
    }

    private fun scaleAnimatorDelays(anim: Animator, factor: Float) {
        val delay = anim.startDelay
        if (delay > 0L) {
            val scaled = (delay.toFloat() * factor).toLong()
            anim.startDelay = if (scaled > 0L) scaled else 0L
        }
        if (anim is AnimatorSet) {
            val list = anim.childAnimations ?: return
            for (i in 0 until list.size) {
                val child = list[i]
                if (child != null) scaleAnimatorDelays(child, factor)
            }
        }
    }

    private fun scaleAnimator(anim: Animator, factor: Float) {
        val d = anim.duration
        if (d > 0L) {
            val scaled = (d.toFloat() * factor).toLong()
            // Keep >= 1L so onAnimationEnd teardown always fires on exit transitions.
            // AnimatorSet.setDuration() already propagates duration to children.
            anim.duration = if (scaled > 1L) scaled else 1L
        }
        val delay = anim.startDelay
        if (delay > 0L) {
            val scaled = (delay.toFloat() * factor).toLong()
            anim.startDelay = if (scaled > 0L) scaled else 0L
        }
        if (anim is AnimatorSet) {
            val list = anim.childAnimations ?: return
            for (i in 0 until list.size) {
                val child = list[i] ?: continue
                if (d > 0L) scaleAnimatorDelays(child, factor)
                else scaleAnimator(child, factor)
            }
        }
    }

    private fun setState(newActive: Boolean, newInstant: Boolean, newScale: Float) {
        state = SpeedState(newActive, newInstant, newScale)
    }

    private fun refresh(force: Boolean) {
        val now = SystemClock.uptimeMillis()
        if (!force && now - lastCheckMs < POLL_MS) return
        val ok = synchronized(refreshLock) {
            refreshLocked(force)
        }
        if (!ok) {
            setState(false, false, 1.0f)
        }
    }

    private fun refreshLocked(force: Boolean): Boolean {
        val now2 = SystemClock.uptimeMillis()
        if (!force && now2 - lastCheckMs < POLL_MS) return true
        try {
            val ctx = appContext ?: return true
            val file = File(ctx.filesDir, PREFS)
            if (!file.isFile || file.length() > MAX_PREFS) {
                setState(false, false, 1.0f)
                lastModified = -1L
                lastCheckMs = now2
                return true
            }
            val mod = file.lastModified()
            if (!force && mod == lastModified) {
                lastCheckMs = now2
                return true
            }
            val text = String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)
            lastModified = mod
            lastCheckMs = now2
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "CAST_NEVER_SUCCEEDS")
            val raw = text as java.lang.String
            if (raw.indexOf("\"smoothAnimations\"") < 0) {
                return false
            }
            val obj = JSONObject(text)
            if (!obj.optBoolean("smoothAnimations", false)) {
                return false
            }
            when (obj.optString("smoothAnimationsScale", "0.5")) {
                "0" -> setState(true, true, 0.01f)
                "0.25" -> setState(true, false, 0.25f)
                "0.5" -> setState(true, false, 0.5f)
                "0.75" -> setState(true, false, 0.75f)
                "1.25" -> setState(true, false, 1.25f)
                "1.5" -> setState(true, false, 1.5f)
                else -> return false
            }
            return true
        } catch (_: Throwable) {
            lastCheckMs = SystemClock.uptimeMillis()
            return false
        }
    }
}
