package app.morphe.extension.shared.patches

import android.content.Context
import android.content.SharedPreferences
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils

/** Stores the timeline folder choice; reads it once, then serves the hot SQL path from memory. */
internal object TimelineFilterSettings {
    private const val PREFS_NAME = "morphe_settings"
    private const val KEY_LEGACY_HIDE_CAMERA = "morphe_hide_camera_in_timeline"
    private const val KEY_SHOWN = "morphe_custom_timeline_buckets"
    private const val KEY_HIDDEN = "morphe_hidden_timeline_buckets"
    private const val KEY_EXCLUDE_MODE = "morphe_timeline_exclude_mode"
    private const val KEY_AUTO_SHOW_ALL = "morphe_timeline_exclude_auto_show_all"

    @Volatile private var cached: TimelineConfig? = null

    /** The saved choice, or [TimelineConfig.DEFAULT] (not cached) before a context is set. */
    fun current(): TimelineConfig = cached ?: load()?.also { cached = it } ?: TimelineConfig.DEFAULT

    fun save(context: Context, config: TimelineConfig) {
        cached = config
        runCatching {
                prefs(context)
                    .edit()
                    .putBoolean(KEY_EXCLUDE_MODE, config.isExcludeMode)
                    .putBoolean(KEY_AUTO_SHOW_ALL, config.isAutoShowAll)
                    .putStringSet(KEY_SHOWN, config.shownBuckets.toHashSet())
                    .putStringSet(KEY_HIDDEN, config.hiddenBuckets.toHashSet())
                    .commit()
            }
            .onFailure { Logger.printException({ "Failed to save timeline folder config" }, it) }
    }

    private fun load(): TimelineConfig? {
        val context = Utils.getContextOrNull() ?: return null
        return runCatching { read(prefs(context)) }.getOrNull()
    }

    private fun read(prefs: SharedPreferences): TimelineConfig =
        storedTimelineConfig(
            isExcludeMode = prefs.getBoolean(KEY_EXCLUDE_MODE, true),
            isAutoShowAll = prefs.getBoolean(KEY_AUTO_SHOW_ALL, false),
            shown = prefs.getStringSet(KEY_SHOWN, null)?.toSet(),
            hidden = prefs.getStringSet(KEY_HIDDEN, null)?.toSet(),
            isLegacyCameraHidden = prefs.getBoolean(KEY_LEGACY_HIDE_CAMERA, false),
        )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
