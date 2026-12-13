package app.morphe.extension.pixiv.downloader

import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.util.LruCache
import android.util.TypedValue
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.ViewParent
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.pixiv.ui.Strings
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.lang.reflect.Modifier
import java.net.HttpURLConnection
import java.net.URL
import java.util.IdentityHashMap
import java.util.concurrent.Executors

object DownloaderHelper {

    private const val TAG = "MorpheDownloader"

    private const val TAG_DOWNLOAD_BUTTON = "morphe_download_button"
    private const val DOWNLOAD_MENU_ID = 0x7f099990

    private const val PXIMG_REFERER = "https://www.pixiv.net/"
    private const val PXIMG_HOST = "https://i.pximg.net"
    private const val USER_AGENT = "PixivAndroidApp/6.202.1 (Android; Mobile)"

    private const val THUMB_CACHE_BYTES = 8 * 1024 * 1024
    private const val THUMB_ATTEMPT_LIMIT = 2
    private const val THUMB_PREFETCH_ROWS = 2

    /**
     * The work model belongs to R8, which hands its fields a fresh set of letters on every release,
     * so no field name is read anywhere below: the pages are rebuilt from the artwork URLs found
     * inside the object, and every one of those URLs already carries the work id, the page number
     * and the original path that the fields used to provide. Only the two getters `getId` and
     * `getTitle` are still looked up by name, and both degrade to a URL-derived id and a "pixiv"
     * title when a release renames them.
     */
    private val ILLUST_URL_REGEX = Regex(
        "^https?://(?:[a-z0-9-]+\\.)*pximg\\.net/(?:[^/]+/)*img-(?:original|master)/.*?(\\d+)_p(\\d+)(?:_[a-z0-9]+)?\\.[a-z0-9]+$",
        RegexOption.IGNORE_CASE
    )

    /**
     * The frame archive of an animated work: every frame plus the delays, as Pixiv ships it. The
     * URL is handed to the app inside the work itself, next to the still that serves as its poster.
     */
    private val UGOIRA_ARCHIVE_REGEX = Regex(
        "^https?://(?:[a-z0-9-]+\\.)*pximg\\.net/(?:[^/]+/)*img-zip-ugoira/.*?(\\d+)_ugoira[^/]*\\.zip$",
        RegexOption.IGNORE_CASE
    )

    /** `_ugoira600x600` in an archive name, used to pick the largest of several offered sizes. */
    private val UGOIRA_SIZE_REGEX = Regex("_ugoira(\\d+)x(\\d+)")

    /**
     * The still of an animated work, which is the only image address the work model carries. Pixiv
     * ships the frame archive under the same upload path, so the archive URL can be built from it.
     * The file name is `{id}_ugoira0.jpg`, or `{id}-{hash}_ugoira0.jpg` once the uploader edits the
     * work, and has no resampled variant, so `img-master` only ever shows up as a safety net.
     */
    private val UGOIRA_STILL_REGEX = Regex(
        "^(https?://(?:[a-z0-9-]+\\.)*pximg\\.net)/(?:[^/]+/)*img-(?:original|master)/img/" +
            "(\\d{4}/\\d{2}/\\d{2}/\\d{2}/\\d{2}/\\d{2})/(\\d+)(?:-[0-9a-z]+)?_ugoira\\d*" +
            "(?:_[a-z0-9]+)?\\.[a-z0-9]+$",
        RegexOption.IGNORE_CASE
    )

    private const val UGOIRA_ARCHIVE_DIR = "/img-zip-ugoira/img/"

    // Matches the CDN host whatever subdomain it uses, so a switch to another one keeps working.
    private const val PXIMG_MARKER = "pximg.net"
    private const val MIME_ZIP = "application/zip"
    private const val MAX_WALK_DEPTH = 8
    private const val MAX_WALK_NODES = 4096
    private const val MAX_FOUND_URLS = 2048
    private val SAMPLE_SUFFIX_REGEX = Regex("_(master1200|square1200|thumb|small|medium|large)$")
    private val FILENAME_ILLEGAL_REGEX = Regex("[\\\\/:*?\"<>|\\u0000-\\u001F]")
    private val SKIPPED_PACKAGE_PREFIXES = listOf(
        "android.", "androidx.", "java.", "javax.", "kotlin.", "retrofit2.", "com.google.", "org.json."
    )

    // Thumbnails get their own pool: a picker with 40 pages queues 40 thumbnail jobs (each with
    // an 8s/12s timeout) that would otherwise run ahead of and starve the real download.
    private val executor = Executors.newFixedThreadPool(2)
    private val thumbnailExecutor = Executors.newFixedThreadPool(3)
    private val mainHandler = Handler(Looper.getMainLooper())

    // Sized in bytes instead of entries: decoded thumbnails differ wildly in size.
    private val thumbnailCache = object : LruCache<String, Bitmap>(THUMB_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private data class ThumbCell(
        val row: Int,
        val url: String?,
        val view: ImageView
    ) {
        var loadStarted = false
        var attempts = 0
    }

    data class PageItem(
        val pageIndex: Int,
        val originalUrl: String,
        val thumbnailUrl: String?,
        var isSelected: Boolean = true
    )

    data class WorkMetadata(
        val id: String,
        val title: String,
        val artist: String
    )

    /** Everything the save button needs, resolved once when the bar is bound. */
    data class WorkDownload(
        val metadata: WorkMetadata,
        val pages: List<PageItem>,
        /** Set for an animated work: the frame archive is saved instead of the poster still. */
        val archiveUrl: String? = null
    )

    private data class SavedFile(
        val filename: String,
        val location: String
    )

    @Volatile
    private var currentBindingToken: Any? = null

    @JvmStatic
    fun onDetailBottomBarBound(view: View?, work: Any?) {
        try {
            if (view == null || work == null) return

            val download = resolveDownload(work)
            if (download == null) {
                // A work with nothing to save (a novel, a restricted work) must not inherit the
                // button of whatever was bound before it.
                removeInjectedMenuItem(view)
                cleanupBrokenBottomBarButton(view)
                return
            }

            // Identifies this binding. Postponed callbacks compare against it so a callback queued
            // by a previous work can never re-bind the bar to that stale work.
            val bindingToken = Any()
            currentBindingToken = bindingToken

            cleanupBrokenBottomBarButton(view)

            view.post {
                try {
                    injectToolbarDownloadButton(view, download, bindingToken)
                } catch (t: Throwable) {
                    Log.w(TAG, "Toolbar injection failed, using bottom bar", t)
                    fallbackInjectBottomBar(view, download)
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "onDetailBottomBarBound failed", t)
        }
    }

    /**
     * Drops the menu item through the toolbar of the bar being bound, so nothing has to be kept in
     * a static field: a stored `Menu` would pin the whole detail activity (bitmaps included) in
     * memory until the next work is bound.
     */
    private fun removeInjectedMenuItem(view: View) {
        try {
            val toolbar = findToolbarInHierarchy(view) ?: return
            val menu = runCatching { toolbar.javaClass.getMethod("getMenu") }.getOrNull()
                ?.invoke(toolbar) as? Menu ?: return
            menu.removeItem(DOWNLOAD_MENU_ID)
        } catch (t: Throwable) {
            Log.w(TAG, "removeInjectedMenuItem failed", t)
        }
    }

    private fun cleanupBrokenBottomBarButton(view: View) {
        try {
            val oldBtn = view.findViewWithTag<View>(TAG_DOWNLOAD_BUTTON)
            if (oldBtn != null && oldBtn.parent is ViewGroup) {
                (oldBtn.parent as ViewGroup).removeView(oldBtn)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "cleanupBrokenBottomBarButton failed", t)
        }
    }

    private fun injectToolbarDownloadButton(view: View, download: WorkDownload, bindingToken: Any) {
        val toolbar = findToolbarInHierarchy(view)
        if (toolbar == null) {
            fallbackInjectBottomBar(view, download)
            return
        }

        val getMenuMethod = runCatching { toolbar.javaClass.getMethod("getMenu") }.getOrNull()
        val menu = getMenuMethod?.invoke(toolbar) as? Menu
        if (menu == null) {
            fallbackInjectBottomBar(view, download)
            return
        }

        var item = menu.findItem(DOWNLOAD_MENU_ID)
        if (item == null) {
            item = menu.add(Menu.NONE, DOWNLOAD_MENU_ID, 1, Strings.download)
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            item.icon = createDownloadIconDrawable(view.context)
        }

        item.setOnMenuItemClickListener {
            try {
                handleDownloadAction(view.context, download)
            } catch (t: Throwable) {
                Log.e(TAG, "Download action failed", t)
                showToast(view.context, Strings.downloadFailed(t.message))
            }
            true
        }

        // The host activity may rebuild its menu (invalidateOptionsMenu) right after binding,
        // which silently drops our item. Verify once the menu settled and fall back if it is gone.
        view.postDelayed({
            if (currentBindingToken !== bindingToken) {
                Log.i(TAG, "Dropping stale menu check for a previous work")
            } else {
                try {
                    if (runCatching { menu.findItem(DOWNLOAD_MENU_ID) }.getOrNull() == null) {
                        Log.w(TAG, "Toolbar menu dropped the item, using bottom bar button")
                        fallbackInjectBottomBar(view, download)
                    }
                } catch (t: Throwable) {
                    Log.w(TAG, "Menu verification failed", t)
                }
            }
        }, 600L)
    }

    private fun fallbackInjectBottomBar(view: View, download: WorkDownload) {
        try {
            val context = view.context
            val layoutId = context.resources.getIdentifier("title_detail_layout", "id", context.packageName)
            val parentLayout = if (layoutId != 0) {
                view.findViewById<ViewGroup>(layoutId)
            } else {
                view as? ViewGroup
            } ?: return

            var downloadBtn = parentLayout.findViewWithTag<TextView>(TAG_DOWNLOAD_BUTTON)
            if (downloadBtn == null) {
                downloadBtn = TextView(context).apply {
                    tag = TAG_DOWNLOAD_BUTTON
                    text = Strings.save
                    textSize = 12f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)

                    val radius = dpToPx(context, 6f)
                    val bg = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        setColor(0xFF0096FA.toInt())
                        cornerRadius = radius
                    }
                    background = bg

                    val pxH = dpToPx(context, 10f).toInt()
                    val pxV = dpToPx(context, 4f).toInt()
                    setPadding(pxH, pxV, pxH, pxV)

                    val margin = dpToPx(context, 12f).toInt()
                    if (parentLayout is RelativeLayout) {
                        val lp = RelativeLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            addRule(RelativeLayout.ALIGN_PARENT_END)
                            addRule(RelativeLayout.CENTER_VERTICAL)
                            marginEnd = margin
                            rightMargin = margin
                        }
                        layoutParams = lp
                    } else if (parentLayout is LinearLayout) {
                        val lp = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            gravity = Gravity.CENTER_VERTICAL or Gravity.END
                            marginEnd = margin
                            rightMargin = margin
                        }
                        layoutParams = lp
                    }
                }
                parentLayout.addView(downloadBtn)
            }

            downloadBtn.setOnClickListener {
                try {
                    handleDownloadAction(context, download)
                } catch (t: Throwable) {
                    Log.e(TAG, "Download action failed", t)
                    showToast(context, Strings.downloadFailed(t.message))
                }
            }
            downloadBtn.visibility = View.VISIBLE
        } catch (t: Throwable) {
            Log.e(TAG, "fallbackInjectBottomBar failed", t)
        }
    }

    private fun findToolbarInHierarchy(view: View): ViewGroup? {
        val context = view.context
        val toolbarResId = context.resources.getIdentifier("tool_bar", "id", context.packageName)
        if (toolbarResId == 0) return null

        var current: ViewParent? = view.parent
        while (current != null) {
            if (current is ViewGroup) {
                val tb = current.findViewById<ViewGroup>(toolbarResId)
                if (tb != null) return tb
            }
            current = current.parent
        }

        val rootTb = view.rootView?.findViewById<ViewGroup>(toolbarResId)
        if (rootTb != null) return rootTb

        val act = getActivity(context)
        return act?.findViewById(toolbarResId)
    }

    private fun getActivity(context: Context?): Activity? {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    private fun handleDownloadAction(context: Context, download: WorkDownload) {
        val archiveUrl = download.archiveUrl
        if (archiveUrl != null) {
            downloadArchive(context, download.metadata, archiveUrl)
            return
        }
        val pages = download.pages
        if (pages.size == 1) {
            downloadSingleImageDirectly(context, download.metadata, pages[0])
        } else {
            showPagePickerDialog(context, download.metadata, pages)
        }
    }

    private class SquareFrameLayout(context: Context) : FrameLayout(context) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            super.onMeasure(widthMeasureSpec, widthMeasureSpec)
        }
    }

    private fun showPagePickerDialog(context: Context, metadata: WorkMetadata, pages: List<PageItem>) {
        val act = getActivity(context)
        if (act == null) {
            showToast(context, Strings.downloadPickerNeedsApp)
            return
        }

        pages.forEach { it.isSelected = true }

        val checkedBadge = createCheckBadgeDrawable(act, isChecked = true)
        val uncheckedBadge = createCheckBadgeDrawable(act, isChecked = false)

        val root = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            val padH = dpToPx(act, 12f).toInt()
            val padTop = dpToPx(act, 12f).toInt()
            setPadding(padH, padTop, padH, 0)
        }

        val controlRow = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = dpToPx(act, 8f).toInt()
            layoutParams = lp
        }

        val selectAllBtn = TextView(act).apply {
            text = Strings.downloadDeselectAll
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF0096FA.toInt())
            setPadding(
                dpToPx(act, 4f).toInt(),
                dpToPx(act, 4f).toInt(),
                dpToPx(act, 12f).toInt(),
                dpToPx(act, 4f).toInt()
            )
        }

        val countText = TextView(act).apply {
            text = Strings.downloadSelectedCount(pages.size, pages.size)
            textSize = 13f
            setTextColor(0xAA888888.toInt())
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        controlRow.addView(selectAllBtn)
        controlRow.addView(countText)
        root.addView(controlRow)

        val divider = View(act).apply {
            setBackgroundColor(0x33888888.toInt())
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(act, 1f).toInt()
            ).apply {
                bottomMargin = dpToPx(act, 8f).toInt()
            }
        }
        root.addView(divider)

        val displayMetrics = act.resources.displayMetrics
        val maxGridHeight = (displayMetrics.heightPixels * 0.52f).toInt()
        val scrollView = ScrollView(act).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                maxGridHeight
            )
        }

        val gridContainer = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
        }

        val cellUpdaters = mutableListOf<() -> Unit>()
        var dialogRef: AlertDialog? = null

        fun updateUI() {
            val selectedCount = pages.count { it.isSelected }
            countText.text = Strings.downloadSelectedCount(selectedCount, pages.size)
            selectAllBtn.text = if (selectedCount == pages.size) Strings.downloadDeselectAll else Strings.downloadSelectAll
            dialogRef?.getButton(AlertDialog.BUTTON_POSITIVE)?.let { btn ->
                btn.text = if (selectedCount > 0) Strings.downloadWithCount(selectedCount) else Strings.download
                btn.isEnabled = selectedCount > 0
            }
        }

        val numColumns = 3
        val gap = dpToPx(act, 3f).toInt()
        val rows = pages.chunked(numColumns)

        // Rough cell side, used as the downsampling target. Thumbnails are decoded to at most twice
        // this edge, so keeping one image per visible cell stays affordable even for 100 pages.
        val cellPx = ((displayMetrics.widthPixels - dpToPx(act, 24f).toInt()) / numColumns)
            .coerceAtLeast(dpToPx(act, 48f).toInt())

        val thumbCells = ArrayList<ThumbCell>(pages.size)
        var lastRowWindow: IntRange? = null

        fun currentRowHeight(): Int {
            val measured = gridContainer.getChildAt(0)?.height ?: 0
            return if (measured > 0) measured + gap * 2 else cellPx + gap * 2
        }

        fun ensureThumb(cell: ThumbCell) {
            if (cell.view.drawable != null || cell.loadStarted) return
            if (cell.attempts >= THUMB_ATTEMPT_LIMIT) return
            val url = cell.url ?: return
            cell.loadStarted = true
            cell.attempts++
            loadThumbnailAsync(url, cell.view, cellPx, onFinished = {
                cell.loadStarted = false
                // Only failed loads consume the attempt budget, released cells may load again.
                if (cell.view.drawable != null) cell.attempts = 0
            })
        }

        fun releaseThumb(cell: ThumbCell) {
            if (cell.view.drawable == null) return
            cell.view.setImageDrawable(null)
            cell.loadStarted = false
        }

        // Loads only the rows around the viewport and drops the bitmaps of far away rows, so the
        // grid never pins one full size bitmap per page.
        fun refreshThumbWindow() {
            if (thumbCells.isEmpty()) return
            val viewport = scrollView.height
            val rowHeight = currentRowHeight().coerceAtLeast(1)
            val firstRow: Int
            val lastRow: Int
            if (viewport <= 0) {
                firstRow = 0
                lastRow = 1
            } else {
                firstRow = scrollView.scrollY / rowHeight
                lastRow = (scrollView.scrollY + viewport) / rowHeight
            }
            val window = firstRow..lastRow
            if (window == lastRowWindow) return
            lastRowWindow = window

            for (cell in thumbCells) {
                when {
                    cell.row in window -> ensureThumb(cell)
                    cell.row < firstRow - THUMB_PREFETCH_ROWS ||
                        cell.row > lastRow + THUMB_PREFETCH_ROWS -> releaseThumb(cell)
                }
            }
        }

        for ((rowIndex, rowPages) in rows.withIndex()) {
            val rowLayout = LinearLayout(act).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = gap * 2
                }
            }

            for (page in rowPages) {
                val cell = SquareFrameLayout(act).apply {
                    val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(gap, 0, gap, 0)
                    }
                    layoutParams = lp
                    isClickable = true
                    isFocusable = true
                }

                val thumbView = ImageView(act).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    val bg = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        setColor(0x22888888.toInt())
                        cornerRadius = dpToPx(act, 6f)
                    }
                    background = bg
                    clipToOutline = true
                }
                cell.addView(thumbView)
                thumbCells.add(ThumbCell(rowIndex, page.thumbnailUrl, thumbView))

                val borderOverlay = View(act).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    val borderDrawable = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        setStroke(dpToPx(act, 2.5f).toInt(), 0xFF0096FA.toInt())
                        cornerRadius = dpToPx(act, 6f)
                        setColor(0x180096FA.toInt())
                    }
                    background = borderDrawable
                    visibility = if (page.isSelected) View.VISIBLE else View.GONE
                }
                cell.addView(borderOverlay)

                val badgeView = ImageView(act).apply {
                    val bSize = dpToPx(act, 26f).toInt()
                    val bMargin = dpToPx(act, 5f).toInt()
                    layoutParams = FrameLayout.LayoutParams(bSize, bSize, Gravity.TOP or Gravity.END).apply {
                        setMargins(0, bMargin, bMargin, 0)
                    }
                    setImageDrawable(if (page.isSelected) checkedBadge else uncheckedBadge)
                }
                cell.addView(badgeView)

                fun updateCell() {
                    badgeView.setImageDrawable(if (page.isSelected) checkedBadge else uncheckedBadge)
                    borderOverlay.visibility = if (page.isSelected) View.VISIBLE else View.GONE
                }
                cellUpdaters.add(::updateCell)

                cell.setOnClickListener {
                    page.isSelected = !page.isSelected
                    updateCell()
                    updateUI()
                }

                rowLayout.addView(cell)
            }

            val remaining = numColumns - rowPages.size
            for (i in 0 until remaining) {
                val dummy = View(act).apply {
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(gap, 0, gap, 0)
                    }
                    visibility = View.INVISIBLE
                }
                rowLayout.addView(dummy)
            }

            gridContainer.addView(rowLayout)
        }

        scrollView.addView(gridContainer)
        root.addView(scrollView)

        scrollView.viewTreeObserver.addOnScrollChangedListener { refreshThumbWindow() }
        scrollView.viewTreeObserver.addOnGlobalLayoutListener { scrollView.post { refreshThumbWindow() } }

        selectAllBtn.setOnClickListener {
            val allSelected = pages.all { it.isSelected }
            val newState = !allSelected
            pages.forEach { it.isSelected = newState }
            cellUpdaters.forEach { it() }
            updateUI()
        }

        val dialog = AlertDialog.Builder(act)
            .setTitle(Strings.downloadPickerTitle)
            .setView(root)
            .setPositiveButton(Strings.downloadWithCount(pages.size)) { _, _ ->
                val selected = pages.filter { it.isSelected }
                if (selected.isNotEmpty()) {
                    downloadSelectedPages(act, metadata, selected, pages.size)
                }
            }
            .setNegativeButton(Strings.cancel, null)
            .create()

        dialogRef = dialog
        dialog.show()
        updateUI()
        refreshThumbWindow()
        scrollView.post { refreshThumbWindow() }
    }

    private fun createCheckBadgeDrawable(context: Context, isChecked: Boolean): Drawable {
        val sizePx = dpToPx(context, 26f).toInt().coerceAtLeast(52)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = sizePx / 2f
        val padding = sizePx * 0.08f
        val badgeRadius = radius - padding

        if (isChecked) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0096FA.toInt()
                style = Paint.Style.FILL
                setShadowLayer(sizePx * 0.10f, 0f, sizePx * 0.04f, 0x88000000.toInt())
            }
            canvas.drawCircle(radius, radius, badgeRadius, bgPaint)

            val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = sizePx * 0.11f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val path = Path().apply {
                moveTo(radius - sizePx * 0.20f, radius + sizePx * 0.01f)
                lineTo(radius - sizePx * 0.05f, radius + sizePx * 0.16f)
                lineTo(radius + sizePx * 0.22f, radius - sizePx * 0.13f)
            }
            canvas.drawPath(path, checkPaint)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x55000000.toInt()
                style = Paint.Style.FILL
                setShadowLayer(sizePx * 0.10f, 0f, sizePx * 0.04f, 0x88000000.toInt())
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xEEFFFFFF.toInt()
                style = Paint.Style.STROKE
                strokeWidth = sizePx * 0.08f
            }
            canvas.drawCircle(radius, radius, badgeRadius, bgPaint)
            canvas.drawCircle(radius, radius, badgeRadius, strokePaint)
        }

        return BitmapDrawable(context.resources, bitmap)
    }

    private fun loadThumbnailAsync(
        url: String?,
        imageView: ImageView,
        targetPx: Int,
        onFinished: (() -> Unit)? = null
    ) {
        if (url.isNullOrBlank()) {
            onFinished?.invoke()
            return
        }

        val cached = thumbnailCache.get(url)
        if (cached != null) {
            imageView.setImageBitmap(cached)
            onFinished?.invoke()
            return
        }

        val context = imageView.context
        val cacheDir = File(context.cacheDir, "morphe_thumbs").apply { if (!exists()) mkdirs() }
        val diskFile = File(cacheDir, "${url.hashCode()}.bin")

        imageView.tag = url
        thumbnailExecutor.execute {
            val bmp = try {
                obtainThumbnail(url, diskFile, targetPx)
            } catch (t: Throwable) {
                Log.w(TAG, "Thumbnail load failed for $url: ${t.message}")
                null
            }
            mainHandler.post {
                if (bmp != null && imageView.tag == url) {
                    imageView.setImageBitmap(bmp)
                }
                onFinished?.invoke()
            }
        }
    }

    private fun obtainThumbnail(url: String, diskFile: File, targetPx: Int): Bitmap? {
        if (diskFile.exists() && diskFile.length() > 0) {
            val fromDisk = decodeSampledFile(diskFile, targetPx)
            if (fromDisk != null) {
                thumbnailCache.put(url, fromDisk)
                return fromDisk
            }
        }

        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            setRequestProperty("Referer", PXIMG_REFERER)
            setRequestProperty("User-Agent", USER_AGENT)
            connectTimeout = 8000
            readTimeout = 12000
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "Thumbnail HTTP $code for $url")
                return null
            }
            val bytes = conn.inputStream.use { it.readBytes() }
            runCatching { FileOutputStream(diskFile).use { it.write(bytes) } }
            val bmp = decodeSampled(bytes, targetPx) ?: return null
            thumbnailCache.put(url, bmp)
            return bmp
        } finally {
            conn.disconnect()
        }
    }

    private fun decodeSampledFile(file: File, targetPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, targetPx)
        }
        return runCatching { BitmapFactory.decodeFile(file.absolutePath, options) }.getOrNull()
    }

    private fun decodeSampled(bytes: ByteArray, targetPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, targetPx)
        }
        return runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) }.getOrNull()
    }

    /** Keeps the decoded edge in [targetPx, 2 * targetPx). */
    private fun sampleSizeFor(width: Int, height: Int, targetPx: Int): Int {
        if (width <= 0 || height <= 0 || targetPx <= 0) return 1
        val longest = maxOf(width, height)
        var sample = 1
        while (longest / (sample * 2) >= targetPx) {
            sample *= 2
        }
        return sample
    }

    /**
     * An animated work is saved as the frame archive Pixiv serves it from: the still on screen is
     * only its poster, and the archive keeps every frame plus its delay, losslessly.
     */
    private fun downloadArchive(context: Context, metadata: WorkMetadata, archiveUrl: String) {
        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                showToast(context, Strings.downloadStarting)
                conn = (URL(archiveUrl).openConnection() as HttpURLConnection).apply {
                    setRequestProperty("Referer", PXIMG_REFERER)
                    setRequestProperty("User-Agent", USER_AGENT)
                    connectTimeout = 15000
                    readTimeout = 30000
                }

                val code = conn.responseCode
                if (code !in 200..299) {
                    Log.w(TAG, "HTTP $code for $archiveUrl")
                    showToast(context, Strings.ugoiraFetchFailed)
                    return@execute
                }

                // A blocked request answers 200 with an HTML error page; writing that to a .zip
                // would leave a file nobody can open.
                val mimeType = conn.contentType?.lowercase()
                if (mimeType != null && !mimeType.contains("zip")) {
                    Log.w(TAG, "Not a zip ($mimeType) for $archiveUrl")
                    showToast(context, Strings.ugoiraFetchFailed)
                    return@execute
                }

                val filename = buildFilename(metadata, pageIndex = 0, totalPages = 1, ext = "zip")
                val location = conn.inputStream.use {
                    saveToStorage(context, it, filename, MIME_ZIP, isArchive = true)
                }
                if (location == null) {
                    showToast(context, Strings.downloadFetchFailed)
                } else {
                    Log.i(TAG, "Saved $filename -> $location")
                    showToast(context, Strings.ugoiraSavedAt(location))
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Archive download failed", t)
                showToast(context, Strings.downloadFailed(t.message))
            } finally {
                conn?.disconnect()
            }
        }
    }

    private fun downloadSingleImageDirectly(context: Context, metadata: WorkMetadata, page: PageItem) {
        executor.execute {
            try {
                showToast(context, Strings.downloadStarting)
                val saved = downloadOne(context, metadata, page, totalPages = 1)
                if (saved != null) {
                    showToast(context, Strings.downloadSaved(saved.location))
                } else {
                    showToast(context, Strings.downloadFetchFailed)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Single image download failed", t)
                showToast(context, Strings.downloadFailed(t.message))
            }
        }
    }

    private fun downloadSelectedPages(
        context: Context,
        metadata: WorkMetadata,
        selected: List<PageItem>,
        totalPages: Int
    ) {
        executor.execute {
            try {
                val total = selected.size
                showToast(context, Strings.downloadStartingMany(total))

                var successCount = 0
                var failCount = 0
                var lastLocation: String? = null

                for ((index, page) in selected.withIndex()) {
                    val saved = downloadOne(context, metadata, page, totalPages)
                    if (saved != null) {
                        successCount++
                        lastLocation = saved.location
                    } else {
                        failCount++
                        Log.w(TAG, "Failed to download page ${page.pageIndex}: ${page.originalUrl}")
                    }

                    if (total >= 5 && (index + 1) % 5 == 0 && (index + 1) < total) {
                        showToast(context, Strings.downloadProgress(index + 1, total))
                    }
                }

                when {
                    failCount == 0 && lastLocation != null ->
                        showToast(context, Strings.downloadSavedMany(successCount, lastLocation))
                    successCount > 0 -> showToast(context, Strings.downloadSavedSome(successCount, failCount))
                    else -> showToast(context, Strings.downloadAllFailed)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Multi image download failed", t)
                showToast(context, Strings.downloadFailed(t.message))
            }
        }
    }

    /**
     * Downloads [page] and stores it. Tries the URL as-is first, then flips the file extension
     * (Pixiv originals come as either .jpg or .png and the URL never tells which).
     * Only a non-2xx response means "wrong extension"; a failed write or a broken transfer ends
     * the attempt instead of being retried as another extension.
     * Returns null when the page could not be stored.
     */
    private fun downloadOne(
        context: Context,
        metadata: WorkMetadata,
        page: PageItem,
        totalPages: Int
    ): SavedFile? {
        for (candidate in extensionCandidates(page.originalUrl)) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(candidate).openConnection() as HttpURLConnection).apply {
                    setRequestProperty("Referer", PXIMG_REFERER)
                    setRequestProperty("User-Agent", USER_AGENT)
                    connectTimeout = 15000
                    readTimeout = 30000
                }

                val code = conn.responseCode
                if (code !in 200..299) {
                    Log.w(TAG, "HTTP $code for $candidate")
                    continue
                }

                val mimeType = conn.contentType?.lowercase()
                val ext = extensionFor(mimeType, candidate)
                val filename = buildFilename(metadata, page.pageIndex, totalPages, ext)
                val location = conn.inputStream.use {
                    saveToStorage(context, it, filename, mimeFor(ext), isArchive = false)
                }
                if (location == null) {
                    Log.e(TAG, "Storage write failed for $filename, not retrying other extensions")
                    return null
                }
                Log.i(TAG, "Saved $filename -> $location")
                return SavedFile(filename, location)
            } catch (t: Throwable) {
                Log.w(TAG, "Download transfer failed for $candidate: ${t.message}")
                return null
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    private fun extensionCandidates(url: String): List<String> {
        val dot = url.lastIndexOf('.')
        val slash = url.lastIndexOf('/')
        if (dot <= slash) return listOf("$url.jpg", "$url.png")
        return when (url.substring(dot + 1).lowercase()) {
            "jpg", "jpeg" -> listOf(url, url.substring(0, dot + 1) + "png")
            "png" -> listOf(url, url.substring(0, dot + 1) + "jpg")
            else -> listOf(url)
        }
    }

    private fun extensionFor(mimeType: String?, url: String): String {
        if (mimeType != null) {
            when {
                mimeType.contains("png") -> return "png"
                mimeType.contains("jpeg") || mimeType.contains("jpg") -> return "jpg"
                mimeType.contains("webp") -> return "webp"
                mimeType.contains("gif") -> return "gif"
            }
        }
        val dot = url.lastIndexOf('.')
        val slash = url.lastIndexOf('/')
        return if (dot > slash) url.substring(dot + 1).lowercase() else "jpg"
    }

    private fun mimeFor(ext: String): String = when (ext) {
        "png" -> "image/png"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        else -> "image/jpeg"
    }

    private fun buildFilename(metadata: WorkMetadata, pageIndex: Int, totalPages: Int, ext: String): String {
        val title = sanitize(metadata.title, 40, "pixiv")
        val artist = sanitize(metadata.artist, 30, "artist")
        val id = sanitize(metadata.id, 24, "illust")
        return if (totalPages <= 1) {
            "${id}_${title}_${artist}.$ext"
        } else {
            "${id}_p${pageIndex}_${title}_${artist}.$ext"
        }
    }

    private fun sanitize(value: String, maxLength: Int, fallback: String): String {
        val cleaned = value
            .replace(FILENAME_ILLEGAL_REGEX, "_")
            .trim()
            .trim('.', '_')
            .take(maxLength)
        return cleaned.ifBlank { fallback }
    }

    /**
     * Resolves everything the save button needs, or null when the work carries no artwork of its
     * own (a novel, a restricted work, or a model shape this code has never seen).
     */
    private fun resolveDownload(work: Any): WorkDownload? {
        val found = ArrayList<String>(16)
        val startedAt = System.nanoTime()
        val nodeLimitHit = try {
            collectPximgUrls(work, 0, IdentityHashMap(), found)
        } catch (t: Throwable) {
            Log.e(TAG, "collectPximgUrls failed", t)
            false
        }
        if (found.size >= MAX_FOUND_URLS) {
            Log.w(TAG, "Stopped at $MAX_FOUND_URLS urls, this work may be missing pages")
        }
        if (nodeLimitHit) {
            Log.w(TAG, "Stopped at $MAX_WALK_NODES objects, this work may be missing pages")
        }

        val metadata = WorkMetadata(
            id = callNumber(work, "getId")?.toString() ?: "pixiv",
            title = callString(work, "getTitle") ?: "pixiv",
            artist = artistName(work) ?: "artist"
        )

        val archives = found.mapNotNull { url -> UGOIRA_ARCHIVE_REGEX.find(url.trim().substringBefore('?')) }
        val chosenArchive = selectArchive(archives, metadata.id)
        if (chosenArchive != null) {
            val id = chosenArchive.groupValues[1]
            Log.i(TAG, "Work $id: archive named by the model in ${elapsedMs(startedAt)}ms")
            return WorkDownload(
                metadata = metadata.copy(id = id),
                pages = emptyList(),
                archiveUrl = chosenArchive.value
            )
        }

        // An animated work names no archive of its own, only its still, and the still sits on the
        // same upload path as the archive. Only the model's own id is trusted here: the graph can
        // carry a neighbour's still - the pager preloads, the user object carries other works - and
        // its archive must never be saved under this work's name.
        val still = found
            .mapNotNull { url -> UGOIRA_STILL_REGEX.find(url.trim().substringBefore('?')) }
            .firstOrNull { it.groupValues[3] == metadata.id }
        if (still != null) {
            val id = still.groupValues[3]
            val archiveUrl = still.groupValues[1] + UGOIRA_ARCHIVE_DIR +
                still.groupValues[2] + "/${id}_ugoira600x600.zip"
            Log.i(TAG, "Work $id: archive derived from the still in ${elapsedMs(startedAt)}ms")
            return WorkDownload(metadata = metadata.copy(id = id), pages = emptyList(), archiveUrl = archiveUrl)
        }

        val matches = found.mapNotNull { url -> ILLUST_URL_REGEX.find(url.trim().substringBefore('?')) }
        if (matches.isEmpty()) {
            Log.i(TAG, "No artwork URL in ${work.javaClass.name} for id ${metadata.id}, urls: ${found.take(6)}")
            return null
        }

        // The object graph can hold more than one work (a user object that carries other works, a
        // cached list), so the pages are taken from one id only: the one the model reports as its
        // own, else the one that owns the most pages - but only when that one is unambiguous.
        val ownId = metadata.id
        val byId = matches.groupBy { match -> match.groupValues[1] }
        val workId = when {
            byId.containsKey(ownId) -> ownId
            else -> {
                val most = byId.values.maxOf { it.size }
                val winners = byId.filterValues { it.size == most }
                if (winners.size != 1) {
                    Log.w(TAG, "Ambiguous work id in ${byId.keys}, showing no button for ${work.javaClass.name}")
                    return null
                }
                winners.keys.first()
            }
        }

        val pageIndexByUrl = sortedMapOf<Int, String>()
        for (match in byId.getValue(workId)) {
            val original = toOriginalUrl(match.value) ?: continue
            pageIndexByUrl.putIfAbsent(match.groupValues[2].toInt(), original)
        }
        if (pageIndexByUrl.isEmpty()) return null

        val pages = pageIndexByUrl.map { (index, url) ->
            PageItem(pageIndex = index, originalUrl = url, thumbnailUrl = toSquareUrl(url))
        }
        Log.i(TAG, "Work $workId: ${pages.size} page(s) in ${elapsedMs(startedAt)}ms")

        return WorkDownload(metadata = metadata.copy(id = workId), pages = pages)
    }

    /**
     * Picks the archive belonging to [ownId] and, when Pixiv offers several sizes of it, the
     * largest. The graph can carry other animated works, so a candidate that matches no known id
     * is only trusted when the graph names exactly one archive id.
     */
    private fun selectArchive(archives: List<MatchResult>, ownId: String): MatchResult? {
        if (archives.isEmpty()) return null
        val own = archives.filter { it.groupValues[1] == ownId }
        val candidates = when {
            own.isNotEmpty() -> own
            archives.map { it.groupValues[1] }.distinct().size == 1 -> archives
            else -> {
                Log.w(TAG, "Ambiguous animation archive in ${archives.map { it.groupValues[1] }}, showing no button")
                return null
            }
        }
        return candidates.maxByOrNull { archiveArea(it.value) }
    }

    private fun archiveArea(url: String): Int {
        val size = UGOIRA_SIZE_REGEX.find(url) ?: return 0
        val width = size.groupValues[1].toIntOrNull() ?: 0
        val height = size.groupValues[2].toIntOrNull() ?: 0
        return width * height
    }

    /**
     * Walks the work object and keeps every URL it serves from the image host. An obfuscated field
     * is only ever read for its value, never matched by name, so a release that renames `metaPages`
     * (or replaces the field with a getter) cannot hide the URLs from this walk.
     */
    private fun collectPximgUrls(
        value: Any?,
        depth: Int,
        seen: IdentityHashMap<Any, Boolean>,
        out: MutableList<String>
    ): Boolean {
        if (value == null || out.size >= MAX_FOUND_URLS) return false
        if (value is String) {
            if (value.contains(PXIMG_MARKER)) out.add(value)
            return false
        }
        if (depth >= MAX_WALK_DEPTH) return false

        when (value) {
            is Collection<*> -> return walkAll(value, depth, seen, out)
            is Array<*> -> return walkAll(value.toList(), depth, seen, out)
            is Map<*, *> -> return walkAll(value.values, depth, seen, out)
            is Number, is Boolean, is Char -> return false
        }

        val cls = value.javaClass
        if (cls.isEnum) return false
        if (SKIPPED_PACKAGE_PREFIXES.any { cls.name.startsWith(it) }) return false
        if (seen.size >= MAX_WALK_NODES) return true
        if (seen.put(value, true) != null) return false

        var hit = false
        var current: Class<*>? = cls
        while (current != null && current != Any::class.java) {
            for (field in current.declaredFields) {
                // Synthetic fields are the enclosing instance of an anonymous class, which drags
                // whole activities and adapters (and their other works) into the walk.
                if (Modifier.isStatic(field.modifiers) || field.isSynthetic) continue
                val member = try {
                    field.isAccessible = true
                    field.get(value)
                } catch (t: Throwable) {
                    null
                }
                if (collectPximgUrls(member, depth + 1, seen, out)) hit = true
            }
            current = current.superclass
        }
        return hit
    }

    /** Walks every child and reports whether any of them hit the node limit. */
    private fun walkAll(
        children: Collection<*>,
        depth: Int,
        seen: IdentityHashMap<Any, Boolean>,
        out: MutableList<String>
    ): Boolean {
        var hit = false
        for (child in children) {
            if (collectPximgUrls(child, depth + 1, seen, out)) hit = true
        }
        return hit
    }

    private fun elapsedMs(startedAt: Long): Long = (System.nanoTime() - startedAt) / 1_000_000

    private fun callMethod(target: Any, name: String): Any? =
        runCatching { target.javaClass.getMethod(name).invoke(target) }.getOrNull()

    private fun callString(target: Any, name: String): String? =
        (callMethod(target, name) as? String)?.takeIf { it.isNotBlank() }

    private fun callNumber(target: Any, name: String): Number? = callMethod(target, name) as? Number

    /**
     * The author only ever reaches the file name, so it keeps the old letter-based lookup instead of
     * earning a walk of its own. Those letters are not stable: on a release that renumbers them the
     * name falls back to "artist" and nothing else changes.
     */
    private fun artistName(work: Any): String? {
        val user = listOf("d", "user").firstNotNullOfOrNull { readMember(work, it) } ?: return null
        return listOf("b", "name").firstNotNullOfOrNull { readMember(user, it) as? String }
    }

    private fun readMember(target: Any, name: String): Any? = try {
        target.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(target)
    } catch (t: Throwable) {
        null
    }

    /**
     * Converts a resampled URL (`https://i.pximg.net/c/540x540_70/img-master/img/.../123_p0_master1200.jpg`)
     * into the original one (`https://i.pximg.net/img-original/img/.../123_p0.jpg`). The file
     * extension is kept as-is; callers retry with the flipped extension when it 404s.
     */
    private fun toOriginalUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        var url = raw.trim()

        val marker = "/img-original/"
        if (!url.contains(marker)) {
            val masterIndex = url.indexOf("/img-master/")
            if (masterIndex < 0) return null
            url = PXIMG_HOST + marker + url.substring(masterIndex + "/img-master/".length)
        }

        val slash = url.lastIndexOf('/')
        if (slash < 0) return null
        val dir = url.substring(0, slash + 1)
        val name = url.substring(slash + 1)
        val dot = name.lastIndexOf('.')
        val ext = if (dot > 0) name.substring(dot) else ".jpg"
        var base = if (dot > 0) name.substring(0, dot) else name
        base = base.replace(SAMPLE_SUFFIX_REGEX, "")
        if (base.isBlank()) return null
        return dir + base + ext
    }

    /**
     * Derives the square preview from an original URL
     * (`.../img-original/img/.../123_p0.jpg` -> `.../c/360x360_70/img-master/img/.../123_p0_square1200.jpg`),
     * so the picker does not need a second URL from the model.
     */
    private fun toSquareUrl(original: String): String? {
        val marker = "/img-original/"
        val markerIndex = original.indexOf(marker)
        if (markerIndex < 0) return null
        val path = original.substring(markerIndex + marker.length)
        val slash = path.lastIndexOf('/')
        if (slash < 0) return null
        val name = path.substring(slash + 1)
        val dot = name.lastIndexOf('.')
        if (dot <= 0) return null
        val base = name.substring(0, dot)
        val ext = name.substring(dot)
        return "$PXIMG_HOST/c/360x360_70/img-master/${path.substring(0, slash + 1)}${base}_square1200$ext"
    }

    private fun createDownloadIconDrawable(context: Context): Drawable {
        val sizePx = dpToPx(context, 24f).toInt().coerceAtLeast(48)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val strokeW = sizePx * 0.08f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            setShadowLayer(sizePx * 0.08f, 0f, sizePx * 0.03f, 0x90000000.toInt())
        }

        val cx = sizePx / 2f
        val arrowTop = sizePx * 0.16f
        val arrowBottom = sizePx * 0.58f
        val wingOffset = sizePx * 0.18f
        val wingH = sizePx * 0.15f

        canvas.drawLine(cx, arrowTop, cx, arrowBottom, paint)

        val arrowPath = Path().apply {
            moveTo(cx - wingOffset, arrowBottom - wingH)
            lineTo(cx, arrowBottom)
            lineTo(cx + wingOffset, arrowBottom - wingH)
        }
        canvas.drawPath(arrowPath, paint)

        val trayLeft = sizePx * 0.20f
        val trayRight = sizePx * 0.80f
        val trayBottom = sizePx * 0.80f
        val trayWing = sizePx * 0.10f

        val trayPath = Path().apply {
            moveTo(trayLeft, trayBottom - trayWing)
            lineTo(trayLeft, trayBottom)
            lineTo(trayRight, trayBottom)
            lineTo(trayRight, trayBottom - trayWing)
        }
        canvas.drawPath(trayPath, paint)

        return BitmapDrawable(context.resources, bitmap)
    }

    /**
     * Returns a human readable location on success, null on failure.
     *
     * API >= 29 goes through MediaStore (no permission needed). Below that the public Pictures
     * directory needs WRITE_EXTERNAL_STORAGE, which this app never requests on the detail screen,
     * so the app-specific external directory is used instead - no dialog, no SecurityException.
     */
    private fun saveToStorage(
        context: Context,
        input: InputStream,
        filename: String,
        mimeType: String,
        isArchive: Boolean
    ): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveToMediaStore(context, input, filename, mimeType, isArchive)
        } else {
            saveToAppPictures(context, input, filename, isArchive)
        }
    }

    private fun saveToMediaStore(
        context: Context,
        input: InputStream,
        filename: String,
        mimeType: String,
        isArchive: Boolean
    ): String? {
        // A zip is not an image: it goes to the Downloads collection, where the file manager and
        // the Downloads app can actually see it.
        val collection = if (isArchive) {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        val folder = if (isArchive) {
            "${Environment.DIRECTORY_DOWNLOADS}/Pixiv"
        } else {
            "${Environment.DIRECTORY_PICTURES}/Pixiv"
        }

        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri: Uri = resolver.insert(collection, contentValues)
            ?: run {
                Log.e(TAG, "MediaStore insert returned null for $filename")
                return null
            }

        try {
            resolver.openOutputStream(uri)?.use { out ->
                input.copyTo(out)
            } ?: throw IllegalStateException("openOutputStream returned null")
            contentValues.clear()
            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
            return "$folder/$filename"
        } catch (t: Throwable) {
            Log.e(TAG, "MediaStore write failed for $filename", t)
            runCatching { resolver.delete(uri, null, null) }
            return null
        }
    }

    private fun saveToAppPictures(context: Context, input: InputStream, filename: String, isArchive: Boolean): String? {
        val kind = if (isArchive) Environment.DIRECTORY_DOWNLOADS else Environment.DIRECTORY_PICTURES
        val base = context.getExternalFilesDir(kind) ?: File(context.filesDir, kind)
        val dir = File(base, "Pixiv")
        if (!dir.exists() && !dir.mkdirs()) {
            Log.e(TAG, "Cannot create directory $dir")
            return null
        }

        val file = File(dir, filename)
        return try {
            FileOutputStream(file).use { out -> input.copyTo(out) }
            file.absolutePath
        } catch (t: Throwable) {
            Log.e(TAG, "File write failed for $file", t)
            runCatching { file.delete() }
            null
        }
    }

    private fun showToast(context: Context, message: String) {
        mainHandler.post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun dpToPx(context: Context, dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        )
    }
}
