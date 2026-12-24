package app.morphe.extension.shared.patches

import android.app.Activity
import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme

/**
 * Timeline folder filtering: show only the checked device folders, or hide the checked ones, on the
 * main Photos tab (#46, #89, #106, #110).
 */
object PhotosTimelineFilter {
    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant") // replaced at patch time
    fun isPatchIncluded(): Boolean = false

    /**
     * Rewrites a timeline query from AllMediaQuery just before Photos runs it. Called on Photos'
     * database threads for every timeline query, so it only reads the in-memory settings.
     */
    @JvmStatic
    fun filterTimelineSqlQuery(sql: String?): String? {
        // Folder, Camera-folder, cover-thumbnail and memories queries are never filtered.
        if (sql.isNullOrEmpty() || TimelineSqlRewriter.isFolderQuery(sql)) return sql
        val config = TimelineFilterSettings.current()
        val rewritten =
            TimelineSqlRewriter.rewriteTimelineSqlQuery(
                sql,
                config.activeBuckets,
                config.isExcludeMode,
                config.isAutoShowAll,
            )
        if (rewritten != sql) {
            Logger.printDebug { "Rewrote timeline SQL: $sql -> $rewritten" }
        }
        return rewritten
    }

    /** The settings row summary of the saved choice. */
    @JvmStatic fun getModeSummary(): String = modeSummary(TimelineFilterSettings.current())

    /** Opens the folder picker once the folders are read off the main thread. */
    @JvmStatic
    @Suppress("UnusedParameter") // the settings screen's call; the dialog takes the device theme
    fun showFolderPickerDialog(activity: Activity, theme: Theme) {
        Utils.runOnBackgroundThread {
            val config = TimelineFilterSettings.current()
            val folders = DeviceFolderScanner.scan(activity)
            activity.runOnUiThread {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    TimelineFolderPicker(activity, folders, config).show()
                }
            }
        }
    }

    /** Rebuilds Photos' timeline caches for the saved choice. Writes Photos' databases. */
    @JvmStatic
    fun clearGridCache(context: Context?) {
        val target = context ?: Utils.getContextOrNull() ?: return
        TimelineGridCache.rebuild(target, TimelineFilterSettings.current())
    }
}
