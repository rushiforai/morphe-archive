package app.morphe.extension.shared.settings

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowManager
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils

/** The colours Morphe's pages use, and the window plumbing every full-screen page shares. */
object MorpheUiPrimitives {
    private const val FALLBACK_STATUS_BAR_DP = 24

    // Morphe's own palette, used when Photos' theme lacks a Material 3 colour.
    private val DARK_FALLBACK =
        mapOf(
                PaletteRole.SURFACE to 0xFF0C0F10,
                PaletteRole.SURFACE_CONTAINER to 0xFF161B1D,
                PaletteRole.HEADER_CARD to 0xFF1A2123,
                PaletteRole.CARD to 0xFF111517,
                PaletteRole.CARD_ACTIVE to 0xFF174E47,
                PaletteRole.CARD_BORDER to 0xFF273033,
                PaletteRole.CARD_BORDER_ACTIVE to 0xFF5AE3CF,
                PaletteRole.PRIMARY to 0xFF5AE3CF,
                PaletteRole.PRIMARY_CONTAINER to 0xFF19524B,
                PaletteRole.ON_PRIMARY to 0xFF00241F,
                PaletteRole.ON_PRIMARY_CONTAINER to 0xFFB8FFF3,
                PaletteRole.TEXT_PRIMARY to 0xFFF2F5F4,
                PaletteRole.TEXT_SECONDARY to 0xFFA7B3B0,
                PaletteRole.OUTLINE to 0xFF2B3538,
                PaletteRole.SEARCH_INPUT to 0xFF14191B,
            )
            .mapValues { it.value.toInt() }

    private val LIGHT_FALLBACK =
        mapOf(
                PaletteRole.SURFACE to 0xFFF8FAFA,
                PaletteRole.SURFACE_CONTAINER to 0xFFFFFFFF,
                PaletteRole.HEADER_CARD to 0xFFEDF4F2,
                PaletteRole.CARD to 0xFFEEF3F2,
                PaletteRole.CARD_ACTIVE to 0xFFC7EFE7,
                PaletteRole.CARD_BORDER to 0xFFCFE0DC,
                PaletteRole.CARD_BORDER_ACTIVE to 0xFF006A60,
                PaletteRole.PRIMARY to 0xFF006A60,
                PaletteRole.PRIMARY_CONTAINER to 0xFFB8EBE1,
                PaletteRole.ON_PRIMARY to 0xFFFFFFFF,
                PaletteRole.ON_PRIMARY_CONTAINER to 0xFF00332D,
                PaletteRole.TEXT_PRIMARY to 0xFF141918,
                PaletteRole.TEXT_SECONDARY to 0xFF43514E,
                PaletteRole.OUTLINE to 0xFFD2DFDC,
                PaletteRole.SEARCH_INPUT to 0xFFEAF0EE,
            )
            .mapValues { it.value.toInt() }

    /**
     * Morphe's colours: Photos' Material 3 palette when its theme has one, Morphe's own otherwise.
     */
    class Theme private constructor(@JvmField val isDark: Boolean, colours: Map<PaletteRole, Int>) {
        @JvmField val surface = colours.getValue(PaletteRole.SURFACE)
        @JvmField val surfaceContainer = colours.getValue(PaletteRole.SURFACE_CONTAINER)
        @JvmField val headerCardBg = colours.getValue(PaletteRole.HEADER_CARD)
        @JvmField val card = colours.getValue(PaletteRole.CARD)
        @JvmField val cardActive = colours.getValue(PaletteRole.CARD_ACTIVE)
        @JvmField val cardBorder = colours.getValue(PaletteRole.CARD_BORDER)
        @JvmField val cardBorderActive = colours.getValue(PaletteRole.CARD_BORDER_ACTIVE)
        @JvmField val primary = colours.getValue(PaletteRole.PRIMARY)
        @JvmField val primaryContainer = colours.getValue(PaletteRole.PRIMARY_CONTAINER)
        @JvmField val onPrimary = colours.getValue(PaletteRole.ON_PRIMARY)
        @JvmField val onPrimaryContainer = colours.getValue(PaletteRole.ON_PRIMARY_CONTAINER)
        @JvmField val textPrimary = colours.getValue(PaletteRole.TEXT_PRIMARY)
        @JvmField val textSecondary = colours.getValue(PaletteRole.TEXT_SECONDARY)
        @JvmField val outline = colours.getValue(PaletteRole.OUTLINE)
        @JvmField val searchInputBg = colours.getValue(PaletteRole.SEARCH_INPUT)

        companion object {
            @JvmStatic
            fun get(context: Context?): Theme {
                val dark = isDarkTheme(context)
                val photos = context?.let {
                    runCatching { ThemeAttributes.palette(it) }
                        .onFailure {
                            Logger.printException({ "Could not read Photos' theme colours" }, it)
                        }
                        .getOrNull()
                }
                return Theme(dark, photos ?: if (dark) DARK_FALLBACK else LIGHT_FALLBACK)
            }
        }
    }

    @JvmStatic
    fun isDarkTheme(context: Context?): Boolean {
        val mode = context?.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK)
        return when (mode) {
            Configuration.UI_MODE_NIGHT_YES -> true
            Configuration.UI_MODE_NIGHT_NO -> false
            else -> Utils.isDarkModeEnabled()
        }
    }

    /** Paints the window and the system bars in the page's surface colour, with matching icons. */
    @JvmStatic
    @Suppress("DEPRECATION") // the system-bar flags are the API the Android 7-10 floor offers
    fun applyWindowChrome(window: Window?, theme: Theme?) {
        if (window == null || theme == null) {
            return
        }
        window.setBackgroundDrawable(ColorDrawable(theme.surface))
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = theme.surface
        window.navigationBarColor = theme.surface
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }
        val light =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                } else {
                    0
                }
        val decor = window.decorView
        decor.systemUiVisibility =
            if (theme.isDark) {
                decor.systemUiVisibility and light.inv()
            } else {
                decor.systemUiVisibility or light
            }
    }

    /**
     * Pads [topBar] below the status bar and cutout, and [scrollTarget] above the navigation bar.
     */
    @JvmStatic
    @Suppress("LongParameterList") // the paddings each side of the page needs
    fun applyEdgeToEdgeInsets(
        root: View?,
        topBar: View?,
        scrollTarget: View?,
        sidePadPx: Int,
        topBasePadPx: Int,
        bottomBasePadPx: Int,
        fallbackStatusPx: Int,
    ) {
        val barLeft = topBar?.paddingLeft ?: sidePadPx
        val barRight = topBar?.paddingRight ?: sidePadPx
        val barBottom = maxOf(topBar?.paddingBottom ?: 0, topBasePadPx)
        val loc = IntArray(2)
        var lastTop = 0
        fun applyTop() {
            root?.getLocationInWindow(loc)
            val desiredTop = (lastTop - loc[1]).coerceAtLeast(0) + topBasePadPx
            if (topBar != null && topBar.paddingTop != desiredTop) {
                topBar.setPadding(barLeft, desiredTop, barRight, barBottom)
            }
        }
        root?.setOnApplyWindowInsetsListener { _, insets ->
            val (top, bottom) = barInsets(insets, fallbackStatusPx)
            lastTop = top
            applyTop()
            scrollTarget?.setPadding(
                sidePadPx,
                scrollTarget.paddingTop,
                sidePadPx,
                bottom + bottomBasePadPx,
            )
            insets
        }
        root?.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (lastTop > 0) applyTop()
        }
    }

    @JvmStatic
    fun resolveFallbackStatusBarHeight(activity: Activity, density: Float): Int {
        val resId = activity.resources.getIdentifier("status_bar_height", "dimen", "android")
        val height =
            if (resId > 0) {
                runCatching { activity.resources.getDimensionPixelSize(resId) }.getOrDefault(0)
            } else {
                0
            }
        return if (height > 0) height else (FALLBACK_STATUS_BAR_DP * density).toInt()
    }

    @Suppress("DEPRECATION") // the system-window insets are what Android 7-10 report
    private fun barInsets(insets: WindowInsets, fallbackTop: Int): Pair<Int, Int> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // On API 30+, WindowInsets reports the exact unconsumed status/nav bar height (0 when
            // the window already fits system windows), so never force fallbackTop and double-pad.
            val bars = insets.getInsets(WindowInsets.Type.statusBars())
            val cutout = insets.getInsets(WindowInsets.Type.displayCutout())
            val navigation = insets.getInsets(WindowInsets.Type.navigationBars())
            maxOf(bars.top, cutout.top) to maxOf(navigation.bottom, cutout.bottom)
        } else {
            val cutout =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) insets.displayCutout else null
            maxOf(fallbackTop, insets.systemWindowInsetTop, cutout?.safeInsetTop ?: 0) to
                maxOf(insets.systemWindowInsetBottom, cutout?.safeInsetBottom ?: 0)
        }
}
