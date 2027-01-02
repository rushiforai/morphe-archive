package tw.pamogug.manager

import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tw.pamogug.manager.map.Locating
import tw.pamogug.manager.map.bearing
import tw.pamogug.manager.map.locating
import tw.pamogug.manager.map.near
import tw.pamogug.manager.points.MapPoint
import tw.pamogug.manager.report.Answer
import tw.pamogug.manager.report.Fix
import tw.pamogug.manager.report.Report
import tw.pamogug.manager.report.ReportDesk
import tw.pamogug.manager.report.ReportStart
import tw.pamogug.manager.report.ReportType
import tw.pamogug.manager.report.Step
import tw.pamogug.manager.report.allowed
import tw.pamogug.manager.report.ways
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReportTest {
    private val report = Report("id", "tw-27q2c4ae", ReportType.LIMIT, null, null, null, false, emptyList(), 60, 40, null, emptyList(), "2026-12-30", "", null, "3.0.0")

    private class Server(url: URL, val code: Int, val says: String) : HttpURLConnection(url) {
        val got = ByteArrayOutputStream()
        override fun connect() {}
        override fun disconnect() {}
        override fun usingProxy() = false
        override fun getOutputStream() = got
        override fun getResponseCode() = if (code == 0) throw IOException("No network") else code
        override fun getErrorStream() = says.byteInputStream()
    }

    private fun answer(code: Int, says: String = "") = ReportDesk("https://reports.example/") { Server(it, code, says) }.send(report, "t")

    @Test fun `it sends what was filled in, and nothing about a place that was not asked for`() {
        lateinit var server: Server
        val desk = ReportDesk("https://reports.example/") { Server(it, 201, "").also { made -> server = made } }
        assertEquals(Answer.Done, desk.send(report, "token", "someone@example.com", listOf(byteArrayOf(-1, -40, 7))))
        assertEquals("https://reports.example/v1/reports", server.url.toString())
        assertEquals("POST", server.requestMethod)
        val parts = server.got.toString(Charsets.ISO_8859_1).split("--" + server.getRequestProperty("Content-Type").substringAfter("boundary="))
        assertEquals(listOf("", "--\r\n"), listOf(parts.first(), parts.last()))
        assertEquals("\r\nContent-Disposition: form-data; name=\"photo\"; filename=\"photo.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n\u00ff\u00d8\u0007\r\n", parts[2])
        val sent = JSONObject(parts[1].substringAfter("name=\"report\"\r\n\r\n"))
        assertEquals("token someone@example.com", "${sent.getString("token")} ${sent.getString("contact")}")
        assertEquals("limit", sent.getString("type"))
        assertEquals(60, sent.getInt("limit"))
        assertTrue(sent.has("lat") && sent.isNull("lat") && sent.isNull("lng") && sent.isNull("accuracy"))
        assertEquals(Answer.Done, desk.takeBack("id"))
        assertEquals("DELETE https://reports.example/v1/reports/id", "${server.requestMethod} ${server.url}")
    }

    @Test fun `it says whether the server said no or nobody answered`() {
        assertEquals(Answer.Refused("often"), answer(429, """{"error":"often"}"""))
        assertEquals(Answer.Refused("full"), answer(503, """{"error":"full"}"""))
        assertEquals(Answer.Lost, answer(0))
        assertEquals(Answer.Lost, answer(500, "x"))
        // The sign-in page of a hotel's network.
        assertEquals(Answer.Lost, answer(302))
        assertEquals(Answer.Lost, answer(403, "<html>"))
    }

    @Test fun `the check loads nothing from anywhere else`() {
        val ours = "https://reports.example/report/"
        assertTrue(allowed("reports.example", ours) && allowed("challenges.cloudflare.com", ours) && allowed("a.challenges.cloudflare.com", ours))
        for (host in listOf(null, "", "example", "evil.reports.example", "evilchallenges.cloudflare.com", "cloudflare.com")) assertFalse(allowed(host, ours), host)
    }

    @Test fun `photos do not go over to the next report`() {
        val desk = ReportDesk("https://reports.example/")
        desk.photos += byteArrayOf(1)
        desk.start = null
        assertTrue(desk.photos.isEmpty())
    }

    @Test fun `without a server nothing offers to report`() {
        assertFalse(ReportDesk("").open)
        assertTrue(ReportDesk("https://reports.example/").open)
    }

    @Test fun `a line drawn on the map says which way`() {
        assertEquals(listOf(0, 90, 180, 270, 45, 0), listOf(0f to -9f, 9f to 0f, 0f to 9f, -9f to 0f, 9f to -9f, -0.01f to -9f).map { (right, down) -> bearing(right, down) })
    }

    @Test fun `it begins with the map only for a point that is missing and not placed yet`() {
        val desk = ReportDesk("https://reports.example/")
        fun step(start: ReportStart) = desk.also { it.start = start }.step
        assertEquals(Step.FORM, step(ReportStart(POINT, 25.0, 121.5, null)))
        assertEquals(Step.PLACE, step(ReportStart(null, 25.0, 121.5, null)))
        assertEquals(Step.WAY, step(ReportStart(null, 25.0, 121.5, null, placed = true)))
    }

    @Test fun `both ways are the one drawn and the opposite`() {
        assertEquals(listOf(emptyList(), listOf(300), listOf(300, 120)), listOf(ways(null, true), ways(300, false), ways(300, true)))
    }

    @Test fun `what stands close by may be the same point`() {
        // About 33 and 111 metres to the north.
        val points = listOf(POINT.copy(id = "far", lat = 25.001), POINT.copy(id = "near", lat = 25.0003), POINT)
        assertEquals(listOf(POINT.id, "near"), near(25.0, 121.5, points).map { it.first.id })
    }

    @Test fun `it says why the phone cannot be found`() {
        val fix = Fix(25.0, 121.5, 5)
        assertEquals(Locating.DENIED, locating(allowed = false, on = true, fix = fix, lost = false))
        assertEquals(Locating.OFF, locating(allowed = true, on = false, fix = fix, lost = false))
        assertEquals(Locating.SEARCHING, locating(allowed = true, on = true, fix = null, lost = false))
        assertEquals(Locating.LOST, locating(allowed = true, on = true, fix = null, lost = true))
        assertEquals(Locating.FOUND, locating(allowed = true, on = true, fix = fix, lost = true))
        assertEquals(Locating.POOR, locating(allowed = true, on = true, fix = fix.copy(accuracy = 80), lost = false))
    }

    private companion object {
        val POINT = MapPoint("tw-1", "official", "speed", listOf("speed"), 25.0, 121.5, listOf(90), false, 60, null, null, "", "official", false, true, false)
    }
}
