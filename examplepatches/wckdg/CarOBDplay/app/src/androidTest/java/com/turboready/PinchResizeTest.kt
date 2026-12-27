package com.turboready

import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.turboready.data.Prefs
import com.turboready.overlay.OverlayController
import com.turboready.service.MonitorService
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** A real two-finger pinch on the floating badge must resize it (second finger ends far outside the badge). */
@RunWith(AndroidJUnit4::class)
class PinchResizeTest {
    private val instr = InstrumentationRegistry.getInstrumentation()

    private fun pinch(cx: Float, cy: Float, from: Float, to: Float) {
        val ua = instr.uiAutomation
        val t0 = SystemClock.uptimeMillis()
        val props = Array(2) { MotionEvent.PointerProperties().apply { id = it; toolType = MotionEvent.TOOL_TYPE_FINGER } }
        fun coords(d: Float) = arrayOf(
            MotionEvent.PointerCoords().apply { x = cx - d; y = cy; pressure = 1f; size = 1f },
            MotionEvent.PointerCoords().apply { x = cx + d; y = cy; pressure = 1f; size = 1f },
        )
        fun ev(t: Long, action: Int, n: Int, d: Float) = MotionEvent.obtain(
            t0, t, action, n, props.copyOf(n).requireNoNulls(), coords(d).copyOf(n).requireNoNulls(),
            0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0,
        )
        var t = t0
        ua.injectInputEvent(ev(t, MotionEvent.ACTION_DOWN, 1, from), true)
        t += 20
        ua.injectInputEvent(ev(t, MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 2, from), true)
        val steps = 20
        for (i in 1..steps) {
            t += 25
            ua.injectInputEvent(ev(t, MotionEvent.ACTION_MOVE, 2, from + (to - from) * i / steps), true)
        }
        t += 20
        ua.injectInputEvent(ev(t, MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 2, to), true)
        t += 20
        ua.injectInputEvent(ev(t, MotionEvent.ACTION_UP, 1, to), true)
    }

    private fun waitBounds(): android.graphics.Rect? {
        repeat(80) {
            OverlayController.screenBounds?.let { return it }
            Thread.sleep(500)
        }
        return null
    }

    @Test
    fun pinchOutGrowsBadge_pinchInShrinksIt() {
        val ctx = instr.targetContext
        val saved = Prefs.current
        // known start: 3-item pill at 52 dp (narrow enough to grow)
        Prefs.update { it.copy(bubbleSizeDp = 52, pillItems = listOf(com.turboready.data.PillItem.TEMP, com.turboready.data.PillItem.RPM, com.turboready.data.PillItem.TURBO), shape = com.turboready.data.BubbleShape.PILL) }
        instr.runOnMainSync { MonitorService.start(ctx) }
        val b0 = waitBounds()
        assertNotNull("badge not on screen", b0)
        Thread.sleep(2000)
        val r0 = OverlayController.screenBounds!!
        val before = Prefs.current.bubbleSizeDp

        pinch(r0.exactCenterX(), r0.exactCenterY(), 10f, 260f)
        Thread.sleep(3000)
        val r1 = OverlayController.screenBounds!!
        val grown = Prefs.current.bubbleSizeDp
        assertTrue("size $before -> $grown", grown > before)
        assertTrue("width ${r0.width()} -> ${r1.width()}", r1.width() > r0.width())

        pinch(r1.exactCenterX(), r1.exactCenterY(), 200f, 20f)
        Thread.sleep(3000)
        val r2 = OverlayController.screenBounds!!
        val shrunk = Prefs.current.bubbleSizeDp
        assertTrue("size $grown -> $shrunk", shrunk < grown)
        android.util.Log.i("PinchResizeTest", "size $before -> $grown -> $shrunk dp, width ${r0.width()} -> ${r1.width()} -> ${r2.width()} px")
        // restore
        Prefs.update { saved }
        Thread.sleep(1500) // let SharedPreferences.apply() reach disk before the runner kills the process
    }
}
