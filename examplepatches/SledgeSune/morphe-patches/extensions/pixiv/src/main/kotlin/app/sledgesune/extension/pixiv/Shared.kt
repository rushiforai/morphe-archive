package app.sledgesune.extension.pixiv

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.TypedValue
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

internal fun dpToPx(context: Context, dp: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.resources.displayMetrics)

internal fun dp(context: Context, value: Float): Int = dpToPx(context, value).toInt()

fun findActivity(context: Context?): Activity? {
    var current = context
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/** The same reply with another body, which is no longer the length or the encoding the headers say. */
internal fun Response.withBody(text: String, contentType: MediaType?): Response =
    newBuilder().removeHeader("Content-Length").removeHeader("Content-Encoding")
        .body(text.toResponseBody(contentType)).build()

/** A reply made on the phone, for a request that isn't sent. */
internal fun jsonResponse(request: Request, json: String): Response {
    val now = System.currentTimeMillis()
    return Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
        // The body's media type alone is not a header, and the app reads the header.
        .header("Content-Type", "application/json").sentRequestAtMillis(now).receivedResponseAtMillis(now)
        .body(json.toResponseBody("application/json".toMediaType())).build()
}
