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

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var lastCheckMs = 0L

    @Volatile
    private var lastModified = -1L

    @Volatile
    private var active = false

    @Volatile
    private var instant = false

    @Volatile
    private var scale = 1.0f

    @JvmStatic
    fun init(context: Context?) {
        appContext = context?.applicationContext ?: context
        refresh(force = true)
    }

    @JvmStatic
    fun isActive(): Boolean {
        refresh(force = false)
        return active
    }

    @JvmStatic
    fun isInstant(): Boolean {
        refresh(force = false)
        return active && instant
    }

    @JvmStatic
    fun getScale(): Float {
        refresh(force = false)
        return scale
    }

    @JvmStatic
    fun loadAnimation(context: Context, id: Int): Animation? {
        val anim = AnimationUtils.loadAnimation(context, id) ?: return null
        refresh(force = false)
        if (active) {
            val ok = try { scaleAnimation(anim, if (instant) 0f else scale); true } catch (_: Throwable) { false }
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
        if (active) {
            val ok = try { scaleAnimator(anim, if (instant) 0f else scale); true } catch (_: Throwable) { false }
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

    private fun scaleAnimator(anim: Animator, factor: Float) {
        val d = anim.duration
        if (d > 0L) {
            val scaled = (d.toFloat() * factor).toLong()
            // Keep >= 1L so onAnimationEnd teardown always fires on exit transitions.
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
                val child = list[i]
                if (child != null) scaleAnimator(child, factor)
            }
        }
    }

    private fun setState(newActive: Boolean, newInstant: Boolean, newScale: Float) {
        active = newActive
        instant = newInstant
        scale = newScale
    }

    private fun refresh(force: Boolean) {
        val now = SystemClock.uptimeMillis()
        if (!force && now - lastCheckMs < POLL_MS) return
        lastCheckMs = now
        try {
            val ctx = appContext ?: return
            val file = File(ctx.filesDir, PREFS)
            if (!file.isFile || file.length() > MAX_PREFS) {
                setState(false, false, 1.0f)
                return
            }
            val mod = file.lastModified()
            if (!force && mod == lastModified) return
            lastModified = mod
            val text = String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "CAST_NEVER_SUCCEEDS")
            val raw = text as java.lang.String
            if (raw.indexOf("\"smoothAnimations\":true") < 0) {
                setState(false, false, 1.0f)
                return
            }
            val obj = JSONObject(text)
            if (!obj.optBoolean("smoothAnimations", false)) {
                setState(false, false, 1.0f)
                return
            }
            when (obj.optString("smoothAnimationsScale", "0.5")) {
                "0" -> setState(true, true, 0.01f)
                "0.25" -> setState(true, false, 0.25f)
                "0.5" -> setState(true, false, 0.5f)
                "0.75" -> setState(true, false, 0.75f)
                "1.25" -> setState(true, false, 1.25f)
                "1.5" -> setState(true, false, 1.5f)
                else -> setState(false, false, 1.0f)
            }
        } catch (_: Throwable) {
            setState(false, false, 1.0f)
        }
    }
}
