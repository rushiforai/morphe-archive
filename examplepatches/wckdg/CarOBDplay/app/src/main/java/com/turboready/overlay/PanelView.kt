package com.turboready.overlay

import com.turboready.core.Labels
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.turboready.core.ConnStatus
import com.turboready.core.CooldownState
import com.turboready.core.LiveState
import com.turboready.core.TempLevel
import com.turboready.data.BadgeTheme
import java.util.Locale

/** Expanded details card: oil, coolant, rpm, load, speed, turbo load. */
class PanelView(ctx: Context) : LinearLayout(ctx) {
    private val d = resources.displayMetrics.density
    private val title = text(15f, medium = true).apply { letterSpacing = 0.12f; isSingleLine = true }
    private val accentBar = View(ctx)
    private val values = mutableMapOf<String, TextView>()
    private val labels = mutableListOf<TextView>()
    private val status = text(10.5f).apply { setTextColor(Palette.SILVER); letterSpacing = 0.04f }

    init {
        orientation = VERTICAL
        val ph = (14 * d).toInt(); val pv = (10 * d).toInt()
        setPadding(ph, pv, ph, pv)
        addView(title, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        addView(accentBar, LayoutParams((22 * d).toInt(), (2 * d).toInt()).apply { topMargin = (4 * d).toInt(); bottomMargin = (8 * d).toInt() })
        accentBar.setBackgroundColor(Palette.RED)
        for (k in listOf("OIL", "COOLANT", "RPM", "LOAD", "SPEED", "TURBO")) addRow(k)
        addView(status, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { topMargin = (6 * d).toInt() })
    }

    private fun text(sp: Float, medium: Boolean = false) = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(Palette.WHITE)
        typeface = Typeface.create(if (medium) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
    }

    private fun addRow(key: String) {
        val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val label = text(10f).apply {
            text = key; setTextColor(Palette.SILVER); letterSpacing = 0.16f
            minWidth = (78 * d).toInt()
        }
        val value = text(14f, medium = true).apply { gravity = Gravity.END; minWidth = (72 * d).toInt() }
        labels += label
        row.addView(label)
        row.addView(value)
        values[key] = value
        addView(row, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { bottomMargin = (2 * d).toInt() })
    }

    private var appliedTheme: BadgeTheme? = null

    private fun applyTheme(th: BadgeTheme) {
        if (th == appliedTheme) return
        appliedTheme = th
        val bodyC = th.body.toInt()
        val textC = th.text.toInt()
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf((bodyC and 0x00FFFFFF) or (0xF5 shl 24), (shade(bodyC) and 0x00FFFFFF) or (0xF5 shl 24)),
        ).apply {
            cornerRadius = 14 * d
            setStroke((1 * d).toInt(), (textC and 0x00FFFFFF) or (0x40 shl 24))
        }
        values.values.forEach { it.setTextColor(textC) }
        val dimC = (textC and 0x00FFFFFF) or (0x99 shl 24)
        labels.forEach { it.setTextColor(dimC) }
        status.setTextColor(dimC)
    }

    private fun shade(c: Int): Int {
        val f = 0.6f
        return (c and 0xFF000000.toInt()) or ((((c shr 16) and 0xFF) * f).toInt() shl 16) or
            ((((c shr 8) and 0xFF) * f).toInt() shl 8) or ((c and 0xFF) * f).toInt()
    }

    fun bind(st: LiveState, done: Boolean, th: BadgeTheme, lang: com.turboready.core.Lang) {
        applyTheme(th)
        val cold = th.cold.toInt(); val warm = th.warm.toInt(); val ready = th.ready.toInt(); val cool = th.cooldown.toInt()
        val textC = th.text.toInt()
        val s = st.snapshot
        fun t(v: Double?) = v?.let { String.format(Locale.US, "%.0f °C", it) } ?: "–"
        fun i(v: Int?, u: String) = v?.let { "$it$u" } ?: "–"
        val cd = st.cooldown
        when {
            done -> {
                title.text = Labels.done(lang)
                title.setTextColor(ready)
                accentBar.setBackgroundColor(ready)
            }
            cd is CooldownState.Running -> {
                title.text = "${Labels.cooling(lang)}  ${cd.remainingSec} s"
                title.setTextColor(cool)
                accentBar.setBackgroundColor(cool)
            }
            else -> {
                title.text = if (st.level == TempLevel.UNKNOWN) Labels.noData(lang) else Labels.level(st.level, lang)
                val col = when (st.level) {
                    TempLevel.COLD -> cold
                    TempLevel.WARM -> warm
                    TempLevel.READY -> ready
                    TempLevel.UNKNOWN -> (textC and 0x00FFFFFF) or (0x99 shl 24)
                }
                title.setTextColor(col)
                accentBar.setBackgroundColor(col)
            }
        }
        values["OIL"]?.text = t(s.oilTemp)
        values["COOLANT"]?.text = t(s.coolantTemp)
        values["RPM"]?.text = i(s.rpm, "")
        values["LOAD"]?.text = i(s.load, " %")
        values["SPEED"]?.text = i(s.speed, " km/h")
        values["TURBO"]?.text = "${(st.loadScore * 100).toInt()} %"
        status.text = when (st.status) {
            ConnStatus.CONNECTED -> st.oilInfo.ifBlank { "OBD connected" }
            ConnStatus.DEMO -> "DEMO · simulated data"
            else -> st.statusText
        }
    }
}
