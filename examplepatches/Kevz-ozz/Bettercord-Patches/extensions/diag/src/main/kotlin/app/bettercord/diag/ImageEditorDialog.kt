@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package app.bettercord.diag

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.SeekBar
import android.widget.TextView
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.ArrayList

/**
 * Native Android full-screen image editor (#19): EXIF auto-orient, pinch-to-zoom & pan,
 * aspect-locked crop, rotate, flip, freehand/highlighter/shapes draw, true pixelated mosaic blur,
 * sticker/emoji stamps & styled text overlays, brightness/contrast/saturation/warmth/vignette,
 * quick filter presets, multi-step undo/redo, reset, and async export.
 */
object ImageEditorDialog {
    private const val MAX_DIM = 2048
    private const val STROKE_PEN = 0
    private const val STROKE_HIGHLIGHT = 1
    private const val STROKE_MOSAIC = 2
    private const val STROKE_SOFTBLUR = 3
    private const val STROKE_ARROW = 4
    private const val STROKE_RECT = 5
    private const val STROKE_CIRCLE = 6

    private const val TEXT_STYLE_OUTLINE = 0
    private const val TEXT_STYLE_BOX = 1
    private const val TEXT_STYLE_CLEAN = 2

    private const val ICON_CLOSE = 0
    private const val ICON_UNDO = 1
    private const val ICON_REDO = 2
    private const val ICON_COMPARE = 3
    private const val ICON_RESET = 4
    private const val ICON_DONE = 5
    private const val ICON_ZOOM = 6
    private const val ICON_CROP = 7
    private const val ICON_ROTATE = 8
    private const val ICON_FLIP = 9
    private const val ICON_DRAW = 10
    private const val ICON_BLUR = 11
    private const val ICON_TEXT = 12
    private const val ICON_STICKER = 13
    private const val ICON_ADJUST = 14
    private const val ICON_TRASH = 15

    private fun dp(c: Context, v: Float): Int =
        Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.resources.displayMetrics))

    private fun dpf(c: Context, v: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.resources.displayMetrics)

    private fun makePillDrawable(fill: Int, radiusPx: Float, strokeColor: Int = 0, strokeWidthPx: Int = 0): GradientDrawable {
        val gd = GradientDrawable()
        gd.setColor(fill)
        gd.cornerRadius = radiusPx
        if (strokeWidthPx > 0 && strokeColor != 0) gd.setStroke(strokeWidthPx, strokeColor)
        return gd
    }

    private fun makeSwatchDrawable(fill: Int, selected: Boolean, densityPx: Int): GradientDrawable {
        val gd = GradientDrawable()
        gd.shape = GradientDrawable.OVAL
        gd.setColor(fill)
        val strokeCol = if (selected) Color.WHITE else Color.parseColor("#4DFFFFFF")
        val strokeW = if (selected) densityPx * 3 else densityPx
        gd.setStroke(Math.max(1, strokeW), strokeCol)
        return gd
    }

    private fun tintSeekBar(sb: SeekBar, accent: Int) {
        try {
            if (Build.VERSION.SDK_INT >= 21) {
                sb.progressTintList = android.content.res.ColorStateList.valueOf(accent)
                sb.thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
                sb.progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#3DFFFFFF"))
            }
        } catch (_: Throwable) { }
    }

    /** Vector glyph renderer so top-bar & dock icons stay razor-sharp at any DPI without external drawables. */
    private class IconGlyphView(context: Context, private val kind: Int, var iconColor: Int) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val path = Path()

        init {
            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
            p.strokeJoin = Paint.Join.ROUND
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            val s = Math.min(w, h)
            if (s <= 0f) return
            val cx = w * 0.5f
            val cy = h * 0.5f
            val r = s * 0.34f
            p.color = iconColor
            p.style = Paint.Style.STROKE
            p.strokeWidth = Math.max(2f, s * 0.088f)
            path.reset()
            when (kind) {
                ICON_CLOSE -> {
                    val d = r * 0.72f
                    canvas.drawLine(cx - d, cy - d, cx + d, cy + d, p)
                    canvas.drawLine(cx + d, cy - d, cx - d, cy + d, p)
                }
                ICON_UNDO -> {
                    val box = RectF(cx - r * 0.85f, cy - r * 0.45f, cx + r * 0.85f, cy + r * 0.95f)
                    path.addArc(box, 195f, 165f)
                    canvas.drawPath(path, p)
                    canvas.drawLine(cx - r * 0.88f, cy - r * 0.1f, cx - r * 0.42f, cy - r * 0.52f, p)
                    canvas.drawLine(cx - r * 0.88f, cy - r * 0.1f, cx - r * 0.36f, cy + r * 0.08f, p)
                }
                ICON_REDO -> {
                    val box = RectF(cx - r * 0.85f, cy - r * 0.45f, cx + r * 0.85f, cy + r * 0.95f)
                    path.addArc(box, 345f, -165f)
                    canvas.drawPath(path, p)
                    canvas.drawLine(cx + r * 0.88f, cy - r * 0.1f, cx + r * 0.42f, cy - r * 0.52f, p)
                    canvas.drawLine(cx + r * 0.88f, cy - r * 0.1f, cx + r * 0.36f, cy + r * 0.08f, p)
                }
                ICON_COMPARE -> {
                    path.moveTo(cx - r, cy)
                    path.quadTo(cx, cy - r * 0.78f, cx + r, cy)
                    path.quadTo(cx, cy + r * 0.78f, cx - r, cy)
                    canvas.drawPath(path, p)
                    canvas.drawCircle(cx, cy, r * 0.28f, p)
                }
                ICON_RESET -> {
                    val box = RectF(cx - r * 0.8f, cy - r * 0.8f, cx + r * 0.8f, cy + r * 0.8f)
                    path.addArc(box, -55f, -270f)
                    canvas.drawPath(path, p)
                    canvas.drawLine(cx + r * 0.45f, cy - r * 0.9f, cx + r * 0.45f, cy - r * 0.36f, p)
                    canvas.drawLine(cx + r * 0.45f, cy - r * 0.36f, cx - r * 0.05f, cy - r * 0.4f, p)
                }
                ICON_DONE -> {
                    canvas.drawLine(cx - r * 0.78f, cy + r * 0.05f, cx - r * 0.2f, cy + r * 0.62f, p)
                    canvas.drawLine(cx - r * 0.2f, cy + r * 0.62f, cx + r * 0.82f, cy - r * 0.52f, p)
                }
                ICON_ZOOM -> {
                    canvas.drawCircle(cx - r * 0.15f, cy - r * 0.15f, r * 0.62f, p)
                    canvas.drawLine(cx + r * 0.32f, cy + r * 0.32f, cx + r * 0.88f, cy + r * 0.88f, p)
                }
                ICON_CROP -> {
                    canvas.drawLine(cx - r * 0.55f, cy - r * 0.9f, cx - r * 0.55f, cy + r * 0.55f, p)
                    canvas.drawLine(cx - r * 0.55f, cy + r * 0.55f, cx + r * 0.9f, cy + r * 0.55f, p)
                    canvas.drawLine(cx - r * 0.9f, cy - r * 0.55f, cx + r * 0.55f, cy - r * 0.55f, p)
                    canvas.drawLine(cx + r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.9f, p)
                }
                ICON_ROTATE -> {
                    val box = RectF(cx - r * 0.75f, cy - r * 0.75f, cx + r * 0.75f, cy + r * 0.75f)
                    path.addArc(box, 180f, 250f)
                    canvas.drawPath(path, p)
                    canvas.drawLine(cx + r * 0.88f, cy + r * 0.15f, cx + r * 0.42f, cy + r * 0.15f, p)
                    canvas.drawLine(cx + r * 0.88f, cy + r * 0.15f, cx + r * 0.88f, cy - r * 0.3f, p)
                }
                ICON_FLIP -> {
                    canvas.drawLine(cx, cy - r * 0.85f, cx, cy + r * 0.85f, p)
                    path.moveTo(cx - r * 0.25f, cy - r * 0.45f)
                    path.lineTo(cx - r * 0.88f, cy + r * 0.5f)
                    path.lineTo(cx - r * 0.25f, cy + r * 0.5f)
                    path.close()
                    canvas.drawPath(path, p)
                    path.reset()
                    path.moveTo(cx + r * 0.25f, cy - r * 0.45f)
                    path.lineTo(cx + r * 0.88f, cy + r * 0.5f)
                    path.lineTo(cx + r * 0.25f, cy + r * 0.5f)
                    path.close()
                    canvas.drawPath(path, p)
                }
                ICON_DRAW -> {
                    path.moveTo(cx - r * 0.75f, cy + r * 0.75f)
                    path.lineTo(cx - r * 0.55f, cy + r * 0.18f)
                    path.lineTo(cx + r * 0.45f, cy - r * 0.82f)
                    path.lineTo(cx + r * 0.82f, cy - r * 0.45f)
                    path.lineTo(cx - r * 0.18f, cy + r * 0.55f)
                    path.close()
                    canvas.drawPath(path, p)
                }
                ICON_BLUR -> {
                    val step = r * 0.52f
                    p.style = Paint.Style.FILL
                    canvas.drawCircle(cx - step, cy - step, r * 0.16f, p)
                    canvas.drawCircle(cx, cy - step, r * 0.22f, p)
                    canvas.drawCircle(cx + step, cy - step, r * 0.16f, p)
                    canvas.drawCircle(cx - step, cy, r * 0.22f, p)
                    canvas.drawCircle(cx, cy, r * 0.26f, p)
                    canvas.drawCircle(cx + step, cy, r * 0.22f, p)
                    canvas.drawCircle(cx - step, cy + step, r * 0.16f, p)
                    canvas.drawCircle(cx, cy + step, r * 0.22f, p)
                    canvas.drawCircle(cx + step, cy + step, r * 0.16f, p)
                }
                ICON_TEXT -> {
                    canvas.drawLine(cx - r * 0.7f, cy - r * 0.68f, cx + r * 0.7f, cy - r * 0.68f, p)
                    canvas.drawLine(cx, cy - r * 0.68f, cx, cy + r * 0.75f, p)
                    canvas.drawLine(cx - r * 0.3f, cy + r * 0.75f, cx + r * 0.3f, cy + r * 0.75f, p)
                }
                ICON_STICKER -> {
                    canvas.drawCircle(cx, cy, r * 0.82f, p)
                    p.style = Paint.Style.FILL
                    canvas.drawCircle(cx - r * 0.28f, cy - r * 0.18f, r * 0.1f, p)
                    canvas.drawCircle(cx + r * 0.28f, cy - r * 0.18f, r * 0.1f, p)
                    p.style = Paint.Style.STROKE
                    val smile = RectF(cx - r * 0.42f, cy - r * 0.25f, cx + r * 0.42f, cy + r * 0.46f)
                    path.addArc(smile, 20f, 140f)
                    canvas.drawPath(path, p)
                }
                ICON_ADJUST -> {
                    canvas.drawLine(cx - r * 0.85f, cy - r * 0.5f, cx + r * 0.85f, cy - r * 0.5f, p)
                    canvas.drawLine(cx - r * 0.85f, cy, cx + r * 0.85f, cy, p)
                    canvas.drawLine(cx - r * 0.85f, cy + r * 0.5f, cx + r * 0.85f, cy + r * 0.5f, p)
                    p.style = Paint.Style.FILL
                    canvas.drawCircle(cx - r * 0.3f, cy - r * 0.5f, r * 0.18f, p)
                    canvas.drawCircle(cx + r * 0.32f, cy, r * 0.18f, p)
                    canvas.drawCircle(cx - r * 0.1f, cy + r * 0.5f, r * 0.18f, p)
                }
                ICON_TRASH -> {
                    canvas.drawLine(cx - r * 0.68f, cy - r * 0.45f, cx + r * 0.68f, cy - r * 0.45f, p)
                    canvas.drawLine(cx - r * 0.25f, cy - r * 0.75f, cx + r * 0.25f, cy - r * 0.75f, p)
                    canvas.drawRect(cx - r * 0.48f, cy - r * 0.45f, cx + r * 0.48f, cy + r * 0.75f, p)
                }
            }
        }
    }

    interface Callback {
        fun onResult(json: String)
    }

    private class Stroke(
        val path: Path?,
        val color: Int,
        val width: Float,
        val kind: Int,
        val x0: Float,
        val y0: Float,
        val x1: Float,
        val y1: Float
    )

    private class OverlayStamp(
        var text: String,
        val isSticker: Boolean,
        var color: Int,
        var style: Int,
        var xRatio: Float,
        var yRatio: Float,
        var scale: Float
    )

    private class EditorSnapshot(
        val bitmap: Bitmap,
        val strokes: ArrayList<Stroke>,
        val stamps: ArrayList<OverlayStamp>,
        val brightness: Float,
        val contrast: Float,
        val saturation: Float,
        val warmth: Float,
        val vignette: Float
    )

    private interface SliderCb {
        fun onVal(p: Int)
    }

    private interface CanvasListener {
        fun onStateChanged()
    }

    private fun trimStr(s: String): String = (s as java.lang.String).trim()
    private fun startsStr(s: String, prefix: String): Boolean = (s as java.lang.String).startsWith(prefix)

    @JvmStatic
    fun open(activity: Activity, rawArg: String, cb: Callback) {
        val parsed = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val uri = trimStr(parsed.optString("uri", ""))
        val allowSkip = parsed.optBoolean("allowSkip", false)
        if (uri.length == 0) {
            cb.onResult(JSONObject().put("status", "cancelled").toString())
            return
        }
        Thread(object : Runnable {
            override fun run() {
                val bmp = try { loadBitmap(activity.applicationContext, uri) } catch (_: Throwable) { null }
                activity.runOnUiThread(object : Runnable {
                    override fun run() {
                        if (activity.isFinishing || activity.isDestroyed) {
                            if (bmp != null && !bmp.isRecycled) try { bmp.recycle() } catch (_: Throwable) { }
                            cb.onResult(JSONObject().put("status", "cancelled").toString())
                            return
                        }
                        if (bmp == null) {
                            cb.onResult(JSONObject().put("status", "error").put("error", "Could not decode image").toString())
                            return
                        }
                        try {
                            showDialog(activity, bmp, uri, allowSkip, cb)
                        } catch (t: Throwable) {
                            if (!bmp.isRecycled) try { bmp.recycle() } catch (_: Throwable) { }
                            cb.onResult(JSONObject().put("status", "error").put("error", t.message ?: t.toString()).toString())
                        }
                    }
                })
            }
        }, "bettercord-img-load").start()
    }

    private fun loadBitmap(c: Context, rawUri: String): Bitmap? {
        val bytes = readUriBytes(c, rawUri) ?: return null
        val opts = BitmapFactory.Options()
        opts.inJustDecodeBounds = true
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        var sample = 1
        while (opts.outWidth / sample > MAX_DIM || opts.outHeight / sample > MAX_DIM) {
            sample *= 2
        }
        val dec = BitmapFactory.Options()
        dec.inSampleSize = sample
        dec.inMutable = true
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, dec) ?: return null
        val oriented = applyExifOrientation(raw, bytes)
        return if (oriented.isMutable) oriented else oriented.copy(Bitmap.Config.ARGB_8888, true)
    }

    private fun applyExifOrientation(bmp: Bitmap, bytes: ByteArray): Bitmap {
        if (Build.VERSION.SDK_INT < 24) return bmp
        return try {
            val exif = ExifInterface(ByteArrayInputStream(bytes))
            val ori = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val m = Matrix()
            if (ori == ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90f)
            else if (ori == ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180f)
            else if (ori == ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270f)
            else if (ori == ExifInterface.ORIENTATION_FLIP_HORIZONTAL) m.postScale(-1f, 1f)
            else if (ori == ExifInterface.ORIENTATION_FLIP_VERTICAL) m.postScale(1f, -1f)
            else if (ori == ExifInterface.ORIENTATION_TRANSPOSE) { m.postRotate(90f); m.postScale(-1f, 1f) }
            else if (ori == ExifInterface.ORIENTATION_TRANSVERSE) { m.postRotate(270f); m.postScale(-1f, 1f) }
            else return bmp
            val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
            if (rotated !== bmp) bmp.recycle()
            rotated
        } catch (_: Throwable) { bmp }
    }

    private fun readUriBytes(c: Context, rawUri: String): ByteArray? {
        var stream: InputStream? = null
        var conn: HttpURLConnection? = null
        try {
            if (startsStr(rawUri, "http://") || startsStr(rawUri, "https://")) {
                conn = URL(rawUri).openConnection() as HttpURLConnection
                conn.connectTimeout = 10000
                conn.readTimeout = 15000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) Bettercord")
                if (conn.responseCode < 200 || conn.responseCode >= 300) return null
                stream = conn.inputStream
            } else if (startsStr(rawUri, "content://")) {
                stream = c.contentResolver.openInputStream(Uri.parse(rawUri))
            } else {
                val path = if (startsStr(rawUri, "file://")) (Uri.parse(rawUri).path ?: rawUri) else rawUri
                val f = File(path)
                stream = if (f.isFile) FileInputStream(f) else c.contentResolver.openInputStream(Uri.parse(rawUri))
            }
            if (stream == null) return null
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(16384)
            var total = 0
            while (true) {
                val n = stream.read(buf)
                if (n < 0) break
                if (n == 0) continue
                total += n
                if (total > 24 * 1024 * 1024) return null
                out.write(buf, 0, n)
            }
            return out.toByteArray()
        } finally {
            if (stream != null) try { stream.close() } catch (_: Throwable) { }
            if (conn != null) try { conn.disconnect() } catch (_: Throwable) { }
        }
    }

    private fun finishDialog(settled: java.util.concurrent.atomic.AtomicBoolean, dialog: Dialog, cb: Callback, obj: JSONObject) {
        if (!settled.compareAndSet(false, true)) return
        try { dialog.dismiss() } catch (_: Throwable) { }
        cb.onResult(obj.toString())
    }

    private fun showDialog(activity: Activity, initialBmp: Bitmap, origUri: String, allowSkip: Boolean, cb: Callback) {
        val dialog = Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val win = dialog.window
        if (win != null && Build.VERSION.SDK_INT < 35) {
            @Suppress("DEPRECATION")
            win.statusBarColor = Color.parseColor("#090A0D")
            @Suppress("DEPRECATION")
            win.navigationBarColor = Color.parseColor("#111318")
        }
        val settled = java.util.concurrent.atomic.AtomicBoolean(false)
        val childModal = arrayOfNulls<Dialog>(1)

        val colStudioBg = Color.parseColor("#090A0D")
        val colDockBg = Color.parseColor("#111318")
        val colTrayBg = Color.parseColor("#F0181A22")
        val colCapsuleBg = Color.parseColor("#E61A1C24")
        val colSurface = Color.parseColor("#2A2D36")
        val colStroke = Color.parseColor("#26FFFFFF")
        val colAccent = Color.parseColor("#5865F2")
        val colSuccess = Color.parseColor("#23A55A")
        val colDanger = Color.parseColor("#DA373C")
        val colMuted = Color.parseColor("#7E828E")
        val oneDp = Math.max(1, dp(activity, 1f))

        val root = LinearLayout(activity)
        root.orientation = LinearLayout.VERTICAL
        root.fitsSystemWindows = true
        root.setBackgroundColor(colStudioBg)

        val canvasView = EditorCanvasView(activity, initialBmp)

        // Anchored 3-zone top studio header: Close left, floating action capsule center, primary Send/Done CTA right.
        val topHeader = RelativeLayout(activity)
        topHeader.setBackgroundColor(colStudioBg)
        topHeader.setPadding(dp(activity, 12f), dp(activity, 8f), dp(activity, 12f), dp(activity, 8f))

        fun makeIconCircle(kind: Int, sizeDp: Float, bgColor: Int, tintColor: Int): FrameLayout {
            val box = FrameLayout(activity)
            val sz = dp(activity, sizeDp)
            box.layoutParams = LinearLayout.LayoutParams(sz, sz)
            if (bgColor != 0) box.background = makePillDrawable(bgColor, sz / 2f, colStroke, oneDp)
            val glyph = IconGlyphView(activity, kind, tintColor)
            val pad = dp(activity, sizeDp * 0.24f)
            val glp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            glp.setMargins(pad, pad, pad, pad)
            box.addView(glyph, glp)
            return box
        }

        fun makeChip(label: String, bgColor: Int, fgColor: Int, strokeCol: Int = 0): TextView {
            val tv = TextView(activity)
            tv.text = label
            tv.textSize = 12f
            tv.setTypeface(null, Typeface.BOLD)
            tv.setTextColor(fgColor)
            tv.gravity = Gravity.CENTER
            tv.setPadding(dp(activity, 12f), dp(activity, 7f), dp(activity, 12f), dp(activity, 7f))
            tv.background = makePillDrawable(bgColor, dpf(activity, 16f), strokeCol, if (strokeCol != 0) oneDp else 0)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.setMargins(dp(activity, 3f), 0, dp(activity, 3f), 0)
            tv.layoutParams = lp
            return tv
        }

        val leftCluster = LinearLayout(activity)
        leftCluster.id = View.generateViewId()
        leftCluster.orientation = LinearLayout.HORIZONTAL
        leftCluster.gravity = Gravity.CENTER_VERTICAL
        val leftLp = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        leftLp.addRule(RelativeLayout.ALIGN_PARENT_LEFT)
        leftLp.addRule(RelativeLayout.CENTER_VERTICAL)

        val btnCancel = makeIconCircle(ICON_CLOSE, 38f, colSurface, Color.WHITE)
        btnCancel.contentDescription = "Cancel"
        leftCluster.addView(btnCancel)

        val btnSkip = if (allowSkip) makeChip("Skip", colSurface, Color.WHITE, colStroke) else null
        if (btnSkip != null) {
            val slp = btnSkip.layoutParams as LinearLayout.LayoutParams
            slp.setMargins(dp(activity, 6f), 0, 0, 0)
            btnSkip.layoutParams = slp
            leftCluster.addView(btnSkip)
        }
        topHeader.addView(leftCluster, leftLp)

        val rightCluster = LinearLayout(activity)
        rightCluster.id = View.generateViewId()
        rightCluster.orientation = LinearLayout.HORIZONTAL
        rightCluster.gravity = Gravity.CENTER_VERTICAL
        val rightLp = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        rightLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT)
        rightLp.addRule(RelativeLayout.CENTER_VERTICAL)

        val btnDonePill = LinearLayout(activity)
        btnDonePill.orientation = LinearLayout.HORIZONTAL
        btnDonePill.gravity = Gravity.CENTER
        btnDonePill.background = makePillDrawable(colAccent, dpf(activity, 19f))
        btnDonePill.setPadding(dp(activity, 14f), dp(activity, 8f), dp(activity, 16f), dp(activity, 8f))
        val doneGlyph = IconGlyphView(activity, ICON_DONE, Color.WHITE)
        val dgLp = LinearLayout.LayoutParams(dp(activity, 16f), dp(activity, 16f))
        dgLp.setMargins(0, 0, dp(activity, 5f), 0)
        btnDonePill.addView(doneGlyph, dgLp)
        val btnDoneText = TextView(activity)
        btnDoneText.text = "Done"
        btnDoneText.textSize = 13f
        btnDoneText.setTypeface(null, Typeface.BOLD)
        btnDoneText.setTextColor(Color.WHITE)
        btnDonePill.addView(btnDoneText)
        rightCluster.addView(btnDonePill)
        topHeader.addView(rightCluster, rightLp)

        val centerWrapper = LinearLayout(activity)
        centerWrapper.orientation = LinearLayout.HORIZONTAL
        centerWrapper.gravity = Gravity.CENTER
        val centerLp = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        centerLp.addRule(RelativeLayout.CENTER_VERTICAL)
        centerLp.addRule(RelativeLayout.RIGHT_OF, leftCluster.id)
        centerLp.addRule(RelativeLayout.LEFT_OF, rightCluster.id)
        centerLp.setMargins(dp(activity, 6f), 0, dp(activity, 6f), 0)

        val centerCapsule = LinearLayout(activity)
        centerCapsule.orientation = LinearLayout.HORIZONTAL
        centerCapsule.gravity = Gravity.CENTER
        centerCapsule.background = makePillDrawable(colCapsuleBg, dpf(activity, 20f), colStroke, oneDp)
        centerCapsule.setPadding(dp(activity, 6f), dp(activity, 3f), dp(activity, 6f), dp(activity, 3f))

        val centerScroll = HorizontalScrollView(activity)
        centerScroll.isHorizontalScrollBarEnabled = false
        val centerInner = LinearLayout(activity)
        centerInner.orientation = LinearLayout.HORIZONTAL
        centerInner.gravity = Gravity.CENTER_VERTICAL

        val btnUndo = makeIconCircle(ICON_UNDO, 34f, 0, colMuted)
        val btnRedo = makeIconCircle(ICON_REDO, 34f, 0, colMuted)
        val btnCompare = makeIconCircle(ICON_COMPARE, 34f, 0, Color.WHITE)
        val btnReset = makeIconCircle(ICON_RESET, 34f, 0, Color.WHITE)
        btnUndo.contentDescription = "Undo"
        btnRedo.contentDescription = "Redo"
        btnCompare.contentDescription = "Hold to compare original"
        btnReset.contentDescription = "Reset edits"
        val btnZoomReset = makeChip("1.0x", colSurface, Color.WHITE, colStroke)
        btnZoomReset.visibility = View.GONE

        centerInner.addView(btnUndo)
        centerInner.addView(btnRedo)
        centerInner.addView(btnCompare)
        centerInner.addView(btnReset)
        centerInner.addView(btnZoomReset)
        centerScroll.addView(centerInner)
        centerCapsule.addView(centerScroll)
        centerWrapper.addView(centerCapsule, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        topHeader.addView(centerWrapper, centerLp)
        root.addView(topHeader, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // Full-bleed dark studio stage with live floating status badge
        val stage = FrameLayout(activity)
        stage.setBackgroundColor(colStudioBg)
        stage.addView(canvasView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        val stageBadge = TextView(activity)
        stageBadge.textSize = 11f
        stageBadge.setTypeface(null, Typeface.BOLD)
        stageBadge.setTextColor(Color.WHITE)
        stageBadge.setPadding(dp(activity, 12f), dp(activity, 5f), dp(activity, 12f), dp(activity, 5f))
        stageBadge.background = makePillDrawable(Color.parseColor("#CC14161D"), dpf(activity, 14f), colStroke, oneDp)
        stageBadge.visibility = View.GONE
        val badgeLp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        badgeLp.setMargins(0, dp(activity, 8f), 0, 0)
        stage.addView(stageBadge, badgeLp)
        root.addView(stage, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        // Floating rounded contextual tray above bottom dock
        val subPanel = LinearLayout(activity)
        subPanel.orientation = LinearLayout.VERTICAL
        subPanel.background = makePillDrawable(colTrayBg, dpf(activity, 18f), colStroke, oneDp)
        subPanel.setPadding(dp(activity, 14f), dp(activity, 12f), dp(activity, 14f), dp(activity, 12f))
        subPanel.visibility = View.GONE
        val subLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        subLp.setMargins(dp(activity, 10f), dp(activity, 4f), dp(activity, 10f), dp(activity, 8f))
        root.addView(subPanel, subLp)

        // Dock bar with crisp vector icon + micro-caption items
        val dockOuter = LinearLayout(activity)
        dockOuter.orientation = LinearLayout.VERTICAL
        dockOuter.setBackgroundColor(colDockBg)
        val divider = View(activity)
        divider.setBackgroundColor(Color.parseColor("#1AFFFFFF"))
        dockOuter.addView(divider, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, oneDp))
        val modeScroll = HorizontalScrollView(activity)
        modeScroll.isHorizontalScrollBarEnabled = false
        val modeRow = LinearLayout(activity)
        modeRow.orientation = LinearLayout.HORIZONTAL
        modeRow.gravity = Gravity.CENTER_VERTICAL
        modeRow.setPadding(dp(activity, 8f), dp(activity, 6f), dp(activity, 8f), dp(activity, 8f))
        modeScroll.addView(modeRow)
        dockOuter.addView(modeScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(dockOuter, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val selectedAdjust = IntArray(1)

        fun updateStageBadge() {
            if (canvasView.comparingOriginal) {
                stageBadge.text = "ORIGINAL"
                stageBadge.visibility = View.VISIBLE
            } else if (canvasView.mode == EditorCanvasView.MODE_CROP) {
                stageBadge.text = canvasView.cropPixelLabel()
                stageBadge.visibility = View.VISIBLE
            } else {
                stageBadge.visibility = View.GONE
            }
        }

        fun formatAdjustValue(idx: Int): String {
            return when (idx) {
                0 -> {
                    val v = Math.round(canvasView.brightness)
                    if (v > 0) "+$v" else "$v"
                }
                1 -> (Math.round(canvasView.contrast * 100f) / 100f).toString() + "x"
                2 -> Math.round(canvasView.saturation * 100f).toString() + "%"
                3 -> {
                    val v = Math.round(canvasView.warmth)
                    if (v > 0) "+$v" else "$v"
                }
                else -> Math.round(canvasView.vignette * 100f).toString() + "%"
            }
        }

        fun showAdjustPanel() {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            val presetScroll = HorizontalScrollView(activity)
            presetScroll.isHorizontalScrollBarEnabled = false
            val presetRow = LinearLayout(activity)
            presetRow.orientation = LinearLayout.HORIZONTAL
            presetRow.setPadding(0, 0, 0, dp(activity, 8f))

            fun addPreset(label: String, b: Float, c: Float, s: Float, w: Float, v: Float) {
                val isCur = Math.abs(canvasView.brightness - b) < 1f && Math.abs(canvasView.contrast - c) < 0.03f &&
                    Math.abs(canvasView.saturation - s) < 0.03f && Math.abs(canvasView.warmth - w) < 1f && Math.abs(canvasView.vignette - v) < 0.03f
                val pBtn = makeChip(label, if (isCur) colAccent else colSurface, Color.WHITE, if (isCur) 0 else colStroke)
                pBtn.setOnClickListener {
                    canvasView.applyFilterPreset(b, c, s, w, v)
                    showAdjustPanel()
                }
                presetRow.addView(pBtn)
            }
            addPreset("Normal", 0f, 1f, 1f, 0f, 0f)
            addPreset("Vivid", 8f, 1.18f, 1.35f, 8f, 0.1f)
            addPreset("B&W", 4f, 1.22f, 0f, 0f, 0.18f)
            addPreset("Warm", 6f, 1.06f, 1.12f, 48f, 0.1f)
            addPreset("Cool", 4f, 1.08f, 1.05f, -45f, 0.1f)
            addPreset("Cinema", -6f, 1.24f, 0.88f, -15f, 0.45f)
            addPreset("Fade", 14f, 0.85f, 0.82f, 12f, 0.08f)
            presetScroll.addView(presetRow)
            subPanel.addView(presetScroll)

            // Single-focus iOS/Telegram parameter selector + 1 wide slider so the photo stays spacious
            val paramScroll = HorizontalScrollView(activity)
            paramScroll.isHorizontalScrollBarEnabled = false
            val paramRow = LinearLayout(activity)
            paramRow.orientation = LinearLayout.HORIZONTAL
            paramRow.setPadding(0, 0, 0, dp(activity, 8f))
            val paramNames = arrayOf("Bright", "Contrast", "Saturate", "Warmth", "Vignette")
            var pi = 0
            while (pi < paramNames.size) {
                val idx = pi
                val active = selectedAdjust[0] == idx
                val chipText = paramNames[idx] + " " + formatAdjustValue(idx)
                val chip = makeChip(chipText, if (active) Color.parseColor("#3D5865F2") else colSurface, Color.WHITE, if (active) colAccent else 0)
                chip.setOnClickListener { selectedAdjust[0] = idx; showAdjustPanel() }
                paramRow.addView(chip)
                pi++
            }
            paramScroll.addView(paramRow)
            subPanel.addView(paramScroll)

            val sliderRow = LinearLayout(activity)
            sliderRow.orientation = LinearLayout.HORIZONTAL
            sliderRow.gravity = Gravity.CENTER_VERTICAL
            val valBadge = makeChip(formatAdjustValue(selectedAdjust[0]), colSurface, Color.WHITE, colStroke)
            valBadge.minWidth = dp(activity, 58f)
            val sb = SeekBar(activity)
            tintSeekBar(sb, colAccent)
            val maxVal = if (selectedAdjust[0] == 4) 100 else 200
            val curProg = when (selectedAdjust[0]) {
                0 -> Math.round(canvasView.brightness + 100f)
                1 -> Math.round(canvasView.contrast * 100f)
                2 -> Math.round(canvasView.saturation * 100f)
                3 -> Math.round(canvasView.warmth + 100f)
                else -> Math.round(canvasView.vignette * 100f)
            }
            sb.max = maxVal
            sb.progress = Math.max(0, Math.min(maxVal, curProg))
            sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    when (selectedAdjust[0]) {
                        0 -> canvasView.brightness = (p - 100).toFloat()
                        1 -> canvasView.contrast = Math.max(0.2f, p / 100f)
                        2 -> canvasView.saturation = p / 100f
                        3 -> canvasView.warmth = (p - 100).toFloat()
                        else -> canvasView.vignette = p / 100f
                    }
                    valBadge.text = formatAdjustValue(selectedAdjust[0])
                    canvasView.invalidate()
                }
                override fun onStartTrackingTouch(s: SeekBar?) { canvasView.pushHistory() }
                override fun onStopTrackingTouch(s: SeekBar?) { showAdjustPanel() }
            })
            val sbLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            sbLp.setMargins(dp(activity, 4f), 0, dp(activity, 6f), 0)
            sliderRow.addView(valBadge)
            sliderRow.addView(sb, sbLp)
            val btnResetOne = makeChip("Reset", colSurface, Color.parseColor("#CBD5E1"))
            btnResetOne.setOnClickListener {
                canvasView.pushHistory()
                when (selectedAdjust[0]) {
                    0 -> canvasView.brightness = 0f
                    1 -> canvasView.contrast = 1f
                    2 -> canvasView.saturation = 1f
                    3 -> canvasView.warmth = 0f
                    else -> canvasView.vignette = 0f
                }
                canvasView.invalidate()
                showAdjustPanel()
            }
            sliderRow.addView(btnResetOne)
            subPanel.addView(sliderRow)
        }

        fun showDrawPanel(mosaic: Boolean) {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            if (!mosaic) {
                val toolScroll = HorizontalScrollView(activity)
                toolScroll.isHorizontalScrollBarEnabled = false
                val toolRow = LinearLayout(activity)
                toolRow.orientation = LinearLayout.HORIZONTAL
                toolRow.setPadding(0, 0, 0, dp(activity, 8f))
                val shapes = arrayOf("Pen", "Highlight", "Arrow", "Box", "Circle")
                val kinds = intArrayOf(STROKE_PEN, STROKE_HIGHLIGHT, STROKE_ARROW, STROKE_RECT, STROKE_CIRCLE)
                var ki = 0
                while (ki < kinds.size) {
                    val kind = kinds[ki]
                    val active = canvasView.drawKind == kind
                    val tb = makeChip(shapes[ki], if (active) colAccent else colSurface, Color.WHITE, if (active) 0 else colStroke)
                    tb.setOnClickListener {
                        canvasView.drawKind = kind
                        showDrawPanel(false)
                    }
                    toolRow.addView(tb)
                    ki++
                }
                toolScroll.addView(toolRow)
                subPanel.addView(toolScroll)

                val swScroll = HorizontalScrollView(activity)
                swScroll.isHorizontalScrollBarEnabled = false
                val swRow = LinearLayout(activity)
                swRow.orientation = LinearLayout.HORIZONTAL
                swRow.gravity = Gravity.CENTER_VERTICAL
                swRow.setPadding(0, dp(activity, 2f), 0, dp(activity, 8f))
                val palette = intArrayOf(
                    Color.WHITE, Color.BLACK, Color.parseColor("#F23F43"), Color.parseColor("#FAA61A"),
                    Color.parseColor("#FEE75C"), Color.parseColor("#23A55A"), Color.parseColor("#00B0F4"),
                    Color.parseColor("#5865F2"), Color.parseColor("#EB459E")
                )
                val swSz = dp(activity, 30f)
                var ci = 0
                while (ci < palette.size) {
                    val col = palette[ci]
                    val sw = View(activity)
                    sw.background = makeSwatchDrawable(col, canvasView.drawColor == col, oneDp)
                    val slp = LinearLayout.LayoutParams(swSz, swSz)
                    slp.setMargins(dp(activity, 4f), dp(activity, 2f), dp(activity, 4f), dp(activity, 2f))
                    sw.layoutParams = slp
                    sw.setOnClickListener {
                        canvasView.drawColor = col
                        showDrawPanel(false)
                    }
                    swRow.addView(sw)
                    ci++
                }
                swScroll.addView(swRow)
                subPanel.addView(swScroll)
            } else {
                val blurRow = LinearLayout(activity)
                blurRow.orientation = LinearLayout.HORIZONTAL
                blurRow.setPadding(0, 0, 0, dp(activity, 8f))
                val bMosaic = makeChip("Pixel Mosaic", if (canvasView.blurKind == STROKE_MOSAIC) colAccent else colSurface, Color.WHITE)
                val bSoft = makeChip("Soft Blur", if (canvasView.blurKind == STROKE_SOFTBLUR) colAccent else colSurface, Color.WHITE)
                bMosaic.setOnClickListener { canvasView.blurKind = STROKE_MOSAIC; showDrawPanel(true) }
                bSoft.setOnClickListener { canvasView.blurKind = STROKE_SOFTBLUR; showDrawPanel(true) }
                blurRow.addView(bMosaic)
                blurRow.addView(bSoft)
                subPanel.addView(blurRow)
            }

            val sizeRow = LinearLayout(activity)
            sizeRow.orientation = LinearLayout.HORIZONTAL
            sizeRow.gravity = Gravity.CENTER_VERTICAL
            val sizeBadge = makeChip((if (mosaic) "Blur " else "Size ") + Math.round(canvasView.strokeWidth) + "px", colSurface, Color.WHITE, colStroke)
            val sb = SeekBar(activity)
            tintSeekBar(sb, colAccent)
            sb.max = 64
            sb.progress = Math.round(canvasView.strokeWidth)
            val sbLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            sbLp.setMargins(dp(activity, 8f), 0, 0, 0)
            sb.layoutParams = sbLp
            sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    canvasView.strokeWidth = Math.max(4, p).toFloat()
                    sizeBadge.text = (if (mosaic) "Blur " else "Size ") + Math.round(canvasView.strokeWidth) + "px"
                    canvasView.invalidate()
                }
                override fun onStartTrackingTouch(s: SeekBar?) { canvasView.previewBrush = true; canvasView.invalidate() }
                override fun onStopTrackingTouch(s: SeekBar?) { canvasView.previewBrush = false; canvasView.invalidate() }
            })
            sizeRow.addView(sizeBadge)
            sizeRow.addView(sb)
            subPanel.addView(sizeRow)
        }

        fun openDarkTextModal(titleText: String, hintText: String, initialValue: String, existingStamp: OverlayStamp?, isCustomSticker: Boolean) {
            if (activity.isFinishing || activity.isDestroyed) return
            try { childModal[0]?.dismiss() } catch (_: Throwable) { }
            val modal = Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar)
            childModal[0] = modal
            modal.setOnDismissListener { if (childModal[0] === modal) childModal[0] = null }
            modal.requestWindowFeature(Window.FEATURE_NO_TITLE)
            @Suppress("DEPRECATION")
            val adjustFlag = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            modal.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or adjustFlag)

            val backdrop = LinearLayout(activity)
            backdrop.orientation = LinearLayout.VERTICAL
            backdrop.gravity = Gravity.CENTER
            backdrop.setBackgroundColor(Color.parseColor("#CC07080B"))
            backdrop.setPadding(dp(activity, 20f), dp(activity, 20f), dp(activity, 20f), dp(activity, 20f))

            val card = LinearLayout(activity)
            card.orientation = LinearLayout.VERTICAL
            card.background = makePillDrawable(Color.parseColor("#1E1F24"), dpf(activity, 20f), colStroke, oneDp)
            card.setPadding(dp(activity, 18f), dp(activity, 16f), dp(activity, 18f), dp(activity, 16f))

            val heading = TextView(activity)
            heading.text = titleText
            heading.textSize = 16f
            heading.setTypeface(null, Typeface.BOLD)
            heading.setTextColor(Color.WHITE)
            heading.setPadding(0, 0, 0, dp(activity, 10f))
            card.addView(heading)

            val input = EditText(activity)
            input.inputType = if (isCustomSticker) InputType.TYPE_CLASS_TEXT else (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE)
            input.hint = hintText
            input.setHintTextColor(Color.parseColor("#8B8E99"))
            input.setTextColor(Color.WHITE)
            input.textSize = 15f
            input.background = makePillDrawable(Color.parseColor("#2B2D34"), dpf(activity, 14f), colStroke, oneDp)
            input.setPadding(dp(activity, 14f), dp(activity, 12f), dp(activity, 14f), dp(activity, 12f))
            if (initialValue.length > 0) {
                input.setText(initialValue)
                input.setSelection(initialValue.length)
            }
            card.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

            val btnRow = LinearLayout(activity)
            btnRow.orientation = LinearLayout.HORIZONTAL
            btnRow.gravity = Gravity.END
            btnRow.setPadding(0, dp(activity, 14f), 0, 0)
            val mCancel = makeChip("Cancel", colSurface, Color.WHITE)
            val mSave = makeChip(if (existingStamp != null) "Save" else "Add", colAccent, Color.WHITE)
            mCancel.setOnClickListener { try { modal.dismiss() } catch (_: Throwable) { } }
            mSave.setOnClickListener {
                val txt = trimStr(input.text.toString())
                if (txt.length > 0) {
                    if (isCustomSticker) canvasView.addSticker(txt)
                    else if (existingStamp != null) canvasView.updateSelectedText(txt)
                    else canvasView.addText(txt)
                }
                try { modal.dismiss() } catch (_: Throwable) { }
            }
            btnRow.addView(mCancel)
            btnRow.addView(mSave)
            card.addView(btnRow)
            backdrop.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            backdrop.setOnClickListener { try { modal.dismiss() } catch (_: Throwable) { } }
            card.setOnClickListener { /* keep touches inside card */ }
            modal.setContentView(backdrop)
            modal.show()
            input.requestFocus()
        }

        fun openTextPrompt(existing: OverlayStamp?) {
            openDarkTextModal(
                if (existing != null) "Edit text overlay" else "Add text overlay",
                "Type text...",
                existing?.text ?: "",
                existing,
                false
            )
        }

        fun showStampPanel(isStickerMode: Boolean) {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            val stripScroll = HorizontalScrollView(activity)
            stripScroll.isHorizontalScrollBarEnabled = false
            val stripRow = LinearLayout(activity)
            stripRow.orientation = LinearLayout.HORIZONTAL
            stripRow.gravity = Gravity.CENTER_VERTICAL
            stripRow.setPadding(0, 0, 0, dp(activity, 8f))
            if (isStickerMode) {
                val stickers = arrayOf("🔥", "😂", "❤️", "👍", "👀", "💀", "✨", "💯", "😭", "🙏", "🚀", "⭐", "🎉", "✅", "⚠️", "🎮")
                var si = 0
                while (si < stickers.size) {
                    val emoji = stickers[si]
                    val eb = makeChip(emoji, colSurface, Color.WHITE, colStroke)
                    eb.textSize = 17f
                    eb.setOnClickListener { canvasView.addSticker(emoji) }
                    stripRow.addView(eb)
                    si++
                }
                val bCustom = makeChip("+ Custom", colAccent, Color.WHITE)
                bCustom.setOnClickListener { openDarkTextModal("Custom sticker", "Emoji or short label...", "", null, true) }
                stripRow.addView(bCustom)
            } else {
                val bAdd = makeChip("+ Add Text", colAccent, Color.WHITE)
                bAdd.setOnClickListener { openTextPrompt(null) }
                stripRow.addView(bAdd)
                val sel = canvasView.selectedStamp()
                if (sel != null && !sel.isSticker) {
                    val bEdit = makeChip("Edit", colSurface, Color.WHITE, colStroke)
                    bEdit.setOnClickListener { openTextPrompt(sel) }
                    stripRow.addView(bEdit)
                    val styleName = if (sel.style == TEXT_STYLE_OUTLINE) "Outline" else if (sel.style == TEXT_STYLE_BOX) "Boxed" else "Clean"
                    val bStyle = makeChip("Style: " + styleName, colSurface, Color.WHITE, colStroke)
                    bStyle.setOnClickListener {
                        canvasView.cycleSelectedStyle()
                        showStampPanel(false)
                    }
                    stripRow.addView(bStyle)
                    val palette = intArrayOf(Color.WHITE, Color.BLACK, Color.parseColor("#F23F43"), Color.parseColor("#FEE75C"), Color.parseColor("#23A55A"), Color.parseColor("#5865F2"), Color.parseColor("#EB459E"))
                    val swSz = dp(activity, 26f)
                    var ci = 0
                    while (ci < palette.size) {
                        val col = palette[ci]
                        val sw = View(activity)
                        sw.background = makeSwatchDrawable(col, sel.color == col, oneDp)
                        val slp = LinearLayout.LayoutParams(swSz, swSz)
                        slp.setMargins(dp(activity, 4f), 0, dp(activity, 4f), 0)
                        sw.layoutParams = slp
                        sw.setOnClickListener {
                            canvasView.setSelectedColor(col)
                            showStampPanel(false)
                        }
                        stripRow.addView(sw)
                        ci++
                    }
                }
            }
            stripScroll.addView(stripRow)
            subPanel.addView(stripScroll)

            val sel = canvasView.selectedStamp()
            if (sel != null) {
                val ctrlRow = LinearLayout(activity)
                ctrlRow.orientation = LinearLayout.HORIZONTAL
                ctrlRow.gravity = Gravity.CENTER_VERTICAL
                val tv = makeChip("Size " + (Math.round(sel.scale * 10f) / 10f).toString() + "x", colSurface, Color.WHITE, colStroke)
                ctrlRow.addView(tv)
                val sb = SeekBar(activity)
                tintSeekBar(sb, colAccent)
                sb.max = 220
                sb.progress = Math.round((sel.scale - 0.4f) * 100f)
                val sbLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                sbLp.setMargins(dp(activity, 6f), 0, dp(activity, 6f), 0)
                sb.layoutParams = sbLp
                sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        if (fromUser) {
                            canvasView.setSelectedScale(0.4f + p / 100f)
                            tv.text = "Size " + (Math.round(canvasView.selectedStamp()?.scale?.times(10f) ?: 10f) / 10f).toString() + "x"
                        }
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) { canvasView.pushHistory() }
                    override fun onStopTrackingTouch(s: SeekBar?) { }
                })
                ctrlRow.addView(sb)
                val bDel = makeIconCircle(ICON_TRASH, 34f, colDanger, Color.WHITE)
                bDel.contentDescription = "Delete selected"
                bDel.setOnClickListener {
                    canvasView.deleteSelectedStamp()
                    showStampPanel(isStickerMode)
                }
                ctrlRow.addView(bDel)
                subPanel.addView(ctrlRow)
            }
        }

        fun showCropPanel() {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            val scroll = HorizontalScrollView(activity)
            scroll.isHorizontalScrollBarEnabled = false
            val row = LinearLayout(activity)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            val aspects = arrayOf("Free", "1:1", "4:5", "3:4", "4:3", "9:16", "16:9")
            val vals = floatArrayOf(0f, 1f, 4f / 5f, 3f / 4f, 4f / 3f, 9f / 16f, 16f / 9f)
            var ai = 0
            while (ai < aspects.size) {
                val targetAsp = vals[ai]
                val active = (targetAsp <= 0f && canvasView.cropAspect <= 0f) || (targetAsp > 0f && Math.abs(canvasView.cropAspect - targetAsp) < 0.01f)
                val chip = makeChip(aspects[ai], if (active) colAccent else colSurface, Color.WHITE, if (active) 0 else colStroke)
                chip.setOnClickListener { canvasView.chooseCropAspect(targetAsp); updateStageBadge(); showCropPanel() }
                row.addView(chip)
                ai++
            }
            val bApply = makeChip("Apply Crop", colSuccess, Color.WHITE)
            bApply.setOnClickListener {
                canvasView.applyCrop()
                canvasView.activeTool = 0
                subPanel.visibility = View.GONE
                updateStageBadge()
            }
            row.addView(bApply)
            scroll.addView(row)
            subPanel.addView(scroll)
        }

        val dockIcons = ArrayList<IconGlyphView>()
        val dockLabels = ArrayList<TextView>()
        val dockTabs = ArrayList<LinearLayout>()
        val dockToolIds = intArrayOf(0, 1, -1, -2, 2, 3, 4, 5, 6)

        fun makeDockItem(iconKind: Int, label: String): LinearLayout {
            val item = LinearLayout(activity)
            item.orientation = LinearLayout.VERTICAL
            item.gravity = Gravity.CENTER
            item.setPadding(dp(activity, 12f), dp(activity, 6f), dp(activity, 12f), dp(activity, 6f))
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.setMargins(dp(activity, 2f), 0, dp(activity, 2f), 0)
            item.layoutParams = lp
            val glyph = IconGlyphView(activity, iconKind, Color.WHITE)
            val glp = LinearLayout.LayoutParams(dp(activity, 22f), dp(activity, 22f))
            glp.setMargins(0, 0, 0, dp(activity, 3f))
            item.addView(glyph, glp)
            val tv = TextView(activity)
            tv.text = label
            tv.textSize = 10f
            tv.setTypeface(null, Typeface.BOLD)
            tv.setTextColor(Color.WHITE)
            item.addView(tv)
            dockIcons.add(glyph)
            dockLabels.add(tv)
            dockTabs.add(item)
            return item
        }

        val btnPan = makeDockItem(ICON_ZOOM, "Zoom")
        val btnCrop = makeDockItem(ICON_CROP, "Crop")
        val btnRotate = makeDockItem(ICON_ROTATE, "Rotate")
        val btnFlip = makeDockItem(ICON_FLIP, "Flip")
        val btnDraw = makeDockItem(ICON_DRAW, "Draw")
        val btnBlur = makeDockItem(ICON_BLUR, "Blur")
        val btnText = makeDockItem(ICON_TEXT, "Text")
        val btnSticker = makeDockItem(ICON_STICKER, "Sticker")
        val btnAdjust = makeDockItem(ICON_ADJUST, "Adjust")
        modeRow.addView(btnPan); modeRow.addView(btnCrop); modeRow.addView(btnRotate); modeRow.addView(btnFlip)
        modeRow.addView(btnDraw); modeRow.addView(btnBlur); modeRow.addView(btnText); modeRow.addView(btnSticker); modeRow.addView(btnAdjust)

        fun setCircleGlyphColor(circle: FrameLayout, color: Int) {
            if (circle.childCount > 0) {
                val child = circle.getChildAt(0) as? IconGlyphView
                if (child != null) { child.iconColor = color; child.invalidate() }
            }
        }

        fun refreshChrome() {
            setCircleGlyphColor(btnUndo, if (canvasView.canUndo()) Color.WHITE else colMuted)
            setCircleGlyphColor(btnRedo, if (canvasView.canRedo()) Color.WHITE else colMuted)
            btnUndo.alpha = if (canvasView.canUndo()) 1f else 0.35f
            btnRedo.alpha = if (canvasView.canRedo()) 1f else 0.35f
            btnUndo.isEnabled = canvasView.canUndo()
            btnRedo.isEnabled = canvasView.canRedo()
            if (canvasView.zoomScale > 1.03f) {
                btnZoomReset.text = (Math.round(canvasView.zoomScale * 10f) / 10f).toString() + "x ↺"
                btnZoomReset.visibility = View.VISIBLE
            } else {
                btnZoomReset.visibility = View.GONE
            }
            var bi = 0
            while (bi < dockTabs.size) {
                val tid = dockToolIds[bi]
                val active = tid >= 0 && tid == canvasView.activeTool
                val tab = dockTabs[bi]
                tab.background = if (active) makePillDrawable(Color.parseColor("#2E5865F2"), dpf(activity, 12f), colAccent, oneDp) else null
                val tint = if (active) Color.parseColor("#A5B4FC") else Color.parseColor("#D1D5DB")
                dockIcons[bi].iconColor = tint
                dockIcons[bi].invalidate()
                dockLabels[bi].setTextColor(tint)
                bi++
            }
            updateStageBadge()
        }

        canvasView.stateListener = object : CanvasListener {
            override fun onStateChanged() {
                refreshChrome()
                if (canvasView.activeTool == 4) showStampPanel(false)
                else if (canvasView.activeTool == 5) showStampPanel(true)
            }
        }

        btnCompare.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View?, ev: MotionEvent?): Boolean {
                val act = ev?.actionMasked ?: return false
                if (act == MotionEvent.ACTION_DOWN) {
                    canvasView.comparingOriginal = true
                    setCircleGlyphColor(btnCompare, colAccent)
                    updateStageBadge()
                    canvasView.invalidate()
                    return true
                } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                    canvasView.comparingOriginal = false
                    setCircleGlyphColor(btnCompare, Color.WHITE)
                    updateStageBadge()
                    canvasView.invalidate()
                    return true
                }
                return false
            }
        })

        btnPan.setOnClickListener {
            canvasView.activeTool = 0; subPanel.visibility = View.GONE; canvasView.mode = EditorCanvasView.MODE_NONE
            canvasView.clearSelection(); refreshChrome()
        }
        btnCrop.setOnClickListener {
            canvasView.activeTool = 1; canvasView.resetZoom(); canvasView.mode = EditorCanvasView.MODE_CROP
            canvasView.clearSelection(); canvasView.resetCropBox(); showCropPanel(); refreshChrome()
        }
        btnRotate.setOnClickListener { canvasView.rotate90(); refreshChrome() }
        btnFlip.setOnClickListener { canvasView.flipHorizontal(); refreshChrome() }
        btnDraw.setOnClickListener {
            canvasView.activeTool = 2; canvasView.mode = EditorCanvasView.MODE_DRAW
            canvasView.clearSelection(); showDrawPanel(false); refreshChrome()
        }
        btnBlur.setOnClickListener {
            canvasView.activeTool = 3; canvasView.mode = EditorCanvasView.MODE_BLUR
            canvasView.clearSelection(); showDrawPanel(true); refreshChrome()
        }
        btnText.setOnClickListener {
            canvasView.activeTool = 4; canvasView.mode = EditorCanvasView.MODE_TEXT
            showStampPanel(false)
            if (canvasView.textCount() == 0) openTextPrompt(null)
            refreshChrome()
        }
        btnSticker.setOnClickListener {
            canvasView.activeTool = 5; canvasView.mode = EditorCanvasView.MODE_STICKER
            showStampPanel(true); refreshChrome()
        }
        btnAdjust.setOnClickListener {
            canvasView.activeTool = 6; canvasView.mode = EditorCanvasView.MODE_NONE
            canvasView.clearSelection(); showAdjustPanel(); refreshChrome()
        }

        btnUndo.setOnClickListener { canvasView.undo(); refreshChrome() }
        btnRedo.setOnClickListener { canvasView.redo(); refreshChrome() }
        btnReset.setOnClickListener { subPanel.visibility = View.GONE; canvasView.activeTool = 0; canvasView.mode = EditorCanvasView.MODE_NONE; canvasView.resetAll(); refreshChrome() }
        btnZoomReset.setOnClickListener { canvasView.resetZoom(); refreshChrome() }
        btnCancel.setOnClickListener { finishDialog(settled, dialog, cb, JSONObject().put("status", "cancelled")) }
        if (btnSkip != null) {
            btnSkip.setOnClickListener { finishDialog(settled, dialog, cb, JSONObject().put("status", "skipped").put("uri", origUri)) }
        }
        btnDonePill.setOnClickListener {
            btnDonePill.isEnabled = false
            btnCancel.isEnabled = false
            if (btnSkip != null) btnSkip.isEnabled = false
            dialog.setCancelable(false)
            btnDoneText.text = "Saving…"
            var readyBmp: Bitmap? = null
            var renderErr: Throwable? = null
            try { readyBmp = canvasView.renderFinalBitmap() } catch (t: Throwable) { renderErr = t }
            val outBmp = readyBmp
            if (outBmp == null) {
                finishDialog(settled, dialog, cb, JSONObject().put("status", "error").put("error", renderErr?.message ?: renderErr?.toString() ?: "Render failed"))
            } else {
                Thread(object : Runnable {
                    override fun run() {
                        var fos: FileOutputStream? = null
                        val resultJson = JSONObject()
                        try {
                            val usePng = outBmp.hasAlpha()
                            val ext = if (usePng) ".png" else ".jpg"
                            val mime = if (usePng) "image/png" else "image/jpeg"
                            val outFile = File(activity.cacheDir, "bettercord-edit-" + System.currentTimeMillis() + ext)
                            fos = FileOutputStream(outFile)
                            outBmp.compress(if (usePng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG, 94, fos)
                            fos.flush()
                            outBmp.recycle()
                            resultJson.put("status", "edited")
                                .put("uri", Uri.fromFile(outFile).toString())
                                .put("mimeType", mime)
                                .put("filename", outFile.name)
                        } catch (t: Throwable) {
                            try { outBmp.recycle() } catch (_: Throwable) { }
                            resultJson.put("status", "error").put("error", t.message ?: t.toString())
                        } finally {
                            if (fos != null) try { fos.close() } catch (_: Throwable) { }
                        }
                        activity.runOnUiThread(object : Runnable {
                            override fun run() {
                                finishDialog(settled, dialog, cb, resultJson)
                            }
                        })
                    }
                }, "bettercord-img-save").start()
            }
        }
        refreshChrome()

        dialog.setOnCancelListener(object : DialogInterface.OnCancelListener {
            override fun onCancel(d: DialogInterface?) {
                finishDialog(settled, dialog, cb, JSONObject().put("status", "cancelled"))
            }
        })
        dialog.setOnDismissListener(object : DialogInterface.OnDismissListener {
            override fun onDismiss(d: DialogInterface?) {
                try { childModal[0]?.dismiss() } catch (_: Throwable) { }
                childModal[0] = null
                canvasView.release()
            }
        })
        dialog.setContentView(root)
        dialog.show()
    }

    private class EditorCanvasView(context: Context, private val origBitmap: Bitmap) : View(context) {
        companion object {
            const val MODE_NONE = 0
            const val MODE_DRAW = 1
            const val MODE_BLUR = 2
            const val MODE_CROP = 3
            const val MODE_TEXT = 4
            const val MODE_STICKER = 5
        }

        var mode = MODE_NONE
        var activeTool = 0
        var drawColor = Color.WHITE
        var drawKind = STROKE_PEN
        var blurKind = STROKE_MOSAIC
        var strokeWidth = 14f
        var brightness = 0f
        var contrast = 1f
        var saturation = 1f
        var warmth = 0f
        var vignette = 0f
        var cropAspect = 0f
            private set
        var zoomScale = 1f
        var comparingOriginal = false
        var previewBrush = false
        var stateListener: CanvasListener? = null

        private val origHasAlpha = origBitmap.hasAlpha()
        private var curBitmap: Bitmap = origBitmap
        private var mosaicBmp: Bitmap? = null
        private var softBlurBmp: Bitmap? = null
        private val strokes = ArrayList<Stroke>()
        private val stamps = ArrayList<OverlayStamp>()
        private val undoStack = ArrayList<EditorSnapshot>()
        private val redoStack = ArrayList<EditorSnapshot>()
        private var selectedStampIndex = -1
        private var stampPushPending = false

        private val imgRect = RectF()
        private val cropRect = RectF()
        private var activePath: Path? = null
        private var activeShapeIndex = -1
        private var strokeStartX = 0f
        private var strokeStartY = 0f
        private var lastStrokeNx = 0f
        private var lastStrokeNy = 0f
        private var strokeMoveCount = 0
        private var dragCorner = -1
        private var draggingStampIndex = -1
        private var panX = 0f
        private var panY = 0f
        private var panning = false
        private var lastX = 0f
        private var lastY = 0f
        private var prevFocusX = 0f
        private var prevFocusY = 0f
        private var mosaicShader: BitmapShader? = null
        private var softBlurShader: BitmapShader? = null
        private val drawPathBuf = Path()
        private val drawMatrixBuf = Matrix()
        private val blurMatrixBuf = Matrix()
        private val brushFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val brushRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Color.WHITE }

        private val doubleTapDetector = android.view.GestureDetector(context, object : android.view.GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (mode != MODE_NONE) return false
                if (zoomScale > 1.05f) {
                    resetZoom()
                } else {
                    zoomScale = 2.2f
                    panX = (width / 2f - e.x) * 0.8f
                    panY = (height / 2f - e.y) * 0.8f
                    clampPan()
                    invalidate()
                }
                notifyState()
                return true
            }
        })

        private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                prevFocusX = detector.focusX
                prevFocusY = detector.focusY
                return true
            }
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor
                val nextZoom = Math.max(1f, Math.min(5f, zoomScale * factor))
                val fx = detector.focusX
                val fy = detector.focusY
                panX += fx - prevFocusX
                panY += fy - prevFocusY
                prevFocusX = fx
                prevFocusY = fy
                zoomScale = nextZoom
                clampPan()
                invalidate()
                stateListener?.onStateChanged()
                return true
            }
        })

        private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 54f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        private val textOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 54f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
        }
        private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(175, 18, 20, 26)
        }
        private val selPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#5865f2")
            strokeWidth = 3f
            pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
        }
        private val cropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.WHITE
            strokeWidth = 4f
        }
        private val cropGridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(120, 255, 255, 255)
            strokeWidth = 1.5f
        }
        private val cropHandlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.WHITE
            strokeWidth = 8f
            strokeCap = Paint.Cap.SQUARE
        }
        private val dimPaint = Paint().apply { color = Color.argb(145, 0, 0, 0) }
        private val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG)

        fun canUndo(): Boolean = undoStack.size > 0
        fun canRedo(): Boolean = redoStack.size > 0
        fun textCount(): Int {
            var count = 0
            var i = 0
            while (i < stamps.size) {
                if (!stamps[i].isSticker) count++
                i++
            }
            return count
        }

        fun selectedStamp(): OverlayStamp? =
            if (selectedStampIndex >= 0 && selectedStampIndex < stamps.size) stamps[selectedStampIndex] else null

        fun clearSelection() {
            if (selectedStampIndex != -1) {
                selectedStampIndex = -1
                invalidate()
            }
        }

        fun resetZoom() {
            zoomScale = 1f
            panX = 0f
            panY = 0f
            invalidate()
        }

        private fun clampPan() {
            if (zoomScale <= 1.01f) {
                zoomScale = 1f
                panX = 0f
                panY = 0f
                return
            }
            computeImgRect()
            val maxX = Math.max(0f, (imgRect.width() * zoomScale - width) / 2f + 100f)
            val maxY = Math.max(0f, (imgRect.height() * zoomScale - height) / 2f + 100f)
            panX = Math.max(-maxX, Math.min(maxX, panX))
            panY = Math.max(-maxY, Math.min(maxY, panY))
        }

        private fun invalidateBlurCaches() {
            mosaicShader = null
            softBlurShader = null
            val m = mosaicBmp
            mosaicBmp = null
            if (m != null && !m.isRecycled) try { m.recycle() } catch (_: Throwable) { }
            val s = softBlurBmp
            softBlurBmp = null
            if (s != null && !s.isRecycled) try { s.recycle() } catch (_: Throwable) { }
        }

        private fun getBlurBitmap(kind: Int): Bitmap {
            if (kind == STROKE_SOFTBLUR) {
                val cached = softBlurBmp
                if (cached != null) return cached
                val sw = Math.max(12, curBitmap.width / 12)
                val sh = Math.max(12, curBitmap.height / 12)
                val tiny = Bitmap.createScaledBitmap(curBitmap, sw, sh, true)
                val up = Bitmap.createScaledBitmap(tiny, curBitmap.width, curBitmap.height, true)
                if (tiny !== up) tiny.recycle()
                softBlurBmp = up
                return up
            }
            val cached = mosaicBmp
            if (cached != null) return cached
            val mw = Math.max(8, curBitmap.width / 18)
            val mh = Math.max(8, curBitmap.height / 18)
            val tiny = Bitmap.createScaledBitmap(curBitmap, mw, mh, true)
            val up = Bitmap.createScaledBitmap(tiny, curBitmap.width, curBitmap.height, false)
            if (tiny !== up) tiny.recycle()
            mosaicBmp = up
            return up
        }

        private fun copyStamps(): ArrayList<OverlayStamp> {
            val out = ArrayList<OverlayStamp>(stamps.size)
            var i = 0
            while (i < stamps.size) {
                val it = stamps[i]
                out.add(OverlayStamp(it.text, it.isSticker, it.color, it.style, it.xRatio, it.yRatio, it.scale))
                i++
            }
            return out
        }

        private fun notifyState() {
            val sl = stateListener
            if (sl != null) sl.onStateChanged()
        }

        private fun isBitmapReferenced(b: Bitmap): Boolean {
            if (b === origBitmap || b === curBitmap) return true
            var i = 0
            while (i < undoStack.size) { if (undoStack[i].bitmap === b) return true; i++ }
            i = 0
            while (i < redoStack.size) { if (redoStack[i].bitmap === b) return true; i++ }
            return false
        }

        private fun recycleIfUnused(b: Bitmap) {
            if (isBitmapReferenced(b) || b.isRecycled) return
            try {
                b.recycle()
            } catch (_: Throwable) {
            }
        }

        private fun clearRedoStack() {
            val dropped = ArrayList<Bitmap>(redoStack.size)
            var i = 0
            while (i < redoStack.size) { dropped.add(redoStack[i].bitmap); i++ }
            redoStack.clear()
            i = 0
            while (i < dropped.size) { recycleIfUnused(dropped[i]); i++ }
        }

        fun pushHistory() {
            clearRedoStack()
            if (undoStack.size >= 24) {
                val oldest = undoStack.removeAt(0)
                recycleIfUnused(oldest.bitmap)
            }
            undoStack.add(EditorSnapshot(
                curBitmap,
                ArrayList(strokes),
                copyStamps(),
                brightness, contrast, saturation, warmth, vignette
            ))
            stateListener?.onStateChanged()
        }

        private fun restoreSnapshot(s: EditorSnapshot) {
            val prevCur = curBitmap
            curBitmap = s.bitmap
            recycleIfUnused(prevCur)
            invalidateBlurCaches()
            strokes.clear(); strokes.addAll(s.strokes)
            stamps.clear(); stamps.addAll(s.stamps)
            selectedStampIndex = if ((mode == MODE_TEXT || mode == MODE_STICKER) && stamps.size > 0) stamps.size - 1 else -1
            brightness = s.brightness; contrast = s.contrast; saturation = s.saturation
            warmth = s.warmth; vignette = s.vignette
            resetCropBox()
            invalidate()
            notifyState()
        }

        fun undo() {
            if (undoStack.isEmpty()) return
            redoStack.add(EditorSnapshot(
                curBitmap,
                ArrayList(strokes),
                copyStamps(),
                brightness, contrast, saturation, warmth, vignette
            ))
            val prev = undoStack.removeAt(undoStack.size - 1)
            restoreSnapshot(prev)
        }

        fun redo() {
            if (redoStack.isEmpty()) return
            undoStack.add(EditorSnapshot(
                curBitmap,
                ArrayList(strokes),
                copyStamps(),
                brightness, contrast, saturation, warmth, vignette
            ))
            val next = redoStack.removeAt(redoStack.size - 1)
            restoreSnapshot(next)
        }

        fun resetAll() {
            pushHistory()
            val prevCur = curBitmap
            curBitmap = origBitmap
            recycleIfUnused(prevCur)
            invalidateBlurCaches()
            strokes.clear(); stamps.clear(); selectedStampIndex = -1
            brightness = 0f; contrast = 1f; saturation = 1f; warmth = 0f; vignette = 0f
            cropAspect = 0f
            resetZoom()
            resetCropBox()
            invalidate()
        }

        fun release() {
            invalidateBlurCaches()
            val prev = curBitmap
            curBitmap = origBitmap
            clearRedoStack()
            val oldUndo = ArrayList<EditorSnapshot>(undoStack)
            undoStack.clear()
            var i = 0
            while (i < oldUndo.size) { recycleIfUnused(oldUndo[i].bitmap); i++ }
            recycleIfUnused(prev)
            if (!origBitmap.isRecycled) {
                try { origBitmap.recycle() } catch (_: Throwable) { }
            }
        }

        fun applyFilterPreset(b: Float, c: Float, s: Float, w: Float, v: Float) {
            pushHistory()
            brightness = b; contrast = c; saturation = s; warmth = w; vignette = v
            invalidate()
        }

        private fun transformOverlays(rotateCw: Boolean, flipH: Boolean) {
            val mat = Matrix()
            if (rotateCw) {
                mat.setRotate(90f)
                mat.postTranslate(1f, 0f)
            } else if (flipH) {
                mat.setScale(-1f, 1f)
                mat.postTranslate(1f, 0f)
            }
            var si = 0
            while (si < strokes.size) {
                val st = strokes[si]
                val nextPath = if (st.path != null) Path().also { st.path.transform(mat, it) } else null
                val nx0 = if (rotateCw) 1f - st.y0 else if (flipH) 1f - st.x0 else st.x0
                val ny0 = if (rotateCw) st.x0 else st.y0
                val nx1 = if (rotateCw) 1f - st.y1 else if (flipH) 1f - st.x1 else st.x1
                val ny1 = if (rotateCw) st.x1 else st.y1
                strokes[si] = Stroke(nextPath, st.color, st.width, st.kind, nx0, ny0, nx1, ny1)
                si++
            }
            var ti = 0
            while (ti < stamps.size) {
                val ts = stamps[ti]
                val ox = ts.xRatio
                val oy = ts.yRatio
                ts.xRatio = if (rotateCw) 1f - oy else if (flipH) 1f - ox else ox
                ts.yRatio = if (rotateCw) ox else oy
                ti++
            }
        }

        fun rotate90() {
            pushHistory()
            val m = Matrix()
            m.postRotate(90f)
            curBitmap = Bitmap.createBitmap(curBitmap, 0, 0, curBitmap.width, curBitmap.height, m, true)
            invalidateBlurCaches()
            transformOverlays(true, false)
            resetZoom()
            resetCropBox()
            invalidate()
        }

        fun flipHorizontal() {
            pushHistory()
            val m = Matrix()
            m.postScale(-1f, 1f, curBitmap.width / 2f, curBitmap.height / 2f)
            curBitmap = Bitmap.createBitmap(curBitmap, 0, 0, curBitmap.width, curBitmap.height, m, true)
            invalidateBlurCaches()
            transformOverlays(false, true)
            resetCropBox()
            invalidate()
        }

        fun addText(txt: String) {
            pushHistory()
            stamps.add(OverlayStamp(txt, false, drawColor, TEXT_STYLE_OUTLINE, 0.5f, 0.5f, 1f))
            selectedStampIndex = stamps.size - 1
            invalidate()
            stateListener?.onStateChanged()
        }

        fun addSticker(txt: String) {
            pushHistory()
            stamps.add(OverlayStamp(txt, true, Color.WHITE, TEXT_STYLE_CLEAN, 0.5f, 0.5f, 1.35f))
            selectedStampIndex = stamps.size - 1
            invalidate()
            stateListener?.onStateChanged()
        }

        fun updateSelectedText(txt: String) {
            val sel = selectedStamp() ?: return
            pushHistory()
            sel.text = txt
            invalidate()
        }

        fun cycleSelectedStyle() {
            val sel = selectedStamp() ?: return
            pushHistory()
            sel.style = (sel.style + 1) % 3
            invalidate()
        }

        fun setSelectedColor(col: Int) {
            val sel = selectedStamp() ?: return
            pushHistory()
            sel.color = col
            invalidate()
        }

        fun setSelectedScale(scaleVal: Float) {
            val sel = selectedStamp() ?: return
            sel.scale = Math.max(0.4f, Math.min(2.6f, scaleVal))
            invalidate()
        }

        fun deleteSelectedStamp() {
            if (selectedStampIndex < 0 || selectedStampIndex >= stamps.size) return
            pushHistory()
            stamps.removeAt(selectedStampIndex)
            selectedStampIndex = if (stamps.size > 0) stamps.size - 1 else -1
            invalidate()
            stateListener?.onStateChanged()
        }

        fun resetCropBox() {
            computeImgRect()
            if (cropAspect > 0f) chooseCropAspect(cropAspect) else {
                cropRect.set(imgRect)
                invalidate()
            }
        }

        fun chooseCropAspect(aspect: Float) {
            cropAspect = aspect
            computeImgRect()
            if (aspect <= 0f) { cropRect.set(imgRect); invalidate(); return }
            val iw = imgRect.width()
            val ih = imgRect.height()
            var cw = iw
            var ch = iw / aspect
            if (ch > ih) { ch = ih; cw = ih * aspect }
            val cx = imgRect.centerX()
            val cy = imgRect.centerY()
            cropRect.set(cx - cw / 2f, cy - ch / 2f, cx + cw / 2f, cy + ch / 2f)
            invalidate()
        }

        fun cropPixelLabel(): String {
            computeImgRect()
            if (imgRect.width() <= 0f || imgRect.height() <= 0f) return "${curBitmap.width} × ${curBitmap.height}"
            val cw = Math.max(16, Math.round(cropRect.width() / imgRect.width() * curBitmap.width))
            val ch = Math.max(16, Math.round(cropRect.height() / imgRect.height() * curBitmap.height))
            return "$cw × $ch px"
        }

        fun applyCrop() {
            computeImgRect()
            if (imgRect.width() <= 0f || imgRect.height() <= 0f) return
            val normL = (cropRect.left - imgRect.left) / imgRect.width()
            val normT = (cropRect.top - imgRect.top) / imgRect.height()
            val normW = Math.max(0.01f, cropRect.width() / imgRect.width())
            val normH = Math.max(0.01f, cropRect.height() / imgRect.height())
            val sx = curBitmap.width / imgRect.width()
            val sy = curBitmap.height / imgRect.height()
            val left = Math.max(0, Math.min(curBitmap.width - 1, Math.round((cropRect.left - imgRect.left) * sx)))
            val top = Math.max(0, Math.min(curBitmap.height - 1, Math.round((cropRect.top - imgRect.top) * sy)))
            val availW = curBitmap.width - left
            val availH = curBitmap.height - top
            val minPixW = Math.min(16, availW)
            val minPixH = Math.min(16, availH)
            val w = Math.max(minPixW, Math.min(availW, Math.round(cropRect.width() * sx)))
            val h = Math.max(minPixH, Math.min(availH, Math.round(cropRect.height() * sy)))
            if (w <= 0 || h <= 0) return
            pushHistory()
            curBitmap = Bitmap.createBitmap(curBitmap, left, top, w, h)
            invalidateBlurCaches()
            val cm = Matrix()
            cm.setTranslate(-normL, -normT)
            cm.postScale(1f / normW, 1f / normH)
            var si = 0
            while (si < strokes.size) {
                val st = strokes[si]
                val nextPath = if (st.path != null) Path().also { st.path.transform(cm, it) } else null
                strokes[si] = Stroke(
                    nextPath, st.color, st.width, st.kind,
                    (st.x0 - normL) / normW, (st.y0 - normT) / normH,
                    (st.x1 - normL) / normW, (st.y1 - normT) / normH
                )
                si++
            }
            var ti = 0
            while (ti < stamps.size) {
                val ts = stamps[ti]
                ts.xRatio = (ts.xRatio - normL) / normW
                ts.yRatio = (ts.yRatio - normT) / normH
                ti++
            }
            cropAspect = 0f
            mode = MODE_NONE
            resetZoom()
            resetCropBox()
            stateListener?.onStateChanged()
        }

        private fun buildColorMatrix(): ColorMatrix {
            val sat = ColorMatrix()
            sat.setSaturation(saturation)
            val c = contrast
            val rShift = warmth * 0.45f
            val gShift = warmth * 0.08f
            val bShift = -warmth * 0.45f
            val t = 128f * (1f - c) + brightness
            val bc = ColorMatrix(floatArrayOf(
                c, 0f, 0f, 0f, t + rShift,
                0f, c, 0f, 0f, t + gShift,
                0f, 0f, c, 0f, t + bShift,
                0f, 0f, 0f, 1f, 0f
            ))
            sat.postConcat(bc)
            return sat
        }

        private fun computeImgRect() {
            val vw = width.toFloat()
            val vh = height.toFloat()
            if (vw <= 0f || vh <= 0f) return
            val bw = curBitmap.width.toFloat()
            val bh = curBitmap.height.toFloat()
            val scale = Math.min(vw / bw, vh / bh)
            val dw = bw * scale
            val dh = bh * scale
            val l = (vw - dw) / 2f
            val t = (vh - dh) / 2f
            imgRect.set(l, t, l + dw, t + dh)
        }

        private fun toImageNormX(screenX: Float): Float {
            val cx = width / 2f
            val ux = (screenX - cx - panX) / zoomScale + cx
            return Math.max(0f, Math.min(1f, (ux - imgRect.left) / imgRect.width()))
        }

        private fun toImageNormY(screenY: Float): Float {
            val cy = height / 2f
            val uy = (screenY - cy - panY) / zoomScale + cy
            return Math.max(0f, Math.min(1f, (uy - imgRect.top) / imgRect.height()))
        }

        private fun findHitStamp(nx: Float, ny: Float): Int {
            val px = nx * imgRect.width()
            val py = ny * imgRect.height()
            var i = stamps.size - 1
            while (i >= 0) {
                val st = stamps[i]
                val cx = st.xRatio * imgRect.width()
                val cy = st.yRatio * imgRect.height()
                val hitW = Math.max(70f, st.text.length * 16f * st.scale)
                val hitH = 54f * st.scale
                if (Math.abs(px - cx) <= hitW && Math.abs(py - cy) <= hitH) return i
                i--
            }
            return -1
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            clampPan()
            resetCropBox()
        }

        private fun drawOverlays(canvas: Canvas, target: RectF, renderScale: Float, showSelection: Boolean) {
            canvas.save()
            canvas.clipRect(target)
            if (vignette > 0.01f) {
                val radius = Math.max(target.width(), target.height()) * 0.72f
                val alpha = Math.min(210, Math.round(vignette * 195f))
                vignettePaint.shader = RadialGradient(
                    target.centerX(), target.centerY(), Math.max(1f, radius),
                    intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(alpha, 0, 0, 0)),
                    floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
                )
                canvas.drawRect(target, vignettePaint)
            }
            var si = 0
            while (si < strokes.size) {
                val st = strokes[si]
                strokePaint.shader = null
                strokePaint.alpha = 255
                strokePaint.strokeWidth = st.width * renderScale
                if (st.kind == STROKE_MOSAIC || st.kind == STROKE_SOFTBLUR) {
                    val bBmp = getBlurBitmap(st.kind)
                    var shader = if (st.kind == STROKE_SOFTBLUR) softBlurShader else mosaicShader
                    if (shader == null) {
                        shader = BitmapShader(bBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                        if (st.kind == STROKE_SOFTBLUR) softBlurShader = shader else mosaicShader = shader
                    }
                    blurMatrixBuf.reset()
                    blurMatrixBuf.postScale(target.width() / bBmp.width.toFloat(), target.height() / bBmp.height.toFloat())
                    blurMatrixBuf.postTranslate(target.left, target.top)
                    shader.setLocalMatrix(blurMatrixBuf)
                    strokePaint.shader = shader
                } else {
                    strokePaint.color = st.color
                    if (st.kind == STROKE_HIGHLIGHT) strokePaint.alpha = 115
                }
                if (st.kind == STROKE_ARROW || st.kind == STROKE_RECT || st.kind == STROKE_CIRCLE) {
                    val ax0 = target.left + st.x0 * target.width()
                    val ay0 = target.top + st.y0 * target.height()
                    val ax1 = target.left + st.x1 * target.width()
                    val ay1 = target.top + st.y1 * target.height()
                    if (st.kind == STROKE_RECT) {
                        canvas.drawRect(Math.min(ax0, ax1), Math.min(ay0, ay1), Math.max(ax0, ax1), Math.max(ay0, ay1), strokePaint)
                    } else if (st.kind == STROKE_CIRCLE) {
                        canvas.drawOval(Math.min(ax0, ax1), Math.min(ay0, ay1), Math.max(ax0, ax1), Math.max(ay0, ay1), strokePaint)
                    } else {
                        canvas.drawLine(ax0, ay0, ax1, ay1, strokePaint)
                        val angle = Math.atan2((ay1 - ay0).toDouble(), (ax1 - ax0).toDouble())
                        val headLen = Math.max(24f, st.width * 2.2f) * renderScale
                        val a1 = angle - 2.65
                        val a2 = angle + 2.65
                        canvas.drawLine(ax1, ay1, (ax1 + headLen * Math.cos(a1)).toFloat(), (ay1 + headLen * Math.sin(a1)).toFloat(), strokePaint)
                        canvas.drawLine(ax1, ay1, (ax1 + headLen * Math.cos(a2)).toFloat(), (ay1 + headLen * Math.sin(a2)).toFloat(), strokePaint)
                    }
                } else if (st.path != null) {
                    drawPathBuf.reset()
                    drawMatrixBuf.reset()
                    drawMatrixBuf.postScale(target.width(), target.height())
                    drawMatrixBuf.postTranslate(target.left, target.top)
                    st.path.transform(drawMatrixBuf, drawPathBuf)
                    canvas.drawPath(drawPathBuf, strokePaint)
                }
                strokePaint.shader = null
                strokePaint.alpha = 255
                si++
            }
            var ti = 0
            while (ti < stamps.size) {
                val ts = stamps[ti]
                val cx = target.left + ts.xRatio * target.width()
                val cy = target.top + ts.yRatio * target.height()
                val fontSize = (if (ts.isSticker) 72f else 52f) * ts.scale * renderScale
                textPaint.textSize = fontSize
                textPaint.color = ts.color
                val lines = (ts.text as java.lang.String).split("\\r?\\n")
                var maxW = 0f
                var li = 0
                while (li < lines.size) {
                    val lw = textPaint.measureText(lines[li])
                    if (lw > maxW) maxW = lw
                    li++
                }
                val lineStep = fontSize * 1.18f
                val totalH = lineStep * Math.max(1, lines.size)
                val firstBaselineY = cy - (totalH - lineStep) * 0.5f
                if (!ts.isSticker && ts.style == TEXT_STYLE_BOX) {
                    val padX = 20f * renderScale
                    val padY = 14f * renderScale
                    val box = RectF(cx - maxW / 2f - padX, firstBaselineY - fontSize * 0.88f - padY, cx + maxW / 2f + padX, firstBaselineY + (lines.size - 1) * lineStep + fontSize * 0.24f + padY)
                    canvas.drawRoundRect(box, 16f * renderScale, 16f * renderScale, boxPaint)
                } else if (!ts.isSticker && ts.style == TEXT_STYLE_OUTLINE) {
                    textOutlinePaint.textSize = fontSize
                    textOutlinePaint.color = if (ts.color == Color.BLACK) Color.WHITE else Color.BLACK
                    textOutlinePaint.strokeWidth = Math.max(4f, fontSize * 0.14f)
                    li = 0
                    while (li < lines.size) {
                        canvas.drawText(lines[li], cx, firstBaselineY + li * lineStep, textOutlinePaint)
                        li++
                    }
                }
                if (ts.style == TEXT_STYLE_CLEAN && !ts.isSticker) textPaint.setShadowLayer(6f * renderScale, 0f, 2f * renderScale, Color.BLACK)
                else textPaint.clearShadowLayer()
                li = 0
                while (li < lines.size) {
                    canvas.drawText(lines[li], cx, firstBaselineY + li * lineStep, textPaint)
                    li++
                }
                if (showSelection && ti == selectedStampIndex) {
                    val selPad = 18f * renderScale
                    val selBox = RectF(cx - maxW / 2f - selPad, firstBaselineY - fontSize * 0.92f - selPad, cx + maxW / 2f + selPad, firstBaselineY + (lines.size - 1) * lineStep + fontSize * 0.26f + selPad)
                    canvas.drawRoundRect(selBox, 12f, 12f, selPaint)
                }
                ti++
            }
            canvas.restore()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            computeImgRect()
            if (imgRect.width() <= 0f || imgRect.height() <= 0f) return
            canvas.save()
            val cx = width / 2f
            val cy = height / 2f
            canvas.translate(cx + panX, cy + panY)
            canvas.scale(zoomScale, zoomScale)
            canvas.translate(-cx, -cy)
            if (comparingOriginal) {
                bmpPaint.colorFilter = null
                canvas.drawBitmap(origBitmap, null, imgRect, bmpPaint)
            } else {
                bmpPaint.colorFilter = ColorMatrixColorFilter(buildColorMatrix())
                canvas.drawBitmap(curBitmap, null, imgRect, bmpPaint)
                drawOverlays(canvas, imgRect, 1f, mode == MODE_TEXT || mode == MODE_STICKER)
            }
            if (!comparingOriginal && mode == MODE_CROP) {
                canvas.drawRect(imgRect.left, imgRect.top, imgRect.right, cropRect.top, dimPaint)
                canvas.drawRect(imgRect.left, cropRect.bottom, imgRect.right, imgRect.bottom, dimPaint)
                canvas.drawRect(imgRect.left, cropRect.top, cropRect.left, cropRect.bottom, dimPaint)
                canvas.drawRect(cropRect.right, cropRect.top, imgRect.right, cropRect.bottom, dimPaint)
                val thirdW = cropRect.width() / 3f
                val thirdH = cropRect.height() / 3f
                canvas.drawLine(cropRect.left + thirdW, cropRect.top, cropRect.left + thirdW, cropRect.bottom, cropGridPaint)
                canvas.drawLine(cropRect.left + thirdW * 2f, cropRect.top, cropRect.left + thirdW * 2f, cropRect.bottom, cropGridPaint)
                canvas.drawLine(cropRect.left, cropRect.top + thirdH, cropRect.right, cropRect.top + thirdH, cropGridPaint)
                canvas.drawLine(cropRect.left, cropRect.top + thirdH * 2f, cropRect.right, cropRect.top + thirdH * 2f, cropGridPaint)
                canvas.drawRect(cropRect, cropPaint)
                val arm = Math.min(dpf(context, 18f), Math.min(cropRect.width(), cropRect.height()) * 0.25f)
                canvas.drawLine(cropRect.left, cropRect.top, cropRect.left + arm, cropRect.top, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.top, cropRect.left, cropRect.top + arm, cropHandlePaint)
                canvas.drawLine(cropRect.right - arm, cropRect.top, cropRect.right, cropRect.top, cropHandlePaint)
                canvas.drawLine(cropRect.right, cropRect.top, cropRect.right, cropRect.top + arm, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.bottom - arm, cropRect.left, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.bottom, cropRect.left + arm, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.right - arm, cropRect.bottom, cropRect.right, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.right, cropRect.bottom - arm, cropRect.right, cropRect.bottom, cropHandlePaint)
                val midW = Math.min(dpf(context, 14f), cropRect.width() * 0.2f)
                val midH = Math.min(dpf(context, 14f), cropRect.height() * 0.2f)
                canvas.drawLine(cropRect.centerX() - midW, cropRect.top, cropRect.centerX() + midW, cropRect.top, cropHandlePaint)
                canvas.drawLine(cropRect.centerX() - midW, cropRect.bottom, cropRect.centerX() + midW, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.centerY() - midH, cropRect.left, cropRect.centerY() + midH, cropHandlePaint)
                canvas.drawLine(cropRect.right, cropRect.centerY() - midH, cropRect.right, cropRect.centerY() + midH, cropHandlePaint)
            }
            canvas.restore()
            if (previewBrush) {
                val r = Math.max(4f, strokeWidth * 0.5f * zoomScale)
                brushFillPaint.color = if (mode == MODE_BLUR) Color.parseColor("#80FFFFFF") else Color.argb(170, Color.red(drawColor), Color.green(drawColor), Color.blue(drawColor))
                brushRingPaint.strokeWidth = dpf(context, 2f)
                canvas.drawCircle(cx, cy, r, brushFillPaint)
                canvas.drawCircle(cx, cy, r, brushRingPaint)
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            computeImgRect()
            if (imgRect.width() <= 0f || imgRect.height() <= 0f) return false
            scaleDetector.onTouchEvent(event)
            if (event.pointerCount == 1 && doubleTapDetector.onTouchEvent(event)) return true
            val action = event.actionMasked
            if (event.pointerCount >= 2 || scaleDetector.isInProgress) {
                if ((activePath != null || activeShapeIndex >= 0) && strokes.size > 0) {
                    if (strokeMoveCount <= 4) {
                        strokes.removeAt(strokes.size - 1)
                        if (undoStack.size > 0) undoStack.removeAt(undoStack.size - 1)
                    } else {
                        val ap = activePath
                        if (ap != null) ap.lineTo(lastStrokeNx, lastStrokeNy)
                    }
                    strokeMoveCount = 0
                    activePath = null
                    activeShapeIndex = -1
                    invalidate()
                }
                panning = false
                draggingStampIndex = -1
                dragCorner = -1
                return true
            }
            val x = event.x
            val y = event.y
            val nx = toImageNormX(x)
            val ny = toImageNormY(y)

            if (mode == MODE_NONE) {
                if (action == MotionEvent.ACTION_DOWN) {
                    panning = true; lastX = x; lastY = y
                    return true
                } else if (action == MotionEvent.ACTION_MOVE && panning && zoomScale > 1.01f) {
                    panX += x - lastX
                    panY += y - lastY
                    lastX = x; lastY = y
                    clampPan()
                    invalidate()
                    return true
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    panning = false
                    return true
                }
            } else if (mode == MODE_DRAW || mode == MODE_BLUR) {
                val kind = if (mode == MODE_BLUR) blurKind else drawKind
                val isShape = kind == STROKE_ARROW || kind == STROKE_RECT || kind == STROKE_CIRCLE
                if (action == MotionEvent.ACTION_DOWN) {
                    pushHistory()
                    strokeMoveCount = 0
                    strokeStartX = nx; strokeStartY = ny
                    lastStrokeNx = nx; lastStrokeNy = ny
                    if (isShape) {
                        activePath = null
                        strokes.add(Stroke(null, drawColor, strokeWidth, kind, nx, ny, nx, ny))
                        activeShapeIndex = strokes.size - 1
                    } else {
                        val p = Path()
                        p.moveTo(nx, ny)
                        activePath = p
                        strokes.add(Stroke(p, drawColor, strokeWidth, kind, nx, ny, nx, ny))
                        activeShapeIndex = -1
                    }
                    invalidate()
                    return true
                } else if (action == MotionEvent.ACTION_MOVE) {
                    strokeMoveCount++
                    if (isShape && activeShapeIndex >= 0 && activeShapeIndex < strokes.size) {
                        strokes[activeShapeIndex] = Stroke(null, drawColor, strokeWidth, kind, strokeStartX, strokeStartY, nx, ny)
                        invalidate()
                        return true
                    }
                    val path = activePath
                    if (path != null) {
                        path.quadTo(lastStrokeNx, lastStrokeNy, (lastStrokeNx + nx) * 0.5f, (lastStrokeNy + ny) * 0.5f)
                        lastStrokeNx = nx; lastStrokeNy = ny
                        invalidate()
                        return true
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    val path = activePath
                    if (path != null) path.lineTo(lastStrokeNx, lastStrokeNy)
                    activePath = null
                    activeShapeIndex = -1
                    strokeMoveCount = 0
                    invalidate()
                    return true
                }
            } else if (mode == MODE_TEXT || mode == MODE_STICKER) {
                if (action == MotionEvent.ACTION_DOWN) {
                    val hit = findHitStamp(nx, ny)
                    if (hit >= 0) {
                        stampPushPending = true
                        selectedStampIndex = hit
                        draggingStampIndex = hit
                        invalidate()
                        notifyState()
                    }
                    return true
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (draggingStampIndex >= 0 && draggingStampIndex < stamps.size) {
                        if (stampPushPending) {
                            pushHistory()
                            stampPushPending = false
                        }
                        val st = stamps[draggingStampIndex]
                        st.xRatio = nx
                        st.yRatio = ny
                        invalidate()
                        return true
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    draggingStampIndex = -1
                    stampPushPending = false
                    return true
                }
            } else if (mode == MODE_CROP) {
                if (action == MotionEvent.ACTION_DOWN) {
                    lastX = x; lastY = y
                    val pad = dpf(context, 24f)
                    dragCorner = if (Math.abs(x - cropRect.left) < pad && Math.abs(y - cropRect.top) < pad) 0
                    else if (Math.abs(x - cropRect.right) < pad && Math.abs(y - cropRect.top) < pad) 1
                    else if (Math.abs(x - cropRect.left) < pad && Math.abs(y - cropRect.bottom) < pad) 2
                    else if (Math.abs(x - cropRect.right) < pad && Math.abs(y - cropRect.bottom) < pad) 3
                    else if (cropAspect <= 0f && Math.abs(x - cropRect.left) < pad && y > cropRect.top && y < cropRect.bottom) 5
                    else if (cropAspect <= 0f && Math.abs(y - cropRect.top) < pad && x > cropRect.left && x < cropRect.right) 6
                    else if (cropAspect <= 0f && Math.abs(x - cropRect.right) < pad && y > cropRect.top && y < cropRect.bottom) 7
                    else if (cropAspect <= 0f && Math.abs(y - cropRect.bottom) < pad && x > cropRect.left && x < cropRect.right) 8
                    else 4
                    return true
                } else if (action == MotionEvent.ACTION_MOVE) {
                    val dx = x - lastX; val dy = y - lastY
                    lastX = x; lastY = y
                    val minS = dpf(context, 32f)
                    if (dragCorner >= 0 && dragCorner <= 3 && cropAspect > 0f) {
                        val anchorX = if (dragCorner == 0 || dragCorner == 2) cropRect.right else cropRect.left
                        val anchorY = if (dragCorner == 0 || dragCorner == 1) cropRect.bottom else cropRect.top
                        val maxW = if (dragCorner == 0 || dragCorner == 2) anchorX - imgRect.left else imgRect.right - anchorX
                        val maxH = if (dragCorner == 0 || dragCorner == 1) anchorY - imgRect.top else imgRect.bottom - anchorY
                        val minW = Math.max(minS, minS * cropAspect)
                        val minH = minW / cropAspect
                        val boundedW = Math.min(maxW, maxH * cropAspect)
                        val rawW = if (Math.abs(dy) > Math.abs(dx)) {
                            val candH = if (dragCorner == 0 || dragCorner == 1) anchorY - (cropRect.top + dy) else (cropRect.bottom + dy) - anchorY
                            candH * cropAspect
                        } else {
                            if (dragCorner == 0 || dragCorner == 2) anchorX - (cropRect.left + dx) else (cropRect.right + dx) - anchorX
                        }
                        val effMinW = Math.min(minW, boundedW)
                        val w = Math.max(effMinW, Math.min(boundedW, rawW))
                        val h = w / cropAspect
                        if (dragCorner == 0 || dragCorner == 2) cropRect.left = anchorX - w else cropRect.right = anchorX + w
                        if (dragCorner == 0 || dragCorner == 1) cropRect.top = anchorY - h else cropRect.bottom = anchorY + h
                    } else if (dragCorner == 0) {
                        cropRect.left = Math.max(imgRect.left, Math.min(cropRect.right - minS, cropRect.left + dx))
                        cropRect.top = Math.max(imgRect.top, Math.min(cropRect.bottom - minS, cropRect.top + dy))
                    } else if (dragCorner == 1) {
                        cropRect.right = Math.min(imgRect.right, Math.max(cropRect.left + minS, cropRect.right + dx))
                        cropRect.top = Math.max(imgRect.top, Math.min(cropRect.bottom - minS, cropRect.top + dy))
                    } else if (dragCorner == 2) {
                        cropRect.left = Math.max(imgRect.left, Math.min(cropRect.right - minS, cropRect.left + dx))
                        cropRect.bottom = Math.min(imgRect.bottom, Math.max(cropRect.top + minS, cropRect.bottom + dy))
                    } else if (dragCorner == 3) {
                        cropRect.right = Math.min(imgRect.right, Math.max(cropRect.left + minS, cropRect.right + dx))
                        cropRect.bottom = Math.min(imgRect.bottom, Math.max(cropRect.top + minS, cropRect.bottom + dy))
                    } else if (dragCorner == 5) {
                        cropRect.left = Math.max(imgRect.left, Math.min(cropRect.right - minS, cropRect.left + dx))
                    } else if (dragCorner == 6) {
                        cropRect.top = Math.max(imgRect.top, Math.min(cropRect.bottom - minS, cropRect.top + dy))
                    } else if (dragCorner == 7) {
                        cropRect.right = Math.min(imgRect.right, Math.max(cropRect.left + minS, cropRect.right + dx))
                    } else if (dragCorner == 8) {
                        cropRect.bottom = Math.min(imgRect.bottom, Math.max(cropRect.top + minS, cropRect.bottom + dy))
                    } else if (dragCorner == 4) {
                        val shiftX = Math.max(imgRect.left - cropRect.left, Math.min(imgRect.right - cropRect.right, dx))
                        val shiftY = Math.max(imgRect.top - cropRect.top, Math.min(imgRect.bottom - cropRect.bottom, dy))
                        cropRect.offset(shiftX, shiftY)
                    }
                    invalidate()
                    notifyState()
                    return true
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    dragCorner = -1
                    return true
                }
            }
            return super.onTouchEvent(event)
        }

        fun renderFinalBitmap(): Bitmap {
            val out = Bitmap.createBitmap(curBitmap.width, curBitmap.height, Bitmap.Config.ARGB_8888)
            out.setHasAlpha(origHasAlpha)
            val canvas = Canvas(out)
            val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            p.colorFilter = ColorMatrixColorFilter(buildColorMatrix())
            canvas.drawBitmap(curBitmap, 0f, 0f, p)
            val scale = if (imgRect.width() > 0f) curBitmap.width / imgRect.width() else 1f
            val target = RectF(0f, 0f, curBitmap.width.toFloat(), curBitmap.height.toFloat())
            drawOverlays(canvas, target, scale, false)
            return out
        }
    }
}
