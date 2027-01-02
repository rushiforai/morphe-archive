package tw.pamogug.manager.report

import androidx.annotation.StringRes
import org.json.JSONArray
import org.json.JSONObject
import tw.pamogug.manager.R
import tw.pamogug.manager.points.MapPoint

/** What can be said about a point. [placed]: with a place, which the others do without. */
enum class ReportType(val word: String, @param:StringRes val title: Int, val placed: Boolean = false) {
    OK("ok", R.string.report_ok),
    LIMIT("limit", R.string.report_limit),
    DIRECTION("direction", R.string.report_direction),
    POSITION("position", R.string.report_position, true),
    KIND("kind", R.string.report_kind),
    GONE("gone", R.string.report_gone),
    MISSING("missing", R.string.report_missing, true),
}

/** What somebody saw at the roadside, as server/src/check.ts takes it. Never who, and only the day. */
data class Report(
    /** A UUID made on the phone, the same when it is sent again. Who knows it can take the report back. */
    val id: String,
    /** Null for one that is missing. */
    val point: String?,
    val type: ReportType,
    /** Of the pole, only for [ReportType.placed]. */
    val lat: Double?,
    val lng: Double?,
    /** Metres, as the phone said, or null if the place was set by hand. */
    val accuracy: Int?,
    val atPole: Boolean,
    val to: List<Int>,
    val limit: Int?,
    val limitSlow: Int?,
    val lane: String?,
    val items: List<String>,
    /** The day in Taiwan, "2026-12-28". */
    val seen: String,
    val note: String,
    /** When the points that the phone had were made. */
    val data: String?,
    val app: String,
) {
    fun json() = JSONObject()
        .put("id", id).put("point", point ?: JSONObject.NULL).put("type", type.word)
        .put("lat", lat ?: JSONObject.NULL).put("lng", lng ?: JSONObject.NULL).put("accuracy", accuracy ?: JSONObject.NULL).put("at_pole", atPole)
        .put("to", JSONArray(to)).put("limit", limit ?: JSONObject.NULL).put("limit_slow", limitSlow ?: JSONObject.NULL).put("lane", lane ?: JSONObject.NULL)
        .put("items", JSONArray(items)).put("seen", seen).put("note", note).put("data", data ?: JSONObject.NULL).put("app", app)
}

/** Where the phone is. */
data class Fix(val lat: Double, val lng: Double, val accuracy: Int)

/** What a report begins with: a [point] from the data made at [data], or a place where one is missing, which may be [placed] already. */
data class ReportStart(val point: MapPoint?, val lat: Double, val lng: Double, val data: String?, val placed: Boolean = false)
