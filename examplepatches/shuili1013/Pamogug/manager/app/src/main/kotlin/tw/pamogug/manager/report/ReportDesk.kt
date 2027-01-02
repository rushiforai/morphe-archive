package tw.pamogug.manager.report

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONException
import org.json.JSONObject
import tw.pamogug.manager.BuildConfig
import tw.pamogug.manager.R
import tw.pamogug.manager.points.upTo
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/** The form, and the two things that are said on a map, which then has the whole screen. */
enum class Step(@param:StringRes val title: Int) { FORM(R.string.report_title), PLACE(R.string.report_where), WAY(R.string.report_to) }

sealed interface Answer {
    data object Done : Answer
    /** The server said no, with one of its words for why. */
    data class Refused(val why: String) : Answer
    /** Nobody answered. It may be sent again. */
    data object Lost : Answer
}

/**
 * Sends reports to the server in server/, when the user presses the button and not before. None of these is kept on the phone.
 * [address] is empty until there is a server: then nothing in the app offers to report.
 */
class ReportDesk(
    val address: String = BuildConfig.REPORTS,
    private val connect: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection },
) {
    val open = address.isNotEmpty()

    /** What the form is about. */
    private var begun by mutableStateOf<ReportStart?>(null)
    var start: ReportStart?
        get() = begun
        set(value) {
            photos.clear()
            begun = value
            // One that is missing has to be placed before anything else can be said of it.
            step = if (value == null || value.point != null) Step.FORM else if (value.placed) Step.WAY else Step.PLACE
        }
    var step by mutableStateOf(Step.FORM)

    /** For the bar at the top. */
    val title get() = if (step == Step.FORM && begun != null && begun?.point == null) R.string.report_missing else step.title

    /** What goes with the report, from [smaller]. Too large to be saved with the form when Android ends the app. */
    val photos = mutableStateListOf<ByteArray>()

    /** Blocks. Sent twice it is still one report. [token] is from [HumanCheck]; [contact] is an email address or empty. */
    fun send(report: Report, token: String, contact: String = "", photos: List<ByteArray> = emptyList()): Answer {
        val border = "----${UUID.randomUUID()}"
        val body = ByteArrayOutputStream()
        fun part(head: String, bytes: ByteArray) {
            body.write("--$border\r\nContent-Disposition: form-data; $head\r\n\r\n".encodeToByteArray())
            body.write(bytes)
            body.write("\r\n".encodeToByteArray())
        }
        part("name=\"report\"", report.json().put("token", token).put("contact", contact).toString().encodeToByteArray())
        for (photo in photos) part("name=\"photo\"; filename=\"photo.jpg\"\r\nContent-Type: image/jpeg", photo)
        body.write("--$border--\r\n".encodeToByteArray())
        return ask("POST", "v1/reports", body.toByteArray(), "multipart/form-data; boundary=$border")
    }

    /** What was pressed in Maps, see [tw.pamogug.manager.taps.TapBox]. Blocks. */
    fun taps(json: String) = ask("POST", "v1/taps", json.encodeToByteArray(), "application/json")

    fun takeBack(id: String) = ask("DELETE", "v1/reports/$id", null)

    private fun ask(method: String, path: String, body: ByteArray?, type: String = ""): Answer {
        try {
            val url = URL(URL(address), path)
            if (url.protocol != "https" && !BuildConfig.DEBUG) throw IOException("Not HTTPS")
            val connection = connect(url)
            try {
                connection.requestMethod = method
                connection.instanceFollowRedirects = false
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                // Android's own names the phone's model and build.
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; K)")
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", type)
                    connection.setFixedLengthStreamingMode(body.size)
                    connection.outputStream.use { it.write(body) }
                }
                val code = connection.responseCode
                if (code in 200..299) return Answer.Done
                if (code !in 400..499 && code != HttpURLConnection.HTTP_UNAVAILABLE) return Answer.Lost
                val said = connection.errorStream?.use { it.upTo(MAX_ANSWER) }?.decodeToString().orEmpty()
                return Answer.Refused(JSONObject(said).getString("error"))
            } finally {
                connection.disconnect()
            }
        } catch (_: IOException) {
            return Answer.Lost
        } catch (_: JSONException) {
            // Not from the server, but from something on the way to it.
            return Answer.Lost
        }
    }

    private companion object {
        const val TIMEOUT_MS = 20_000
        const val MAX_ANSWER = 8_000
    }
}
