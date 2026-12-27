package com.turboready.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.content.ContextCompat
import com.turboready.data.BubbleShape
import com.turboready.data.LabelMode
import kotlin.math.max
import kotlin.math.min

/**
 * The floating badge, drawn entirely relative to its size so pinch-zoom scales text and icons too.
 * Round: one big number + ring. Pill: up to 5 cells (icon/label + value) + progress line.
 */
class BubbleView(ctx: Context) : View(ctx) {

    private val d = resources.displayMetrics.density
    private var shape = BubbleShape.PILL
    var sizePx = (52 * d).toInt()
        private set
    private var opacity = 0.85f
    private var model: BadgeModel? = null
    private var layoutKey: Any? = null

    private val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = 0xFF000000.toInt() }
    private val hair = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val numP = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) }
    private val unitP = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
    private val labP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); letterSpacing = 0.12f
    }
    private val rect = RectF()
    private val arcRect = RectF()
    private val icons = HashMap<Int, Drawable>()

    /** Size asked for (settings / pinch); [sizePx] may be smaller so a long pill still fits the screen. */
    private var requestedPx = sizePx
    /** Widest the badge may get (screen width minus a margin), set by the controller. */
    var maxWidthPx = Int.MAX_VALUE
        set(v) { if (field != v) { field = v; fit() } }

    fun configure(sizeDp: Float, shape: BubbleShape, opacityPct: Int) {
        requestedPx = (sizeDp * d).toInt()
        this.shape = shape
        fit()
        opacity = opacityPct.coerceIn(20, 100) / 100f
        invalidate()
    }

    fun setModel(m: BadgeModel) {
        val key = m.cells.map { it.item } to m.labelMode
        val relayout = key != layoutKey
        if (m != model) { model = m; invalidate() }
        if (relayout) { layoutKey = key; fit() }
    }

    /** Pill width grows linearly with size, so shrink the size (text + icons together) until it fits. */
    private fun fit() {
        val old = sizePx
        sizePx = requestedPx
        if (shape == BubbleShape.PILL && maxWidthPx < Int.MAX_VALUE) {
            val w = pillW()
            if (w > maxWidthPx) sizePx = (sizePx * maxWidthPx / w).toInt().coerceAtLeast((24 * d).toInt())
        }
        if (sizePx != old) invalidate()
        requestLayout()
    }

    // ------------------------------------------------------------ measuring

    private fun pillH() = sizePx * 0.78f
    private fun pad(h: Float) = h * 0.38f
    private fun cellGap(h: Float) = h * 0.34f
    private fun iconSize(h: Float) = h * 0.46f
    private fun iconGap(h: Float) = h * 0.10f

    private fun setPillFonts(h: Float) {
        numP.textSize = h * 0.44f
        unitP.textSize = h * 0.28f
        labP.textSize = h * 0.22f
    }

    private fun labelWidth(c: Cell, mode: LabelMode, h: Float): Float = when {
        c.item == com.turboready.data.PillItem.STATUS -> 0f
        mode == LabelMode.ICONS && c.icon != null -> iconSize(h) + iconGap(h)
        mode == LabelMode.TEXT && c.label.isNotEmpty() -> labP.measureText(c.label) + iconGap(h) * 1.2f
        else -> 0f
    }

    /** "°" sits high in its glyph box, so it is drawn at full number size to line up; other units small. */
    private fun unitPaint(u: String): Paint = if (u == "°") numP else unitP

    private fun valueWidth(c: Cell): Float {
        if (c.item == com.turboready.data.PillItem.STATUS) return labP.measureText(c.template) * 1.25f
        val u = c.template.takeLastWhile { !it.isDigit() }
        val n = c.template.dropLast(u.length)
        return numP.measureText(n) + if (u.isNotEmpty()) unitPaint(u).measureText(u) + 1 else 0f
    }

    private fun pillW(): Float {
        val m = model ?: return sizePx * 2.6f
        val h = pillH()
        setPillFonts(h)
        val statusP = labP.textSize
        var w = pad(h) * 2
        m.cells.forEachIndexed { i, c ->
            if (c.item == com.turboready.data.PillItem.STATUS) labP.textSize = h * 0.30f
            w += labelWidth(c, m.labelMode, h) + valueWidth(c)
            labP.textSize = statusP
            if (i > 0) w += cellGap(h)
        }
        return w
    }

    fun desiredW() = if (shape == BubbleShape.PILL) pillW().toInt() else sizePx
    fun desiredH() = if (shape == BubbleShape.PILL) pillH().toInt() else sizePx

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) = setMeasuredDimension(desiredW(), desiredH())

    // ------------------------------------------------------------ drawing

    private fun icon(id: Int): Drawable = icons.getOrPut(id) { ContextCompat.getDrawable(context, id)!!.mutate() }

    private fun drawIcon(c: Canvas, id: Int, color: Int, l: Float, t: Float, size: Float, alpha: Int) {
        val dr = icon(id)
        dr.setTint(color)
        dr.alpha = alpha
        dr.setBounds(l.toInt(), t.toInt(), (l + size).toInt(), (t + size).toInt())
        dr.draw(c)
    }

    private fun withAlpha(c: Int, a: Int) = (c and 0x00FFFFFF) or (min(255, a * (c ushr 24) / 255) shl 24)

    override fun onDraw(c: Canvas) {
        val m = model ?: return
        val a = (opacity * 255).toInt()
        val textA = min(255, a + 80)
        val w = width.toFloat()
        val h = height.toFloat()
        val ob = max(1.2f * d, h * 0.03f)
        rect.set(ob / 2, ob / 2, w - ob / 2, h - ob / 2)
        val r = rect.height() / 2

        if (m.solid) {
            body.shader = null; body.color = m.body
        } else {
            body.shader = LinearGradient(0f, 0f, 0f, h, lighten(m.body), m.body, Shader.TileMode.CLAMP)
        }
        body.alpha = a
        c.drawRoundRect(rect, r, r, body)
        outline.strokeWidth = ob; outline.alpha = min(255, a + 60)
        c.drawRoundRect(rect, r, r, outline)
        hair.strokeWidth = max(0.6f * d, h * 0.015f)
        hair.color = withAlpha(m.text, 0x40); hair.alpha = min(hair.alpha, a)
        val hi = ob + hair.strokeWidth
        c.drawRoundRect(RectF(hi, hi, w - hi, h - hi), r - hi, r - hi, hair)

        if (shape == BubbleShape.CIRCLE) drawCircle(c, m, w, h, textA) else drawPill(c, m, w, h, r, textA)
    }

    private fun lighten(c: Int): Int {
        val f = 0.10f
        val rr = ((c shr 16) and 0xFF); val gg = ((c shr 8) and 0xFF); val bb = (c and 0xFF)
        fun l(v: Int) = (v + (255 - v) * f).toInt().coerceIn(0, 255)
        return (c and 0xFF000000.toInt()) or (l(rr) shl 16) or (l(gg) shl 8) or l(bb)
    }

    private fun ringPaint(m: BadgeModel, cx: Float, cy: Float, linear: Pair<Float, Float>?): Paint {
        if (m.gradient) {
            ring.shader = if (linear != null) {
                LinearGradient(linear.first, 0f, linear.second, 0f, m.gradFrom, m.gradTo, Shader.TileMode.CLAMP)
            } else {
                SweepGradient(cx, cy, intArrayOf(m.gradFrom, m.gradFrom, m.gradTo, m.gradFrom), floatArrayOf(0f, 0.25f, 0.85f, 1f))
                    .also { it.setLocalMatrix(Matrix().apply { setRotate(-90f, cx, cy) }) }
            }
        } else {
            ring.shader = null
            ring.color = if (m.solid) m.text else m.accent
        }
        return ring
    }

    private fun drawCircle(c: Canvas, m: BadgeModel, w: Float, h: Float, textA: Int) {
        val sw = max(2f * d, h * 0.055f)
        val inset = h * 0.03f + sw / 2 + h * 0.045f
        arcRect.set(inset, inset, w - inset, h - inset)
        track.strokeWidth = sw
        track.color = withAlpha(m.text, 0x2E)
        c.drawArc(arcRect, 0f, 360f, false, track)
        val rv = m.ring
        if (rv != null && rv > 0f) {
            val p = ringPaint(m, w / 2, h / 2, null)
            p.strokeWidth = sw; p.alpha = textA
            c.drawArc(arcRect, -90f, 360f * rv.coerceIn(0f, 1f), false, p)
        }
        val cy = h / 2
        numP.color = m.text; numP.alpha = textA
        numP.textAlign = Paint.Align.CENTER
        numP.textSize = h * 0.38f
        val txt = m.main + if (m.unit == "°") "°" else ""
        while (numP.measureText(txt) > w * 0.62f && numP.textSize > 6f) numP.textSize *= 0.92f
        c.drawText(txt, w / 2, cy + numP.textSize * 0.30f - h * 0.035f, numP)
        val subColor = if (m.solid) m.text else m.accent
        val icon = m.subIcon
        if (icon != null) {
            val s = h * 0.2f
            drawIcon(c, icon, subColor, w / 2 - s / 2, cy + h * 0.13f, s, textA)
        } else {
            labP.color = subColor; labP.alpha = textA
            labP.textAlign = Paint.Align.CENTER
            labP.textSize = h * 0.135f
            while (labP.measureText(m.sub) > w * 0.56f && labP.textSize > 5f) labP.textSize *= 0.92f
            c.drawText(m.sub, w / 2, cy + h * 0.27f, labP)
        }
    }

    private fun drawPill(c: Canvas, m: BadgeModel, w: Float, h: Float, r: Float, textA: Int) {
        setPillFonts(h)
        // progress line
        val y = h - h * 0.13f
        val x0 = r * 0.85f
        val x1 = w - r * 0.85f
        val sw = max(1.6f * d, h * 0.05f)
        track.strokeWidth = sw; track.color = withAlpha(m.text, 0x26)
        c.drawLine(x0, y, x1, y, track)
        val rv = m.ring
        if (rv != null && rv > 0f) {
            val p = ringPaint(m, 0f, 0f, x0 to x1)
            p.strokeWidth = sw; p.alpha = textA
            c.drawLine(x0, y, x0 + (x1 - x0) * rv.coerceIn(0f, 1f), y, p)
        }

        val cy = h * 0.47f
        var x = pad(h)
        m.cells.forEachIndexed { i, cell ->
            if (i > 0) {
                hair.color = withAlpha(m.text, 0x38)
                val gx = x + cellGap(h) / 2
                c.drawLine(gx, h * 0.24f, gx, h * 0.70f, hair)
                x += cellGap(h)
            }
            if (cell.item == com.turboready.data.PillItem.STATUS) {
                labP.textSize = h * 0.30f
                labP.color = cell.valueColor; labP.alpha = textA; labP.textAlign = Paint.Align.LEFT
                val vw = valueWidth(cell)
                val tw = labP.measureText(cell.value)
                c.drawText(cell.value, x + (vw - tw) / 2, cy + labP.textSize * 0.36f, labP)
                x += vw
                setPillFonts(h)
                return@forEachIndexed
            }
            val lw = labelWidth(cell, m.labelMode, h)
            when {
                lw > 0 && m.labelMode == LabelMode.ICONS && cell.icon != null -> {
                    val s = iconSize(h)
                    drawIcon(c, cell.icon, cell.iconColor, x, cy - s / 2, s, textA)
                }
                lw > 0 && m.labelMode == LabelMode.TEXT -> {
                    labP.color = cell.iconColor; labP.alpha = textA; labP.textAlign = Paint.Align.LEFT
                    c.drawText(cell.label, x, cy + labP.textSize * 0.36f, labP)
                }
            }
            x += lw
            numP.color = cell.valueColor; numP.alpha = textA; numP.textAlign = Paint.Align.LEFT
            unitP.color = cell.valueColor; unitP.alpha = (textA * 0.75f).toInt(); unitP.textAlign = Paint.Align.LEFT
            val base = cy + numP.textSize * 0.36f
            c.drawText(cell.value, x, base, numP)
            if (cell.unit.isNotEmpty()) {
                val up = unitPaint(cell.unit)
                if (up === numP) numP.alpha = (textA * 0.8f).toInt()
                c.drawText(cell.unit, x + numP.measureText(cell.value) + 1, base, up)
            }
            x += valueWidth(cell)
        }
    }
}
