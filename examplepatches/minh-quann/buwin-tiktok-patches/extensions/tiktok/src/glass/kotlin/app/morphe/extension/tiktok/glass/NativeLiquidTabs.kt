/* Native component bridge. Original Kyant/MEBIECO effects and gesture bodies. */
package app.morphe.extension.tiktok.glass

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.graphics.RenderNode
import android.view.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.*
import androidx.savedstate.*
import app.morphe.extension.tiktok.glass.resources.GlassResourceTable
import app.morphe.extension.tiktok.glass.mebieco.components.LiquidBottomTab
import app.morphe.extension.tiktok.glass.mebieco.components.LiquidBottomTabs
import app.morphe.extension.tiktok.interaction.NativeVideoAmbient
import app.morphe.extension.tiktok.settings.Settings
import app.morphe.extension.tiktok.feed.NativeGlassTouchDispatcher
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import java.lang.ref.WeakReference
import java.util.WeakHashMap

internal object NativeLiquidTabs {
    fun nativeChildCount(bar: ViewGroup, count: Int): Int =
        if (count > 0 && bar.getChildAt(count - 1) is MirrorView) count - 1 else count
    private val hosts = WeakHashMap<View, Host>()
    private val queued = WeakHashMap<View, Any>()
    private val fadeLevels = WeakHashMap<View, Float>()
    fun prepare(bar: View, chin: Int, capture: Boolean) {
        if (bar !is ViewGroup) return
        hosts[bar]?.let { it.update(capture, chin); it.sync(); return }
        if (queued.containsKey(bar)) return
        val token = Any(); queued[bar] = token
        bar.post {
            if (queued[bar] !== token) return@post
            queued.remove(bar)
            if (bar.isAttachedToWindow && hosts[bar] == null) {
                try { hosts[bar] = Host(bar, chin, capture) }
                catch (e: RuntimeException) { android.util.Log.e("morphe: NativeGlass", "Original Kyant tabs could not attach", e) }
            }
        }
    }
    fun canShareScene(bar: View): Boolean = hosts[bar]?.canShareScene() == true
    fun sceneChanged(bar: View) { hosts[bar]?.sceneChanged() }
    fun layout(bar: View) { hosts[bar]?.layout() }
    fun consumeTouch(bar: View, event: MotionEvent): Boolean = hosts[bar]?.ownedTouch(event, null) == true
    fun dispatchFromMask(mask: View, event: MotionEvent): Boolean {
        val bar = app.morphe.extension.tiktok.feed.NativeBottomBar.tabs(mask) ?: return false
        if (bar.parent !== mask) return false
        return hosts[bar]?.ownedTouch(event, mask) == true
    }
    fun touch(bar: View, event: MotionEvent) { hosts[bar]?.touch(event) }
    fun fade(bar: View, percent: Int): Boolean {
        val alpha = percent.coerceIn(0, 100) / 100f
        fadeLevels[bar] = alpha
        val host = hosts[bar] ?: return false
        host.foregroundAlpha = alpha
        host.sync()
        return true
    }
    fun release(bar: View) { queued.remove(bar); fadeLevels.remove(bar); hosts.remove(bar)?.close(); NativeVideoAmbient.release(bar); NativeGlassScene.release(bar) }

    private class ScopedResources(private val original: Resources) : Resources(original.assets, original.displayMetrics, original.configuration) {
        override fun getText(id: Int): CharSequence = GlassResourceTable.text(id) ?: original.getText(id)
        override fun getText(id: Int, def: CharSequence?): CharSequence = GlassResourceTable.text(id) ?: original.getText(id, def)
    }
    private class GlassContext(base: Context) : ContextWrapper(base) {
        private val scoped = ScopedResources(base.resources)
        override fun getResources(): Resources = scoped
    }
    private class Owner : SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val controller = SavedStateRegistryController.create(this)
        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry
        init { controller.performAttach(); controller.performRestore(null); registry.currentState = Lifecycle.State.RESUMED }
        fun close() { registry.currentState = Lifecycle.State.DESTROYED }
    }
    /** Native tab actions/accessibility stay intact; Compose owns gestures in its capsule. */
    private class MirrorView(context: Context) : AbstractComposeView(context) {
        private var contentBlock by mutableStateOf<(@Composable () -> Unit)?>(null)
        @Composable override fun Content() { contentBlock?.invoke() }
        fun setContent(block: @Composable () -> Unit) { contentBlock = block }
        var mirror = false
        override fun dispatchTouchEvent(event: MotionEvent): Boolean = if (mirror) super.dispatchTouchEvent(event) else false
    }
    private class Host(bar: ViewGroup, var chin: Int, private var capture: Boolean) : ViewTreeObserver.OnPreDrawListener, NativeGlassTouchDispatcher.Receiver {
        private val barRef = WeakReference(bar)
        private val tabs = (0 until bar.childCount).map { bar.getChildAt(it) }
        private val original = tabs.map { it.alpha to it.importantForAccessibility }
        private val originalClipChildren = bar.clipChildren
        private val originalClipPadding = bar.clipToPadding
        private val owner = Owner()
        private val compose = MirrorView(GlassContext(bar.context))
        private val scope = CoroutineScope(AndroidUiDispatcher.Main + SupervisorJob())
        private val recomposer = Recomposer(scope.coroutineContext)
        private var selected by mutableIntStateOf(0)
        var foregroundAlpha by mutableFloatStateOf(fadeLevels[bar] ?: 1f)
        private var shifts by mutableStateOf<List<Offset>>(emptyList())
        private var icons by mutableStateOf<List<Bitmap>>(emptyList())
        private var invertedCreate by mutableStateOf<Bitmap?>(null)
        private var activeIcons by mutableStateOf<List<Bitmap?>>(emptyList())
        private var inactiveIcons by mutableStateOf<List<Bitmap?>>(emptyList())
        private data class Artwork(val drawable: android.graphics.drawable.Drawable?, val state: Int,
            val width: Int, val height: Int)
        private val artwork = arrayOfNulls<Artwork>(tabs.size)
        private var frame: Bitmap? = null
        private val backdropNode = RenderNode("MorpheLiquidTabsBackdrop")
        private var backdropVersion by mutableIntStateOf(0)
        private var ambientVersion = Long.MIN_VALUE
        private var liveVideoEnabled = false
        private var nextSampleAt = 0L
        private val liveBackdrop = NativeGlassVideoBackdrop(Runnable { wake() })
        private var darkPage by mutableStateOf(capture)
        private var backdropDirty = true
        private var themeDirty = true
        private var sceneProbeDirty = true
        private var sceneProbeTab = -1
        private var surfaceInScene = WeakReference<View>(null)
        private val themeCanvas = Canvas()
        private var frameScheduled = false
        private var scheduled = false
        private var lastWakeup = SystemClock.uptimeMillis()
        private var lastTextureTimestamp = Long.MIN_VALUE
        private var lastSurfaceCopy = Long.MIN_VALUE
        private var ambientAttempted = false
        private var ambientTries = 0
        private var ambientRetryAt = 0L
        private var liveTexture = false
        private val sourceBounds = Rect()
        private val surfaceBounds = Rect()
        private var textureRef = WeakReference<android.graphics.SurfaceTexture>(null)
        private val viewport = Rect()
        private val at = IntArray(2)
        private val barAt = IntArray(2)
        private var video: WeakReference<View> = WeakReference(null)
        private var pending = false
        private var closed = false
        private var mirroredEvent = false
        private var ownsTouch = false
        private val inverseTouch = android.graphics.Matrix()
        private val touchWindowAt = IntArray(2)
        private val touchVisible = Rect()
        private var dragGesture = false
        private var downX = 0f
        private var downY = 0f
        private val handler = Handler(Looper.getMainLooper())
        private val scrollListener = ViewTreeObserver.OnScrollChangedListener {
            // Keep a valid source during ordinary scrolls; snapshot validates its visible
            // bounds. Do not rescan the entire Activity on every scroll notification.
            wake()
        }
        private val layoutListener = ViewTreeObserver.OnGlobalLayoutListener { themeDirty = true; sceneProbeDirty = true; wake() }
        private val captureFrame = object : Runnable {
            override fun run() {
                scheduled = false; frameScheduled = false
                val root = barRef.get() ?: return
                if (closed || !root.isAttachedToWindow || !root.isShown || root.windowVisibility != View.VISIBLE) return
                val now = SystemClock.uptimeMillis()
                val useVideo = capture && Settings.GLASS_LIVE_VIDEO_BACKGROUND.get()
                val modeChanged = liveVideoEnabled != useVideo
                if (modeChanged) {
                    liveVideoEnabled = useVideo; backdropDirty = true
                    android.util.Log.i("morphe: NativeGlassLive", "enabled=$useVideo; home=$capture")
                }
                if (modeChanged || now >= nextSampleAt) {
                    if (capture && !pending) snapshot(root)
                    if (liveBackdrop.update(root, video.get(), useVideo)) backdropDirty = true
                    nextSampleAt = now + if (video.get() is TextureView) 32L else 50L
                }
                if (liveBackdrop.animating()) backdropDirty = true
                val ambient = NativeVideoAmbient.version(root)
                if (capture && (ambientVersion != ambient || NativeVideoAmbient.needsFrame(root))) backdropDirty = true
                ambientVersion = ambient
                if (backdropDirty) recordBackdrop(root)
                if (capture || (!NativeGlassScene.available(root) && SystemClock.uptimeMillis() - lastWakeup < 350L)) schedule()
            }
        }
        private fun schedule() {
            if (scheduled || closed) return
            scheduled = true
            if (liveBackdrop.animating() || barRef.get()?.let { NativeVideoAmbient.needsFrame(it) } == true) {
                frameScheduled = true
                compose.postOnAnimation(captureFrame)
            } else handler.postDelayed(captureFrame,
                if (capture) (nextSampleAt - SystemClock.uptimeMillis()).coerceAtLeast(1L) else 100L)
        }
        fun canShareScene(): Boolean {
            val bar = barRef.get() ?: return false
            val index = tabs.indexOfFirst { it.isSelected }
            val old = surfaceInScene.get()
            if (old != null && (!old.isAttachedToWindow || !old.isShown || !old.getGlobalVisibleRect(viewport))) sceneProbeDirty = true
            if (sceneProbeDirty || sceneProbeTab != index) {
                sceneProbeDirty = false; sceneProbeTab = index; surfaceInScene.clear()
                val queue = java.util.ArrayDeque<View>()
                queue.add((bar.parent as? View) ?: bar.rootView)
                var visited = 0
                while (queue.isNotEmpty() && visited++ < 1600) {
                    val child = queue.removeFirst()
                    if (child === bar || !child.isShown) continue
                    if (child is SurfaceView && child.getGlobalVisibleRect(viewport)) {
                        surfaceInScene = WeakReference(child); break
                    }
                    if (child is ViewGroup) for (i in 0 until child.childCount) queue.add(child.getChildAt(i))
                }
            }
            // A SurfaceView RenderNode also owns a compositor-position listener. Never
            // replay that node through a refracting/blurred layer: preserve native drawing
            // and use only the bounded asynchronous pixel strip for this renderer.
            return surfaceInScene.get() == null
        }
        fun sceneChanged() { wake() }
        private fun wake() {
            if (closed) return
            backdropDirty = true
            lastWakeup = SystemClock.uptimeMillis()
            if (barRef.get() == null) return
            if (!frameScheduled) {
                // Scroll/cover changes must preempt the idle capture timer, including
                // SurfaceView feeds that cannot share the native scene display list.
                handler.removeCallbacks(captureFrame)
                scheduled = true; frameScheduled = true
                compose.postOnAnimation(captureFrame)
            }
        }
        fun update(captureVideo: Boolean, bottomChin: Int) {
            chin = bottomChin
            if (capture == captureVideo) return
            capture = captureVideo
            nextSampleAt = 0L
            themeDirty = true
            // A page switch must never keep refracting the previous feed video.
            video = WeakReference(null); frame = null
            barRef.get()?.let { NativeVideoAmbient.release(it) }
            lastSurfaceCopy = Long.MIN_VALUE; liveTexture = false; sourceBounds.setEmpty(); textureRef.clear()
            lastTextureTimestamp = Long.MIN_VALUE
            ambientAttempted = false
            ambientTries = 0; ambientRetryAt = 0L
            wake()
        }
        init {
            require(tabs.isNotEmpty()) { "Native bottom tabs are empty" }
            compose.id = View.generateViewId()
            bar.clipChildren = false; bar.clipToPadding = false
            compose.clipChildren = false; compose.clipToPadding = false
            // Keep TikTok's native accessibility actions; the copied component is visual.
            compose.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            compose.setViewTreeLifecycleOwner(owner)
            compose.setViewTreeSavedStateRegistryOwner(owner)
            compose.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            compose.setParentCompositionContext(recomposer)
            scope.launch { recomposer.runRecomposeAndApplyChanges() }
            compose.setContent {
                // Match MEBIECO: record the GPU backdrop into a layer without drawing a
                // source image on screen. Read the version only in draw, never composition.
                val backdrop = rememberLayerBackdrop(onDraw = {
                    @Suppress("UNUSED_VARIABLE") val version = backdropVersion
                    drawIntoCanvas { canvas ->
                        val native = canvas.nativeCanvas
                        val bar = barRef.get()
                        if (bar != null && NativeGlassScene.draw(bar, native)) {
                            if (capture) {
                                val bitmap = frame
                                if (bitmap != null && !bitmap.isRecycled) {
                                    val save = native.save()
                                    native.translate((sourceBounds.left-barAt[0]).toFloat(), (sourceBounds.top-barAt[1]).toFloat())
                                    native.drawBitmap(bitmap, null, surfaceBounds, null)
                                    native.restoreToCount(save)
                                }
                                drawVideoBackground(bar, native)
                            }
                        } else if (backdropNode.hasDisplayList() && native.isHardwareAccelerated) native.drawRenderNode(backdropNode)
                    }
                })
                // The original moving lens reveals active artwork. Tint each normal
                // glyph separately so the create bitmap can keep its black/white inverse.
                val ink = if (darkPage) Color(0xFF999999) else Color(0xFF666666)
                // Paint the ambient strip in the same child/display list as the glass.
                // Painting it before native dispatchDraw lets the native row overwrite
                // it, leaving black around a capsule whose backdrop already has color.
                Box(Modifier.fillMaxSize().drawBehind {
                    @Suppress("UNUSED_VARIABLE") val version = backdropVersion
                    if (capture) drawIntoCanvas { canvas ->
                        barRef.get()?.let { drawVideoBackground(it, canvas.nativeCanvas) }
                    }
                }) {
                Box(Modifier.fillMaxSize().layerBackdrop(backdrop))
                val tabContent: @Composable RowScope.(Boolean) -> Unit = { active ->
                    val tabInk = if (active) { if (darkPage) Color.White else Color.Black } else ink
                    tabs.forEachIndexed { index, tab ->
                        LiquidBottomTab(
                            onClick = { if (!mirroredEvent && !tab.isSelected) tab.performClick(); selected = index },
                            modifier = Modifier.graphicsLayer {
                                val shift = shifts.getOrNull(index) ?: Offset.Zero
                                translationX = shift.x; translationY = shift.y
                            }
                        ) {
                            val artwork = if (active && index == tabs.size / 2) invertedCreate
                                else (if (active) activeIcons else inactiveIcons).getOrNull(index) ?: icons.getOrNull(index)
                            artwork?.let { bitmap ->
                                Image(bitmap.asImageBitmap(), contentDescription = null,
                                    modifier = if (index == tabs.size / 2) Modifier.size(width = 48.dp, height = 34.dp) else Modifier.size(20.dp),
                                    contentScale = ContentScale.Fit,
                                    colorFilter = if (index == tabs.size / 2) null else ColorFilter.tint(tabInk))
                            }
                            val text = label(tab)
                            if (text.isNotBlank()) BasicText(text, style = TextStyle(tabInk, 12.sp))
                        }
                    }
                }
                LiquidBottomTabs(
                    selectedTabIndex = { selected },
                    onTabSelected = { index ->
                        // Compose owns pointer gestures; invoke the original native action once.
                        // Keep compatibility with the legacy native-first mirror path.
                        val nativeIndex = tabs.indexOfFirst { it.isSelected }
                        if ((!mirroredEvent || dragGesture) && index in tabs.indices
                            && nativeIndex != index && selected != index) tabs[index].performClick()
                        selected = index
                    },
                    backdrop = backdrop,
                    tabsCount = tabs.size,
                    blurRadiusDp = 2f,
                    tintActiveContent = false,
                    isDark = darkPage,
                    activeTabColor = if (darkPage) "#FFFFFF" else "#000000",
                    activeContent = { tabContent(true) },
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .graphicsLayer { alpha = foregroundAlpha }
                        .padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 12.dp)
                ) {
                    tabContent(false)
                }
                }
            }
            bar.addView(compose, ViewGroup.LayoutParams(0, 0))
            tabs.forEach { it.alpha = 0f }
            bar.viewTreeObserver.addOnPreDrawListener(this)
            layout(); sync()
            NativeGlassTouchDispatcher.attach(bar, this)
            bar.viewTreeObserver.addOnScrollChangedListener(scrollListener)
            bar.viewTreeObserver.addOnGlobalLayoutListener(layoutListener)
            wake()
        }
        fun layout() {
            val bar = barRef.get() ?: return
            val width = bar.width.coerceAtLeast(1)
            val height = bar.height.coerceAtLeast(1)
            // The original pill can grow beyond 56dp. Its Compose host owns the full 76dp
            // frame, including the source's shadow/press space, not just the capsule bounds.
            if (compose.measuredWidth != width || compose.measuredHeight != height) {
                compose.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
                backdropDirty = true
            }
            if (compose.left != 0 || compose.top != 0 || compose.right != width || compose.bottom != height) {
                compose.layout(0, 0, width, height)
                wake()
            }
        }
        fun sync() {
            // Both TikTok's own tab animations and our foreground-fade traversal can write
            // alpha back to one after mounting. Suppress the native copy again immediately
            // before dispatchDraw; keep its bounds, visibility and click listeners intact.
            tabs.forEach { if (it.alpha != 0f) it.alpha = 0f }
            if (tabs.indices.any { shifts.getOrNull(it) != Offset(tabs[it].translationX, tabs[it].translationY) }) {
                shifts = tabs.map { Offset(it.translationX, it.translationY) }
            }
            val index = tabs.indexOfFirst { it.isSelected }
            if (index >= 0 && selected != index) { selected = index; themeDirty = true; wake() }
            if (tabs.all { it.width > 0 && it.height > 0 }) {
                // TikTok swaps selected/unselected glyphs after navigation. A one-time
                // bitmap cache permanently leaves Home filled and the other tabs outlined.
                // Check five small native subtrees without allocating on unchanged frames.
                var changed: MutableList<Bitmap>? = null
                tabs.forEachIndexed { index, tab ->
                    val view = icon(tab)
                    val drawable = view?.drawable
                    val state = drawable?.state?.contentHashCode() ?: 0
                    val width = view?.width ?: 0
                    val height = view?.height ?: 0
                    val previous = artwork[index]
                    if (previous == null || previous.drawable !== drawable || previous.state != state
                        || previous.width != width || previous.height != height) {
                        val bitmap = if (view == null) Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                        else Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
                        val image = if (index == tabs.size / 2) trimIcon(bitmap) else bitmap
                        if (index == tabs.size / 2)
                            invertedCreate = app.morphe.extension.tiktok.navigation.CreateTabArtwork.inverted(image)
                        val next = changed ?: icons.toMutableList().also { changed = it }
                        if (index < next.size) next[index] = image else next.add(image)
                        artwork[index] = Artwork(drawable, state, width, height)
                    }
                }
                changed?.let {
                    icons = it
                    if (activeIcons.isEmpty()) {
                        activeIcons = tabs.map { tab -> tabArtwork(tab, true) }
                        inactiveIcons = tabs.map { tab -> tabArtwork(tab, false) }
                    }
                }
            }
        }
        override fun onPreDraw(): Boolean {
            layout(); sync()
            // Restart only when visible again after backgrounding; hidden windows stop
            // their sampler instead of keeping a handler/repaint loop alive.
            val bar = barRef.get()
            if (liveVideoEnabled != (capture && Settings.GLASS_LIVE_VIDEO_BACKGROUND.get())) wake()
            if (capture && bar != null && (ambientVersion != NativeVideoAmbient.version(bar)
                    || NativeVideoAmbient.needsFrame(bar))) wake()
            if (capture && !scheduled && bar?.windowVisibility == View.VISIBLE && bar.isShown) wake()
            return true
        }
        override fun dispatch(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                if (!app.morphe.extension.tiktok.feed.NativeGlassBar.isGlass()) return false
                val bar = barRef.get() ?: return false
                if (!bar.getGlobalVisibleRect(touchVisible) || !touchVisible.contains(event.rawX.toInt(), event.rawY.toInt())) return false
            }
            return ownedTouch(event, null, fromWindow = true)
        }
        fun ownedTouch(event: MotionEvent, mask: View?, fromWindow: Boolean = false): Boolean {
            if (!ownsTouch && event.actionMasked != MotionEvent.ACTION_DOWN) return false
            val bar = barRef.get() ?: return false
            if (closed || !bar.isShown || !compose.isAttachedToWindow) {
                if (ownsTouch) {
                    val cancel = MotionEvent.obtain(event); cancel.action = MotionEvent.ACTION_CANCEL
                    compose.mirror = true
                    try { compose.dispatchTouchEvent(cancel) }
                    finally { compose.mirror = false; cancel.recycle(); ownsTouch = false }
                    bar.parent?.requestDisallowInterceptTouchEvent(false)
                }
                return false
            }
            val copied = MotionEvent.obtain(event)
            try {
                if (fromWindow) {
                    bar.getLocationInWindow(touchWindowAt)
                    copied.offsetLocation(-touchWindowAt[0].toFloat(), -touchWindowAt[1].toFloat())
                } else if (mask != null) {
                    copied.offsetLocation((mask.scrollX-bar.left).toFloat(), (mask.scrollY-bar.top).toFloat())
                    if (!bar.matrix.isIdentity) {
                        if (!bar.matrix.invert(inverseTouch)) return false
                        copied.transform(inverseTouch)
                    }
                }
                copied.offsetLocation(-compose.left.toFloat(), -compose.top.toFloat())
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    val d = bar.resources.displayMetrics.density
                    ownsTouch = copied.x >= 16*d && copied.x < compose.width-16*d
                        && copied.y >= 8*d && copied.y < 64*d
                    if (ownsTouch && fromWindow && NativeGlassTouchDispatcher.covered(bar)) ownsTouch = false
                    if (ownsTouch) bar.parent?.requestDisallowInterceptTouchEvent(true)
                }
                if (!ownsTouch) return false
                wake()
                // The original Compose detector receives DOWN first and owns the entire
                // stream, including moves outside the pill. The seek bar never sees it.
                compose.mirror = true
                mirroredEvent = false
                try { compose.dispatchTouchEvent(copied) }
                finally { compose.mirror = false }
                if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    ownsTouch = false
                    bar.parent?.requestDisallowInterceptTouchEvent(false)
                } else bar.parent?.requestDisallowInterceptTouchEvent(true)
                return true
            } finally { copied.recycle() }
        }
        fun touch(event: MotionEvent) {
            wake()
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                downX = event.x; downY = event.y; dragGesture = false
            } else {
                val slop = ViewConfiguration.get(compose.context).scaledTouchSlop
                if (kotlin.math.abs(event.x - downX) > slop || kotlin.math.abs(event.y - downY) > slop) dragGesture = true
            }
            val copied = MotionEvent.obtain(event)
            copied.offsetLocation(-compose.left.toFloat(), -compose.top.toFloat())
            compose.mirror = true
            mirroredEvent = true
            try { compose.dispatchTouchEvent(copied) } finally { mirroredEvent = false; compose.mirror = false; copied.recycle() }
        }
        private fun findVideo(root: View): View? {
            val queue = java.util.ArrayDeque<View>(); queue.add(root)
            var best: View? = null; var area = 0L; var visited = 0
            val visible = Rect()
            while (queue.isNotEmpty() && visited++ < 1600) {
                val v = queue.removeFirst()
                if (v === compose || !v.isShown) continue
                if (v is TextureView || v is SurfaceView) {
                    if (v.getGlobalVisibleRect(visible) && visible.width().toLong()*visible.height() > area) {
                        best = v; area = visible.width().toLong()*visible.height()
                    }
                } else if (v is ViewGroup) for (i in 0 until v.childCount) queue.add(v.getChildAt(i))
            }
            return best
        }
        private fun snapshot(bar: ViewGroup) {
            var source = video.get()
            if (source == null || !source.isAttachedToWindow || !source.isShown || !source.getGlobalVisibleRect(viewport)
                || viewport.height() < source.height / 2) {
                source = findVideo((bar.parent as? View) ?: bar.rootView); video = WeakReference(source)
                lastTextureTimestamp = Long.MIN_VALUE; lastSurfaceCopy = Long.MIN_VALUE
                ambientAttempted = false
                ambientTries = 0; ambientRetryAt = 0L
                frame = null; backdropDirty = true; sourceBounds.setEmpty(); textureRef.clear()
                // select() drops stale source data but retains a bounded visual handoff.
            }
            liveTexture = false
            source ?: return
            NativeVideoAmbient.select(bar, source)
            // LIVE preview uses a separate SurfaceView path without the native video
            // cover callback. Copy only a 64x8 edge once per selected source, never a
            // window screenshot or a recurring full-frame readback/blur loop.
            if (!ambientAttempted && SystemClock.uptimeMillis() >= ambientRetryAt
                && source is SurfaceView && source.holder.surface.isValid
                && !NativeVideoAmbient.hasColors(bar) && NativeVideoAmbient.reachesBar(bar, source)) {
                val ticket = NativeVideoAmbient.fallbackTicket(bar, source)
                val poster = if (ticket != null) NativeVideoAmbient.nativePoster(source) else null
                val buffer = source.holder.surfaceFrame
                if (ticket != null && poster != null) {
                    ambientAttempted = true
                    if (NativeVideoAmbient.fallback(bar, source, ticket, poster)) wake()
                    poster.recycle()
                } else if (ticket != null && buffer.width() > 0 && buffer.height() > 0) {
                    ambientAttempted = true
                    ambientTries++
                    val edge = Bitmap.createBitmap(64, 8, Bitmap.Config.ARGB_8888)
                    // PixelCopy consumes buffer pixels, not the cropped/measured View's
                    // pixels. LIVE can render e.g. 720x1280 into a much taller View.
                    val strip = Rect(buffer.left, buffer.top+buffer.height()*3/4, buffer.right, buffer.bottom)
                    pending = true
                    try {
                        PixelCopy.request(source, strip, edge, { result ->
                            pending = false
                            if (result != PixelCopy.SUCCESS && ambientTries < 3) {
                                ambientAttempted = false; ambientRetryAt = SystemClock.uptimeMillis()+500L
                            }
                            val accepted = !closed && capture && video.get() === source && result == PixelCopy.SUCCESS
                                && NativeVideoAmbient.fallback(bar, source, ticket, edge)
                            android.util.Log.d("morphe: NativeGlass", "Ambient edge result=$result accepted=$accepted buffer=$strip")
                            if (accepted) wake()
                            edge.recycle()
                        }, handler)
                    } catch (_: IllegalArgumentException) {
                        pending = false; edge.recycle()
                        if (ambientTries < 3) { ambientAttempted = false; ambientRetryAt = SystemClock.uptimeMillis()+500L }
                    }
                }
            }
            if (pending) return
            source.getLocationInWindow(at); compose.getLocationInWindow(barAt)
            val picture = Rect(at[0], at[1], at[0]+source.width, at[1]+source.height)
            if (sourceBounds != picture) { sourceBounds.set(picture); backdropDirty = true }
            val d = bar.resources.displayMetrics.density
            val capsule = Rect(barAt[0]+(16*d).toInt(), barAt[1]+(8*d).toInt(),
                barAt[0]+compose.width-(16*d).toInt(), barAt[1]+(64*d).toInt())
            if (!Rect.intersects(picture, capsule)) {
                if (frame != null) { frame = null; backdropDirty = true }
                // Ambient uses the existing native cover palette, and draw checks edge
                // proximity. A distant letterboxed video causes no pixel copies at all.
                return
            }
            if (source is TextureView) {
                val texture = source.surfaceTexture ?: return
                if (!source.isAvailable) return
                liveTexture = true
                if (textureRef.get() !== texture) {
                    textureRef = WeakReference(texture); backdropDirty = true
                }
                val timestamp = texture.timestamp
                if (timestamp != lastTextureTimestamp) {
                    lastTextureTimestamp = timestamp
                    // The recorded display list references the player's existing GPU
                    // layer. Redraw the Compose backdrop without traversing native views
                    // or recomposing the tabs on every video frame.
                    backdropVersion++
                }
            } else if (source is SurfaceView && source.holder.surface.isValid) {
                val now = SystemClock.uptimeMillis()
                if (lastSurfaceCopy != Long.MIN_VALUE && now-lastSurfaceCopy < 200L) return
                val strip = Rect(barAt[0], barAt[1], barAt[0]+compose.width, barAt[1]+compose.height)
                if (!strip.intersect(picture)) return
                strip.offset(-picture.left, -picture.top)
                val width = minOf(192, strip.width())
                if (width <= 0 || strip.height() <= 0) return
                val height = (width.toLong()*strip.height()/strip.width()).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                lastSurfaceCopy = now; pending = true
                try {
                    PixelCopy.request(source, strip, bitmap, { result ->
                        pending = false
                        if (!closed && capture && video.get() === source && result == PixelCopy.SUCCESS) {
                            surfaceBounds.set(strip); publish(bitmap)
                        } else bitmap.recycle()
                    }, handler)
                } catch (_: IllegalArgumentException) { pending = false; bitmap.recycle() }
            }
        }
        private fun recordBackdrop(bar: ViewGroup) {
            if (compose.width <= 0 || compose.height <= 0) return
            compose.getLocationInWindow(barAt)
            viewport.set(barAt[0], barAt[1], barAt[0]+compose.width, barAt[1]+compose.height)
            if (NativeGlassScene.available(bar)) {
                if (themeDirty) {
                    val color = NativeGlassBackdrop.draw(bar.rootView, bar, themeCanvas, viewport, null, null,
                        android.graphics.Color.WHITE, sampleOnly = true)
                    darkPage = capture || (android.graphics.Color.red(color)*299 + android.graphics.Color.green(color)*587
                        + android.graphics.Color.blue(color)*114) < 128000
                    themeDirty = false
                }
                backdropDirty = false; backdropVersion++
                return
            }
            backdropNode.setPosition(0, 0, compose.width, compose.height)
            val canvas = backdropNode.beginRecording(compose.width, compose.height)
            var background = if (capture) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            try {
                background = NativeGlassBackdrop.draw(bar.rootView, bar, canvas, viewport,
                    if (capture) video.get() else null, if (capture) frame else null,
                    if (capture) android.graphics.Color.BLACK else android.graphics.Color.WHITE, surfaceBounds)
                if (capture) drawVideoBackground(bar, canvas)
            } catch (error: RuntimeException) {
                android.util.Log.w("morphe: NativeGlass", "Could not record native backdrop", error)
            } finally { backdropNode.endRecording() }
            darkPage = capture || (android.graphics.Color.red(background)*299 + android.graphics.Color.green(background)*587
                + android.graphics.Color.blue(background)*114) < 128000
            backdropDirty = false
            backdropVersion++
        }
        private fun publish(bitmap: Bitmap) {
            if (closed) { bitmap.recycle(); return }
            // RenderNode owns references to recorded bitmap pixels. Let Android reclaim old
            // frames safely instead of recycling a bitmap still used by RenderThread.
            frame = bitmap
            backdropDirty = true
        }
        private fun drawVideoBackground(bar: View, canvas: Canvas) {
            NativeVideoAmbient.drawSmooth(bar, canvas)
            if (liveVideoEnabled) liveBackdrop.draw(canvas)
        }
        fun close() {
            closed = true; handler.removeCallbacks(captureFrame); compose.removeCallbacks(captureFrame)
            if (ownsTouch) barRef.get()?.parent?.requestDisallowInterceptTouchEvent(false)
            ownsTouch = false
            val bar = barRef.get()
            if (bar != null) {
                NativeGlassTouchDispatcher.detach(bar, this)
                if (bar.viewTreeObserver.isAlive) {
                    bar.viewTreeObserver.removeOnPreDrawListener(this)
                    bar.viewTreeObserver.removeOnScrollChangedListener(scrollListener)
                    bar.viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
                }
                bar.clipChildren = originalClipChildren; bar.clipToPadding = originalClipPadding
                tabs.forEachIndexed { i, tab -> tab.alpha = original[i].first; tab.importantForAccessibility = original[i].second }
                compose.disposeComposition()
                bar.post { bar.removeView(compose) }
            }
            owner.close()
            recomposer.cancel(); scope.cancel()
            backdropNode.discardDisplayList()
            liveBackdrop.close()
            frame = null; icons = emptyList()
        }
        // MEBIECO supplies a separate activeTabIcons set to activeContent. An outline
        // bitmap tinted white is still an outline: waiting for TikTok's actual selection
        // to replace it cannot fill the icon while the finger is still down.
        private fun tabArtwork(tab: View, filled: Boolean): Bitmap? {
            val key = app.morphe.extension.tiktok.navigation.BottomTabLabels.keyFor(tab)
            val name = when (key) {
                "HOME" -> "home"
                "FRIENDS" -> "friends"
                "INBOX" -> "inbox"
                "PROFILE" -> "profile"
                "MALL" -> "bag"
                else -> return null
            }
            val resources = tab.resources
            val suffix = if (filled) "_fill" else ""
            // A side-by-side install can rename the manifest package while the native
            // resource table keeps TikTok's package. Resolve from the original bar ID.
            val resourcePackage = try { resources.getResourcePackageName(barRef.get()?.id ?: tab.id) }
                catch (_: Resources.NotFoundException) { tab.context.packageName }
            val id = resources.getIdentifier("icon_bitmap_exp_02_icon_${name}${suffix}_dark", "raw", resourcePackage)
            if (id == 0) return null
            return try { resources.openRawResource(id).use { android.graphics.BitmapFactory.decodeStream(it) } }
            catch (_: Resources.NotFoundException) { null }
        }
        private fun label(view: View): String {
            if (view.visibility != View.VISIBLE) return ""
            if (view is android.widget.TextView) return view.text.toString()
            if (view is ViewGroup) return (0 until view.childCount).map { label(view.getChildAt(it)) }.filter { it.isNotBlank() }.joinToString(" ")
            return ""
        }
        // Native ImageView padding can make the middle glyph tiny even in a larger
        // Compose box. Trim its transparent margins once, when copying tab artwork.
        private fun trimIcon(bitmap: Bitmap): Bitmap {
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            var left = bitmap.width; var top = bitmap.height; var right = -1; var bottom = -1
            for (y in 0 until bitmap.height) for (x in 0 until bitmap.width) {
                if ((pixels[y * bitmap.width + x] ushr 24) > 16) {
                    left = minOf(left, x); top = minOf(top, y)
                    right = maxOf(right, x); bottom = maxOf(bottom, y)
                }
            }
            return if (right >= left && bottom >= top) Bitmap.createBitmap(bitmap, left, top, right-left+1, bottom-top+1) else bitmap
        }
        private fun icon(view: View): android.widget.ImageView? {
            if (view.visibility != View.VISIBLE) return null
            if (view is android.widget.ImageView && view.width > 0 && view.height > 0 && view.drawable != null) return view
            if (view is ViewGroup) for (i in 0 until view.childCount) icon(view.getChildAt(i))?.let { return it }
            return null
        }
    }
}
