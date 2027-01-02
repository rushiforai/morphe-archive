package tw.pamogug.manager

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import org.json.JSONObject
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import tw.pamogug.core.Packages
import tw.pamogug.core.SettingsContract
import tw.pamogug.core.TapsContract
import tw.pamogug.manager.report.ReportDesk
import tw.pamogug.manager.settings.SettingsProvider
import tw.pamogug.manager.taps.Tap
import tw.pamogug.manager.taps.TapBox
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class TapsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val saved = context.getSharedPreferences("taps", Context.MODE_PRIVATE)
    private var clock = 1_800_000_000_000L
    private val sent = mutableListOf<Pair<URL, String>>()
    /** What the server says next: a code, and why not. Null: no network. */
    private var answer: Pair<Int, String>? = 201 to ""

    private inner class Server(url: URL) : HttpURLConnection(url) {
        val body = ByteArrayOutputStream()
        override fun connect() = Unit
        override fun disconnect() = Unit
        override fun usingProxy() = false
        override fun getOutputStream() = body
        override fun getResponseCode(): Int {
            val (code, _) = answer ?: throw IOException("no network")
            sent += url to body.toString("UTF-8")
            return code
        }
        override fun getErrorStream() = """{"error":"${answer?.second}"}""".byteInputStream()
    }

    private val desk = ReportDesk("https://example.org/report/") { Server(it) }
    private val box = TapBox(saved, desk, "2.1.0") { clock }
    private fun last() = JSONObject(sent.last().second).getJSONArray("taps").let { all -> List(all.length()) { all.getJSONObject(it) } }

    @Before fun provider() { Robolectric.buildContentProvider(SettingsProvider::class.java).create(SettingsContract.AUTHORITY) }

    @Test fun `what is sent is what the server takes, and nothing else`() {
        assertTrue(box.put(Tap.Point("tw-6ygvq5r6", still = false)))
        assertTrue(box.put(Tap.Missing(25.04782, 121.51701, 92, "both")))
        assertTrue(box.send())
        assertEquals("https://example.org/report/v1/taps", sent.single().first.toString())
        val (gone, new) = last()
        assertEquals(setOf("id", "answer", "point", "app"), gone.keys().asSequence().toSet())
        assertEquals(listOf("gone", "tw-6ygvq5r6", "2.1.0"), listOf(gone["answer"], gone["point"], gone["app"]))
        assertEquals(setOf("id", "answer", "lat", "lng", "heading", "kind", "app"), new.keys().asSequence().toSet())
        assertEquals(listOf<Any>("new", 25.04782, 121.51701, 92, "both"), listOf(new["answer"], new["lat"], new["lng"], new["heading"], new["kind"]))
        assertTrue(Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}").matches(new.getString("id")))
        assertTrue(box.empty)
    }

    @Test fun `the same point counts once in 30 days`() {
        val tap = Tap.Point("tw-6ygvq5r6", still = true)
        assertTrue(box.put(tap))
        assertTrue(box.send())
        assertFalse(box.put(tap.copy(still = false)))
        assertEquals(setOf("tw-6ygvq5r6"), box.known())
        clock += 31 * 24 * 60 * 60_000L
        assertEquals(emptySet(), box.known())
        assertTrue(box.put(tap))
    }

    @Test fun `a missing one is the same nearby and the same way`() {
        assertTrue(box.put(Tap.Missing(25.0478, 121.5170, 350, "speed")))
        assertFalse(box.put(Tap.Missing(25.0480, 121.5171, 10, "red")))
        assertTrue(box.put(Tap.Missing(25.0478, 121.5170, 170, "speed")), "the other way")
        assertTrue(box.put(Tap.Missing(25.0488, 121.5170, 350, "speed")), "110 metres on")
    }

    @Test fun `without a network it waits, also when the app is ended`() {
        answer = null
        box.put(Tap.Point("tw-6ygvq5r6", still = true))
        assertFalse(box.send())
        answer = 429 to "often"
        assertFalse(box.send())
        answer = 503 to "full"
        assertFalse(TapBox(saved, desk, "2.1.0") { clock }.send())
        assertFalse(box.empty)
        val before = last().single().getString("id")
        answer = 201 to ""
        assertTrue(TapBox(saved, desk, "2.1.0") { clock }.send())
        assertEquals(before, last().single().getString("id"), "sent again it is still one")
    }

    @Test fun `what the server will never take is not kept for ever`() {
        box.put(Tap.Point("tw-6ygvq5r6", still = true))
        answer = 400 to "form"
        assertTrue(box.send())
        assertTrue(box.empty)
    }

    @Test fun `no more than ten go at once`() {
        repeat(13) { box.put(Tap.Point("tw-000$it".padEnd(9, 'a'), still = true)) }
        assertTrue(box.send())
        assertEquals(listOf(10, 3), sent.map { JSONObject(it.second).getJSONArray("taps").length() })
    }

    @Test fun `nonsense is no tap`() {
        assertNull(Tap.of("still", "../x", null, null, null, null))
        assertNull(Tap.of("maybe", "tw-6ygvq5r6", null, null, null, null))
        assertNull(Tap.of("new", null, 35.0, 139.0, 90, "speed"))
        assertNull(Tap.of("new", null, Double.NaN, 121.5, 90, "speed"))
        assertNull(Tap.of("new", null, 25.0, 121.5, 360, "speed"))
        assertNull(Tap.of("new", null, 25.0, 121.5, 90, "trap"))
        assertNotNull(Tap.of("new", null, 25.0, 121.5, 0, "red"))
    }

    @Test fun `only the patched Maps may hand something over, and only when switched on`() {
        val uri = Uri.parse(TapsContract.URI)
        val provider = Robolectric.buildContentProvider(SettingsProvider::class.java).create(SettingsContract.AUTHORITY).get()
        val tap = ContentValues().apply { put("answer", "gone"); put("point", "tw-6ygvq5r6") }
        assertFailsWith<SecurityException> { provider.insert(uri, tap) }
        shadowOf(provider).setCallingPackage(Packages.PATCHED_MAPS)
        assertNull(provider.insert(uri, tap), "off")
        assertTrue(context.graph.taps.empty)
        context.graph.settings.set(context.graph.settings.settings.value.copy(roadReports = true))
        assertNull(provider.insert(uri, ContentValues().apply { put("answer", "gone") }))
        if (context.graph.reports.open) {
            assertEquals(uri, provider.insert(uri, tap))
            assertFalse(context.graph.taps.empty)
        }
        assertFailsWith<SecurityException> { provider.insert(Uri.parse(SettingsContract.URI), tap) }
    }
}
