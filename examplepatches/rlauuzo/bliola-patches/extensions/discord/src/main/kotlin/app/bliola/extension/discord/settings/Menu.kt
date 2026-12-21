// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.settings

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Build
import android.os.Process
import android.text.Editable
import android.text.SpannableString
import android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
import android.text.TextPaint
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.text.style.MetricAffectingSpan
import android.text.style.RelativeSizeSpan
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.Window
import android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
import android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
import android.view.animation.DecelerateInterpolator
import android.view.animation.PathInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.roundToInt
import android.widget.Switch as SwitchView

internal const val BLURPLE = 0xFF5865F2.toInt()

private val GROUP_ICONS = mapOf(
    "Appearance" to "paintpaletteicon",
    "Calls" to "phonecallicon",
    "Chat" to "chaticon",
    "Media" to "imageicon",
    "Message menu" to "menuicon",
    "Nitro" to "nitrowheelicon",
    "Privacy" to "shieldlockicon",
    "Promotions" to "gifticon",
    "Servers" to "servericon",
    "Settings" to "settingsicon",
    "Sharing" to "shareicon",
    "Upload menu" to "uploadicon"
)

/**
 * Gives a full-screen dialog's window and the system bars over it the page color of [theme]. Android 7 to 10 have only
 * the deprecated calls for the system bars.
 */
@Suppress("DEPRECATION")
internal fun Window.fill(theme: Theme) {
    setBackgroundDrawable(ColorDrawable(theme.page.toInt()))
    statusBarColor = theme.page.toInt()
    if (!theme.lightBars || Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        navigationBarColor = theme.page.toInt()
    }
    if (theme.lightBars) {
        var flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
        decorView.systemUiVisibility = flags
    }
}

/**
 * The full-screen menu of [board]'s switches over [activity], in the look of Discord's settings and [theme]'s colors.
 * Runs on the main thread.
 */
internal class Menu(activity: Activity, private val board: SwitchBoard, private val theme: Theme) {
    private val dialog: Dialog = object : Dialog(activity, theme.style) {
        // Dialog itself calls this for the back gesture, also on Android 16, where Activity no longer does.
        @SuppressLint("GestureBackNavigation")
        @Deprecated("Deprecated in Java")
        override fun onBackPressed() = back()
    }
    private val context: Context = dialog.context
    private val normal = font("Normal")
    private val medium = font("Medium")

    private var openGroup: SwitchGroup? = null

    private val title = text("Bliola", 18f, theme.text).apply { typeface = font("Semibold") }
    private val restart = iconButton("retryicon", "Restart Discord") { button ->
        button.isEnabled = false
        button.animate().rotation(120f).setDuration(220).setInterpolator(DecelerateInterpolator()).withEndAction { relaunch() }
    }.apply { visibility = if (board.pendingRestart) View.VISIBLE else View.INVISIBLE }
    private val search: EditText = searchInput()
    private val clear = iconButton("circlexiconprimary", "Clear search") { search.text.clear() }.apply {
        scaleType = ImageView.ScaleType.FIT_CENTER
        setPadding(dp(14), dp(10), dp(14), dp(10))
        visibility = View.GONE
    }
    private val searchField = LinearLayout(context).apply {
        background = GradientDrawable().apply {
            setColor(theme.field.toInt())
            setStroke(dp(1), theme.edge.toInt())
            cornerRadius = dp(8).toFloat()
        }
        addView(search, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        addView(clear, dp(48), dp(40))
    }
    private val list = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }
    // Discord's scrollbar is the one of Android's light theme, also in its dark theme.
    private val scroll = ScrollView(ContextThemeWrapper(context, android.R.style.Theme_Material_Light)).apply {
        clipToPadding = false
        scrollBarStyle = View.SCROLLBARS_OUTSIDE_OVERLAY
        addView(list, MATCH_PARENT, WRAP_CONTENT)
    }

    @Suppress("DEPRECATION")
    fun show(onDismiss: () -> Unit = {}) {
        dialog.setOnDismissListener { onDismiss() }
        dialog.setContentView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setOnApplyWindowInsetsListener { page, insets ->
                page.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, 0)
                scroll.setPadding(0, 0, 0, insets.systemWindowInsetBottom)
                insets.consumeSystemWindowInsets()
            }
            addView(appBar(), MATCH_PARENT, dp(56))
            addView(searchField, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                setMargins(dp(16), dp(22), dp(16), dp(8))
            })
            addView(scroll, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        })
        fillList()
        dialog.window!!.fill(theme)
        // Makes the keyboard part of the window's insets.
        dialog.window!!.setSoftInputMode(SOFT_INPUT_ADJUST_RESIZE or SOFT_INPUT_STATE_HIDDEN)
        dialog.show()
    }

    /** Opens the page of [group], or the first page for null. */
    private fun open(group: SwitchGroup?) {
        openGroup = group
        context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(search.windowToken, 0)
        title.text = group?.name ?: "Bliola"
        searchField.visibility = if (group == null) View.VISIBLE else View.GONE
        fillList()
    }

    private fun back() {
        when {
            openGroup != null -> open(null)
            search.text.isNotEmpty() -> search.text.clear()
            else -> dialog.dismiss()
        }
    }

    private fun fillList() {
        list.removeAllViews()
        val group = openGroup
        val query = search.text.trim().toString()
        when {
            group != null -> list.addView(card(group.switches.map(::row), dp(12)))
            query.isEmpty() -> list.addView(card(board.groups.map(::groupRow), dp(56)))
            else -> {
                val found = board.search(query)
                if (found.isEmpty()) list.addView(text("No results", 16f, theme.muted))
                found.forEachIndexed { index, (name, switches) ->
                    list.addView(sectionTitle(name), LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                        topMargin = if (index == 0) 0 else dp(24)
                        bottomMargin = dp(8)
                    })
                    list.addView(card(switches.map(::row), dp(12)))
                }
            }
        }
        scroll.scrollTo(0, 0)
    }

    private fun appBar() = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPaddingRelative(dp(4), dp(6), dp(4), 0)
        addView(iconButton("arrowlargelefticon", "Back") { back() }, dp(48), dp(48))
        addView(title, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { marginStart = dp(4) })
        addView(restart, dp(48), dp(48))
    }

    private fun searchInput() = EditText(context).apply {
        hint = "Search"
        textSize = 16f
        typeface = normal
        setTextColor(theme.text.toInt())
        setHintTextColor(theme.description.toInt())
        background = null
        isSingleLine = true
        imeOptions = EditorInfo.IME_ACTION_DONE
        minHeight = dp(40)
        setPaddingRelative(dp(12), 0, 0, 0)
        setCompoundDrawablesRelative(icon("magnifyingglassicon", theme.muted, dp(20)), null, null, null)
        compoundDrawablePadding = dp(12)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            textCursorDrawable = GradientDrawable().apply {
                setColor(BLURPLE)
                setSize(dp(2), 0)
            }
        }
        addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable) {
                clear.visibility = if (text.isEmpty()) View.GONE else View.VISIBLE
                fillList()
            }

            override fun beforeTextChanged(text: CharSequence, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {}
        })
    }

    /** Call it when a restart switch changes. The restart button shows while a feature waits, and turns once each time. */
    private fun showRestart() {
        if (!restart.isEnabled) return
        restart.visibility = if (board.pendingRestart) View.VISIBLE else View.INVISIBLE
        if (board.pendingRestart) {
            restart.rotation = -180f
            restart.animate().rotation(0f).setDuration(260).setInterpolator(PathInterpolator(0.2f, 0.8f, 0.2f, 1f))
        }
    }

    private fun relaunch() {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(Intent.makeRestartActivityTask(launch.component))
        Process.killProcess(Process.myPid())
    }

    private fun font(weight: String) = Typeface.createFromAsset(context.assets, "fonts/ggsans-$weight.ttf")

    /** Discord's own icon called [name], as assets/phoenix_fat_client_aliases.txt in its APK lists them. */
    private fun icon(name: String, color: Long, size: Int = dp(24)): Drawable {
        // Clone app renames only the manifest's package, so the resources can keep Discord's.
        val resources = context.resources
        val id = resources.getIdentifier(
            "design_components_icon_native_redesign_generated_images_$name",
            "drawable",
            resources.getResourcePackageName(context.applicationInfo.icon)
        )
        return context.getDrawable(id)!!.mutate().apply {
            setTint(color.toInt())
            setBounds(0, 0, size, size)
        }
    }

    private fun iconButton(name: String, label: String, onClick: (View) -> Unit) = ImageButton(context).apply {
        setImageDrawable(icon(name, theme.muted))
        background = RippleDrawable(ColorStateList.valueOf(theme.press.toInt()), null, null)
        contentDescription = label
        setOnClickListener { onClick(it) }
    }

    private fun text(content: String, size: Float, color: Long) = TextView(context).apply {
        text = content
        textSize = size
        typeface = medium
        setTextColor(color.toInt())
    }

    private fun sectionTitle(title: String) = text(title, 16f, theme.muted).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            isAccessibilityHeading = true
        }
    }

    private fun card(rows: List<View>, dividerStart: Int) = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable().apply {
            setColor(theme.group.toInt())
            cornerRadius = dp(16).toFloat()
        }
        clipToOutline = true
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                addView(View(context).apply { setBackgroundColor(theme.divider.toInt()) }, LinearLayout.LayoutParams(MATCH_PARENT, dp(1)).apply {
                    marginStart = dividerStart
                })
            }
            addView(row, MATCH_PARENT, WRAP_CONTENT)
        }
    }

    private fun groupRow(group: SwitchGroup) = Button(context, null, 0).apply {
        text = group.name
        textSize = 16f
        typeface = medium
        setTextColor(theme.text.toInt())
        gravity = Gravity.CENTER_VERTICAL
        minHeight = dp(56)
        setPaddingRelative(dp(16), dp(10), dp(16), dp(10))
        setCompoundDrawablesRelative(
            icon(GROUP_ICONS[group.name] ?: "puzzlepieceicon", theme.text),
            null,
            icon("chevronlargerighticon", theme.muted, dp(20)),
            null
        )
        compoundDrawablePadding = dp(16)
        background = ripple()
        setOnClickListener { open(group) }
    }

    private fun ripple() = RippleDrawable(ColorStateList.valueOf(theme.press.toInt()), null, ColorDrawable(Color.WHITE))

    private fun row(switch: Switch) = SwitchView(context).apply {
        val reason = switch.unavailableReason()
        val description = when {
            reason != null -> reason
            switch.applies == Applies.AFTER_RESTART -> "${switch.description} After restart."
            else -> switch.description
        }
        text = SpannableString("${switch.label}\n$description").apply {
            val start = switch.label.length + 1
            setSpan(FontSpan(normal), start, length, SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(RelativeSizeSpan(13f / 16), start, length, SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(ForegroundColorSpan(theme.description.toInt()), start, length, SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        textSize = 16f
        typeface = medium
        setTextColor(theme.text.toInt())
        minHeight = dp(56)
        setPaddingRelative(dp(12), dp(10), dp(12), dp(10))
        switchPadding = dp(14)
        switchMinWidth = dp(56)
        showText = false
        // Switch shrinks the track by the insets of an InsetDrawable, but not by those of a layer.
        thumbDrawable = LayerDrawable(arrayOf(GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.WHITE)
            setSize(dp(20), dp(20))
        })).apply { setLayerInset(0, 0, dp(4), 0, dp(4)) }
        // The track's padding keeps the thumb off its ends.
        trackDrawable = LayerDrawable(arrayOf(StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_checked), pill(BLURPLE))
            addState(intArrayOf(), pill(theme.switchOff.toInt()).apply { setStroke(dp(1), theme.edge.toInt()) })
        })).apply { setPadding(dp(4), 0, dp(4), 0) }
        background = ripple()
        if (reason != null) {
            isEnabled = false
            isChecked = switch.onWhileUnavailable
            alpha = 0.45f
        } else {
            isChecked = switch.saved
            setOnCheckedChangeListener { _, on ->
                board.set(switch, on)
                if (switch.applies == Applies.AFTER_RESTART) showRestart()
            }
        }
    }

    private fun pill(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(14).toFloat()
        setSize(dp(56), dp(28))
    }

    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
}

/** Sets part of a text in [font]. Android's own span takes a font only from Android 9 on. */
private class FontSpan(private val font: Typeface) : MetricAffectingSpan() {
    override fun updateMeasureState(paint: TextPaint) {
        paint.typeface = font
    }

    override fun updateDrawState(paint: TextPaint) {
        paint.typeface = font
    }
}
