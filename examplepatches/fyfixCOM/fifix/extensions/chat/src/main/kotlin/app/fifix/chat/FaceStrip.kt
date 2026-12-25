package app.fifix.chat

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.LinearLayout
import android.widget.TextView
import com.facebook.drawee.view.SimpleDraweeView

/**
 * Overlapping round avatars at the end of a reaction pill, and "+N" when more people reacted than fit.
 * The pictures are Discord's own image views (Fresco), so they share its cache.
 */
class FaceStrip(context: Context) : ViewGroup(context) {
    companion object {
        /** Most pictures in one pill; JS asks Discord for this many people. */
        const val MOST = 5
        private const val SIZE = 18f
        private const val STEP = 12f
        private const val RING = 1.5f
        private const val MARGIN = 6f
    }

    private val density = context.resources.displayMetrics.density
    private val size = (SIZE * density).toInt()
    private val step = (STEP * density).toInt()
    private val ring = RING * density
    private val clear = Paint(Paint.ANTI_ALIAS_FLAG)
    private val more = TextView(context)
    private val moreShape = GradientDrawable()
    private var faces = 0

    init {
        clear.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        val padding = (4f * density).toInt()
        moreShape.cornerRadius = size / 2f
        more.gravity = Gravity.CENTER
        more.maxLines = 1
        more.includeFontPadding = false
        more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
        more.setPadding(padding, 0, padding, 0)
        more.minWidth = size
        more.background = moreShape
        more.visibility = View.GONE
        addView(more)
    }

    fun place(): LinearLayout.LayoutParams {
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.marginStart = (MARGIN * density).toInt()
        return params
    }

    /** [number] is the pill's own count: "+N" takes its color and font. The last child is always "+N". */
    fun show(urls: Array<String?>, count: Int, number: TextView?) {
        val room = if (count > MOST) MOST - 1 else MOST
        val wanted = if (urls.size < room) urls.size else room
        while (faces > wanted) removeViewAt(--faces)
        while (faces < wanted) addView(face(), faces++)
        var i = 0
        while (i < faces) {
            val view = getChildAt(i) as SimpleDraweeView
            val url = urls[i++]
            if (url == view.tag) continue
            view.tag = url
            view.setImageURI(url)
        }
        val rest = count - faces
        if (count > MOST && rest > 0) {
            val color = if (number != null) number.currentTextColor else -0x77000001
            more.text = "+" + rest
            more.setTextColor(color)
            if (number != null) more.typeface = number.typeface
            moreShape.setColor(color and 0x00FFFFFF or 0x33000000)
            more.visibility = View.VISIBLE
        } else more.visibility = View.GONE
        requestLayout()
        invalidate()
    }

    private fun face(): View {
        val view = SimpleDraweeView(context)
        val circle = GradientDrawable()
        circle.shape = GradientDrawable.OVAL
        circle.setColor(0x33808080)
        view.background = circle
        view.outlineProvider = ViewOutlineProvider.BACKGROUND
        view.clipToOutline = true
        return view
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val exact = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY)
        var i = 0
        while (i < faces) getChildAt(i++).measure(exact, exact)
        var width = if (faces > 0) step * (faces - 1) + size else 0
        if (more.visibility != View.GONE) {
            more.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), exact)
            width = step * faces + more.measuredWidth
        }
        setMeasuredDimension(width, size)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val rtl = layoutDirection == View.LAYOUT_DIRECTION_RTL
        var i = 0
        while (i < childCount) {
            val child = getChildAt(i)
            val left = if (rtl) r - l - i * step - child.measuredWidth else i * step
            if (child.visibility != View.GONE) child.layout(left, 0, left + child.measuredWidth, size)
            i++
        }
    }

    // The ring around each picture is cut out of the one before it, on a layer of its own so the pill stays whole.
    override fun dispatchDraw(canvas: Canvas) {
        val layer = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        super.dispatchDraw(canvas)
        canvas.restoreToCount(layer)
    }

    override fun drawChild(canvas: Canvas, child: View, drawingTime: Long): Boolean {
        if (child !== getChildAt(0)) {
            val radius = size / 2f + ring
            canvas.drawRoundRect(child.left - ring, child.top - ring, child.right + ring, child.bottom + ring, radius, radius, clear)
        }
        return super.drawChild(canvas, child, drawingTime)
    }
}
