package app.morphe.extension.chmate

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout

/** A search input mounted in the activity window above ChMate's native settings content. */
internal object NativeSettingsSearchBar {
    private const val TAG = "haiagaru.settings.inlineSearch"

    fun mount(host: Activity, @Suppress("UNUSED_PARAMETER") root: View, hint: String): EditText? {
        // ChMate 242 draws its settings rows through Compose. A child added to
        // the fragment's Compose host appears in the accessibility tree but is
        // painted underneath the Compose surface and cannot receive taps.
        // Mount on the activity decor instead so the field stays visible and
        // interactive in 191/226 as well as 242.
        val container = host.window?.decorView as? ViewGroup ?: return null
        container.findViewWithTag<EditText>(TAG)?.let { field ->
            field.hint = hint
            field.contentDescription = hint
            return field
        }

        val field = EditText(host).apply {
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
        field.setOnTouchListener { view, event ->
            if (event.action != android.view.MotionEvent.ACTION_UP) return@setOnTouchListener false
            val edit = view as EditText
            val close = edit.compoundDrawables[2] ?: return@setOnTouchListener false
            val hitStart = edit.width - edit.paddingRight - close.bounds.width() - edit.compoundDrawablePadding
            if (event.x < hitStart) return@setOnTouchListener false
            edit.text?.clear()
            hideKeyboard(host, edit)
            edit.clearFocus()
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

    fun remove(host: Activity) {
        val container = host.window?.decorView as? ViewGroup ?: return
        container.findViewWithTag<EditText>(TAG)?.let { field ->
            if (field.hasFocus()) {
                hideKeyboard(host, field)
                field.clearFocus()
            }
            container.removeView(field)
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
