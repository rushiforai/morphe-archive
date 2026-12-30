package tw.pamogug.manager.update

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import tw.pamogug.manager.points.upTo
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateStep {
    data object Idle : UpdateStep
    data object Checking : UpdateStep
    /** GitHub has nothing newer. */
    data object Newest : UpdateStep
    data class Newer(val versionName: String) : UpdateStep
    /** GitHub could not be asked. */
    data object Offline : UpdateStep
    /** GitHub answers no more questions from this address for a while. */
    data object Limited : UpdateStep
    /** GitHub says something that no release of this app looks like. */
    data object Unclear : UpdateStep
}

/** Compares as numbers, so that 2.0.10 is newer than 2.0.9 and 2.1 the same as 2.1.0. */
fun compareVersions(a: String, b: String): Int {
    fun numbers(version: String) = version.split('.').map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
    val (left, right) = numbers(a) to numbers(b)
    for (i in 0 until maxOf(left.size, right.size)) {
        val order = left.getOrElse(i) { 0 }.compareTo(right.getOrElse(i) { 0 })
        if (order != 0) return order
    }
    return 0
}

private val TAG = Regex("v(\\d{1,6}(?:\\.\\d{1,6}){1,3})")

/** What GitHub's [answer] about the latest release means for the [installed] version. */
fun updateIn(answer: String, installed: String): UpdateStep = try {
    val version = TAG.matchEntire(JSONObject(answer).getString("tag_name"))?.groupValues?.get(1)
    when {
        version == null -> UpdateStep.Unclear
        compareVersions(version, installed) > 0 -> UpdateStep.Newer(version)
        else -> UpdateStep.Newest
    }
} catch (_: JSONException) {
    UpdateStep.Unclear
}

/**
 * Tells whether GitHub has a newer version of this app, when asked to. It neither downloads nor installs one.
 */
class UpdateFlow(
    val installed: String,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val connect: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection },
) {
    private val current = MutableStateFlow<UpdateStep>(UpdateStep.Idle)
    val step: StateFlow<UpdateStep> = current.asStateFlow()

    /** On the main thread. */
    fun check() {
        if (current.value == UpdateStep.Checking) return
        current.value = UpdateStep.Checking
        scope.launch { current.value = withContext(io) { ask() } }
    }

    private fun ask(): UpdateStep = try {
        val connection = connect(URL(LATEST))
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            // Android's own names the phone's model and build.
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; K)")
            when (connection.responseCode) {
                HttpURLConnection.HTTP_OK -> updateIn(connection.inputStream.use { it.upTo(MAX_ANSWER) }.decodeToString(), installed)
                403, 429 -> UpdateStep.Limited
                else -> UpdateStep.Unclear
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: IOException) {
        UpdateStep.Offline
    }

    companion object {
        /** Leaves out drafts and pre-releases. */
        const val LATEST = "https://api.github.com/repos/shuili1013/Pamogug/releases/latest"
        private const val TIMEOUT_MS = 20_000
        private const val MAX_ANSWER = 1_000_000
    }
}
