package app.mapsvoice.cards

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** The README's pictures (.github/screenshots, made after each regular release): pictures of the card and its settings, at the car's 1920 x 1080 and 200 dpi, with sample readings. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [29], qualifiers = "w1536dp-h864dp-land-notnight-200dpi")
class ShotsTest {
    private fun font(weight: Int) = Typeface.createFromFile(File(System.getenv("FONTS"), "gs$weight.ttf"))

    private val own = Bundle().apply {
        val ids = arrayOf("levels", "range", "tyres", "fuel_use", "distance", "openings")
        putStringArray("order", ids); putStringArray("hidden", emptyArray())
        putString("colour", "cosmos_black"); putBoolean("sunroof", false); putBoolean("litres", true); putString("trim", "Dynamic")
        putStringArray("part_ids", ids)
        putStringArray("part_names", arrayOf("Battery and fuel", "Gear and range", "Tyre pressure", "Fuel use", "Distance", "Doors and windows"))
        putStringArray("part_notes", arrayOf("The level and range of each", "Electric and fuel range together",
            "On a drawing of the car, which also shows open doors", "Measured, and the car's own average", "Total, electric and hybrid", "Which ones are open"))
        putStringArray("colour_ids", arrayOf("cosmos_black", "arctic_white", "harbour_grey", "quartz_blue"))
        putStringArray("colour_names", arrayOf("Cosmos Black", "Arctic White", "Harbour Grey", "Quartz Blue"))
    }

    /** BYD Destroyer Services' steering-wheel icon (ic_mono.xml), tinted for the light Dusty Nebula card. */
    private fun wheelIcon(): Bitmap {
        val size = 96
        val b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = androidx.core.graphics.PathParser.createPathFromPathData(
            "M54,29 A25,25 0 1,1 54,79 A25,25 0 1,1 54,29 Z " +
                "M37.5,48.5 A17,17 0 0,1 70.5,48.5 Q62,45.5 54,45.5 Q46,45.5 37.5,48.5 Z " +
                "M37.2,55.5 Q44.2,56.5 47.8,60.5 L49.5,70.2 A17,17 0 0,1 37.2,55.5 Z " +
                "M70.8,55.5 A17,17 0 0,1 58.5,70.2 L60.2,60.5 Q63.8,56.5 70.8,55.5 Z",
        )
        p.fillType = android.graphics.Path.FillType.EVEN_ODD
        c.save()
        // Center and scale the 50-unit wheel inside the 96px icon canvas.
        val s = size / 54f
        c.translate(size / 2f - 54f * s, size / 2f - 54f * s)
        c.scale(s, s)
        c.drawPath(p, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1C1B20.toInt() })
        c.restore()
        return b
    }

    private fun values(doors: IntArray, unit: String = "psi") = Bundle().apply {
        putString("status", "ok"); putBoolean("dark", false); putString("theme", "dusty_nebula")
        putParcelable("app_icon", wheelIcon()); putBundle("destroyer05", own)
        putBundle("car", Bundle().apply {
            putString("theme", "dusty_nebula")
            putString("pressure_unit", unit); putInt("battery", 78); putInt("range_electric", 42); putInt("fuel", 56); putInt("range_fuel", 640)
            putIntArray("tyres", intArrayOf(240, 238, 241, 237)); putIntArray("tyre_temps", intArrayOf(34, 34, 31, 31))
            putIntArray("lights", intArrayOf(1, 1, 0, 0, 0)); putIntArray("doors", doors); putIntArray("windows", intArrayOf(0, -1, -1, -1))
            putString("gear", "D"); putString("drive_mode", "hev"); putString("drive_style", "normal"); putDouble("fuel_use", 3.9); putString("fuel_use_state", "ok"); putInt("fuel_use_km", 210); putDouble("fuel_use_margin", 0.3)
            putDouble("fuel_use_car", 3.6); putDouble("fuel_use_car_50", 4.5)
            putInt("distance", 12345); putInt("distance_electric", 8000); putInt("distance_hybrid", 4345)
        })
    }

    private fun idle(times: Int) = repeat(times) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }

    private fun shot(name: String, width: Int, height: Int, then: (ComposeView) -> Unit = {}, content: ComposeView.(Fonts) -> Unit) {
        assumeTrue("only for the README pictures (SHOTS and FONTS set)", System.getenv("SHOTS") != null)
        var crash: Throwable? = null
        Thread.setDefaultUncaughtExceptionHandler { _, error -> crash = error }
        val a = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val view = ComposeView(a)
        view.content(Fonts(font(400), font(500)))
        a.setContentView(FrameLayout(a).apply { addView(view, FrameLayout.LayoutParams(width, height)) })
        idle(60)
        then(view)
        idle(60)
        assertNull(crash?.stackTraceToString(), crash)
        val b = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(b))
        File(System.getenv("SHOTS"), "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun touch(v: ComposeView, x: Float, ys: List<Float>) {
        val start = SystemClock.uptimeMillis()
        fun send(action: Int, y: Float) {
            val e = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action, x, y, 0)
            v.dispatchTouchEvent(e); e.recycle(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
        send(MotionEvent.ACTION_DOWN, ys.first())
        ys.drop(1).forEach { send(MotionEvent.ACTION_MOVE, it) }
        send(MotionEvent.ACTION_UP, ys.last())
    }

    @Test fun card() = shot("card", 500, 930) { f -> setContent { CarCard(values(IntArray(6)), f) {} } }
    /** Scrolled to the end, with a door open. */
    @Test fun scrolled() = shot("scrolled", 500, 930, { v ->
        repeat(3) { touch(v, 250f, (0..20).map { 850f - 35f * it }); idle(40) }
    }) { f -> setContent { CarCard(values(intArrayOf(1, 0, 0, 0, 0, 0)), f) {} } }
    /** The card's three sizes at the car's own full height, about 692 dp (865 px; 16 dp between two cards): a third, two thirds, full (not in the README). */
    private fun sized(size: String, unit: String = "psi") = values(IntArray(6), unit).apply { putString("size", size) }
    @Test fun third() = shot("third", 500, 275) { f -> setContent { CarCard(sized("third"), f) {} } }
    @Test fun medium() = shot("medium", 500, 570) { f -> setContent { CarCard(sized("two_thirds"), f) {} } }
    @Test fun full() = shot("full", 500, 865) { f -> setContent { CarCard(sized("full"), f) {} } }
    /** Portrait (1080 x 1920): one card across the bottom at its two sizes, and beside the music card; also at 240 dpi's width. */
    private fun wide(size: String) = sized(size).apply { putBoolean("wide", true) }
    @Test fun wideThird() = shot("wide-third", 925, 188) { f -> setContent { CarCard(wide("third"), f) {} } }
    @Test fun wideMedium() = shot("wide-medium", 925, 275) { f -> setContent { CarCard(wide("two_thirds"), f) {} } }
    @Test fun wideNarrow() = shot("wide-narrow", 650, 275) { f -> setContent { CarCard(wide("two_thirds"), f) {} } }
    @Test fun wideMiddle() = shot("wide-middle", 780, 275) { f -> setContent { CarCard(wide("two_thirds"), f) {} } }
    @Test fun pair() = shot("pair", 363, 178) { f -> setContent { CarCard(sized("third").apply { putBoolean("pair", true) }, f) {} } }
    /** The rear fog lamp on too: the beam sign must not move. */
    @Test fun mediumFog() = shot("medium-fog", 500, 570) { f -> setContent { CarCard(sized("two_thirds").apply {
        getBundle("car")!!.putIntArray("lights", intArrayOf(1, 1, 0, 0, 0, 0, 1)) }, f) {} } }
    @Test fun mediumKpa() = shot("medium-kpa", 500, 570) { f -> setContent { CarCard(sized("two_thirds", "kpa"), f) {} } }
    /** In kPa, to see that it fits (not in the README). */
    @Test fun kpa() = shot("kpa", 500, 930) { f -> setContent { CarCard(values(IntArray(6), "kpa"), f) {} } }
    @Test fun settings() = shot("settings", 1100, WRAP_CONTENT) { f -> setContent { CarSettings(values(IntArray(6)), f) {} } }
}
