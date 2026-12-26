package app.sledgesune.extension.pixiv

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import app.sledgesune.extension.pixiv.aiflag.AiFilterConfig
import app.sledgesune.extension.pixiv.aiflag.AiHomeFilter
import app.sledgesune.extension.pixiv.aiflag.AiReason
import app.sledgesune.extension.pixiv.aiflag.AiVerdict
import app.sledgesune.extension.pixiv.ui.Strings
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * Lists the flagged works among your illustration and manga bookmarks, public and private, and removes the ticked
 * ones. Uses pixiv's app API with the app's own sign-in. Works only while the page is open.
 */
class AiBookmarksPage private constructor(private val activity: Activity, private val onBack: () -> Unit) {

    private val main = Handler(Looper.getMainLooper())

    /** One thread to scan, one to remove. */
    private val background = Executors.newFixedThreadPool(2)

    // Everything below is only touched on the main thread.
    private val all = ArrayList<DiscoveryFeedPatch.Work>()
    private val shown = ArrayList<Pair<DiscoveryFeedPatch.Work, AiVerdict>>()
    private val seen = HashSet<String>()
    private val ticked = HashSet<String>()
    private var scanning = false
    private var removing = false

    private val dark = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    private val textColor = if (dark) 0xFFEEEEEE.toInt() else 0xFF1F2937.toInt()
    private val barColor = if (dark) 0xFF1E1E1E.toInt() else 0xFFFFFFFF.toInt()

    private val status = label(14f)
    private val tickAll = label(14f, true)
    private val remove = label(14f, true)
    private val adapter = Adapter()

    private fun build(): View {
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(if (dark) 0xFF121212.toInt() else 0xFFF5F5F7.toInt())
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        root.addView(bar(
            label(24f).apply { text = "←"; contentDescription = Strings.back; setOnClickListener { onBack() } },
            label(18f, true).apply { text = Strings.aiBookmarks }
        ))
        status.setOnClickListener { if (!scanning && !removing) scan() }
        root.addView(status)
        root.addView(GridView(activity).apply {
            numColumns = 3
            horizontalSpacing = dp(2)
            verticalSpacing = dp(2)
            adapter = this@AiBookmarksPage.adapter
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        tickAll.setOnClickListener {
            val ids = shown.map { it.first.id }
            if (ticked.containsAll(ids)) ticked.clear() else ticked.addAll(ids)
            refresh()
        }
        remove.setTextColor(0xFFDC2626.toInt())
        remove.setOnClickListener { confirmRemove() }
        root.addView(bar(tickAll, View(activity).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) }, remove))

        root.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) = Unit
            override fun onViewDetachedFromWindow(view: View) {
                background.shutdownNow()
            }
        })
        scan()
        return root
    }

    private fun scan() {
        if (!AiFilterConfig.getEnabled(activity)) {
            status.text = Strings.aiBookmarksOff
            refresh()
            return
        }
        scanning = true
        all.clear()
        shown.clear()
        seen.clear()
        ticked.clear()
        status.text = Strings.aiBookmarksScanning(0)
        refresh()
        background.execute {
            var error: String? = null
            try {
                val user = DiscoveryFeedPatch.appUserId(activity) ?: throw Exception("not signed in to the app")
                for (restrict in listOf("public", "private")) {
                    var path: String? = "v1/user/bookmarks/illust?user_id=$user&restrict=$restrict&filter=for_android"
                    while (path != null) {
                        val request = path
                        val page = JSONObject(patiently { DiscoveryFeedPatch.appApi(activity, "GET", request, null) })
                        val batch = parse(page)
                        main.post {
                            all += batch
                            show(batch)
                            status.text = Strings.aiBookmarksScanning(all.size)
                            refresh()
                        }
                        // The sign-in goes along, so follow only pixiv's own address.
                        path = page.optString("next_url").takeIf { it.startsWith(DiscoveryFeedPatch.APP_API) }
                            ?.removePrefix(DiscoveryFeedPatch.APP_API)
                        Thread.sleep(PAUSE_MS)
                    }
                }
            } catch (_: InterruptedException) {
                return@execute
            } catch (t: Throwable) {
                error = t.message ?: t.toString()
            }
            main.post {
                scanning = false
                // Again from the start: an artist flagged halfway also counts for the works before that.
                shown.clear()
                show(all)
                status.text = error?.let { Strings.aiBookmarksFailed(all.size, it) }
                    ?: Strings.aiBookmarksDone(shown.size, all.size)
                refresh()
            }
        }
    }

    private fun show(works: List<DiscoveryFeedPatch.Work>) {
        for (work in works) {
            val verdict = AiFilterConfig.check(activity, work.info) ?: continue
            shown += work to verdict
            // A tag or the artist can be a wrong guess, and a removed bookmark is gone: tick only pixiv's own label.
            if (seen.add(work.id) && verdict.reason == AiReason.LABEL) ticked += work.id
        }
    }

    private fun confirmRemove() {
        val works = shown.map { it.first }.filter { it.id in ticked }
        if (works.isEmpty() || removing) return
        AlertDialog.Builder(activity)
            .setTitle(Strings.aiBookmarksRemove(works.size))
            .setMessage(Strings.aiBookmarksConfirm)
            .setNegativeButton(Strings.aiCancel, null)
            .setPositiveButton(Strings.aiBookmarksRemove(works.size)) { _, _ -> removeAll(works) }
            .show()
    }

    private fun removeAll(works: List<DiscoveryFeedPatch.Work>) {
        removing = true
        refresh()
        background.execute {
            var error: String? = null
            try {
                works.forEachIndexed { index, work ->
                    try {
                        patiently { DiscoveryFeedPatch.deleteBookmark(activity, work.id) }
                    } catch (t: Exception) {
                        // 404: no longer bookmarked, which is what we want.
                        if (t.message?.startsWith("HTTP 404") != true) throw t
                    }
                    main.post {
                        all.remove(work)
                        shown.removeAll { it.first === work }
                        ticked.remove(work.id)
                        status.text = Strings.aiBookmarksRemoving(index + 1, works.size)
                        refresh()
                    }
                    Thread.sleep(PAUSE_MS)
                }
            } catch (_: InterruptedException) {
                return@execute
            } catch (t: Throwable) {
                error = t.message ?: t.toString()
            }
            main.post {
                removing = false
                if (!scanning) status.text = Strings.aiBookmarksDone(shown.size, all.size)
                error?.let { Toast.makeText(activity, it, Toast.LENGTH_LONG).show() }
                refresh()
            }
        }
    }

    /** Waits and tries again when pixiv says there were too many requests. */
    private fun <T> patiently(request: () -> T): T {
        repeat(10) {
            try {
                return request()
            } catch (t: Exception) {
                val message = t.message.orEmpty()
                if (!message.contains("rate limit", true) && !message.startsWith("HTTP 429")) throw t
                main.post { status.text = Strings.aiBookmarksWaiting }
                Thread.sleep(30_000)
            }
        }
        return request()
    }

    private fun refresh() {
        tickAll.text = Strings.aiBookmarksTickAll
        remove.text = Strings.aiBookmarksRemove(ticked.size)
        remove.isEnabled = ticked.isNotEmpty() && !removing
        remove.alpha = if (remove.isEnabled) 1f else 0.4f
        adapter.notifyDataSetChanged()
    }

    private inner class Cell : FrameLayout(activity) {
        val image = DiscoveryFeedPatch.SquareImageView(activity).apply {
            scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
        }
        val reason = label(11f).apply {
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xB3000000.toInt())
            setPadding(dp(6), dp(3), dp(6), dp(3))
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        val tick = CheckBox(activity).apply { setBackgroundColor(0x80FFFFFF.toInt()) }

        init {
            val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
            addView(image, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, wrap))
            addView(reason, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, wrap, Gravity.BOTTOM))
            addView(tick, LayoutParams(wrap, wrap, Gravity.TOP or Gravity.END))
        }

        fun bind(work: DiscoveryFeedPatch.Work, verdict: AiVerdict) {
            DiscoveryFeedPatch.loadThumb(image, work.thumb)
            image.contentDescription = work.title
            image.setOnClickListener { DiscoveryFeedPatch.openWork(activity, work.id) }
            reason.text = when (verdict.reason) {
                AiReason.LABEL -> Strings.aiShortLabel
                AiReason.TAG -> "#${verdict.tag}"
                AiReason.ARTIST -> Strings.aiShortArtist(work.user)
            }
            tick.contentDescription = work.title
            tick.isChecked = work.id in ticked
            tick.setOnClickListener {
                if (!ticked.remove(work.id)) ticked.add(work.id)
                refresh()
            }
        }
    }

    private inner class Adapter : BaseAdapter() {
        override fun getCount() = shown.size
        override fun getItem(position: Int) = shown[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, recycled: View?, parent: ViewGroup): View =
            (recycled as? Cell ?: Cell()).also { it.bind(shown[position].first, shown[position].second) }
    }

    private fun bar(vararg views: View) = LinearLayout(activity).apply {
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(barColor)
        minimumHeight = dp(56)
        views.forEach(::addView)
    }

    private fun label(size: Float, bold: Boolean = false) = TextView(activity).apply {
        textSize = size
        setTextColor(textColor)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(16), dp(10), dp(16), dp(10))
    }

    private fun dp(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()

    companion object {
        /** Between requests, so pixiv doesn't start refusing them. */
        private const val PAUSE_MS = 400L

        fun build(activity: Activity, onBack: () -> Unit): View = AiBookmarksPage(activity, onBack).build()

        internal fun parse(page: JSONObject): List<DiscoveryFeedPatch.Work> {
            val works = page.getJSONArray("illusts")
            return (0 until works.length()).map(works::getJSONObject).map { json ->
                DiscoveryFeedPatch.Work().apply {
                    id = json.getLong("id").toString()
                    title = json.optString("title")
                    info = AiHomeFilter.infoOf(json)
                    userId = info.userId
                    user = info.userName
                    thumb = json.optJSONObject("image_urls")?.optString("square_medium")
                }
            }
        }
    }
}
