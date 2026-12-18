package app.morphe.extension.chmate

import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.EditText
import android.widget.FrameLayout

/** A search input mounted in the activity window above ChMate's native settings content. */
internal object NativeSettingsSearchBar {
    private const val TAG = "haiagaru.settings.inlineSearch"

    fun mount(host: Activity, fragment: Any, root: View, hint: String): EditText? {
        // ChMate 242 draws its settings rows through Compose. A child added to
        // the fragment's Compose host appears in the accessibility tree but is
        // painted underneath the Compose surface and cannot receive taps.
        // Mount on the activity decor instead so the field stays visible and
        // interactive in 191/226 as well as 242.
        val container = host.window?.decorView as? ViewGroup ?: return null
        findField(container)?.let { field ->
            if (field.owner === root) return field
            field.remove()
        }

        val field = SearchField(host, fragment, root).apply {
            tag = TAG
            id = View.generateViewId()
            this.hint = hint
            contentDescription = hint
            setSingleLine(true)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            textSize = 16f
            setPadding(dp(host, 14), dp(host, 8), dp(host, 14), dp(host, 8))
            setTextColor(resolveColor(host, android.R.attr.textColorPrimary, Color.BLACK))
            setHintTextColor(resolveColor(host, android.R.attr.textColorSecondary, Color.GRAY))
            background = GradientDrawable().apply {
                cornerRadius = dp(host, 24).toFloat()
                setColor(resolveColor(host, android.R.attr.colorBackground, Color.WHITE))
                setStroke(dp(host, 1), resolveColor(host, android.R.attr.colorControlNormal, 0x66888888))
            }
            setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_search, 0,
                android.R.drawable.ic_menu_close_clear_cancel, 0)
            compoundDrawablePadding = dp(host, 8)
        }

        field.setOnEditorActionListener { view, actionId, _ ->
            if (actionId != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH &&
                actionId != android.view.inputmethod.EditorInfo.IME_ACTION_DONE) return@setOnEditorActionListener false
            hideKeyboard(host, view)
            view.clearFocus()
            true
        }
        // Selecting text can end on the clear icon. Only a tap starting
        // on that icon owns the gesture; otherwise EditText handles it all.
        val slop = ViewConfiguration.get(host).scaledTouchSlop
        var clearGesture = false
        var tap = false
        var downX = 0f
        var downY = 0f
        fun inClear(x: Float, y: Float): Boolean {
            val icon = field.compoundDrawables[2] ?: return false
            val left = field.width - field.paddingRight - icon.bounds.width() - field.compoundDrawablePadding
            return x >= left && x < field.width && y >= 0 && y < field.height
        }
        field.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                downX = event.x
                downY = event.y
                clearGesture = inClear(downX, downY)
                tap = clearGesture
            }
            if (!clearGesture) return@setOnTouchListener false
            if (event.pointerCount > 1 || kotlin.math.abs(event.x - downX) > slop ||
                kotlin.math.abs(event.y - downY) > slop) tap = false
            when (event.actionMasked) {
                MotionEvent.ACTION_CANCEL -> clearGesture = false
                MotionEvent.ACTION_UP -> {
                    clearGesture = false
                    if (tap && inClear(event.x, event.y) &&
                        event.eventTime - event.downTime < ViewConfiguration.getLongPressTimeout()) {
                        field.text?.clear()
                        hideKeyboard(host, field)
                        field.clearFocus()
                    }
                }
            }
            true
        }

        if (container !is FrameLayout) return null
        container.addView(field, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(host, 48), Gravity.TOP
        ).apply {
            // Occupy the title area, leaving ChMate's back button clear. This
            // avoids covering the first preference row or changing list height.
            topMargin = contentTop(host, container) + dp(host, 4)
            leftMargin = dp(host, 56)
            rightMargin = dp(host, 8)
        })
        field.elevation = dp(host, 32).toFloat()
        field.translationZ = dp(host, 32).toFloat()
        field.bringToFront()
        field.setHintTextColor(resolveColor(host, android.R.attr.textColorSecondary, Color.GRAY))
        field.setSelectAllOnFocus(false)
        return field
    }

    fun contains(host: Activity, event: MotionEvent): Boolean {
        val decor = host.window.peekDecorView() as? ViewGroup ?: return false
        val field = findField(decor) ?: return false
        return field.isShown && event.x >= field.left && event.x < field.right &&
            event.y >= field.top && event.y < field.bottom
    }

    /** mount adds the search field directly to the decor. */
    private fun findField(decor: ViewGroup): SearchField? {
        for (index in decor.childCount - 1 downTo 0) {
            (decor.getChildAt(index) as? SearchField)?.let { return it }
        }
        return null
    }

    fun remove(host: Activity, owner: View? = null) {
        val decor = host.window.peekDecorView() as? ViewGroup ?: return
        val field = findField(decor) ?: return
        if (owner == null || field.owner === owner) field.remove()
    }

    private class SearchField(private val host: Activity, private val fragment: Any, val owner: View) : EditText(host),
        ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private var observer: ViewTreeObserver? = null
        private val resumed = fragment.javaClass.getMethod("isResumed")
        private val fragmentView = fragment.javaClass.getMethod("getView")
        private val visibleBounds = Rect()

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            owner.addOnAttachStateChangeListener(this)
            observer = viewTreeObserver.also { it.addOnPreDrawListener(this) }
        }

        override fun onDetachedFromWindow() {
            owner.removeOnAttachStateChangeListener(this)
            observer?.takeIf { it.isAlive }?.removeOnPreDrawListener(this)
            observer = null
            super.onDetachedFromWindow()
        }

        override fun onPreDraw(): Boolean {
            // Legacy ChMate can retain the outgoing view in the window while
            // restoring the root settings fragment.
            if (fragmentView.invoke(fragment) !== owner) {
                remove()
                return true
            }
            // SlidingPaneLayout keeps both fragments resumed when it slides
            // this pane entirely outside the window.
            val visible = owner.isShown && owner.getGlobalVisibleRect(visibleBounds) &&
                resumed.invoke(fragment) == true
            if (!visible) clearSearchFocus()
            val next = if (visible) View.VISIBLE else View.GONE
            if (visibility != next) visibility = next
            return true
        }

        override fun onViewAttachedToWindow(view: View) = Unit
        override fun onViewDetachedFromWindow(view: View) = remove()

        fun remove() {
            clearSearchFocus()
            (parent as? ViewGroup)?.removeView(this)
        }

        private fun clearSearchFocus() {
            if (hasFocus()) {
                hideKeyboard(host, this)
                clearFocus()
            }
        }
    }

    private fun hideKeyboard(host: Activity, view: View) {
        (host.getSystemService(Activity.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
            ?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun contentTop(host: Activity, root: View): Int {
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            root.rootWindowInsets?.let { insets ->
                return insets.getSystemWindowInsetTop()
            }
        }
        val statusId = host.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (statusId != 0) host.resources.getDimensionPixelSize(statusId) else dp(host, 24)
    }

    private fun resolveColor(host: Activity, attr: Int, fallback: Int): Int {
        val value = TypedValue()
        return if (host.theme.resolveAttribute(attr, value, true)) {
            if (value.resourceId != 0) try {
                host.getColor(value.resourceId)
            } catch (_: Exception) { value.data } else value.data
        } else fallback
    }

    private fun dp(host: Activity, value: Int) = (value * host.resources.displayMetrics.density + 0.5f).toInt()
}
