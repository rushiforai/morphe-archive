package tw.pamogug.manager

import android.app.job.JobScheduler
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import tw.pamogug.core.Packages
import tw.pamogug.core.PointsContract
import tw.pamogug.core.SettingsContract
import tw.pamogug.manager.points.PointFile
import tw.pamogug.manager.points.PointStore
import tw.pamogug.manager.points.PointUpdateJob
import tw.pamogug.manager.points.PointUpdater
import tw.pamogug.manager.settings.SettingsProvider
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class PointsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val resolver = context.contentResolver
    private val uri = Uri.parse(PointsContract.URI)
    private val store get() = context.graph.points
    private val later = File(context.filesDir, "points/official.points")
    private val own = context.assets.open("official.points").use { it.readBytes() }
    private lateinit var provider: SettingsProvider

    @Before fun provider() {
        provider = Robolectric.buildContentProvider(SettingsProvider::class.java).create(SettingsContract.AUTHORITY).get()
    }

    private fun json() = JSONObject(GZIPInputStream(ByteArrayInputStream(own)).readBytes().decodeToString())
    private fun pack(o: JSONObject): ByteArray = ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(o.toString().toByteArray()) } }.toByteArray()
    private fun made(on: String, change: JSONObject.() -> Unit = {}) = pack(json().put("made", on).apply(change))

    // ---- served to Maps ------------------------------------------------------------------

    private val reports = context.assets.open("community.points").use { it.readBytes() }

    private fun row(have: String = "", at: Int = 0): Map<String, String> =
        resolver.query(uri.buildUpon().appendQueryParameter("have", have).build(), null, null, null, null)!!.use {
            assertEquals(2, it.count)
            it.moveToPosition(at)
            it.columnNames.associateWith { name -> it.getString(it.getColumnIndexOrThrow(name)) }
        }

    /** Robolectric's pipe is a plain file, which ends for the reader where the writing thread has got to: ask until it is all there. */
    private fun served(layer: String, size: Int): ByteArray {
        repeat(50) {
            val bytes = resolver.openInputStream(Uri.parse("${PointsContract.URI}/$layer"))!!.use { Thread.sleep(20); it.readBytes() }
            if (bytes.size >= size) return bytes
        }
        throw AssertionError("$layer never came whole")
    }

    @Test fun `the points that came with the app are served`() {
        val row = row()
        assertEquals(setOf("layer", "version", "made", "hash", "bytes", "count"), row.keys)
        assertEquals("official" to "1", row["layer"] to row["version"])
        val bytes = served("official", own.size)
        assertContentEquals(own, bytes)
        assertEquals(PointFile.hash(bytes), row["hash"])
        assertEquals(own.size.toString(), row["bytes"])
        val points = json().getJSONArray("points")
        val waiting = (0 until points.length()).count { points.getJSONObject(it).run { has("active") && getString("status") != "pending" } }
        val state = store.state.value!!
        assertTrue(points.length() - (state.count - state.reported + state.pending) in 0..waiting)
        assertEquals(row["count"], (state.count - state.reported).toString())
    }

    @Test fun `what users reported is a second row and file`() {
        val row = row(at = 1)
        assertEquals("community" to "1", row["layer"] to row["version"])
        val bytes = served("community", reports.size)
        assertContentEquals(reports, bytes)
        assertEquals(PointFile.hash(bytes), row["hash"])
        assertEquals(1, store.state.value!!.reported)
        assertEquals(1, PointFile.read(reports, "community").count)
        assertFailsWith<IOException> { PointFile.read(reports) }
        assertFailsWith<IOException> { PointFile.read(own, "community") }
    }

    @Test fun `nothing can be written and other layers are not there`() {
        assertFailsWith<SecurityException> { provider.openFile(Uri.parse("${PointsContract.URI}/official"), "rw") }
        for (path in listOf("", "/mine", "/official/x", "/../official")) {
            assertFailsWith<FileNotFoundException>(path) { provider.openFile(Uri.parse(PointsContract.URI + path), "r") }
        }
    }

    @Test fun `only Maps itself is believed to have them`() {
        val hash = row()["hash"]!!
        val shadow = org.robolectric.Shadows.shadowOf(provider)
        shadow.setCallingPackage("some.other.app")
        row(hash)
        assertFalse(store.state.value!!.taken)
        shadow.setCallingPackage(Packages.PATCHED_MAPS)
        row("0000")
        assertFalse(store.state.value!!.taken)
        row(hash)
        assertTrue(store.state.value!!.taken)
        assertTrue(PointStore(context).apply { held() }.state.value!!.taken)
    }

    @Test fun `those not in use are not counted`() {
        val o = json()
        val all = o.getJSONArray("points")
        val official = (0 until all.length()).map(all::getJSONObject).filter { it.getString("status") == "official" && !it.has("active") }
        val before = PointFile.read(pack(o)).count
        for ((i, active) in listOf("{\"suspended\":true}", "{\"from\":\"2999-01-01\"}", "{\"from\":\"2020-01-01\"}", "{\"from\":\"soon\"}", "{}").withIndex()) {
            official[i].put("active", JSONObject(active))
        }
        assertEquals(before - 2, PointFile.read(pack(o)).count)
    }

    // ---- kept ----------------------------------------------------------------------------

    @Test fun `a later file takes over, is announced and kept, until the app brings a newer one`() {
        var told = 0
        resolver.registerContentObserver(uri, true, object : ContentObserver(null) {
            override fun onChange(self: Boolean) { told++ }
        })
        val new = PointFile.read(made("2030-01-01T00:00:00Z"))
        store.held()
        store.replace(new)
        assertEquals(1, told)
        assertEquals(new.hash, row()["hash"])
        assertEquals(new.hash, PointStore(context).held()!!.hash)
        assertEquals(listOf("official.points"), later.parentFile!!.list()!!.toList())
        later.writeBytes(made("2020-01-01T00:00:00Z"))
        assertEquals(PointFile.hash(own), PointStore(context).held()!!.hash)
        assertFalse(later.exists())
    }

    @Test fun `a damaged later file is thrown away`() {
        later.parentFile!!.mkdirs()
        later.writeBytes(made("2030-01-01T00:00:00Z").copyOf(5000))
        assertEquals(PointFile.hash(own), store.held()!!.hash)
        assertFalse(later.exists())
    }

    // ---- the updater ---------------------------------------------------------------------

    private val day = 24 * 60 * 60_000L
    private val index = "https://example.org/a/latest.json"
    private var time = 1_900_000_000_000L  // 2030-03
    private val asked = mutableListOf<String>()
    private val answers = mutableMapOf<String, () -> Answer>()
    private class Answer(val code: Int, val body: ByteArray = ByteArray(0), val to: String? = null, val breaks: Boolean = false)

    private fun updater(address: String = index) = PointUpdater(store, context.getSharedPreferences("points", 0), address, { time }) { url ->
        asked += url.toString()
        val answer = answers[url.toString()]?.invoke() ?: Answer(404)
        object : HttpURLConnection(url) {
            override fun connect() {}
            override fun disconnect() {}
            override fun usingProxy() = false
            override fun getResponseCode() = answer.code
            override fun getHeaderField(name: String) = if (name == "Location") answer.to else null
            override fun getInputStream(): InputStream = if (!answer.breaks) answer.body.inputStream() else object : InputStream() {
                override fun read() = throw IOException("Connection reset")
            }
        }
    }

    private fun publish(file: ByteArray, made: String = "2030-02-01T00:00:00Z", change: JSONObject.() -> Unit = {}) {
        val latest = JSONObject().put("format", "tw-enforcement-points").put("version", 1).put("made", made).put("bytes", file.size)
            .put("sha256", PointFile.hash(file)).put("file", "official.points").apply(change)
        answers[index] = { Answer(200, latest.toString().toByteArray()) }
        answers["https://example.org/a/official.points"] = { Answer(200, file) }
    }

    @Test fun `without an address nothing is asked or scheduled`() {
        assertEquals("", PointUpdater.ADDRESS)
        assertFalse(updater("").due())
        assertFalse(updater("").update())
        assertEquals(emptyList(), asked)
        PointUpdateJob.schedule(context)
        row()
        assertEquals(emptyList(), context.getSystemService(JobScheduler::class.java).allPendingJobs)
    }

    @Test fun `newer points are taken once a week`() {
        val new = made("2030-02-01T00:00:00Z")
        publish(new)
        assertTrue(updater().update())
        assertEquals(PointFile.hash(new), row()["hash"])
        assertEquals(2, asked.size)
        time += 7 * day - 1
        assertFalse(updater().update())
        assertEquals(2, asked.size)
        time += 1
        assertFalse(updater().update(), "the same again")
        assertEquals(3, asked.size, "only the index")
        time -= 100 * day
        assertTrue(updater().due(), "the clock was set back")
    }

    @Test fun `a file sent on to another server is followed over HTTPS only`() {
        val new = made("2030-02-01T00:00:00Z")
        publish(new)
        answers["https://example.org/a/official.points"] = { Answer(302, to = "https://files.example.net/x") }
        answers["https://files.example.net/x"] = { Answer(200, new) }
        assertTrue(updater().update())

        time += 8 * day
        publish(made("2030-03-01T00:00:00Z"), "2030-03-01T00:00:00Z")
        answers["https://example.org/a/official.points"] = { Answer(302, to = "http://files.example.net/x") }
        assertFalse(updater().update())
        assertFalse(asked.any { it.startsWith("http://") })
        assertEquals(PointFile.hash(new), row()["hash"])
    }

    @Test fun `whatever is wrong the old ones stay and the next try is a day later`() {
        val good = made("2030-02-01T00:00:00Z")
        val few = made("2030-02-01T00:00:00Z") {
            val all = getJSONArray("points")
            put("points", JSONArray().also { for (i in 0 until all.length() / 2) it.put(all[i]) })
        }
        val wrong = mapOf<String, () -> Unit>(
            "no answer" to { answers.clear() },
            "not an index" to { answers[index] = { Answer(200, "<html>".toByteArray()) } },
            "a huge index" to { answers[index] = { Answer(200, ByteArray(100_000)) } },
            "cut off" to { publish(good); answers["https://example.org/a/official.points"] = { Answer(200, good.copyOf(1000)) } },
            "longer" to { publish(good); answers["https://example.org/a/official.points"] = { Answer(200, good + 1) } },
            "breaks" to { publish(good); answers["https://example.org/a/official.points"] = { Answer(200, good, breaks = true) } },
            "damaged" to { publish(good) { put("sha256", "0".repeat(64)) } },
            "another version of the index" to { publish(good) { put("version", 2) } },
            "another version of the file" to { publish(made("2030-02-01T00:00:00Z") { put("version", 2) }) },
            "another date in the file" to { publish(made("2030-01-01T00:00:00Z")) },
            "from the future" to { publish(made("2031-01-01T00:00:00Z"), "2031-01-01T00:00:00Z") },
            "not a date" to { publish(good) { put("made", "2030-99-99T00:00:00Z") } },
            "elsewhere" to { publish(good) { put("file", "https://example.net/official.points") } },
            "above" to { publish(good) { put("file", "../official.points") } },
            "too large" to { publish(good) { put("bytes", 5_000_000) } },
            "half of the points" to { publish(few) },
        )
        for ((what, prepare) in wrong) {
            answers.clear()
            prepare()
            assertTrue(updater().due(), what)
            assertFalse(updater().update(), what)
            assertEquals(PointFile.hash(own), row()["hash"], what)
            assertFalse(later.exists(), what)
            assertFalse(updater().due(), what)
            time += day
        }
        assertNull(asked.find { "example.net" in it })
        publish(good)
        assertTrue(updater().update())
        assertNotNull(later.takeIf { it.exists() })
    }
}
