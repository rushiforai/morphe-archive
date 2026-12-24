package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.net.Uri
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection

/**
 * Opens a creation's bytes: content URIs locally, Google media URLs over HTTPS with the user's
 * token.
 */
internal object MediaStreams {
    private const val HTTP_ERROR = 400

    fun open(context: Context, uri: Uri): InputStream? {
        if (!MediaText.isHttpScheme(uri.scheme)) {
            return context.contentResolver.openInputStream(uri)
        }
        val url = CreationNaming.originalQualityUrl(uri.toString())
        if (!TrustedGoogleMedia.isMediaUrl(url)) {
            throw IOException("Untrusted media URL blocked")
        }
        val token = AuthTokens.get(context, null)
        val attempts =
            listOfNotNull(
                url to token,
                uri.toString() to token,
                token?.let { uri.toString() to null },
            )
        val connection = connect(attempts)
        return runCatching { DisconnectingStream(connection) }
            .onFailure { connection.disconnect() }
            .getOrThrow()
    }

    private fun connect(attempts: List<Pair<String, String?>>): HttpURLConnection {
        for ((url, token) in attempts.dropLast(1)) {
            val connection = TrustedGoogleMedia.open(url, token)
            if (connection.responseCode < HTTP_ERROR) {
                return connection
            }
            Logger.printInfo { "HTTP ${connection.responseCode}; trying the next media URL" }
            connection.disconnect()
        }
        val (url, token) = attempts.last()
        return TrustedGoogleMedia.open(url, token)
    }

    private class DisconnectingStream(private val connection: HttpURLConnection) :
        FilterInputStream(connection.inputStream) {
        override fun close() {
            try {
                super.close()
            } finally {
                connection.disconnect()
            }
        }
    }
}
