package app.morphe.extension.shared.patches.toolkit.dedup

import android.content.Context
import app.morphe.extension.shared.patches.toolkit.similarity.SimilarityThreshold

/** The Find duplicates settings, kept across restarts in the page's own preferences. */
internal class DedupPrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): DedupSettings =
        DedupSettings(
            SimilarityThreshold.parse(prefs.getString(THRESHOLD, null)),
            KeepRule.saved(prefs.getString(KEEP, null)),
            CompareLimit.parse(prefs.getString(LIMIT, null)),
        )

    fun save(settings: DedupSettings) {
        prefs
            .edit()
            .putString(THRESHOLD, settings.threshold.toString())
            .putString(KEEP, settings.keep.name)
            .putString(LIMIT, settings.limit.serialize())
            .apply()
    }

    private companion object {
        const val PREFS = "morphe_find_duplicates"
        const val THRESHOLD = "similarity_threshold"
        const val KEEP = "keep"
        const val LIMIT = "compare_limit"
    }
}
