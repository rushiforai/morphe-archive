package io.github.kvmy666.gboardplus.extension.vault

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.inputmethodservice.InputMethodService
import android.text.Editable
import android.text.InputType
import android.text.Selection
import android.text.Spannable
import android.text.SpannableString
import android.text.TextUtils
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.clipimg.ClipImageFeature
import io.github.kvmy666.gboardplus.extension.clipimg.ClipboardImagePolicy
import io.github.kvmy666.gboardplus.extension.clipimg.ImageRowView
import io.github.kvmy666.gboardplus.extension.glyph.GlyphViews
import io.github.kvmy666.gboardplus.extension.search.ClipboardSearch
import io.github.kvmy666.gboardplus.extension.search.SearchGate
import io.github.kvmy666.gboardplus.extension.search.SearchState
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Clipboard vault popup, ported scene-by-scene from the module's
 * `showClipboardPopup`/`buildClipboardRow`/`showEntryOptions`.
 *
 * Text rows render exactly as in P1/C1. Image rows are no longer filtered: the body is the
 * shared [ImageRowView] (thumbnail + label + tap-to-paste) wrapped with the same `⋮` options
 * anchor the text rows use. The toolbar carries the module's second danger chip
 * (`Delete Images`) beside `Delete Texts`, and the image counter/budget readout sits above the
 * list. When `toolbar_use_icons` is true every chrome glyph is resolved through [GlyphViews];
 * emoji mode keeps the original strings and TextViews byte-for-byte.
 *
 * The store is reached only from a private single-thread executor; every view mutation
 * happens on the main thread via `View.post`. No clipboard or editor text is ever logged —
 * a failure logs its class name once, through [GbpLog].
 */
object VaultPopup {
    private const val UNDO_WINDOW_MS = 15_000L
    private const val PAGE_SIZE = 50

    /** Sort state persists across popups, exactly like the module's `clipSortMode` field. */
    @Volatile
    private var sortMode = ClipboardDatabase.SortMode.NEWEST

    /** One popup at a time; a second open dismisses the first. */
    @Volatile
    private var activePopup: PopupWindow? = null

    private object UI {
        val BG = Color.parseColor("#0F0F14")
        val SURFACE = Color.parseColor("#191921")
        val ELEVATED = Color.parseColor("#23232E")
        val ACCENT = Color.parseColor("#7C8AFF")
        val ACCENT_BG = Color.parseColor("#332E3BFF")
        val TEXT = Color.parseColor("#ECECF1")
        val TEXT_DIM = Color.parseColor("#9A9AB0")
        val DIVIDER = Color.parseColor("#2A2A36")
        val DANGER = Color.parseColor("#FF6B6B")
        val RIPPLE = Color.parseColor("#33FFFFFF")
    }

    /**
     * A chrome label whose prefix depends on the mode: emoji mode keeps the module's
     * `"<emoji>  <text>"` string; icon mode draws the glyph beside a plain label.
     */
    private class ChromeChip(
        val root: View,
        val label: TextView,
        private val emojiPrefix: String?
    ) {
        fun setLabel(text: String) {
            label.text = if (emojiPrefix != null) "$emojiPrefix  $text" else text
        }

        fun setColor(color: Int) {
            label.setTextColor(color)
        }
    }

    @JvmStatic
    fun show(
        context: Context,
        service: InputMethodService,
        anchor: View,
        db: ClipboardDatabase
    ) {
        // Daemon worker: the popup's dismiss path shuts it down, but a popup that never showed
        // must not keep the process (or a test worker) alive.
        val executor: ExecutorService = Executors.newSingleThreadExecutor { r ->
            Thread(r, "gbp-vault").apply { isDaemon = true }
        }
        try {
            try { activePopup?.dismiss() } catch (_: Throwable) {}

            val dp = context.resources.displayMetrics.density
            fun px(v: Float): Int = (v * dp).toInt()

            val popupWidth = anchor.width.takeIf { it > 0 }
                ?: context.resources.displayMetrics.widthPixels
            val fullText = GbpPrefs.bool(context, "clip_full_text_enabled")
            val iconMode = GbpPrefs.bool(context, "toolbar_use_icons")
            val imagesEnabled = GbpPrefs.bool(context, "clip_images_enabled")
            val imgMaxBytes = GbpPrefs.int(context, "clip_img_max_mb").toLong() * 1024L * 1024L

            // Emoji mode builds the original TextViews; icon mode asks GlyphViews for the
            // mapped drawable. A missing resource falls back to the emoji.
            fun chip(
                name: String,
                emoji: String,
                text: String,
                tint: Int,
                iconPx: Float,
                textSp: Float
            ): ChromeChip {
                if (iconMode) {
                    val c = GlyphViews.chip(context, name, emoji, text, tint, px(iconPx), textSp)
                    return ChromeChip(c.root, c.label, null)
                }
                val tv = TextView(context).apply {
                    this.text = "$emoji  $text"
                    textSize = textSp
                    setTextColor(tint)
                }
                return ChromeChip(tv, tv, emoji)
            }

            val outerContainer = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = roundTop(UI.BG, 22f * dp)
                clipToOutline = true
            }

            // ── Header: title + close ──
            val headerRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(px(16f), px(12f), px(10f), px(8f))
            }
            val titleLabel: View = if (iconMode) {
                val c = GlyphViews.chip(
                    context, "ic_clipboard", "📋", "Clipboard history",
                    UI.TEXT, px(18f), 15f
                )
                c.label.typeface = Typeface.DEFAULT_BOLD
                c.root.layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                c.root
            } else {
                TextView(context).apply {
                    text = "📋  Clipboard history"
                    setTextColor(UI.TEXT)
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                }
            }
            val closeBtn: View = if (iconMode) {
                GlyphViews.iconView(
                    context, "ic_lucide_x", "✕", UI.TEXT_DIM, px(20f)
                ).apply {
                    // Size the view to the full hit target; the 8dp padding leaves the 20dp
                    // glyph content intact instead of squeezing it into a 20dp box.
                    layoutParams = LinearLayout.LayoutParams(px(36f), px(36f))
                    minimumWidth = px(36f)
                    minimumHeight = px(36f)
                    setPadding(px(8f), px(8f), px(8f), px(8f))
                }
            } else {
                TextView(context).apply {
                    text = "✕"
                    textSize = 15f
                    gravity = Gravity.CENTER
                    setTextColor(UI.TEXT_DIM)
                    minWidth = px(36f)
                    minHeight = px(36f)
                    background = ripple(null, 18f * dp)
                }
            }
            headerRow.addView(titleLabel)
            headerRow.addView(closeBtn)
            outerContainer.addView(headerRow)

            // ── Segmented tabs: All | Favorites ──
            var showFavoritesOnly = false
            var displayLimit = PAGE_SIZE
            var searchQuery = ""

            val tabStrip = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                background = roundRect(UI.SURFACE, 12f * dp)
                setPadding(px(3f), px(3f), px(3f), px(3f))
            }
            fun tab(name: String, emoji: String, label: String): ChromeChip {
                val c = chip(name, emoji, label, UI.TEXT_DIM, 18f, 12f)
                when (val root = c.root) {
                    is LinearLayout -> root.gravity = Gravity.CENTER
                    is TextView -> root.gravity = Gravity.CENTER
                }
                c.root.setPadding(0, px(8f), 0, px(8f))
                c.label.gravity = Gravity.CENTER
                c.root.layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                return c
            }
            // Emoji-mode typo fix: the old "🐈‍⬛ All" read as a black cat.
            val tabAll = tab("ic_lucide_list", "🗂️", "All")
            val tabFav = tab("ic_lucide_heart", "❣️", "Favorites")
            tabStrip.addView(tabAll.root)
            tabStrip.addView(tabFav.root)
            outerContainer.addView(tabStrip, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(px(14f), 0, px(14f), px(8f)) })

            // ── Collapsible search row (hidden until 🔍 is tapped) ──
            // The field is display-only for keystrokes: Gboard types into the redirected
            // editor ([SearchState.editor]); [syncFromEditor] mirrors it here.
            val searchRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundRect(UI.SURFACE, 12f * dp)
                setPadding(px(12f), 0, px(4f), 0)
                visibility = View.GONE
            }
            val searchField = EditText(context).apply {
                hint = "Search clipboard…"
                setHintTextColor(UI.TEXT_DIM)
                setTextColor(UI.TEXT)
                textSize = 14f
                background = null
                isSingleLine = true
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                imeOptions = EditorInfo.IME_ACTION_SEARCH
                setPadding(0, px(10f), 0, px(10f))
            }
            val searchClear: View = if (iconMode) {
                GlyphViews.iconView(
                    context, "ic_lucide_x", "✕", UI.TEXT_DIM, px(18f)
                ).apply {
                    // 32dp hit target, 7dp padding, 18dp glyph content.
                    layoutParams = LinearLayout.LayoutParams(px(32f), px(32f))
                    minimumWidth = px(32f)
                    minimumHeight = px(32f)
                    setPadding(px(7f), px(7f), px(7f), px(7f))
                    visibility = View.GONE
                }
            } else {
                TextView(context).apply {
                    text = "✕"
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setTextColor(UI.TEXT_DIM)
                    minWidth = px(32f)
                    minHeight = px(32f)
                    background = ripple(null, 16f * dp)
                    visibility = View.GONE
                }
            }
            searchRow.addView(searchField, LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ))
            searchRow.addView(searchClear)
            outerContainer.addView(searchRow, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(px(14f), 0, px(14f), px(8f)) })

            fun paintTab(tabView: ChromeChip, active: Boolean) {
                tabView.root.background =
                    if (active) roundRect(UI.ACCENT_BG, 9f * dp) else null
                tabView.setColor(if (active) UI.ACCENT else UI.TEXT_DIM)
            }
            fun updateTabs() {
                paintTab(tabAll, !showFavoritesOnly)
                paintTab(tabFav, showFavoritesOnly)
            }

            // ── Toolbar: sort cycle + two type-scoped delete chips ──
            // Icon mode drops the decorative emoji from the labels; emoji mode keeps today's.
            val sortLabels = if (iconMode) {
                listOf("Newest", "Oldest", "Pinned first", "Favorites first")
            } else {
                listOf("Newest ↓", "Oldest ↑", "📌 First", "❣️ First")
            }
            val sortModes = listOf(
                ClipboardDatabase.SortMode.NEWEST,
                ClipboardDatabase.SortMode.OLDEST,
                ClipboardDatabase.SortMode.PINNED_FIRST,
                ClipboardDatabase.SortMode.FAVORITES_FIRST
            )
            val chipR = 10f * dp
            val sortRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(px(14f), 0, px(14f), px(8f))
            }
            val sortChip = chip(
                "ic_lucide_arrow_up_down", "⇅",
                sortLabels[sortModes.indexOf(sortMode).coerceAtLeast(0)],
                UI.TEXT, 14f, 11f
            )
            sortChip.root.setPadding(px(12f), px(7f), px(12f), px(7f))
            sortChip.root.background = ripple(UI.SURFACE, chipR)
            val searchChip = chip("ic_lucide_search", "🔍", "Search", UI.TEXT, 14f, 11f)
            searchChip.root.setPadding(px(12f), px(7f), px(12f), px(7f))
            searchChip.root.background = ripple(UI.SURFACE, chipR)
            // The single "Delete all" is now two type-scoped buttons. They must NEVER touch
            // the other type — that is the highest-risk regression in this feature, and it is
            // enforced in SQL by softDeleteAll(kind) rather than trusted to the caller.
            fun dangerChip(label: String): ChromeChip {
                val c = chip("ic_lucide_trash_2", "🗑", label, UI.DANGER, 14f, 11f)
                c.root.setPadding(px(10f), px(7f), px(10f), px(7f))
                c.root.background = ripple(Color.parseColor("#1FFF6B6B"), chipR)
                return c
            }
            val deleteTexts = dangerChip("Texts")
            val deleteImages = dangerChip("Images")
            sortRow.addView(sortChip.root)
            sortRow.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            sortRow.addView(searchChip.root)
            sortRow.addView(View(context), LinearLayout.LayoutParams(px(6f), 1))
            sortRow.addView(deleteTexts.root)
            sortRow.addView(View(context), LinearLayout.LayoutParams(px(6f), 1))
            sortRow.addView(deleteImages.root)
            outerContainer.addView(sortRow)

            // ── Undo bar (hidden until a delete arms it) ──
            var pendingDeadline = 0L
            var pendingLabel = ""

            val undoBar = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                visibility = View.GONE
                background = roundRect(UI.ELEVATED, 12f * dp, UI.DIVIDER, px(1f))
                setPadding(px(14f), px(9f), px(8f), px(9f))
            }
            val undoLabel = TextView(context).apply {
                setTextColor(UI.TEXT)
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }
            val undoChip = chip("ic_undo_button", "↩", "Undo", UI.ACCENT, 14f, 12f)
            undoChip.label.typeface = Typeface.DEFAULT_BOLD
            undoChip.root.setPadding(px(12f), px(6f), px(12f), px(6f))
            undoChip.root.background = ripple(null, 10f * dp)
            undoBar.addView(undoLabel)
            undoBar.addView(undoChip.root)
            outerContainer.addView(undoBar, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(px(14f), 0, px(14f), px(8f)) })

            // ── Counters: "Images: 34 items, 41.2 MB / 100.0 MB" ──
            // The spec puts this in the settings app; it lives here because the store sits in
            // Gboard's private data dir, which the module's own process cannot read.
            val statsLabel = TextView(context).apply {
                setTextColor(UI.TEXT_DIM)
                textSize = 10f
                setPadding(px(16f), 0, px(16f), px(6f))
            }
            outerContainer.addView(statsLabel)

            // ── Scrollable list ──
            val scrollView = ScrollView(context).apply {
                isVerticalScrollBarEnabled = false
                setPadding(px(10f), 0, px(10f), px(8f))
                clipToPadding = false
            }
            val listContainer = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
            }
            scrollView.addView(listContainer)
            outerContainer.addView(scrollView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))

            // Full height covers the keyboard (fine for browsing clips); when search opens we
            // LIFT the popup above the keyboard so the keys are usable.
            val fullHeight = px(360f)
            val searchHeight = px(300f)

            // Non-focusable: the popup must not take IME focus or the keyboard hides.
            val popup = PopupWindow(
                outerContainer, popupWidth, fullHeight, false
            ).apply {
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                isOutsideTouchable = true
                isTouchable = true
                elevation = 16f * dp
            }

            fun optButton(): View = if (iconMode) {
                GlyphViews.iconView(
                    context, "ic_lucide_ellipsis_vertical", "⋮", UI.TEXT_DIM, px(20f)
                ).apply {
                    minimumWidth = px(34f)
                    minimumHeight = px(34f)
                    background = ripple(null, 17f * dp)
                }
            } else {
                TextView(context).apply {
                    text = "⋮"
                    textSize = 18f
                    setTextColor(UI.TEXT_DIM)
                    gravity = Gravity.CENTER
                    minWidth = px(34f)
                    minHeight = px(34f)
                    background = ripple(null, 17f * dp)
                }
            }

            // Mutually recursive row/list helpers are assigned through local function refs.
            lateinit var reloadList: () -> Unit
            lateinit var buildRow: (ClipboardDatabase.Entry, List<IntRange>) -> Unit
            lateinit var showOptions: (ClipboardDatabase.Entry, View) -> Unit

            buildRow = { entry, ranges ->
                try {
                    if (entry.isImage) {
                        // Image body comes from the shared factory (thumbnail + label + tap
                        // paste); the vault owns the card and the `⋮` options anchor. A null
                        // build still renders the label, so an occupant never vanishes (C9).
                        val row = LinearLayout(context).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            background = ripple(UI.SURFACE, 14f * dp)
                        }
                        val body = ImageRowView.build(context, entry, service) {
                            try { popup.dismiss() } catch (t: Throwable) {
                                GbpLog.once(
                                    "vault:imgPaste",
                                    "vault image paste callback failed ${t.javaClass.simpleName}"
                                )
                            }
                        }
                        if (body != null) {
                            row.addView(body, LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            ))
                        } else {
                            val label = TextView(context).apply {
                                text = ClipboardImagePolicy.rowLabel(
                                    entry.imgW, entry.imgH, entry.imgBytes,
                                    entry.isAnimated, entry.isScreenshot
                                )
                                setTextColor(UI.TEXT_DIM)
                                textSize = 14f
                                maxLines = 1
                                ellipsize = TextUtils.TruncateAt.END
                                setPadding(px(14f), px(11f), 0, px(11f))
                            }
                            row.addView(label, LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            ))
                        }
                        val optBtn = optButton()
                        row.addView(optBtn)
                        optBtn.setOnClickListener { showOptions(entry, optBtn) }
                        listContainer.addView(row, LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { setMargins(0, px(3f), 0, px(3f)) })
                    } else {
                        val row = LinearLayout(context).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            background = ripple(UI.SURFACE, 14f * dp)
                            setPadding(px(14f), px(11f), px(6f), px(11f))
                        }
                        val badge: View = if (iconMode) {
                            when {
                                entry.isPinned -> GlyphViews.iconView(
                                    context, "ic_lucide_pin", "📌", UI.TEXT, px(15f)
                                ).apply { setPadding(0, 0, px(6f), 0) }
                                entry.isFavorite -> GlyphViews.iconView(
                                    context, "ic_lucide_heart", "❣️", UI.ACCENT, px(15f)
                                ).apply { setPadding(0, 0, px(6f), 0) }
                                else -> TextView(context)
                            }
                        } else {
                            TextView(context).apply {
                                // Emoji-mode typo fix: favorites used ★ here; the rest of the
                                // app uses ❣️.
                                text = when {
                                    entry.isPinned -> "📌"
                                    entry.isFavorite -> "❣️"
                                    else -> ""
                                }
                                setTextColor(
                                    if (entry.isFavorite && !entry.isPinned) UI.ACCENT else UI.TEXT
                                )
                                textSize = 13f
                                setPadding(
                                    0, 0,
                                    if (entry.isPinned || entry.isFavorite) px(6f) else 0,
                                    0
                                )
                            }
                        }
                        val textView = TextView(context).apply {
                            text = if (ranges.isEmpty()) entry.text else highlight(entry.text, ranges)
                            setTextColor(UI.TEXT)
                            textSize = 14f
                            if (fullText) {
                                maxLines = Int.MAX_VALUE
                                ellipsize = null
                            } else {
                                maxLines = 3
                                ellipsize = TextUtils.TruncateAt.END
                            }
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                        }
                        val optBtn = optButton()
                        row.addView(badge)
                        row.addView(textView)
                        row.addView(optBtn)
                        row.setOnClickListener {
                            try {
                                service.currentInputConnection?.commitText(entry.text, 1)
                                popup.dismiss()
                            } catch (t: Throwable) {
                                GbpLog.once(
                                    "vault:commit",
                                    "vault commit failed ${t.javaClass.simpleName}"
                                )
                            }
                        }
                        optBtn.setOnClickListener { showOptions(entry, optBtn) }
                        listContainer.addView(row, LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { setMargins(0, px(3f), 0, px(3f)) })
                    }
                } catch (t: Throwable) {
                    GbpLog.once("vault:row", "vault row failed ${t.javaClass.simpleName}")
                }
            }

            showOptions = { entry, anchorView ->
                try {
                    val optContainer = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        background = roundRect(UI.ELEVATED, 16f * dp, UI.DIVIDER, px(1f))
                        clipToOutline = true
                        setPadding(px(6f), px(6f), px(6f), px(6f))
                    }
                    val optPopup = PopupWindow(
                        optContainer, px(176f), LinearLayout.LayoutParams.WRAP_CONTENT, true
                    ).apply {
                        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                        isOutsideTouchable = true
                        elevation = 20f * dp
                    }
                    fun runOnDb(action: () -> Unit) {
                        executor.submit {
                            try {
                                action()
                                anchorView.post { reloadList() }
                            } catch (t: Throwable) {
                                GbpLog.once(
                                    "vault:option",
                                    "vault option failed ${t.javaClass.simpleName}"
                                )
                            }
                        }
                    }
                    fun optRow(
                        glyph: String,
                        emoji: String,
                        label: String,
                        danger: Boolean,
                        action: () -> Unit
                    ): View {
                        val tint = if (danger) UI.DANGER else UI.TEXT
                        val view: View = if (iconMode) {
                            GlyphViews.chip(context, glyph, emoji, label, tint, px(16f), 14f).root
                        } else {
                            TextView(context).apply {
                                text = "$emoji  $label"
                                setTextColor(tint)
                                textSize = 14f
                            }
                        }
                        view.background = ripple(null, 10f * dp)
                        view.setPadding(px(14f), px(11f), px(14f), px(11f))
                        view.setOnClickListener {
                            try { optPopup.dismiss() } catch (_: Throwable) {}
                            action()
                        }
                        return view
                    }
                    optContainer.addView(
                        optRow(
                            if (entry.isPinned) "ic_lucide_pin_off" else "ic_lucide_pin",
                            "📌", if (entry.isPinned) "Unpin" else "Pin", false
                        ) {
                            runOnDb { db.togglePin(entry.id) }
                        },
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    )
                    optContainer.addView(
                        optRow(
                            if (entry.isFavorite) "ic_lucide_heart_off" else "ic_lucide_heart",
                            "❣️", if (entry.isFavorite) "Unfavorite" else "Favorite", false
                        ) {
                            runOnDb { db.toggleFavorite(entry.id) }
                        },
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    )
                    optContainer.addView(
                        optRow("ic_lucide_trash_2", "🗑", "Delete", true) {
                            runOnDb {
                                // Hard-delete the row, then unlink the image bytes only when
                                // that row held the last reference (text returns null).
                                val hash = db.delete(entry.id)
                                if (hash != null) {
                                    ClipImageFeature.releaseHashes(context, listOf(hash))
                                }
                            }
                        },
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    )
                    optPopup.showAsDropDown(anchorView)
                } catch (t: Throwable) {
                    GbpLog.once("vault:options", "vault options failed ${t.javaClass.simpleName}")
                }
            }

            reloadList = {
                executor.submit {
                    try {
                        // Images are part of the vault now; only tombstones are filtered by
                        // the database query itself.
                        val all = db.getAll(sortMode, showFavoritesOnly)
                        val query = searchQuery
                        // When searching, rank by relevance (overrides sort mode); otherwise
                        // keep the sort-mode order and render plain (no highlight) rows.
                        val rows: List<Pair<ClipboardDatabase.Entry, List<IntRange>>> =
                            if (query.isBlank()) all.map { it to emptyList() }
                            else ClipboardSearch.search(all, query).map { it.entry to it.matchRanges }

                        // Cost readout, computed on the DB thread with the rest of the query.
                        val imgCount = db.countLive(ClipboardDatabase.KIND_IMAGE)
                        val imgBytes = db.liveImageBytes()
                        val hint = ClipImageFeature.budgetHint()
                        statsLabel.post {
                            statsLabel.visibility =
                                if (imagesEnabled || imgCount > 0) View.VISIBLE else View.GONE
                            statsLabel.text = if (hint != null) hint else {
                                "Images: $imgCount item${if (imgCount == 1) "" else "s"}, " +
                                    "${ClipboardImagePolicy.formatBytes(imgBytes)} / " +
                                    ClipboardImagePolicy.formatBytes(imgMaxBytes)
                            }
                            statsLabel.setTextColor(if (hint != null) UI.DANGER else UI.TEXT_DIM)
                        }

                        listContainer.post {
                            try {
                                listContainer.removeAllViews()
                                if (rows.isEmpty()) {
                                    listContainer.addView(TextView(context).apply {
                                        text = when {
                                            query.isNotBlank() -> "No matches for \"$query\""
                                            showFavoritesOnly ->
                                                "No favorites yet. Long-press an entry and tap the heart."
                                            else -> "No clipboard history yet"
                                        }
                                        setTextColor(UI.TEXT_DIM)
                                        textSize = 14f
                                        gravity = Gravity.CENTER
                                        setPadding(px(16f), px(40f), px(16f), px(40f))
                                    })
                                } else {
                                    val shown = displayLimit.coerceAtMost(rows.size)
                                    rows.take(shown).forEach { (entry, ranges) ->
                                        buildRow(entry, ranges)
                                    }
                                    val remaining = rows.size - shown
                                    if (remaining > 0) {
                                        val more = remaining.coerceAtMost(PAGE_SIZE)
                                        val moreView: View = if (iconMode) {
                                            val c = GlyphViews.chip(
                                                context, "ic_lucide_chevrons_down", "♾️",
                                                "Load $more more ($remaining left)",
                                                UI.ACCENT, px(16f), 13f
                                            )
                                            c.root.gravity = Gravity.CENTER
                                            c.root.background = ripple(UI.SURFACE, 12f * dp)
                                            c.root.setPadding(0, px(12f), 0, px(12f))
                                            c.root.layoutParams = LinearLayout.LayoutParams(
                                                LinearLayout.LayoutParams.MATCH_PARENT,
                                                LinearLayout.LayoutParams.WRAP_CONTENT
                                            ).apply { setMargins(0, px(6f), 0, px(2f)) }
                                            c.root.setOnClickListener {
                                                displayLimit += PAGE_SIZE
                                                reloadList()
                                            }
                                            c.root
                                        } else {
                                            TextView(context).apply {
                                                text = "♾️  Load $more more  ($remaining left)"
                                                setTextColor(UI.ACCENT)
                                                textSize = 13f
                                                gravity = Gravity.CENTER
                                                background = ripple(UI.SURFACE, 12f * dp)
                                                setPadding(0, px(12f), 0, px(12f))
                                                layoutParams = LinearLayout.LayoutParams(
                                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                                ).apply { setMargins(0, px(6f), 0, px(2f)) }
                                                setOnClickListener {
                                                    displayLimit += PAGE_SIZE
                                                    reloadList()
                                                }
                                            }
                                        }
                                        listContainer.addView(moreView)
                                    }
                                }
                            } catch (t: Throwable) {
                                GbpLog.once(
                                    "vault:render",
                                    "vault render failed ${t.javaClass.simpleName}"
                                )
                            }
                        }
                    } catch (t: Throwable) {
                        GbpLog.once("vault:reload", "vault reload failed ${t.javaClass.simpleName}")
                    }
                }
            }

            fun commitPendingDeleteBlocking() {
                try {
                    // Commit text + image tombstones and unlink released image bytes whose
                    // refcount reached zero. One owner for the 15 s window in this file.
                    ClipImageFeature.commitPendingDelete(context)
                } catch (t: Throwable) {
                    GbpLog.once(
                        "vault:commitDelete",
                        "vault commit delete failed ${t.javaClass.simpleName}"
                    )
                }
            }

            val undoTicker = object : Runnable {
                override fun run() {
                    try {
                        val remain = ((pendingDeadline - System.currentTimeMillis()) / 1000L).toInt()
                        if (remain <= 0) {
                            executor.submit { commitPendingDeleteBlocking() }
                            undoBar.visibility = View.GONE
                            reloadList()
                            return
                        }
                        undoLabel.text = "$pendingLabel (${remain}s)"
                        undoBar.postDelayed(this, 250L)
                    } catch (t: Throwable) {
                        GbpLog.once("vault:ticker", "vault ticker failed ${t.javaClass.simpleName}")
                    }
                }
            }

            fun hideUndo() {
                undoBar.removeCallbacks(undoTicker)
                undoBar.visibility = View.GONE
            }

            fun armUndo(kind: Int, count: Int, deadline: Long) {
                pendingDeadline = deadline
                pendingLabel = if (kind == ClipboardDatabase.KIND_IMAGE) {
                    "Deleted $count image${if (count == 1) "" else "s"}"
                } else {
                    "Deleted $count text${if (count == 1) "" else "s"}"
                }
                undoBar.visibility = View.VISIBLE
                undoBar.removeCallbacks(undoTicker)
                undoTicker.run()
            }

            closeBtn.setOnClickListener { popup.dismiss() }

            tabAll.root.setOnClickListener {
                if (showFavoritesOnly) {
                    showFavoritesOnly = false
                    displayLimit = PAGE_SIZE
                    updateTabs()
                    reloadList()
                }
            }
            tabFav.root.setOnClickListener {
                if (!showFavoritesOnly) {
                    showFavoritesOnly = true
                    displayLimit = PAGE_SIZE
                    updateTabs()
                    reloadList()
                }
            }
            sortChip.root.setOnClickListener {
                val idx = (sortModes.indexOf(sortMode) + 1) % sortModes.size
                sortMode = sortModes[idx]
                sortChip.setLabel(sortLabels[idx])
                displayLimit = PAGE_SIZE
                reloadList()
            }

            // ── Search wiring ──
            fun styleSearchChip(active: Boolean) {
                searchChip.setColor(if (active) UI.ACCENT else UI.TEXT)
                searchChip.root.background =
                    ripple(if (active) UI.ACCENT_BG else UI.SURFACE, chipR)
            }
            val searchDebounce = Runnable {
                displayLimit = PAGE_SIZE
                reloadList()
            }
            searchField.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    searchQuery = s?.toString().orEmpty()
                    searchClear.visibility = if (searchQuery.isEmpty()) View.GONE else View.VISIBLE
                    searchField.removeCallbacks(searchDebounce)
                    searchField.postDelayed(searchDebounce, 120L)
                }
            })

            // Mirror the redirected editor's text into the visible field; the field's
            // TextWatcher then updates the query and re-runs the filter. setText() does not
            // pass back through the redirect, so there is no recursion.
            fun syncFromEditor() {
                val ic = SearchState.editor as? BaseInputConnection ?: return
                val text = try {
                    ic.editable?.toString() ?: ""
                } catch (t: Throwable) {
                    GbpLog.once(
                        "vault:searchRead",
                        "vault search read failed ${t.javaClass.simpleName}"
                    )
                    return
                }
                searchField.post {
                    if (searchField.text?.toString() == text) return@post
                    searchField.setText(text)
                    searchField.setSelection(text.length)
                }
            }

            fun openSearch() {
                searchRow.visibility = View.VISIBLE
                styleSearchChip(true)
                // Self-contained editor that RETAINS text. fullEditor=true disables
                // BaseInputConnection's dummy mode (which turns commitText into key events
                // and clears the buffer); we back it with our own persistent Editable so
                // commit/compose/delete accumulate normally. Needs no focus.
                val buffer = Editable.Factory.getInstance().newEditable("")
                    .apply { Selection.setSelection(this, 0) }
                SearchState.editor = object : BaseInputConnection(searchField, true) {
                    override fun getEditable(): Editable = buffer
                }
                SearchState.onEdit = { syncFromEditor() }
                SearchState.active = true
                searchField.isCursorVisible = true
                searchField.requestFocus()
                // CRITICAL: keys live BELOW the lifted panel, i.e. OUTSIDE it. With
                // outside-touch dismissal on, the first key tap would close the popup and
                // leak the keystroke to the app. Disable it so the keyboard stays usable and
                // the redirect stays armed; the ✕ / result tap still close the popup.
                popup.isOutsideTouchable = false
                // Lift the panel to sit ON TOP OF the keyboard so the keys show below.
                val kbH = anchor.rootView?.height?.takeIf { it > 0 } ?: searchHeight
                try {
                    popup.update(0, kbH, popupWidth, searchHeight)
                } catch (t: Throwable) {
                    GbpLog.once(
                        "vault:searchLift",
                        "vault search lift failed ${t.javaClass.simpleName}"
                    )
                }
            }

            fun closeSearch(clearText: Boolean) {
                SearchGate.deactivate()
                popup.isOutsideTouchable = true
                searchRow.visibility = View.GONE
                styleSearchChip(false)
                if (clearText && searchQuery.isNotEmpty()) searchField.setText("")
                // Drop the panel back over the keyboard.
                try {
                    popup.update(0, anchor.height, popupWidth, fullHeight)
                } catch (t: Throwable) {
                    GbpLog.once(
                        "vault:searchDrop",
                        "vault search drop failed ${t.javaClass.simpleName}"
                    )
                }
            }

            searchClear.setOnClickListener {
                try {
                    (SearchState.editor as? BaseInputConnection)?.editable?.clear()
                } catch (t: Throwable) {
                    GbpLog.once(
                        "vault:searchClear",
                        "vault search clear failed ${t.javaClass.simpleName}"
                    )
                }
                searchField.setText("")
            }
            searchChip.root.setOnClickListener {
                if (searchRow.visibility == View.VISIBLE) closeSearch(clearText = true) else openSearch()
            }

            // ── Delete + 15-second soft-delete undo ──
            fun deleteAllOfKind(kind: Int) {
                executor.submit {
                    try {
                        // One pending batch at a time: a second delete commits the first.
                        if (db.hasPendingDelete()) commitPendingDeleteBlocking()
                        val deadline = System.currentTimeMillis() + UNDO_WINDOW_MS
                        val n = db.softDeleteAll(kind, deadline)
                        undoBar.post {
                            if (n > 0) armUndo(kind, n, deadline) else hideUndo()
                            reloadList()
                        }
                    } catch (t: Throwable) {
                        GbpLog.once("vault:delete", "vault delete failed ${t.javaClass.simpleName}")
                    }
                }
            }

            deleteTexts.root.setOnClickListener {
                deleteAllOfKind(ClipboardDatabase.KIND_TEXT)
            }
            deleteImages.root.setOnClickListener {
                deleteAllOfKind(ClipboardDatabase.KIND_IMAGE)
            }

            undoChip.root.setOnClickListener {
                hideUndo()
                executor.submit {
                    try {
                        db.undoPendingDelete()
                        undoBar.post { reloadList() }
                    } catch (t: Throwable) {
                        GbpLog.once("vault:undo", "vault undo failed ${t.javaClass.simpleName}")
                    }
                }
            }

            undoBar.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {}
                override fun onViewDetachedFromWindow(v: View) {
                    undoBar.removeCallbacks(undoTicker)
                }
            })

            // Resume a batch left pending by a previous popup/process. The deadline is
            // absolute: expired commits, still-live re-arms with the time actually left.
            executor.submit {
                try {
                    if (!db.hasPendingDelete()) return@submit
                    val deadline = db.pendingDeadline()
                    val kind = db.pendingKind()
                    val n = db.countPending()
                    if (System.currentTimeMillis() >= deadline) {
                        commitPendingDeleteBlocking()
                        undoBar.post { hideUndo(); reloadList() }
                    } else {
                        undoBar.post { armUndo(kind, n, deadline) }
                    }
                } catch (t: Throwable) {
                    GbpLog.once("vault:resume", "vault resume failed ${t.javaClass.simpleName}")
                }
            }

            popup.setOnDismissListener {
                try { undoBar.removeCallbacks(undoTicker) } catch (_: Throwable) {}
                try { executor.shutdown() } catch (_: Throwable) {}
                // Never leave the IC redirected once the popup is gone.
                SearchGate.deactivate()
                if (activePopup === popup) activePopup = null
            }

            updateTabs()
            reloadList()
            activePopup = popup
            anchor.post {
                try {
                    popup.showAtLocation(anchor, Gravity.BOTTOM or Gravity.START, 0, anchor.height)
                } catch (t: Throwable) {
                    GbpLog.once("vault:anchor", "vault anchor failed ${t.javaClass.simpleName}")
                }
            }
        } catch (t: Throwable) {
            try { executor.shutdown() } catch (_: Throwable) {}
            GbpLog.once("vault:show", "vault show failed ${t.javaClass.simpleName}")
        }
    }

    // Bold + accent-tint the matched character ranges. Ranges are clamped to the text
    // length so they stay valid even if the row is later truncated for display.
    private fun highlight(text: String, ranges: List<IntRange>): CharSequence {
        val span = SpannableString(text)
        val len = text.length
        for (r in ranges) {
            val start = r.first.coerceIn(0, len)
            val end = (r.last + 1).coerceIn(start, len)
            if (start >= end) continue
            span.setSpan(
                StyleSpan(Typeface.BOLD), start, end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            span.setSpan(
                ForegroundColorSpan(UI.ACCENT), start, end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        return span
    }

    // Solid rounded rectangle.
    private fun roundRect(
        color: Int,
        radius: Float,
        strokeColor: Int? = null,
        strokeWidthPx: Int = 0
    ): GradientDrawable = GradientDrawable().apply {
        cornerRadius = radius
        setColor(color)
        if (strokeColor != null && strokeWidthPx > 0) setStroke(strokeWidthPx, strokeColor)
    }

    // Rounded only on the top edge (for the bottom-anchored sheet).
    private fun roundTop(color: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            cornerRadii = floatArrayOf(radius, radius, radius, radius, 0f, 0f, 0f, 0f)
            setColor(color)
        }

    // Ripple over an optional rounded base, clipped to the same radius.
    private fun ripple(baseColor: Int?, radius: Float): RippleDrawable {
        val content = baseColor?.let { roundRect(it, radius) }
        val mask = roundRect(Color.WHITE, radius)
        return RippleDrawable(ColorStateList.valueOf(UI.RIPPLE), content, mask)
    }
}
