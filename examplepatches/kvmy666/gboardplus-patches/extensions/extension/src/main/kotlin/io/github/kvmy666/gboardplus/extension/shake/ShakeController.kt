package io.github.kvmy666.gboardplus.extension.shake

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.undo.UndoEngine
import kotlin.math.sqrt

/**
 * The sensor side of shake-to-undo, split out so the lifecycle is testable without a real
 * accelerometer.
 */
interface SensorBinder {
    fun hasAccelerometer(context: Context): Boolean
    fun register(context: Context, listener: SensorEventListener): Boolean
    fun unregister(listener: SensorEventListener)
}

/** Production binder over [SensorManager]; every call is guarded and content-free. */
internal object AndroidSensorBinder : SensorBinder {
    @Volatile
    private var manager: SensorManager? = null

    override fun hasAccelerometer(context: Context): Boolean = try {
        sensorManager(context)?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
    } catch (t: Throwable) {
        logOnce("has", t)
        false
    }

    override fun register(context: Context, listener: SensorEventListener): Boolean = try {
        val sm = sensorManager(context) ?: return false
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return false
        sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
        true
    } catch (t: Throwable) {
        logOnce("register", t)
        false
    }

    override fun unregister(listener: SensorEventListener) {
        try {
            manager?.unregisterListener(listener)
        } catch (t: Throwable) {
            logOnce("unregister", t)
        }
    }

    private fun sensorManager(context: Context): SensorManager? =
        manager ?: (context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager)
            ?.also { manager = it }

    private fun logOnce(what: String, t: Throwable) {
        GbpLog.once("shake:sensor:$what:${t.javaClass.name}", "shake sensor $what failed: ${t.javaClass.simpleName}")
    }
}

/**
 * Shake-to-undo lifecycle: register only while the keyboard is visible and the feature is
 * on, debounce spikes, marshal to the main thread and offer the Cancel/Undo alert.
 *
 * Port of the module's `registerShake` / `unregisterShake` / `onShakeDetected`
 * (`GboardPlusHook.kt:843-904`). The H5 fix is in [io.github.kvmy666.gboardplus.extension.GbpRuntime]:
 * `onFinishInputView` now calls [unregister] before its process gate, so the listener really
 * goes away when the keyboard hides.
 */
object ShakeController {

    /** |a|/g spike to count as a shake (module constant). */
    internal const val SHAKE_BASE_THRESHOLD_G = 2.7f

    /** One shake = one prompt (module constant). */
    internal const val SHAKE_COOLDOWN_MS = 800L

    /** Test seam; production uses [AndroidSensorBinder]. */
    internal var binderForTest: SensorBinder? = null

    private val binder: SensorBinder get() = binderForTest ?: AndroidSensorBinder

    @Volatile
    private var registered = false

    @Volatile
    private var listener: SensorEventListener? = null

    @Volatile
    private var sensitivity = 1.0f

    @Volatile
    private var lastShakeMs = 0L

    @Volatile
    private var serviceRef: InputMethodService? = null

    @Volatile
    private var anchorRef: View? = null

    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /** Register once when both the undo master and the shake toggle are on. Idempotent. */
    @JvmStatic
    @Synchronized
    fun register(context: Context) {
        try {
            if (registered) return
            val app = context.applicationContext ?: context
            if (!GbpPrefs.bool(app, "undo_enabled") || !GbpPrefs.bool(app, "shake_undo_enabled")) return
            sensitivity = GbpPrefs.float(app, "shake_sensitivity").takeIf { it > 0f } ?: 1.0f
            if (!binder.hasAccelerometer(app)) {
                GbpLog.once("shake:noaccel", "shake: no accelerometer — disabled")
                return
            }
            val l = listener ?: createListener(app).also { listener = it }
            if (!binder.register(app, l)) {
                GbpLog.once("shake:regfail", "shake: register failed")
                return
            }
            registered = true
            GbpLog.log("shake: registered")
        } catch (t: Throwable) {
            logOnce("register", t)
        }
    }

    /** Idempotent and safe from any thread; the H5 path calls this unconditionally. */
    @JvmStatic
    @Synchronized
    fun unregister() {
        try {
            if (!registered) return
            val l = listener ?: return
            binder.unregister(l)
            registered = false
            GbpLog.log("shake: unregistered")
        } catch (t: Throwable) {
            logOnce("unregister", t)
        }
    }

    /** Anchor registration: the toolbar the centered alert attaches to. */
    @JvmStatic
    fun onToolbarReady(service: InputMethodService, toolbar: View) {
        serviceRef = service
        anchorRef = toolbar
    }

    /** Called when the keyboard hides; the alert anchor is gone with the input view. */
    @JvmStatic
    fun onKeyboardHidden() {
        unregister()
        serviceRef = null
        anchorRef = null
    }

    internal fun isRegisteredForTest(): Boolean = registered

    /** Clear process state between tests (the fake binder is installed separately). */
    internal fun resetForTest() {
        registered = false
        listener = null
        lastShakeMs = 0L
        serviceRef = null
        anchorRef = null
        sensitivity = 1.0f
    }

    private fun createListener(context: Context): SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            try {
                val gx = e.values[0] / SensorManager.GRAVITY_EARTH
                val gy = e.values[1] / SensorManager.GRAVITY_EARTH
                val gz = e.values[2] / SensorManager.GRAVITY_EARTH
                val gForce = sqrt(gx * gx + gy * gy + gz * gz)
                val threshold = SHAKE_BASE_THRESHOLD_G / sensitivity.coerceIn(0.1f, 2.0f)
                if (gForce <= threshold) return
                val now = SystemClock.uptimeMillis()
                if (now - lastShakeMs < SHAKE_COOLDOWN_MS) return // debounce
                lastShakeMs = now
                // Sensor thread → marshal to main before touching the IC / UI.
                mainHandler.post { onShakeDetected(context) }
            } catch (t: Throwable) {
                logOnce("sensor", t)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    // Runs on the MAIN thread. A shake offers to restore the last deletion via a
    // Cancel/Undo alert — never auto-applies. No-op if nothing to undo.
    private fun onShakeDetected(context: Context) {
        try {
            if (!GbpPrefs.bool(context, "undo_enabled") || !GbpPrefs.bool(context, "shake_undo_enabled")) return
            if (UndoAlert.isShowing()) return
            val service = serviceRef ?: return
            val anchor = anchorRef ?: return
            if (!anchor.isShown) return
            if (!UndoEngine.hasUndo()) {
                GbpLog.once("shake:nothing", "shake: nothing to undo")
                return
            }
            GbpLog.log("shake: detected -> alert")
            UndoAlert.show(context, service, anchor)
        } catch (t: Throwable) {
            logOnce("detect", t)
        }
    }

    private fun logOnce(what: String, t: Throwable) {
        GbpLog.once("shake:$what:${t.javaClass.name}", "shake $what failed: ${t.javaClass.simpleName}")
    }
}
