package tw.pamogug.manager.report

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.roundToInt

const val MOST_PHOTOS = 3
private const val MAX_PHOTO = 500_000

/**
 * The picture drawn anew and small enough for the server, so that nothing goes along of what the camera noted, such as
 * the place. Null if it cannot be read. Blocks.
 */
fun smaller(resolver: ContentResolver, photo: Uri): ByteArray? = try {
    var bytes: ByteArray? = null
    for ((side, quality) in listOf(1600 to 80, 1600 to 60, 1200 to 60, 900 to 50)) {
        val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, photo)) { decoder, info, _ ->
            val by = side.toFloat() / max(info.size.width, info.size.height)
            if (by < 1) decoder.setTargetSize(max(1, (info.size.width * by).roundToInt()), max(1, (info.size.height * by).roundToInt()))
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
        bitmap.recycle()
        if (bytes.size <= MAX_PHOTO) break
    }
    bytes?.takeIf { it.size <= MAX_PHOTO }
} catch (_: IOException) {
    null
} catch (_: SecurityException) {
    null
}
