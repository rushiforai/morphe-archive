package app.crack.extension

import android.util.Log
import java.io.File

/**
 * The size of the disk cache behind Crack's images, which the user chooses in the app.
 *
 * The Image cache size patch makes the code that builds the cache ask [diskCacheBytes]. Crack builds
 * it once, for the first image after a launch, so a new choice applies from the next launch.
 */
@Suppress("unused")
object ImageCache {
    private const val TAG = "CrackInject"
    private const val BYTES_PER_MB = 1024L * 1024L

    /** The size until the user chooses one, 2 GB. The plugin's screen shows the same. */
    private const val DEFAULT_BYTES = 2048 * BYTES_PER_MB

    /** Holds the chosen size in MB, as text. The Palace plugin `image-cache` writes it. */
    private const val DISK_CACHE_FILE = "crack-inject/image-disk-cache-mb"

    /** The size the user chose, or [DEFAULT_BYTES] when there is none that can be read. */
    @JvmStatic
    fun diskCacheBytes(): Long {
        try {
            val file = File(ScriptLoader.context.filesDir, DISK_CACHE_FILE)
            if (!file.isFile) return DEFAULT_BYTES
            val megabytes = file.readText().trim().toInt()
            if (megabytes > 0) return megabytes * BYTES_PER_MB
            Log.e(TAG, "The image disk cache cannot be $megabytes MB")
        } catch (e: Exception) {
            Log.e(TAG, "Cannot read the size of the image disk cache", e)
        }
        return DEFAULT_BYTES
    }
}
