package io.github.kvmy666.gboardplus.extension.clipimg

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.vault.ClipboardDatabase
import java.io.File

/**
 * Reusable image row for the vault. **Not wired here** — the vault rows call
 * [build] when they start rendering image entries.
 *
 * Shape: a horizontal `LinearLayout` with a 48dp thumbnail and a one-line
 * [ClipboardImagePolicy.rowLabel] caption. The thumbnail is decoded from `thumbPath` on the
 * image worker and posted back to the view; a neutral placeholder is visible until then.
 *
 * Tap commits the image through [ClipImageFeature.paste]. Long-press and the options anchor
 * are deliberately left to the vault (it owns pin/favorite/delete); this factory returns a
 * plain row and adds no option child. A null return means the entry is not an image or the
 * row could not be built; the caller should skip it.
 */
object ImageRowView {

    private const val THUMB_DP = 48f
    private const val PLACEHOLDER_COLOR = 0xFFE6E6E6.toInt()

    @JvmStatic
    fun build(
        context: Context,
        entry: ClipboardDatabase.Entry,
        service: InputMethodService,
        onChanged: () -> Unit
    ): View? {
        return try {
            if (!entry.isImage) return null
            val density = context.resources.displayMetrics.density
            val thumbPx = (THUMB_DP * density).toInt()
            val pad = (6f * density).toInt()

            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(pad, pad, pad, pad)
            }

            val thumb = ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(PLACEHOLDER_COLOR)
                layoutParams = LinearLayout.LayoutParams(thumbPx, thumbPx)
            }

            val caption = TextView(context).apply {
                text = ClipboardImagePolicy.rowLabel(
                    entry.imgW, entry.imgH, entry.imgBytes, entry.isAnimated, entry.isScreenshot
                )
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(Color.DKGRAY)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { marginStart = pad }
            }

            row.addView(thumb)
            row.addView(caption)

            loadThumbnail(entry.thumbPath, thumb)

            row.setOnClickListener {
                // Paste copies the small WebP and commits it; run it off the UI thread and
                // report completion back on it.
                ClipImageFeature.submitImage(Runnable {
                    val ok = ClipImageFeature.paste(service, entry)
                    if (ok) {
                        row.post { try { onChanged() } catch (_: Throwable) {} }
                    }
                })
            }
            row
        } catch (t: Throwable) {
            GbpLog.once("clipimg:row", "image row build failed ${t.javaClass.simpleName}")
            null
        }
    }

    private fun loadThumbnail(path: String?, view: ImageView) {
        if (path.isNullOrEmpty()) return
        ClipImageFeature.submitImage(Runnable {
            val bitmap = try {
                if (File(path).isFile) BitmapFactory.decodeFile(path) else null
            } catch (t: Throwable) {
                GbpLog.once("clipimg:row:thumb", "thumb decode failed ${t.javaClass.simpleName}")
                null
            }
            if (bitmap != null) {
                view.post {
                    try { view.setImageBitmap(bitmap) } catch (t: Throwable) {
                        GbpLog.once("clipimg:row:attach", "thumb attach failed ${t.javaClass.simpleName}")
                    }
                }
            }
        })
    }
}
