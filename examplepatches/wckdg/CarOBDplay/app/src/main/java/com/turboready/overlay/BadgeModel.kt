package com.turboready.overlay

import com.turboready.core.Labels
import com.turboready.R
import com.turboready.core.ConnStatus
import com.turboready.core.CooldownState
import com.turboready.core.LiveState
import com.turboready.core.TempLevel
import com.turboready.core.TempSource
import com.turboready.core.tempLevel
import com.turboready.data.AppSettings
import com.turboready.data.LabelMode
import com.turboready.data.MAX_PILL_ITEMS
import com.turboready.data.PillItem
import kotlin.math.roundToInt

/** One cell of the pill: icon/label + value. [template] is the widest expected value (stable width). */
data class Cell(
    val item: PillItem,
    val icon: Int?,
    val label: String,
    val value: String,
    val unit: String,
    val template: String,
    val valueColor: Int,
    val iconColor: Int,
)

/** Everything the badge needs to draw itself. */
data class BadgeModel(
    val body: Int,
    val text: Int,
    val accent: Int,
    val solid: Boolean,
    val ring: Float?,
    val gradient: Boolean,
    val gradFrom: Int,
    val gradTo: Int,
    val main: String,
    val unit: String,
    val sub: String,
    val subIcon: Int?,
    val cells: List<Cell>,
    val labelMode: LabelMode,
)

object BadgeModels {

    fun iconFor(item: PillItem, src: TempSource? = null): Int? = when (item) {
        PillItem.TEMP -> if (src == TempSource.COOLANT) R.drawable.ic_m_coolant else R.drawable.ic_m_oil
        PillItem.OIL -> R.drawable.ic_m_oil
        PillItem.COOLANT -> R.drawable.ic_m_coolant
        PillItem.RPM -> R.drawable.ic_m_rpm
        PillItem.TURBO -> R.drawable.ic_m_turbo
        PillItem.LOAD -> R.drawable.ic_m_load
        PillItem.SPEED -> R.drawable.ic_m_speed
        PillItem.STATUS -> null
    }

    private fun dim(c: Int, a: Int = 0xB4) = (c and 0x00FFFFFF) or (a shl 24)

    fun statusShort(st: LiveState) = when (st.status) {
        ConnStatus.WAITING_FOR_CAR -> "OFF"
        ConnStatus.CONNECTING, ConnStatus.INIT -> "LINK"
        ConnStatus.ERROR -> "ERROR"
        ConnStatus.NO_DEVICE -> "SETUP"
        ConnStatus.NO_PERMISSION -> "ALLOW"
        ConnStatus.BT_OFF -> "BT OFF"
        else -> "OBD"
    }

    fun build(st: LiveState, s: AppSettings): BadgeModel {
        val th = s.theme
        val body = th.body.toInt()
        val text = th.text.toInt()
        val cold = th.cold.toInt()
        val warm = th.warm.toInt()
        val ready = th.ready.toInt()
        val cool = th.cooldown.toInt()
        val solid = th.solid
        val cd = st.cooldown
        val temp = st.displayTemp
        val sn = st.snapshot

        fun levelColor(l: TempLevel) = when (l) {
            TempLevel.COLD -> cold
            TempLevel.WARM -> warm
            TempLevel.READY -> ready
            TempLevel.UNKNOWN -> dim(text, 0x80)
        }

        val accent = when {
            cd is CooldownState.Running -> cool
            cd is CooldownState.Done -> ready
            else -> levelColor(st.level)
        }
        val readyFrom = if (st.source == TempSource.COOLANT) s.coolReadyFrom else s.oilReadyFrom
        val warmFrac = temp?.let { ((it - 20.0) / (readyFrom - 20.0).coerceAtLeast(1.0)).toFloat().coerceIn(0.04f, 1f) }
        val ring = when (cd) {
            is CooldownState.Running -> cd.remainingSec / cd.totalSec.toFloat().coerceAtLeast(1f)
            is CooldownState.Done -> 1f
            else -> warmFrac
        }
        val gradient = !solid && cd !is CooldownState.Running && st.level == TempLevel.WARM

        // ---- round badge
        val icons = s.labelMode == LabelMode.ICONS
        val main: String
        val unit: String
        val sub: String
        val subIcon: Int?
        when {
            cd is CooldownState.Running -> { main = "${cd.remainingSec}"; unit = "s"; sub = "TURBO"; subIcon = if (icons) R.drawable.ic_m_turbo else null }
            temp == null -> { main = "--"; unit = ""; sub = statusShort(st); subIcon = null }
            cd is CooldownState.Done -> { main = "${temp.roundToInt()}"; unit = "°"; sub = "OFF OK"; subIcon = null }
            else -> {
                main = "${temp.roundToInt()}"; unit = "°"
                sub = st.source?.short ?: ""
                subIcon = if (icons) iconFor(PillItem.TEMP, st.source) else null
            }
        }

        // ---- pill cells
        var items = s.pillItems.distinct().take(MAX_PILL_ITEMS).ifEmpty { listOf(PillItem.TEMP) }
        if (cd is CooldownState.Running && PillItem.TURBO !in items) items = (listOf(PillItem.TURBO) + items).take(MAX_PILL_ITEMS)
        val secondary = if (solid) text else dim(text)
        val cells = items.map { item ->
            when (item) {
                PillItem.TEMP -> Cell(item, iconFor(item, st.source), st.source?.let { if (it == TempSource.COOLANT) "H2O" else "OIL" } ?: "TEMP",
                    temp?.roundToInt()?.toString() ?: "--", "°", "188°", text, if (solid) text else accent)
                PillItem.OIL -> {
                    val l = tempLevel(sn.oilTemp, s.oilColdBelow, s.oilReadyFrom)
                    Cell(item, iconFor(item), item.label, sn.oilTemp?.roundToInt()?.toString() ?: "--", "°", "188°",
                        text, if (solid) text else levelColor(l))
                }
                PillItem.COOLANT -> {
                    val l = tempLevel(sn.coolantTemp, s.coolColdBelow, s.coolReadyFrom)
                    Cell(item, iconFor(item), item.label, sn.coolantTemp?.roundToInt()?.toString() ?: "--", "°", "188°",
                        text, if (solid) text else levelColor(l))
                }
                PillItem.RPM -> Cell(item, iconFor(item), item.label, sn.rpm?.toString() ?: "--", "", "8888", text, secondary)
                PillItem.LOAD -> Cell(item, iconFor(item), item.label, sn.load?.toString() ?: "--", "%", "100%", text, secondary)
                PillItem.SPEED -> Cell(item, iconFor(item), item.label, sn.speed?.toString() ?: "--", "", "288", text, secondary)
                PillItem.TURBO -> when (cd) {
                    is CooldownState.Running -> Cell(item, iconFor(item), item.label, "${cd.remainingSec}", "s", "100%",
                        if (solid) text else cool, if (solid) text else cool)
                    is CooldownState.Done -> Cell(item, iconFor(item), item.label, "OK", "", "100%", if (solid) text else ready, if (solid) text else ready)
                    else -> Cell(item, iconFor(item), item.label, "${(st.loadScore * 100).roundToInt()}", "%", "100%", text, secondary)
                }
                PillItem.STATUS -> {
                    val word = when {
                        cd is CooldownState.Running -> "COOLING"
                        cd is CooldownState.Done -> "OFF OK"
                        temp == null -> statusShort(st)
                        else -> Labels.level(st.level, s.lang)
                    }
                    Cell(item, null, "", word, "", "COOLING", if (solid) text else accent, accent)
                }
            }
        }
        return BadgeModel(
            body = if (solid) accent else body, text = text, accent = accent, solid = solid,
            ring = ring, gradient = gradient, gradFrom = cold, gradTo = ready,
            main = main, unit = unit, sub = sub, subIcon = subIcon, cells = cells, labelMode = s.labelMode,
        )
    }
}
