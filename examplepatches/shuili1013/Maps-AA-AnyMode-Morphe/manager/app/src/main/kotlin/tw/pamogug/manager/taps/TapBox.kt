package tw.pamogug.manager.taps

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import tw.pamogug.manager.BuildConfig
import tw.pamogug.manager.graph
import tw.pamogug.manager.report.Answer
import tw.pamogug.manager.report.ReportDesk
import java.util.UUID
import kotlin.math.cos
import kotlin.math.hypot

/** One press in Google Maps, as server/src/taps.ts takes it. */
sealed interface Tap {
    /** Whether the point [id] is still there. */
    data class Point(val id: String, val still: Boolean) : Tap
    /** One is missing where the car was, going [heading]. [kind] is "speed", "red" or "both". */
    data class Missing(val lat: Double, val lng: Double, val heading: Int, val kind: String) : Tap

    companion object {
        private val POINT = Regex("(tw|c)-[0-9a-z]{4,12}")

        /** Null for what the server would refuse. */
        fun of(answer: String?, point: String?, lat: Double?, lng: Double?, heading: Int?, kind: String?): Tap? = when (answer) {
            "still", "gone" -> point?.takeIf(POINT::matches)?.let { Point(it, answer == "still") }
            "new" -> if (lat == null || lng == null || heading == null || lat !in 21.5..26.6 || lng !in 118.0..122.6 || heading !in 0..359 || kind !in listOf("speed", "red", "both")) null
            // To a metre, as the server keeps it.
            else Missing(Math.round(lat * 1e5) / 1e5, Math.round(lng * 1e5) / 1e5, heading, kind!!)
            else -> null
        }
    }
}

/**
 * Keeps what was pressed in Maps until there is a network, and sends it without a name, a time or where the way went.
 * The same point is answered once in 30 days: what comes after that is dropped here, as the server cannot tell two
 * phones from one.
 */
class TapBox(
    private val saved: SharedPreferences,
    private val desk: ReportDesk,
    private val version: String = BuildConfig.VERSION_NAME,
    private val now: () -> Long = System::currentTimeMillis,
) {
    /** False if it was answered lately or there is no room. */
    @Synchronized fun put(tap: Tap): Boolean {
        if (!desk.open) return false
        val before = answered()
        val waiting = waiting()
        val about = when (tap) {
            is Tap.Point -> tap.id
            is Tap.Missing -> before.keys.firstOrNull { near(it, tap) } ?: "${tap.lat},${tap.lng},${tap.heading}"
        }
        if (about in before || waiting.length() >= MOST) return false
        waiting.put(JSONObject().apply {
            put("id", UUID.randomUUID().toString())
            put("app", version)
            when (tap) {
                is Tap.Point -> put("answer", if (tap.still) "still" else "gone").put("point", tap.id)
                is Tap.Missing -> put("answer", "new").put("lat", tap.lat).put("lng", tap.lng).put("heading", tap.heading).put("kind", tap.kind)
            }
        })
        before[about] = now()
        saved.edit(commit = true) { putString(WAITING, waiting.toString()); putString(ANSWERED, JSONObject(before as Map<*, *>).toString()) }
        return true
    }

    val empty: Boolean @Synchronized get() = waiting().length() == 0

    /** Which points need not be asked about. */
    @Synchronized fun known(): Set<String> = answered().keys

    /** Blocks. False if it has to be tried again. */
    fun send(): Boolean {
        while (true) {
            val some = synchronized(this) { waiting() }.let { all -> List(minOf(all.length(), AT_ONCE)) { all.getJSONObject(it) } }
            if (some.isEmpty()) return true
            when (val answer = desk.taps(JSONObject().put("taps", JSONArray(some)).toString())) {
                Answer.Done -> Unit
                // Wrong now is wrong tomorrow. Too many or too full is not.
                is Answer.Refused -> if (answer.why in LATER) return false else Log.w(TAG, "refused: ${answer.why}")
                Answer.Lost -> return false
            }
            val gone = some.map { it.getString("id") }.toSet()
            synchronized(this) {
                val left = waiting().let { all -> List(all.length()) { all.getJSONObject(it) } }.filter { it.getString("id") !in gone }
                saved.edit(commit = true) { putString(WAITING, JSONArray(left).toString()) }
            }
        }
    }

    private fun waiting() = try { JSONArray(saved.getString(WAITING, "[]")) } catch (_: JSONException) { JSONArray() }

    /** What was answered in the last 30 days, and when. A clock that was wrong does not keep it for ever. */
    private fun answered(): MutableMap<String, Long> {
        val all = try { JSONObject(saved.getString(ANSWERED, "{}")!!) } catch (_: JSONException) { JSONObject() }
        return all.keys().asSequence().associateWith { all.optLong(it) }.filterValues { now() - it in 0 until AGAIN }.toMutableMap()
    }

    /** The same way within 50 metres: pressed twice, or the next day. */
    private fun near(place: String, tap: Tap.Missing): Boolean {
        val (lat, lng, heading) = place.split(",").mapNotNull(String::toDoubleOrNull).takeIf { it.size == 3 } ?: return false
        val metres = hypot((lat - tap.lat) * 111_320, (lng - tap.lng) * 111_320 * cos(Math.toRadians(lat)))
        val turned = ((heading - tap.heading) % 360 + 540) % 360 - 180
        return metres <= 50 && turned in -45.0..45.0
    }

    private companion object {
        const val TAG = "PamogugTaps"
        const val WAITING = "waiting"
        const val ANSWERED = "answered"
        const val MOST = 100
        /** MOST_AT_ONCE of the server. */
        const val AT_ONCE = 10
        const val AGAIN = 30 * 24 * 60 * 60_000L
        val LATER = setOf("often", "full")
    }
}

/** Sends what waits as soon as there is a network, and tries again later and later. */
class TapJob : JobService() {
    private var work: Job? = null

    override fun onStartJob(parameters: JobParameters): Boolean {
        work = graph.scope.launch(Dispatchers.IO) { jobFinished(parameters, !graph.taps.send()) }
        return true
    }

    override fun onStopJob(parameters: JobParameters): Boolean {
        work?.cancel()
        return true
    }

    companion object {
        private const val ID = 7321

        fun schedule(context: Context) {
            val jobs = context.getSystemService(JobScheduler::class.java)
            // One that failed waits longer and longer: a new answer is no reason to begin anew.
            if (jobs.getPendingJob(ID) != null) return
            jobs.schedule(
                JobInfo.Builder(ID, ComponentName(context, TapJob::class.java)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(false).setBackoffCriteria(60_000, JobInfo.BACKOFF_POLICY_EXPONENTIAL).build(),
            )
        }
    }
}
