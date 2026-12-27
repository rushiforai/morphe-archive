package tw.pamogug.manager.points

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
import org.json.JSONException
import org.json.JSONObject
import tw.pamogug.manager.graph
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.DateTimeException
import java.time.Instant

/**
 * Looks once a week whether newer enforcement points were published, and puts them in place of those held if everything
 * about them is right. On any failure the old ones stay and the next try is a day later. Nothing about the user or the
 * phone is sent.
 *
 * What is published are the two files patch/tools/camera_points/phone.py writes beside points.json, in one folder.
 */
class PointUpdater(
    private val store: PointStore,
    private val saved: SharedPreferences,
    private val address: String = ADDRESS,
    private val now: () -> Long = System::currentTimeMillis,
    private val connect: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection },
) {
    fun due(): Boolean {
        val next = saved.getLong(NEXT, 0)
        // More than a week ahead: the clock was wrong when it was written.
        return address.isNotEmpty() && (now() >= next || next > now() + WEEK)
    }

    /** Whether there are new points now. Blocks while it downloads. */
    fun update(): Boolean {
        if (!due()) return false
        // Before anything is asked, so that a crash cannot make it ask without end.
        saved.edit(commit = true) { putLong(NEXT, now() + DAY) }
        return try {
            val new = newer()
            if (new != null) store.replace(new)
            saved.edit { putLong(NEXT, now() + WEEK) }
            new != null
        } catch (e: IOException) {
            Log.w(PointStore.TAG, "no update, keeping the old points: ${e.message}")
            false
        }
    }

    /** Null if what is published is no newer than what is held. */
    private fun newer(): PointFile? {
        val held = store.held()
        val size: Int
        val hash: String
        val made: String
        val name: String
        try {
            val latest = JSONObject(get(URL(address), MAX_LATEST).decodeToString())
            if (latest.getString("format") != PointFile.FORMAT || latest.getInt("version") != PointFile.VERSION) throw IOException("Another format")
            size = latest.getInt("bytes")
            hash = latest.getString("sha256")
            made = latest.getString("made")
            name = latest.getString("file")
        } catch (e: JSONException) {
            throw IOException("Index not readable", e)
        }
        try {
            if (!PointFile.MADE.matches(made) || Instant.parse(made).toEpochMilli() > now() + DAY) throw IOException("Impossible date")
        } catch (e: DateTimeException) {
            throw IOException("Impossible date", e)
        }
        if (held != null && made <= held.made) return null
        if (size !in 1..PointFile.MAX_BYTES) throw IOException("Impossible size")
        // Beside the index, not wherever it says.
        if (!Regex("[\\w-][\\w.-]*").matches(name)) throw IOException("Impossible name")

        val bytes = get(URL(URL(address), name), size)
        if (bytes.size != size) throw IOException("Cut off")
        if (PointFile.hash(bytes) != hash.lowercase()) throw IOException("Damaged")
        val file = PointFile.read(bytes)
        if (file.made != made) throw IOException("Another file")
        if (held != null && file.count < held.count * LEAST_SHARE) throw IOException("Only ${file.count} of ${held.count} points")
        return file
    }

    /** Over HTTPS alone, also wherever it is sent on to. */
    private fun get(from: URL, most: Int): ByteArray {
        var url = from
        repeat(REDIRECTS) {
            if (url.protocol != "https") throw IOException("Not HTTPS")
            val connection = connect(url)
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                // Android's own names the phone's model and build.
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; K)")
                connection.setRequestProperty("Accept-Encoding", "identity")
                when (val code = connection.responseCode) {
                    HttpURLConnection.HTTP_OK -> return connection.inputStream.use { it.upTo(most) }
                    301, 302, 303, 307, 308 -> url = URL(url, connection.getHeaderField("Location") ?: throw IOException("Sent nowhere"))
                    else -> throw IOException("HTTP $code")
                }
            } finally {
                connection.disconnect()
            }
        }
        throw IOException("Sent on too often")
    }

    companion object {
        /**
         * Where latest.json is published, "https://...". Empty means that no update is ever looked for: nothing is
         * scheduled and no request is made. THIS IS THE ONE LINE TO SET, once the user has agreed to publish the data.
         */
        const val ADDRESS = ""

        private const val DAY = 24 * 60 * 60_000L
        private const val WEEK = 7 * DAY
        private const val NEXT = "next_check"
        private const val MAX_LATEST = 64_000
        private const val LEAST_SHARE = 0.7
        private const val REDIRECTS = 6
        private const val TIMEOUT_MS = 20_000
    }
}

/** Runs [PointUpdater] when there is a network. Asked for whenever the app or Maps looks at the points and a week has passed. */
class PointUpdateJob : JobService() {
    private var work: Job? = null

    override fun onStartJob(parameters: JobParameters): Boolean {
        work = graph.scope.launch(Dispatchers.IO) {
            updater(this@PointUpdateJob).update()
            jobFinished(parameters, false)
        }
        return true
    }

    /** The next one is asked for anew. */
    override fun onStopJob(parameters: JobParameters): Boolean {
        work?.cancel()
        return false
    }

    companion object {
        private const val ID = 7320

        private fun updater(context: Context) =
            PointUpdater(context.graph.points, context.getSharedPreferences("points", Context.MODE_PRIVATE))

        fun schedule(context: Context) {
            if (PointUpdater.ADDRESS.isEmpty() || !updater(context).due()) return
            val jobs = context.getSystemService(JobScheduler::class.java)
            if (jobs.getPendingJob(ID) != null) return
            jobs.schedule(
                JobInfo.Builder(ID, ComponentName(context, PointUpdateJob::class.java)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build(),
            )
        }
    }
}
