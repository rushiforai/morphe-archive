/* Live, bounded video-edge extension inside the original bottom-tabs component. */
package app.morphe.extension.tiktok.glass

import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.SurfaceHolder
import android.view.Surface
import android.view.TextureView
import android.view.View
import java.lang.ref.WeakReference

/** Replays only the player's texture, never the controls, into a mirrored lower edge.
 * TextureView stays on the GPU. SurfaceView uses one bounded 192px strip in flight;
 * GPU RenderEffect supplies the blur. If regional copy fails, retry a bounded
 * 192x384 thumbnail and crop its edge; never read a full-resolution video frame.
 */
class NativeGlassVideoBackdrop(private val changed: Runnable) {
    private val raw = RenderNode("MorpheLiveVideoEdge")
    private val softened = RenderNode("MorpheSoftVideoEdge")
    private val blurred = RenderNode("MorpheBlurredVideoEdge")
    private var source = WeakReference<View>(null)
    private val visible = Rect()
    private val sourceAt = IntArray(2)
    private val barAt = IntArray(2)
    private val image = Paint(Paint.FILTER_BITMAP_FLAG)
    private val mask = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
    private val shade = Paint()
    private val handler = Handler(Looper.getMainLooper())
    private var generation = 0
    private var pending = false
    private var pendingAt = 0L
    private var wholeSurface = false
    private var failures = 0
    private var copyDelay = 50L
    private var lastStatus = ""
    private var copiedSurface = WeakReference<Surface>(null)
    private var surfaceHolder: SurfaceHolder? = null
    private val surfaceEvents = object : SurfaceHolder.Callback {
        override fun surfaceCreated(holder: SurfaceHolder) = resetSurface()
        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = resetSurface()
        override fun surfaceDestroyed(holder: SurfaceHolder) = resetSurface()
    }
    private var enabled = false
    private var active = false
    private var width = 0
    private var height = 0
    private var textureStamp = Long.MIN_VALUE
    private var surfaceAt = Long.MIN_VALUE
    private var started = 0L
    private var sampled: Bitmap? = null
    private var edgeBottom = -1
    private var edgeMirrored = true
    private var textureIdentity = WeakReference<SurfaceTexture>(null)
    private val replay = ReplayTransform()
    private val lastReplay = Matrix()

    fun wantsFrames(): Boolean = enabled && source.get()?.isShown == true && (active || pending)
    fun animating(): Boolean = active && SystemClock.uptimeMillis() - started < 180L

    fun update(bar: View, player: View?, useVideo: Boolean): Boolean {
        if (!useVideo) {
            if (!enabled) return false
            close()
            return true
        }
        enabled = true
        if (source.get() !== player) {
            generation++; pending = false; active = false
            sampled = null; textureStamp = Long.MIN_VALUE; surfaceAt = Long.MIN_VALUE
            failures = 0; copyDelay = 50L
            surfaceHolder?.removeCallback(surfaceEvents)
            surfaceHolder = (player as? SurfaceView)?.holder
            surfaceHolder?.addCallback(surfaceEvents)
            copiedSurface.clear()
            source = WeakReference(player)
            status("source=${player?.javaClass?.name ?: "none"}")
        }
        if (player == null || !eligibleEdge(bar, player, visible, barAt)) {
            val wasActive = active
            active = false
            return wasActive
        }
        if (bar.width <= 0 || bar.height <= 0 || player.width <= 0 || player.height <= 0) return false
        player.getLocationOnScreen(sourceAt)
        bar.getLocationOnScreen(barAt)
        val mirrored = visible.bottom < barAt[1] + bar.height
        val bottom = ((if (mirrored) visible.bottom else barAt[1] + bar.height) - sourceAt[1]).coerceIn(1, player.height)
        val resized = width != bar.width || height != bar.height
        if (resized) {
            width = bar.width; height = bar.height
            raw.setPosition(0, 0, width, height); blurred.setPosition(0, 0, width, height)
            softened.setPosition(0, 0, width, height)
            val radius = 16f * bar.resources.displayMetrics.density
            softened.setRenderEffect(RenderEffect.createBlurEffect(radius * 0.55f, radius * 0.55f, Shader.TileMode.CLAMP))
            blurred.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP))
            mask.shader = LinearGradient(0f, 0f, 0f, height * 0.65f,
                intArrayOf(0x55FFFFFF, 0x88FFFFFF.toInt(), Color.WHITE),
                floatArrayOf(0f, 0.4f, 1f), Shader.TileMode.CLAMP)
            shade.shader = LinearGradient(0f, 0f, 0f, height.toFloat(),
                0x11000000, 0x55000000, Shader.TileMode.CLAMP)
        }
        if (player is TextureView) {
            val texture = player.surfaceTexture ?: return false
            if (!player.isAvailable) return false
            // Some native TextureView paths keep reporting timestamp=0. Availability,
            // not a positive timestamp, determines whether a texture can be replayed.
            val stamp = texture.timestamp
            val transform = replay.update(bar, player, visible.bottom, mirrored) ?: return false
            if (active && !resized && stamp > 0L && textureIdentity.get() === texture
                && textureStamp == stamp && edgeBottom == bottom && edgeMirrored == mirrored
                && lastReplay == transform) return false
            val canvas = raw.beginRecording(width, height)
            try {
                // Preserve the native crop/translation. Fitting the entire wider
                // player into the bar compressed the reflected edge at the seam.
                canvas.concat(transform)
                player.draw(canvas)
            } finally { raw.endRecording() }
            lastReplay.set(transform)
            textureIdentity = WeakReference(texture)
            textureStamp = stamp; edgeBottom = bottom; edgeMirrored = mirrored
            finishRecording()
            return true
        }
        if (player is SurfaceView) {
            val surface = decoderSurface(player)
            if (surface == null || !surface.isValid) { status("surface-not-ready"); return resized }
            if (copiedSurface.get() !== surface) {
                resetSurface(); copiedSurface = WeakReference(surface)
            }
            val now = SystemClock.uptimeMillis()
            if (pending && now - pendingAt >= 1000L) {
                generation++; pending = false
                wholeSurface = true
                status("surface-copy-timeout; retry-thumbnail")
            }
            if (pending || surfaceAt != Long.MIN_VALUE && now - surfaceAt < copyDelay) return false
            val buffer = player.holder.surfaceFrame
            val displayHeight = (height.toFloat() * player.width / width).toInt().coerceAtLeast(1)
            val strip = bufferStrip(buffer, player.height, bottom, displayHeight)
            if (strip == null) wholeSurface = true
            val fullCopy = wholeSurface
            val bitmapHeight = if (fullCopy) (192L * player.height / player.width).toInt().coerceIn(1, 384)
                else (192L * strip!!.height() / strip.width()).toInt().coerceIn(1, 96)
            val bitmap = Bitmap.createBitmap(192, bitmapHeight, Bitmap.Config.ARGB_8888)
            val bitmapStrip = if (fullCopy) bufferStrip(Rect(0, 0, 192, bitmapHeight), player.height, bottom, displayHeight) else null
            val ticket = generation
            val requestWidth = width; val requestHeight = height
            pending = true; pendingAt = now; surfaceAt = now
            try {
                // SimKit can hand its decoder a different Surface than SurfaceView's
                // holder. Copy that actual producer surface when it is available.
                val finished = PixelCopy.OnPixelCopyFinishedListener { result ->
                    if (ticket == generation) pending = false
                    if (result == PixelCopy.SUCCESS && enabled && ticket == generation && source.get() === player
                        && copiedSurface.get() === surface
                        && width == requestWidth && height == requestHeight
                        && eligibleEdge(bar, player, visible, barAt)) {
                        sampled = bitmap
                        failures = 0; copyDelay = 50L
                        val canvas = raw.beginRecording(width, height)
                        try {
                            if (mirrored) { canvas.translate(0f, height.toFloat()); canvas.scale(1f, -1f) }
                            canvas.drawBitmap(bitmap, bitmapStrip, Rect(0, 0, width, height), image)
                        } finally { raw.endRecording() }
                        finishRecording()
                        status("live=surface; thumbnail=$fullCopy; decoder=${surface !== player.holder.surface}; buffer=$buffer; strip=$strip")
                        changed.run()
                    } else {
                        bitmap.recycle()
                        if (enabled && ticket == generation) {
                            // SOURCE_NO_DATA has no queued buffer regardless of crop.
                            // Back off instead of allocating/copying thumbnails at 20Hz.
                            if (result != PixelCopy.ERROR_SOURCE_NO_DATA) wholeSurface = true
                            failures++
                            copyDelay = if (failures < 3) 100L else if (failures < 6) 250L else 1000L
                            status("surface-copy-result=$result; thumbnail=$fullCopy; buffer=$buffer; strip=$strip")
                        }
                    }
                }
                if (fullCopy) PixelCopy.request(surface, bitmap, finished, handler)
                else PixelCopy.request(surface, strip!!, bitmap, finished, handler)
            } catch (_: IllegalArgumentException) {
                pending = false; wholeSurface = true; bitmap.recycle()
                status("surface-copy-unavailable; thumbnail=$fullCopy; buffer=$buffer; strip=$strip")
            }
        }
        return resized
    }

    private fun resetSurface() {
        generation++; pending = false; active = false
        surfaceAt = Long.MIN_VALUE; wholeSurface = false
        failures = 0; copyDelay = 50L
        changed.run()
    }

    private fun status(message: String) {
        if (message == lastStatus) return
        lastStatus = message
        android.util.Log.i("morphe: NativeGlassLive", message)
    }

    private fun finishRecording() {
        val softCanvas = softened.beginRecording(width, height)
        try { softCanvas.drawRenderNode(raw) } finally { softened.endRecording() }
        val canvas = blurred.beginRecording(width, height)
        try { canvas.drawRenderNode(raw) } finally { blurred.endRecording() }
        if (!active) started = SystemClock.uptimeMillis()
        active = true
    }

    fun draw(canvas: Canvas) {
        if (!active || !canvas.isHardwareAccelerated || !raw.hasDisplayList()) return
        val alpha = ((SystemClock.uptimeMillis() - started) * 255L / 180L).coerceIn(0L, 255L).toInt()
        val save = canvas.saveLayerAlpha(0f, 0f, width.toFloat(), height.toFloat(), alpha)
        canvas.drawRenderNode(softened)
        val overlay = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        canvas.drawRenderNode(blurred)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), mask)
        canvas.restoreToCount(overlay)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), shade)
        canvas.restoreToCount(save)
    }

    fun close() {
        generation++; pending = false; enabled = false; active = false
        surfaceHolder?.removeCallback(surfaceEvents); surfaceHolder = null; copiedSurface.clear()
        source.clear(); textureIdentity.clear(); sampled = null; textureStamp = Long.MIN_VALUE; surfaceAt = Long.MIN_VALUE
        raw.discardDisplayList(); softened.discardDisplayList(); blurred.discardDisplayList()
    }

    /** Reusable matrices: map the native picture into bar coordinates, preserving
     * its crop and parent transforms, then reflect only its actual visible edge.
     */
    class ReplayTransform {
        private val playerGlobal = Matrix()
        private val barGlobal = Matrix()
        private val inverse = Matrix()
        private val relative = Matrix()
        private val reflection = Matrix()
        private val result = Matrix()
        private val at = IntArray(2)
        fun update(bar: View, player: View, bottomOnScreen: Int, mirrored: Boolean): Matrix? {
            playerGlobal.reset(); player.transformMatrixToGlobal(playerGlobal)
            barGlobal.reset(); bar.transformMatrixToGlobal(barGlobal)
            if (!barGlobal.invert(inverse)) return null
            relative.setConcat(inverse, playerGlobal)
            if (mirrored) {
                bar.getLocationOnScreen(at)
                reflection.setScale(1f, -1f)
                reflection.postTranslate(0f, (bottomOnScreen - at[1]).toFloat())
                result.setConcat(reflection, relative)
            } else result.set(relative)
            return result
        }
    }

    companion object {
        private val relatedGetters = java.util.WeakHashMap<Class<*>, java.lang.reflect.Method?>()
        private val surfaceGetters = java.util.WeakHashMap<Class<*>, java.lang.reflect.Method?>()

        /** Prefer the public SimKit holder's decoder surface over the display holder.
         * Legacy/native SurfaceView implementations still use the ordinary holder.
         */
        @JvmStatic fun decoderSurface(player: SurfaceView): Surface? {
            try {
                val type = player.javaClass
                if (!relatedGetters.containsKey(type)) relatedGetters[type] =
                    try { type.getMethod("getRelatedSurfaceHolder") } catch (_: NoSuchMethodException) { null }
                val holder = relatedGetters[type]?.invoke(player)
                if (holder != null) {
                    val holderType = holder.javaClass
                    if (!surfaceGetters.containsKey(holderType)) surfaceGetters[holderType] =
                        try { holderType.getMethod("getSurface") } catch (_: NoSuchMethodException) { null }
                    val surface = surfaceGetters[holderType]?.invoke(holder) as? Surface
                    if (surface?.isValid == true) return surface
                }
            } catch (_: ReflectiveOperationException) { } catch (_: RuntimeException) { }
            return player.holder.surface
        }
        /** Live glass is independent of the saved status-bar fill/shift mode. */
        @JvmStatic fun eligibleEdge(bar: View, player: View, visible: Rect): Boolean {
            return eligibleEdge(bar, player, visible, IntArray(2))
        }
        private fun eligibleEdge(bar: View, player: View, visible: Rect, at: IntArray): Boolean {
            if (!player.isShown || player.rootView !== bar.rootView || !player.getGlobalVisibleRect(visible)) return false
            bar.getLocationOnScreen(at)
            val tolerance = (8 * bar.resources.displayMetrics.density).toInt()
            return visible.top < at[1] && visible.bottom >= at[1] - tolerance
                && visible.right > at[0] && visible.left < at[0] + bar.width
        }
        /** Surface buffer pixels differ from the cropped/measured SurfaceView bounds. */
        @JvmStatic fun bufferStrip(buffer: Rect, viewHeight: Int, visibleBottom: Int, displayHeight: Int): Rect? {
            if (buffer.isEmpty || viewHeight <= 0 || visibleBottom <= 0 || displayHeight <= 0) return null
            val bottom = (buffer.top + visibleBottom.toLong() * buffer.height() / viewHeight)
                .coerceIn((buffer.top + 1).toLong(), buffer.bottom.toLong()).toInt()
            val height = (displayHeight.toLong() * buffer.height() / viewHeight).coerceAtLeast(1L).toInt()
            return Rect(buffer.left, (bottom - height).coerceAtLeast(buffer.top), buffer.right, bottom)
        }
    }
}
