@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package app.bettercord.diag

import android.app.Activity
import android.app.AlertDialog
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
import android.graphics.drawable.GradientDrawable
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.text.InputType
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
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
                            cb.onResult(JSONObject().put("status", "cancelled").toString())
                            return
                        }
                        if (bmp == null) {
                            cb.onResult(JSONObject().put("status", "error").put("error", "Could not decode image").toString())
                            return
                        }
                        showDialog(activity, bmp, uri, allowSkip, cb)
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
                if (n <= 0) break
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
        if (win != null) {
            win.statusBarColor = Color.parseColor("#16181d")
            win.navigationBarColor = Color.parseColor("#16181d")
        }
        val settled = java.util.concurrent.atomic.AtomicBoolean(false)

        val root = LinearLayout(activity)
        root.orientation = LinearLayout.VERTICAL
        root.fitsSystemWindows = true
        root.setBackgroundColor(Color.parseColor("#0e0f12"))

        val canvasView = EditorCanvasView(activity, initialBmp)

        // Top toolbar (horizontally scrollable so narrow phones never clip actions):
        val topScroll = HorizontalScrollView(activity)
        topScroll.isHorizontalScrollBarEnabled = false
        topScroll.setBackgroundColor(Color.parseColor("#16181d"))
        val topBar = LinearLayout(activity)
        topBar.orientation = LinearLayout.HORIZONTAL
        topBar.gravity = Gravity.CENTER_VERTICAL
        topBar.setPadding(16, 16, 16, 14)

        fun styleBtn(b: Button, bg: Int, fg: Int) {
            b.setTextColor(fg)
            val pill = GradientDrawable()
            pill.setColor(bg)
            pill.cornerRadius = 18f
            b.background = pill
        }

        fun makeBtn(label: String, bg: Int, fg: Int): Button {
            val b = Button(activity)
            b.text = label
            b.textSize = 12f
            b.isAllCaps = false
            styleBtn(b, bg, fg)
            b.minHeight = 0
            b.minimumHeight = 0
            b.setPadding(24, 14, 24, 14)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.setMargins(6, 0, 6, 0)
            b.layoutParams = lp
            return b
        }

        val colSurface = Color.parseColor("#2b2d31")
        val colAccent = Color.parseColor("#5865f2")
        val colMutedFg = Color.parseColor("#6d6f78")

        val btnCancel = makeBtn("Cancel", colSurface, Color.WHITE)
        val btnUndo = makeBtn("Undo", colSurface, colMutedFg)
        val btnRedo = makeBtn("Redo", colSurface, colMutedFg)
        val btnReset = makeBtn("Reset", colSurface, Color.WHITE)
        val btnZoomReset = makeBtn("1.0x", colSurface, Color.WHITE)
        btnZoomReset.visibility = View.GONE
        val btnSkip = if (allowSkip) makeBtn("Skip", Color.parseColor("#4e5058"), Color.WHITE) else null
        val btnDone = makeBtn("Done", colAccent, Color.WHITE)

        topBar.addView(btnCancel)
        topBar.addView(btnUndo)
        topBar.addView(btnRedo)
        topBar.addView(btnReset)
        topBar.addView(btnZoomReset)
        if (btnSkip != null) topBar.addView(btnSkip)
        topBar.addView(btnDone)
        topScroll.addView(topBar)
        root.addView(topScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // Canvas area
        val stage = FrameLayout(activity)
        stage.addView(canvasView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(stage, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        // Sub-controls panel (Adjustments / Color / Crop / Stickers / Text)
        val subPanel = LinearLayout(activity)
        subPanel.orientation = LinearLayout.VERTICAL
        subPanel.setBackgroundColor(Color.parseColor("#16181d"))
        subPanel.setPadding(20, 8, 20, 8)
        subPanel.visibility = View.GONE
        root.addView(subPanel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // Bottom mode strip
        val modeScroll = HorizontalScrollView(activity)
        modeScroll.isHorizontalScrollBarEnabled = false
        modeScroll.setBackgroundColor(Color.parseColor("#16181d"))
        val modeRow = LinearLayout(activity)
        modeRow.orientation = LinearLayout.HORIZONTAL
        modeRow.setPadding(12, 10, 12, 16)
        modeScroll.addView(modeRow)
        root.addView(modeScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        fun addSlider(name: String, maxVal: Int, initialProgress: Int, onChange: SliderCb): SeekBar {
            val row = LinearLayout(activity)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            val tv = TextView(activity)
            tv.text = name
            tv.textSize = 12f
            tv.setTextColor(Color.WHITE)
            tv.layoutParams = LinearLayout.LayoutParams(190, ViewGroup.LayoutParams.WRAP_CONTENT)
            val sb = SeekBar(activity)
            sb.max = maxVal
            sb.progress = Math.max(0, Math.min(maxVal, initialProgress))
            sb.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) onChange.onVal(p) }
                override fun onStartTrackingTouch(s: SeekBar?) { canvasView.pushHistory() }
                override fun onStopTrackingTouch(s: SeekBar?) { }
            })
            row.addView(tv)
            row.addView(sb)
            subPanel.addView(row)
            return sb
        }

        fun showAdjustPanel() {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            val presetScroll = HorizontalScrollView(activity)
            presetScroll.isHorizontalScrollBarEnabled = false
            val presetRow = LinearLayout(activity)
            presetRow.orientation = LinearLayout.HORIZONTAL
            presetRow.setPadding(0, 0, 0, 8)
            val sliders = ArrayList<SeekBar>(5)
            fun syncSliders() {
                if (sliders.size >= 5) {
                    sliders[0].progress = Math.round(canvasView.brightness + 100f)
                    sliders[1].progress = Math.round(canvasView.contrast * 100f)
                    sliders[2].progress = Math.round(canvasView.saturation * 100f)
                    sliders[3].progress = Math.round(canvasView.warmth + 100f)
                    sliders[4].progress = Math.round(canvasView.vignette * 100f)
                }
            }
            fun addPreset(label: String, b: Float, c: Float, s: Float, w: Float, v: Float) {
                val pBtn = makeBtn(label, colSurface, Color.WHITE)
                pBtn.setOnClickListener {
                    canvasView.applyFilterPreset(b, c, s, w, v)
                    syncSliders()
                }
                presetRow.addView(pBtn)
            }
            addPreset("Normal", 0f, 1f, 1f, 0f, 0f)
            addPreset("Vivid", 8f, 1.18f, 1.35f, 8f, 0.1f)
            addPreset("B&W", 4f, 1.22f, 0f, 0f, 0.18f)
            addPreset("Warm", 6f, 1.06f, 1.12f, 48f, 0.1f)
            addPreset("Cool", 4f, 1.08f, 1.05f, -45f, 0.1f)
            addPreset("Cinema", -6f, 1.24f, 0.88f, -15f, 0.45f)
            presetScroll.addView(presetRow)
            subPanel.addView(presetScroll)
            sliders.add(addSlider("Brightness", 200, Math.round(canvasView.brightness + 100f), object : SliderCb {
                override fun onVal(p: Int) { canvasView.brightness = (p - 100).toFloat(); canvasView.invalidate() }
            }))
            sliders.add(addSlider("Contrast", 200, Math.round(canvasView.contrast * 100f), object : SliderCb {
                override fun onVal(p: Int) { canvasView.contrast = Math.max(0.2f, p / 100f); canvasView.invalidate() }
            }))
            sliders.add(addSlider("Saturation", 200, Math.round(canvasView.saturation * 100f), object : SliderCb {
                override fun onVal(p: Int) { canvasView.saturation = p / 100f; canvasView.invalidate() }
            }))
            sliders.add(addSlider("Warmth", 200, Math.round(canvasView.warmth + 100f), object : SliderCb {
                override fun onVal(p: Int) { canvasView.warmth = (p - 100).toFloat(); canvasView.invalidate() }
            }))
            sliders.add(addSlider("Vignette", 100, Math.round(canvasView.vignette * 100f), object : SliderCb {
                override fun onVal(p: Int) { canvasView.vignette = p / 100f; canvasView.invalidate() }
            }))
        }

        fun showDrawPanel(mosaic: Boolean) {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            if (!mosaic) {
                val toolScroll = HorizontalScrollView(activity)
                toolScroll.isHorizontalScrollBarEnabled = false
                val toolRow = LinearLayout(activity)
                toolRow.orientation = LinearLayout.HORIZONTAL
                toolRow.setPadding(0, 0, 0, 8)
                val shapes = arrayOf("Freehand", "Highlight", "Arrow", "Box", "Circle")
                val kinds = intArrayOf(STROKE_PEN, STROKE_HIGHLIGHT, STROKE_ARROW, STROKE_RECT, STROKE_CIRCLE)
                var ki = 0
                while (ki < kinds.size) {
                    val kind = kinds[ki]
                    val active = canvasView.drawKind == kind
                    val tb = makeBtn(shapes[ki], if (active) colAccent else colSurface, Color.WHITE)
                    tb.setOnClickListener {
                        canvasView.drawKind = kind
                        showDrawPanel(false)
                    }
                    toolRow.addView(tb)
                    ki++
                }
                toolScroll.addView(toolRow)
                subPanel.addView(toolScroll)
            } else {
                val blurRow = LinearLayout(activity)
                blurRow.orientation = LinearLayout.HORIZONTAL
                blurRow.setPadding(0, 0, 0, 8)
                val bMosaic = makeBtn("Mosaic", if (canvasView.blurKind == STROKE_MOSAIC) colAccent else colSurface, Color.WHITE)
                val bSoft = makeBtn("Soft Blur", if (canvasView.blurKind == STROKE_SOFTBLUR) colAccent else colSurface, Color.WHITE)
                bMosaic.setOnClickListener { canvasView.blurKind = STROKE_MOSAIC; showDrawPanel(true) }
                bSoft.setOnClickListener { canvasView.blurKind = STROKE_SOFTBLUR; showDrawPanel(true) }
                blurRow.addView(bMosaic)
                blurRow.addView(bSoft)
                subPanel.addView(blurRow)
            }
            val row = LinearLayout(activity)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            if (!mosaic) {
                val palette = intArrayOf(Color.WHITE, Color.BLACK, Color.parseColor("#f23f43"), Color.parseColor("#fee75c"), Color.parseColor("#23a55a"), Color.parseColor("#5865f2"), Color.parseColor("#eb459e"))
                var ci = 0
                while (ci < palette.size) {
                    val col = palette[ci]
                    val selected = canvasView.drawColor == col
                    val sw = makeBtn(if (selected) "●" else "  ", col, if (col == Color.WHITE || col == Color.parseColor("#fee75c")) Color.BLACK else Color.WHITE)
                    sw.setOnClickListener {
                        canvasView.drawColor = col
                        showDrawPanel(false)
                    }
                    row.addView(sw)
                    ci++
                }
            }
            val sizeLabel = TextView(activity)
            sizeLabel.text = if (mosaic) "Blur size" else "Size"
            sizeLabel.setTextColor(Color.WHITE)
            sizeLabel.textSize = 12f
            sizeLabel.setPadding(16, 0, 8, 0)
            row.addView(sizeLabel)
            val sb = SeekBar(activity)
            sb.max = 64
            sb.progress = Math.round(canvasView.strokeWidth)
            sb.layoutParams = LinearLayout.LayoutParams(220, ViewGroup.LayoutParams.WRAP_CONTENT)
            sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { canvasView.strokeWidth = Math.max(4, p).toFloat() }
                override fun onStartTrackingTouch(s: SeekBar?) { }
                override fun onStopTrackingTouch(s: SeekBar?) { }
            })
            row.addView(sb)
            subPanel.addView(row)
        }

        fun openTextPrompt(existing: OverlayStamp?) {
            val input = EditText(activity)
            input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            input.hint = "Text overlay"
            if (existing != null) input.setText(existing.text)
            AlertDialog.Builder(activity)
                .setTitle(if (existing != null) "Edit text" else "Add text")
                .setView(input)
                .setPositiveButton(if (existing != null) "Save" else "Add") { _, _ ->
                    val txt = trimStr(input.text.toString())
                    if (txt.length > 0) {
                        if (existing != null) canvasView.updateSelectedText(txt)
                        else canvasView.addText(txt)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        fun showStampPanel(isStickerMode: Boolean) {
            subPanel.removeAllViews()
            subPanel.visibility = View.VISIBLE
            val stripScroll = HorizontalScrollView(activity)
            stripScroll.isHorizontalScrollBarEnabled = false
            val stripRow = LinearLayout(activity)
            stripRow.orientation = LinearLayout.HORIZONTAL
            stripRow.setPadding(0, 0, 0, 8)
            if (isStickerMode) {
                val stickers = arrayOf("🔥", "😂", "❤️", "👍", "👀", "💀", "✨", "💯", "😭", "🙏", "🚀", "⭐", "🎉", "✅", "⚠️", "🎮")
                var si = 0
                while (si < stickers.size) {
                    val emoji = stickers[si]
                    val eb = makeBtn(emoji, colSurface, Color.WHITE)
                    eb.textSize = 16f
                    eb.setOnClickListener { canvasView.addSticker(emoji) }
                    stripRow.addView(eb)
                    si++
                }
                val bCustom = makeBtn("+ Custom", colAccent, Color.WHITE)
                bCustom.setOnClickListener {
                    val input = EditText(activity)
                    input.inputType = InputType.TYPE_CLASS_TEXT
                    input.hint = "Emoji or label"
                    AlertDialog.Builder(activity)
                        .setTitle("Custom sticker")
                        .setView(input)
                        .setPositiveButton("Add") { _, _ ->
                            val txt = trimStr(input.text.toString())
                            if (txt.length > 0) canvasView.addSticker(txt)
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
                stripRow.addView(bCustom)
            } else {
                val bAdd = makeBtn("+ Add Text", colAccent, Color.WHITE)
                bAdd.setOnClickListener { openTextPrompt(null) }
                stripRow.addView(bAdd)
                val sel = canvasView.selectedStamp()
                if (sel != null && !sel.isSticker) {
                    val bEdit = makeBtn("Edit", colSurface, Color.WHITE)
                    bEdit.setOnClickListener { openTextPrompt(sel) }
                    stripRow.addView(bEdit)
                    val styleName = if (sel.style == TEXT_STYLE_OUTLINE) "Outline" else if (sel.style == TEXT_STYLE_BOX) "Boxed" else "Clean"
                    val bStyle = makeBtn("Style: " + styleName, colSurface, Color.WHITE)
                    bStyle.setOnClickListener {
                        canvasView.cycleSelectedStyle()
                        showStampPanel(false)
                    }
                    stripRow.addView(bStyle)
                    val palette = intArrayOf(Color.WHITE, Color.BLACK, Color.parseColor("#f23f43"), Color.parseColor("#fee75c"), Color.parseColor("#23a55a"), Color.parseColor("#5865f2"))
                    var ci = 0
                    while (ci < palette.size) {
                        val col = palette[ci]
                        val sw = makeBtn(if (sel.color == col) "●" else "  ", col, if (col == Color.WHITE || col == Color.parseColor("#fee75c")) Color.BLACK else Color.WHITE)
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
                val tv = TextView(activity)
                tv.text = "Size"
                tv.setTextColor(Color.WHITE)
                tv.textSize = 12f
                ctrlRow.addView(tv)
                val sb = SeekBar(activity)
                sb.max = 220
                sb.progress = Math.round((sel.scale - 0.4f) * 100f)
                sb.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        if (fromUser) canvasView.setSelectedScale(0.4f + p / 100f)
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) { canvasView.pushHistory() }
                    override fun onStopTrackingTouch(s: SeekBar?) { }
                })
                ctrlRow.addView(sb)
                val bDel = makeBtn("Delete", Color.parseColor("#da373c"), Color.WHITE)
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
            val row = LinearLayout(activity)
            row.orientation = LinearLayout.HORIZONTAL
            val bFree = makeBtn("Free", if (canvasView.cropAspect <= 0f) colAccent else colSurface, Color.WHITE)
            val bSq = makeBtn("1:1", if (Math.abs(canvasView.cropAspect - 1f) < 0.01f) colAccent else colSurface, Color.WHITE)
            val b43 = makeBtn("4:3", if (Math.abs(canvasView.cropAspect - 4f / 3f) < 0.01f) colAccent else colSurface, Color.WHITE)
            val b169 = makeBtn("16:9", if (Math.abs(canvasView.cropAspect - 16f / 9f) < 0.01f) colAccent else colSurface, Color.WHITE)
            val bApply = makeBtn("Apply Crop", Color.parseColor("#23a55a"), Color.WHITE)
            bFree.setOnClickListener { canvasView.chooseCropAspect(0f); showCropPanel() }
            bSq.setOnClickListener { canvasView.chooseCropAspect(1f); showCropPanel() }
            b43.setOnClickListener { canvasView.chooseCropAspect(4f / 3f); showCropPanel() }
            b169.setOnClickListener { canvasView.chooseCropAspect(16f / 9f); showCropPanel() }
            bApply.setOnClickListener {
                canvasView.applyCrop()
                subPanel.visibility = View.GONE
            }
            row.addView(bFree); row.addView(bSq); row.addView(b43); row.addView(b169); row.addView(bApply)
            subPanel.addView(row)
        }

        val btnPan = makeBtn("Zoom", colAccent, Color.WHITE)
        val btnCrop = makeBtn("Crop", colSurface, Color.WHITE)
        val btnRotate = makeBtn("Rotate", colSurface, Color.WHITE)
        val btnFlip = makeBtn("Flip", colSurface, Color.WHITE)
        val btnDraw = makeBtn("Draw", colSurface, Color.WHITE)
        val btnBlur = makeBtn("Blur", colSurface, Color.WHITE)
        val btnText = makeBtn("Text", colSurface, Color.WHITE)
        val btnSticker = makeBtn("Sticker", colSurface, Color.WHITE)
        val btnAdjust = makeBtn("Adjust", colSurface, Color.WHITE)
        modeRow.addView(btnPan); modeRow.addView(btnCrop); modeRow.addView(btnRotate); modeRow.addView(btnFlip)
        modeRow.addView(btnDraw); modeRow.addView(btnBlur); modeRow.addView(btnText); modeRow.addView(btnSticker); modeRow.addView(btnAdjust)

        fun refreshChrome() {
            styleBtn(btnUndo, colSurface, if (canvasView.canUndo()) Color.WHITE else colMutedFg)
            styleBtn(btnRedo, colSurface, if (canvasView.canRedo()) Color.WHITE else colMutedFg)
            if (canvasView.zoomScale > 1.03f) {
                val label = ((Math.round(canvasView.zoomScale * 10f)) / 10f).toString() + "x ↺"
                btnZoomReset.text = label
                btnZoomReset.visibility = View.VISIBLE
            } else {
                btnZoomReset.visibility = View.GONE
            }
            val toolBtns = arrayOf(btnPan, btnCrop, btnDraw, btnBlur, btnText, btnSticker, btnAdjust)
            var bi = 0
            while (bi < toolBtns.size) {
                styleBtn(toolBtns[bi], if (bi == canvasView.activeTool) colAccent else colSurface, Color.WHITE)
                bi++
            }
        }

        canvasView.stateListener = object : CanvasListener {
            override fun onStateChanged() {
                refreshChrome()
                if (canvasView.activeTool == 4) showStampPanel(false)
                else if (canvasView.activeTool == 5) showStampPanel(true)
            }
        }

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
        btnDone.setOnClickListener {
            btnDone.isEnabled = false
            btnDone.text = "Saving..."
            Thread(object : Runnable {
                override fun run() {
                    var fos: FileOutputStream? = null
                    val resultJson = JSONObject()
                    try {
                        val outBmp = canvasView.renderFinalBitmap()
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
        refreshChrome()

        dialog.setOnCancelListener(object : DialogInterface.OnCancelListener {
            override fun onCancel(d: DialogInterface?) {
                finishDialog(settled, dialog, cb, JSONObject().put("status", "cancelled"))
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
        var stateListener: CanvasListener? = null

        private var curBitmap: Bitmap = origBitmap.copy(Bitmap.Config.ARGB_8888, true)
        private var mosaicBmp: Bitmap? = null
        private var softBlurBmp: Bitmap? = null
        private val strokes = ArrayList<Stroke>()
        private val stamps = ArrayList<OverlayStamp>()
        private val undoStack = ArrayList<EditorSnapshot>()
        private val redoStack = ArrayList<EditorSnapshot>()
        private var selectedStampIndex = -1

        private val imgRect = RectF()
        private val cropRect = RectF()
        private var activePath: Path? = null
        private var activeShapeIndex = -1
        private var strokeStartX = 0f
        private var strokeStartY = 0f
        private var strokeJustStarted = false
        private var dragCorner = -1
        private var draggingStampIndex = -1
        private var panX = 0f
        private var panY = 0f
        private var panning = false
        private var lastX = 0f
        private var lastY = 0f
        private var lastTapMs = 0L
        private var lastTapX = 0f
        private var lastTapY = 0f
        private var prevFocusX = 0f
        private var prevFocusY = 0f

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
            mosaicBmp = null
            softBlurBmp = null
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

        fun pushHistory() {
            if (undoStack.size >= 24) undoStack.removeAt(0)
            undoStack.add(EditorSnapshot(
                curBitmap.copy(Bitmap.Config.ARGB_8888, true),
                ArrayList(strokes),
                copyStamps(),
                brightness, contrast, saturation, warmth, vignette
            ))
            redoStack.clear()
            stateListener?.onStateChanged()
        }

        private fun restoreSnapshot(s: EditorSnapshot) {
            curBitmap = s.bitmap.copy(Bitmap.Config.ARGB_8888, true)
            invalidateBlurCaches()
            strokes.clear(); strokes.addAll(s.strokes)
            stamps.clear(); stamps.addAll(s.stamps)
            selectedStampIndex = if (stamps.size > 0) stamps.size - 1 else -1
            brightness = s.brightness; contrast = s.contrast; saturation = s.saturation
            warmth = s.warmth; vignette = s.vignette
            resetCropBox()
            invalidate()
            stateListener?.onStateChanged()
        }

        fun undo() {
            if (undoStack.isEmpty()) return
            redoStack.add(EditorSnapshot(
                curBitmap.copy(Bitmap.Config.ARGB_8888, true),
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
                curBitmap.copy(Bitmap.Config.ARGB_8888, true),
                ArrayList(strokes),
                copyStamps(),
                brightness, contrast, saturation, warmth, vignette
            ))
            val next = redoStack.removeAt(redoStack.size - 1)
            restoreSnapshot(next)
        }

        fun resetAll() {
            pushHistory()
            curBitmap = origBitmap.copy(Bitmap.Config.ARGB_8888, true)
            invalidateBlurCaches()
            strokes.clear(); stamps.clear(); selectedStampIndex = -1
            brightness = 0f; contrast = 1f; saturation = 1f; warmth = 0f; vignette = 0f
            cropAspect = 0f
            resetZoom()
            resetCropBox()
            invalidate()
        }

        fun applyFilterPreset(b: Float, c: Float, s: Float, w: Float, v: Float) {
            pushHistory()
            brightness = b; contrast = c; saturation = s; warmth = w; vignette = v
            invalidate()
        }

        fun rotate90() {
            pushHistory()
            val m = Matrix()
            m.postRotate(90f)
            curBitmap = Bitmap.createBitmap(curBitmap, 0, 0, curBitmap.width, curBitmap.height, m, true)
            invalidateBlurCaches()
            strokes.clear(); stamps.clear(); selectedStampIndex = -1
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
            strokes.clear(); stamps.clear(); selectedStampIndex = -1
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

        fun applyCrop() {
            computeImgRect()
            if (imgRect.width() <= 0f || imgRect.height() <= 0f) return
            val sx = curBitmap.width / imgRect.width()
            val sy = curBitmap.height / imgRect.height()
            val left = Math.max(0, Math.round((cropRect.left - imgRect.left) * sx))
            val top = Math.max(0, Math.round((cropRect.top - imgRect.top) * sy))
            val w = Math.max(16, Math.min(curBitmap.width - left, Math.round(cropRect.width() * sx)))
            val h = Math.max(16, Math.min(curBitmap.height - top, Math.round(cropRect.height() * sy)))
            pushHistory()
            curBitmap = Bitmap.createBitmap(curBitmap, left, top, w, h)
            invalidateBlurCaches()
            strokes.clear(); stamps.clear(); selectedStampIndex = -1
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
                    val shader = BitmapShader(bBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                    val sm = Matrix()
                    sm.postScale(target.width() / bBmp.width.toFloat(), target.height() / bBmp.height.toFloat())
                    sm.postTranslate(target.left, target.top)
                    shader.setLocalMatrix(sm)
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
                    val mapped = Path()
                    val m = Matrix()
                    m.postScale(target.width(), target.height())
                    m.postTranslate(target.left, target.top)
                    st.path.transform(m, mapped)
                    canvas.drawPath(mapped, strokePaint)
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
                val tw = textPaint.measureText(ts.text)
                if (!ts.isSticker && ts.style == TEXT_STYLE_BOX) {
                    val padX = 20f * renderScale
                    val padY = 14f * renderScale
                    val box = RectF(cx - tw / 2f - padX, cy - fontSize * 0.88f - padY, cx + tw / 2f + padX, cy + fontSize * 0.24f + padY)
                    canvas.drawRoundRect(box, 16f * renderScale, 16f * renderScale, boxPaint)
                } else if (!ts.isSticker && ts.style == TEXT_STYLE_OUTLINE) {
                    textOutlinePaint.textSize = fontSize
                    textOutlinePaint.color = if (ts.color == Color.BLACK) Color.WHITE else Color.BLACK
                    textOutlinePaint.strokeWidth = Math.max(4f, fontSize * 0.14f)
                    canvas.drawText(ts.text, cx, cy, textOutlinePaint)
                }
                if (ts.style == TEXT_STYLE_CLEAN && !ts.isSticker) textPaint.setShadowLayer(6f * renderScale, 0f, 2f * renderScale, Color.BLACK)
                else textPaint.clearShadowLayer()
                canvas.drawText(ts.text, cx, cy, textPaint)
                if (showSelection && ti == selectedStampIndex) {
                    val selPad = 18f * renderScale
                    val selBox = RectF(cx - tw / 2f - selPad, cy - fontSize * 0.92f - selPad, cx + tw / 2f + selPad, cy + fontSize * 0.26f + selPad)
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
            bmpPaint.colorFilter = ColorMatrixColorFilter(buildColorMatrix())
            canvas.drawBitmap(curBitmap, null, imgRect, bmpPaint)
            drawOverlays(canvas, imgRect, 1f, mode == MODE_TEXT || mode == MODE_STICKER)
            if (mode == MODE_CROP) {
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
                val arm = Math.min(34f, Math.min(cropRect.width(), cropRect.height()) * 0.25f)
                canvas.drawLine(cropRect.left, cropRect.top, cropRect.left + arm, cropRect.top, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.top, cropRect.left, cropRect.top + arm, cropHandlePaint)
                canvas.drawLine(cropRect.right - arm, cropRect.top, cropRect.right, cropRect.top, cropHandlePaint)
                canvas.drawLine(cropRect.right, cropRect.top, cropRect.right, cropRect.top + arm, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.bottom - arm, cropRect.left, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.left, cropRect.bottom, cropRect.left + arm, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.right - arm, cropRect.bottom, cropRect.right, cropRect.bottom, cropHandlePaint)
                canvas.drawLine(cropRect.right, cropRect.bottom - arm, cropRect.right, cropRect.bottom, cropHandlePaint)
            }
            canvas.restore()
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            computeImgRect()
            if (imgRect.width() <= 0f || imgRect.height() <= 0f) return false
            scaleDetector.onTouchEvent(event)
            val action = event.actionMasked
            if (event.pointerCount >= 2 || scaleDetector.isInProgress) {
                if (strokeJustStarted && strokes.size > 0) {
                    strokes.removeAt(strokes.size - 1)
                    if (undoStack.size > 0) undoStack.removeAt(undoStack.size - 1)
                    strokeJustStarted = false
                    activePath = null
                    activeShapeIndex = -1
                    invalidate()
                }
                return true
            }
            val x = event.x
            val y = event.y
            val nx = toImageNormX(x)
            val ny = toImageNormY(y)

            if (mode == MODE_NONE) {
                if (action == MotionEvent.ACTION_DOWN) {
                    val now = SystemClock.uptimeMillis()
                    if (now - lastTapMs < 280L && Math.abs(x - lastTapX) < 56f && Math.abs(y - lastTapY) < 56f) {
                        if (zoomScale > 1.02f) resetZoom() else zoomScale = 2.2f
                        clampPan()
                        invalidate()
                        stateListener?.onStateChanged()
                        lastTapMs = 0L
                        return true
                    }
                    lastTapMs = now; lastTapX = x; lastTapY = y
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
                    strokeJustStarted = true
                    strokeStartX = nx; strokeStartY = ny
                    if (isShape) {
                        activePath = null
                        strokes.add(Stroke(null, drawColor, strokeWidth, kind, nx, ny, nx, ny))
                        activeShapeIndex = strokes.size - 1
                    } else {
                        val p = Path()
                        p.moveTo(nx, ny)
                        activePath = p
                        activeShapeIndex = -1
                        strokes.add(Stroke(p, drawColor, strokeWidth, kind, nx, ny, nx, ny))
                    }
                    invalidate()
                    return true
                } else if (action == MotionEvent.ACTION_MOVE) {
                    strokeJustStarted = false
                    if (isShape && activeShapeIndex >= 0 && activeShapeIndex < strokes.size) {
                        strokes[activeShapeIndex] = Stroke(null, drawColor, strokeWidth, kind, strokeStartX, strokeStartY, nx, ny)
                        invalidate()
                        return true
                    }
                    val path = activePath
                    if (path != null) {
                        path.lineTo(nx, ny)
                        invalidate()
                        return true
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    activePath = null
                    activeShapeIndex = -1
                    strokeJustStarted = false
                    return true
                }
            } else if (mode == MODE_TEXT || mode == MODE_STICKER) {
                if (action == MotionEvent.ACTION_DOWN) {
                    val hit = findHitStamp(nx, ny)
                    if (hit >= 0) {
                        pushHistory()
                        selectedStampIndex = hit
                        draggingStampIndex = hit
                        invalidate()
                        stateListener?.onStateChanged()
                    }
                    return true
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (draggingStampIndex >= 0 && draggingStampIndex < stamps.size) {
                        val st = stamps[draggingStampIndex]
                        st.xRatio = nx
                        st.yRatio = ny
                        invalidate()
                        return true
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    draggingStampIndex = -1
                    return true
                }
            } else if (mode == MODE_CROP) {
                if (action == MotionEvent.ACTION_DOWN) {
                    lastX = x; lastY = y
                    val pad = 54f
                    dragCorner = if (Math.abs(x - cropRect.left) < pad && Math.abs(y - cropRect.top) < pad) 0
                    else if (Math.abs(x - cropRect.right) < pad && Math.abs(y - cropRect.top) < pad) 1
                    else if (Math.abs(x - cropRect.left) < pad && Math.abs(y - cropRect.bottom) < pad) 2
                    else if (Math.abs(x - cropRect.right) < pad && Math.abs(y - cropRect.bottom) < pad) 3
                    else 4
                    return true
                } else if (action == MotionEvent.ACTION_MOVE) {
                    val dx = x - lastX; val dy = y - lastY
                    lastX = x; lastY = y
                    val minS = 64f
                    if (dragCorner == 0) {
                        cropRect.left = Math.max(imgRect.left, Math.min(cropRect.right - minS, cropRect.left + dx))
                        cropRect.top = Math.max(imgRect.top, Math.min(cropRect.bottom - minS, cropRect.top + dy))
                        if (cropAspect > 0f) {
                            val h = Math.min(cropRect.bottom - imgRect.top, cropRect.width() / cropAspect)
                            cropRect.top = cropRect.bottom - Math.max(minS, h)
                            cropRect.left = Math.max(imgRect.left, cropRect.right - cropRect.height() * cropAspect)
                        }
                    } else if (dragCorner == 1) {
                        cropRect.right = Math.min(imgRect.right, Math.max(cropRect.left + minS, cropRect.right + dx))
                        cropRect.top = Math.max(imgRect.top, Math.min(cropRect.bottom - minS, cropRect.top + dy))
                        if (cropAspect > 0f) {
                            val h = Math.min(cropRect.bottom - imgRect.top, cropRect.width() / cropAspect)
                            cropRect.top = cropRect.bottom - Math.max(minS, h)
                            cropRect.right = Math.min(imgRect.right, cropRect.left + cropRect.height() * cropAspect)
                        }
                    } else if (dragCorner == 2) {
                        cropRect.left = Math.max(imgRect.left, Math.min(cropRect.right - minS, cropRect.left + dx))
                        cropRect.bottom = Math.min(imgRect.bottom, Math.max(cropRect.top + minS, cropRect.bottom + dy))
                        if (cropAspect > 0f) {
                            val h = Math.min(imgRect.bottom - cropRect.top, cropRect.width() / cropAspect)
                            cropRect.bottom = cropRect.top + Math.max(minS, h)
                            cropRect.left = Math.max(imgRect.left, cropRect.right - cropRect.height() * cropAspect)
                        }
                    } else if (dragCorner == 3) {
                        cropRect.right = Math.min(imgRect.right, Math.max(cropRect.left + minS, cropRect.right + dx))
                        cropRect.bottom = Math.min(imgRect.bottom, Math.max(cropRect.top + minS, cropRect.bottom + dy))
                        if (cropAspect > 0f) {
                            val h = Math.min(imgRect.bottom - cropRect.top, cropRect.width() / cropAspect)
                            cropRect.bottom = cropRect.top + Math.max(minS, h)
                            cropRect.right = Math.min(imgRect.right, cropRect.left + cropRect.height() * cropAspect)
                        }
                    } else if (dragCorner == 4) {
                        val shiftX = Math.max(imgRect.left - cropRect.left, Math.min(imgRect.right - cropRect.right, dx))
                        val shiftY = Math.max(imgRect.top - cropRect.top, Math.min(imgRect.bottom - cropRect.bottom, dy))
                        cropRect.offset(shiftX, shiftY)
                    }
                    invalidate()
                    return true
                }
            }
            return super.onTouchEvent(event)
        }

        fun renderFinalBitmap(): Bitmap {
            val out = Bitmap.createBitmap(curBitmap.width, curBitmap.height, Bitmap.Config.ARGB_8888)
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
