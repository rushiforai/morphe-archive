package app.morphe.extension.shared.patches.avatar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.min
import org.json.JSONObject

/** Downloads an account's profile picture and shapes it into a round avatar. */
internal object AvatarDownload {
    private const val USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo"
    private const val TIMEOUT_MILLIS = 10_000
    private const val MASK_COLOUR = 0xFF000000.toInt()
    private const val TOP_SAMPLE_FRACTION = 10

    /**
     * The round profile picture, or null for a default or missing one. Network; off main thread.
     */
    fun profilePicture(token: String): Bitmap? {
        val url = pictureUrl(token)?.takeUnless { isDefaultAvatarUrl(it) }
        val avatar = url?.let { downloadBitmap(it) }?.takeUnless { isDefaultSilhouette(it) }
        if (url == null) {
            Logger.printDebug { "Skipping default or empty picture URL" }
        } else if (avatar == null) {
            Logger.printInfo { "Downloaded avatar is null or default blue silhouette, skipping" }
        }
        return avatar?.let { makeCircular(it) }
    }

    fun isDefaultSilhouette(bitmap: Bitmap): Boolean {
        if (bitmap.width <= 0 || bitmap.height <= 0) return false
        return runCatching {
                val x = bitmap.width / 2
                isBlueSilhouette(
                    bitmap.getPixel(x, bitmap.height / 2),
                    bitmap.getPixel(x, max(1, bitmap.height / TOP_SAMPLE_FRACTION)),
                )
            }
            .getOrDefault(false)
    }

    /** A centre square of [source], masked to a circle. */
    fun makeCircular(source: Bitmap): Bitmap {
        val size = min(source.width, source.height)
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val radius = size / 2f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        canvas.drawARGB(0, 0, 0, 0)
        paint.color = MASK_COLOUR
        canvas.drawCircle(radius, radius, radius, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        val left = (source.width - size) / 2
        val top = (source.height - size) / 2
        canvas.drawBitmap(
            source,
            Rect(left, top, left + size, top + size),
            Rect(0, 0, size, size),
            paint,
        )
        return out
    }

    private fun downloadBitmap(url: String): Bitmap? {
        val connection = TrustedGoogleMedia.open(url, null)
        return try {
            connection.inputStream.use { BitmapFactory.decodeStream(it) }
        } finally {
            connection.disconnect()
        }
    }

    private fun pictureUrl(token: String): String? {
        val connection = URL(USER_INFO_URL).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            // This authenticated API has a fixed endpoint; never forward its token on redirects.
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            val code = connection.responseCode
            Logger.printDebug { "userinfo HTTP response code: $code" }
            if (code == HttpURLConnection.HTTP_OK) {
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                JSONObject(json).optString("picture").ifEmpty { null }
            } else {
                null
            }
        } finally {
            connection.disconnect()
        }
    }
}
