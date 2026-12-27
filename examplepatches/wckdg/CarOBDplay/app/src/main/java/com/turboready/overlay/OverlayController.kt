package com.turboready.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Point
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import com.turboready.core.LiveState
import com.turboready.data.AppSettings
import com.turboready.data.DiagLog
import com.turboready.data.Prefs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Floating badge above all apps. The window is only as big as the badge and FLAG_NOT_FOCUSABLE,
 * so navigation and music stay fully usable. FLAG_SPLIT_TOUCH is NOT set, so a second finger that
 * lands outside the badge still belongs to the gesture (pinch-to-resize works on a tiny badge).
 */
class OverlayController(
    private val ctx: Context,
    private val onHiddenChanged: (hiddenUntilWallMs: Long) -> Unit,
) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val main = Handler(Looper.getMainLooper())
    private val density = ctx.resources.displayMetrics.density
    private fun dp(v: Float) = (v * density).roundToInt()

    private val bubble = BubbleView(ctx)
    private val panel = PanelView(ctx)
    private var bubbleAdded = false
    private var panelAdded = false
    private var panelDone = false
    private var hidden = false
    private var suppressed = false
    private var settings: AppSettings = Prefs.current
    private var liveSizeDp = settings.bubbleSizeDp.toFloat()
    private var last = LiveState()
    private var snapAnim: ValueAnimator? = null

    private val flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN

    private fun newParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        flags,
        PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private val bp = newParams()
    private val pp = newParams()

    private val hidePanelR = Runnable { hidePanel() }
    private val unhideR = Runnable { unhide() }

    init {
        configureBubble()
        @SuppressLint("ClickableViewAccessibility")
        bubble.setOnTouchListener { _, e -> onTouch(e) }
        panel.setOnClickListener { hidePanel() }
    }

    private fun configureBubble() {
        bubble.maxWidthPx = screenSize().x - dp(8f)
        bubble.configure(liveSizeDp, settings.shape, settings.opacity)
    }

    fun canDraw() = Settings.canDrawOverlays(ctx)

    // ------------------------------------------------------------ settings / render

    fun applySettings(s: AppSettings) {
        val old = settings
        settings = s
        if (!scaling) liveSizeDp = s.bubbleSizeDp.toFloat()
        configureBubble()
        if (!s.overlayEnabled) {
            hidePanel(); removeBubble(); return
        }
        if (bubbleAdded && (s.posX < 0 || s.posY < 0) && (old.posX >= 0 || old.posY >= 0)) {
            placeDefault(); safeUpdate()
        }
        render(last)
        if (bubbleAdded && (old.shape != s.shape || old.pillItems != s.pillItems || old.labelMode != s.labelMode ||
                (!scaling && old.bubbleSizeDp != s.bubbleSizeDp))
        ) {
            main.post { clampPos(); safeUpdate() }
        }
        ensureShown()
    }

    private var lastW = 0

    fun render(st: LiveState) {
        last = st
        bubble.setModel(BadgeModels.build(st, settings))
        // cooldown prepends the turbo cell -> pill gets wider; keep it on screen
        val w = bw()
        if (bubbleAdded && w != lastW && !dragging && !scaling) main.post { clampPos(); safeUpdate() }
        lastW = w
        if (panelAdded) panel.bind(st, panelDone, settings.theme, settings.lang)
        if (!bubbleAdded) ensureShown()
    }

    /** Hide while the dashboard is on screen. */
    fun setSuppressed(b: Boolean) {
        if (b == suppressed) return
        suppressed = b
        if (b) { hidePanel(); removeBubble() } else { ensureShown(); render(last) }
    }

    // ------------------------------------------------------------ windows

    private fun ensureShown() {
        if (!settings.overlayEnabled || hidden || suppressed || bubbleAdded || !canDraw()) return
        bubble.setModel(BadgeModels.build(last, settings))
        if (settings.posX < 0 || settings.posY < 0) placeDefault() else { bp.x = settings.posX; bp.y = settings.posY }
        clampPos()
        try {
            wm.addView(bubble, bp)
            bubbleAdded = true
            publishBounds()
        } catch (e: Exception) {
            DiagLog.i("OVERLAY", "Cannot show badge: ${e.message}")
        }
    }

    private fun removeBubble() {
        snapAnim?.cancel()
        if (bubbleAdded) runCatching { wm.removeViewImmediate(bubble) }
        bubbleAdded = false
    }

    private fun safeUpdate() {
        if (bubbleAdded) runCatching { wm.updateViewLayout(bubble, bp) }
        publishBounds()
    }

    private fun publishBounds() {
        screenBounds = if (bubbleAdded) android.graphics.Rect(bp.x, bp.y, bp.x + bw(), bp.y + bh()) else null
    }

    private fun screenSize(): Point =
        if (Build.VERSION.SDK_INT >= 30) {
            wm.currentWindowMetrics.bounds.let { Point(it.width(), it.height()) }
        } else {
            Point().also {
                @Suppress("DEPRECATION")
                wm.defaultDisplay.getRealSize(it)
            }
        }

    private fun bw() = bubble.desiredW()
    private fun bh() = bubble.desiredH()

    private fun placeDefault() {
        val s = screenSize()
        bp.x = s.x - bw() - dp(6f)
        bp.y = (s.y * 0.3f).toInt()
    }

    private fun clampPos() {
        val s = screenSize()
        bp.x = bp.x.coerceIn(0, max(0, s.x - bw()))
        bp.y = bp.y.coerceIn(0, max(0, s.y - bh()))
    }

    fun onScreenChanged() {
        main.post {
            configureBubble()
            clampPos(); safeUpdate()
            if (settings.snapToEdge) snapToEdge(save = false)
            hidePanel()
        }
    }

    private fun savePos() {
        val x = bp.x; val y = bp.y
        Prefs.update { it.copy(posX = x, posY = y) }
    }

    // ------------------------------------------------------------ touch

    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var dragging = false
    private var armed = false
    private var longFired = false
    private var scaling = false
    private var multiTouch = false
    private var scaleStart = 0f
    private var pinchStartSpan = 1f
    private val slop = max(10, ViewConfiguration.get(ctx).scaledTouchSlop)

    private val armR = Runnable {
        armed = true
        bubble.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
    private val longR = Runnable {
        longFired = true
        bubble.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        hideFor(HIDE_MS)
        Toast.makeText(ctx, "TurboReady hidden for 10 min", Toast.LENGTH_SHORT).show()
    }

    /** Distance between the first two fingers. */
    private fun span(e: MotionEvent): Float =
        if (e.pointerCount < 2) 0f else hypot(e.getX(1) - e.getX(0), e.getY(1) - e.getY(0)).coerceAtLeast(1f)

    /**
     * Own pinch handling (ScaleGestureDetector needs ~27 mm finger distance before it reacts,
     * far too much for a tiny badge). Size follows the ratio of finger distances.
     */
    private fun onPinch(e: MotionEvent) {
        val sp = span(e)
        if (sp <= 1f) return
        if (!scaling) {
            if (kotlin.math.abs(sp - pinchStartSpan) < dp(4f)) return
            scaling = true
            pinchStartSpan = sp
            scaleStart = liveSizeDp
            return
        }
        resizeLive((scaleStart * sp / pinchStartSpan).coerceIn(MIN_SIZE_DP, MAX_SIZE_DP))
    }

    private fun endPinch() {
        if (!scaling) return
        val v = liveSizeDp.roundToInt()
        Prefs.update { it.copy(bubbleSizeDp = v) }
        scaling = false
    }

    /** Resize around the badge centre; text and icons scale with it. */
    private fun resizeLive(sizeDp: Float) {
        val ow = bw(); val oh = bh()
        liveSizeDp = sizeDp
        configureBubble()
        // pill already as wide as the screen: don't let the stored size run away past what is shown
        liveSizeDp = min(liveSizeDp, bubble.sizePx / density + 1f)
        val nw = bw(); val nh = bh()
        bp.x -= (nw - ow) / 2
        bp.y -= (nh - oh) / 2
        clampPos(); safeUpdate()
    }

    private fun cancelPending() {
        main.removeCallbacks(armR); main.removeCallbacks(longR)
    }

    private fun onTouch(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                snapAnim?.cancel()
                downX = e.rawX; downY = e.rawY
                startX = bp.x; startY = bp.y
                dragging = false; armed = false; longFired = false; multiTouch = false
                main.postDelayed(armR, ARM_MS)
                main.postDelayed(longR, LONG_MS)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                // second finger: pinch-to-resize, no drag / tap / long-press
                if (!multiTouch) pinchStartSpan = span(e)
                multiTouch = true
                dragging = false
                cancelPending()
                hidePanel()
            }
            MotionEvent.ACTION_MOVE -> {
                if (multiTouch) { if (e.pointerCount >= 2) onPinch(e); return true }
                if (longFired) return true
                val dx = e.rawX - downX
                val dy = e.rawY - downY
                val dist = hypot(dx, dy)
                // accidental-touch guard: drag only after moving > slop, or after a short hold
                if (!dragging && (dist > slop || (armed && dist > dp(3f)))) {
                    dragging = true
                    cancelPending()
                    hidePanel()
                }
                if (dragging) {
                    bp.x = startX + dx.toInt()
                    bp.y = startY + dy.toInt()
                    clampPos(); safeUpdate()
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (e.pointerCount <= 2) endPinch()
            }
            MotionEvent.ACTION_UP -> {
                cancelPending()
                endPinch()
                when {
                    multiTouch -> { if (settings.snapToEdge) snapToEdge(save = true) else savePos() }
                    dragging -> if (settings.snapToEdge) snapToEdge(save = true) else savePos()
                    !longFired -> togglePanel()
                }
                dragging = false
                multiTouch = false
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelPending()
                endPinch()
                if (dragging || multiTouch) savePos()
                dragging = false
                multiTouch = false
            }
        }
        return true
    }

    private fun snapToEdge(save: Boolean) {
        if (!bubbleAdded) return
        val s = screenSize()
        val margin = dp(4f)
        val target = if (bp.x + bw() / 2 < s.x / 2) margin else s.x - bw() - margin
        snapAnim?.cancel()
        snapAnim = ValueAnimator.ofInt(bp.x, target).apply {
            duration = 220
            interpolator = DecelerateInterpolator()
            addUpdateListener { bp.x = it.animatedValue as Int; safeUpdate() }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (save) savePos()
                }
            })
            start()
        }
    }

    // ------------------------------------------------------------ details panel

    private fun togglePanel() {
        if (panelAdded) hidePanel() else showPanel(PANEL_MS, done = false)
    }

    private fun showPanel(durationMs: Long, done: Boolean) {
        if (!bubbleAdded) return
        panelDone = done
        panel.bind(last, done, settings.theme, settings.lang)
        panel.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val pw = panel.measuredWidth
        val ph = panel.measuredHeight
        val s = screenSize()
        val gap = dp(6f)
        val belowOrAbove = bw() > s.x / 3
        if (belowOrAbove) {
            // wide pill: put the panel under (or above) it
            pp.x = (bp.x + bw() / 2 - pw / 2).coerceIn(0, max(0, s.x - pw))
            pp.y = if (bp.y + bh() + gap + ph < s.y) bp.y + bh() + gap else bp.y - ph - gap
        } else {
            pp.x = if (bp.x + bw() / 2 > s.x / 2) bp.x - pw - gap else bp.x + bw() + gap
            pp.y = bp.y + bh() / 2 - ph / 2
        }
        pp.x = pp.x.coerceIn(0, max(0, s.x - pw))
        pp.y = pp.y.coerceIn(0, max(0, s.y - ph))
        try {
            if (panelAdded) wm.updateViewLayout(panel, pp) else { wm.addView(panel, pp); panelAdded = true }
        } catch (e: Exception) {
            DiagLog.i("OVERLAY", "Panel: ${e.message}")
        }
        main.removeCallbacks(hidePanelR)
        main.postDelayed(hidePanelR, durationMs)
    }

    private fun hidePanel() {
        main.removeCallbacks(hidePanelR)
        if (panelAdded) runCatching { wm.removeViewImmediate(panel) }
        panelAdded = false
        panelDone = false
    }

    fun onCooldownFinished() {
        if (bubbleAdded) showPanel(DONE_MS, done = true)
    }

    // ------------------------------------------------------------ hide

    fun hideFor(ms: Long) {
        hidden = true
        hidePanel(); removeBubble()
        main.removeCallbacks(unhideR)
        main.postDelayed(unhideR, ms)
        onHiddenChanged(System.currentTimeMillis() + ms)
    }

    fun unhide() {
        hidden = false
        main.removeCallbacks(unhideR)
        ensureShown()
        render(last)
        onHiddenChanged(0)
    }

    fun destroy() {
        main.removeCallbacksAndMessages(null)
        hidePanel(); removeBubble()
    }

    companion object {
        const val HIDE_MS = 10 * 60 * 1000L
        const val PANEL_MS = 5000L
        const val DONE_MS = 10_000L
        const val ARM_MS = 250L
        const val LONG_MS = 1200L
        const val MIN_SIZE_DP = 32f
        const val MAX_SIZE_DP = 130f

        /** Current on-screen badge rectangle (for instrumentation tests), null when not shown. */
        @Volatile
        var screenBounds: android.graphics.Rect? = null
            private set
    }
}
