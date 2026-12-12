package app.morphe.extension.shared.patches

import android.content.Context
import android.view.View
import app.morphe.extension.shared.Logger
import java.util.Locale

/** The Floating menu bar style: Photos' stock expanded bar, compact, or icons only. */
@Suppress("FunctionOnlyReturningConstant") // isPatchIncluded and getDefaultMode are patched
object FloatingTabBarHelper {
    const val MODE_STOCK = "stock"
    const val MODE_COMPACT = "compact"
    const val MODE_ICON_ONLY = "icon_only"

    private const val PREFS = "com.google.android.apps.photos.phenotype"
    private const val MODE_KEY = "morphe_floating_bar_mode"
    private const val LEGACY_STOCK_KEY = "expanded"

    /** [photosConstant] names the FloatingTabBarLayout mode constant; null keeps Photos' own. */
    private enum class BarMode(
        val key: String,
        val chipName: String,
        val displayName: String,
        val photosConstant: String?,
    ) {
        STOCK(MODE_STOCK, "Stock", "Stock (Expanded) • Classic text labels", null),
        COMPACT(
            MODE_COMPACT,
            "Compact",
            "Compact (Modern UI) • Unselected tabs as icons",
            "COMPACT",
        ),
        ICON_ONLY(
            MODE_ICON_ONLY,
            "Minimal",
            "Minimal (Icon Only) • All tabs as icons",
            "ICON_ONLY",
        ),
    }

    @JvmStatic fun isPatchIncluded(): Boolean = false

    /** The style chosen at patch time, used until the user picks one. */
    @JvmStatic fun getDefaultMode(): String = MODE_STOCK

    @JvmStatic fun getCurrentMode(context: Context?): String = currentMode(context).key

    @JvmStatic
    fun setBarMode(context: Context?, mode: String?) {
        if (context == null || mode == null) return
        runCatching {
                context
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(MODE_KEY, parseMode(mode).key)
                    .apply()
            }
            .onFailure { Logger.printException({ "Error saving floating bar mode" }, it) }
    }

    @JvmStatic fun getModeDisplayName(context: Context?): String = currentMode(context).displayName

    @JvmStatic fun getModeChipName(context: Context?): String = currentMode(context).chipName

    /**
     * Injection point: FloatingTabBarLayout.onMeasure. Swaps Photos' default mode for the chosen
     * one, found by name among [stockDefault]'s constants since the class is obfuscated.
     */
    @JvmStatic
    fun getInitialMode(stockDefault: Enum<*>?, view: View?): Enum<*>? {
        val target = currentMode(view?.context).photosConstant ?: return stockDefault
        val chosen =
            runCatching {
                    stockDefault?.declaringJavaClass?.enumConstants?.firstOrNull {
                        it.name.equals(target, ignoreCase = true)
                    }
                }
                .onFailure {
                    Logger.printException({ "Error resolving floating tab bar mode" }, it)
                }
                .getOrNull()
        return chosen ?: stockDefault
    }

    private fun currentMode(context: Context?): BarMode {
        val stored = context?.let {
            runCatching {
                    it.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(MODE_KEY, null)
                }
                .getOrNull()
        }
        return parseMode(stored ?: getDefaultMode())
    }

    // Unknown values fall back to the stock bar.
    private fun parseMode(value: String): BarMode {
        val key = value.trim().lowercase(Locale.ROOT)
        return if (key == LEGACY_STOCK_KEY) {
            BarMode.STOCK
        } else {
            BarMode.entries.firstOrNull { it.key == key } ?: BarMode.STOCK
        }
    }
}
