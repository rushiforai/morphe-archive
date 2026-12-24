package app.morphe.extension.shared.patches.storyfonts

import android.content.Context
import android.util.LruCache
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.CdnAssetDownloader
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * Story font files in the app's files/fonts: Google Sans extracted from the extension's assets, the
 * rest downloaded from Google Fonts' CDN the first time a story asks for them. A file under
 * [MIN_FONT_BYTES] is a failed download.
 */
internal object FontStore {
    private const val MIN_FONT_BYTES = 1_000L
    private const val FONTS_DIR = "fonts"
    private const val ASSET_DIR = "fonts/"
    // A story uses two or three cuts of a few hundred KB each; this holds a few stories' worth.
    private const val MAX_CACHED_BYTES = 8 * 1024 * 1024
    private val PATCHED_FONTS_DIR = File("/data/data/app.morphe.android.apps.photos/files/fonts")
    private val STOCK_FONTS_DIR = File("/data/data/com.google.android.apps.photos/files/fonts")

    private val bytesCache =
        object : LruCache<String, ByteArray>(MAX_CACHED_BYTES) {
            override fun sizeOf(key: String, value: ByteArray): Int = value.size
        }

    // At most one download per catalog file; bounded by the catalog's size.
    private val fetching: MutableSet<String> = ConcurrentHashMap.newKeySet()

    fun anyContext(given: Context?): Context? = given ?: Utils.getContext() ?: Utils.getActivity()

    fun dir(given: Context?): File {
        val context = anyContext(given)
        return when {
            context != null -> File(context.filesDir, FONTS_DIR).apply { mkdirs() }
            PATCHED_FONTS_DIR.exists() -> PATCHED_FONTS_DIR
            else -> STOCK_FONTS_DIR
        }
    }

    fun isUsable(file: File): Boolean = file.exists() && file.length() > MIN_FONT_BYTES

    /**
     * A usable font file: on disk, or extracted from the assets when bundled. A catalog font that
     * is missing starts downloading and is null until it lands.
     */
    fun fileOrFetch(context: Context?, dir: File, fileName: String): File? {
        val file = File(dir, fileName)
        if (!isUsable(file)) {
            extractBundled(context, file)
        }
        if (isUsable(file)) {
            return file
        }
        fetch(file)
        return null
    }

    fun extractBundledFonts(context: Context?, dir: File) {
        FontCatalog.BUNDLED.forEach { name -> extractBundled(context, File(dir, name)) }
    }

    /**
     * Font bytes from memory, the fonts directory, or the assets, in that order; a missing catalog
     * font starts downloading and is null until it lands.
     */
    fun bytes(context: Context?, dir: File, fileName: String): ByteArray? {
        val loaded =
            bytesCache.get(fileName)
                ?: diskBytes(File(dir, fileName))
                ?: assetBytes(context, dir, fileName)
        if (loaded == null) {
            fetch(File(dir, fileName))
        } else {
            bytesCache.put(fileName, loaded)
        }
        return loaded
    }

    fun readFile(file: File): ByteArray? =
        if (file.exists() && file.canRead()) runCatching { file.readBytes() }.getOrNull() else null

    private fun fetch(dest: File) {
        val font = FontCatalog.byFileName(dest.name) ?: return
        if (!fetching.add(font.fileName)) return
        Thread(
                {
                    Logger.printInfo { "Downloading font on demand: ${dest.name}" }
                    runCatching { CdnAssetDownloader.download(font.url, dest) }
                    fetching.remove(font.fileName)
                },
                "FontDownloader-${dest.name}",
            )
            .start()
    }

    private fun diskBytes(file: File): ByteArray? =
        if (isUsable(file)) readFile(file)?.takeIf { it.isNotEmpty() } else null

    private fun assetBytes(context: Context?, dir: File, fileName: String): ByteArray? {
        val ctx = anyContext(context) ?: return null
        val bytes =
            runCatching { ctx.assets.open(ASSET_DIR + fileName).use { it.readBytes() } }
                .getOrNull()
                ?.takeIf { it.size > MIN_FONT_BYTES }
        if (bytes != null) {
            extractBundled(ctx, File(dir, fileName))
            Logger.printDebug { "Supplying $fileName from assets (${bytes.size} bytes)" }
        }
        return bytes
    }

    private fun extractBundled(context: Context?, dest: File) {
        val ctx = anyContext(context) ?: return
        if (isUsable(dest)) {
            return
        }
        runCatching {
            ctx.assets.open(ASSET_DIR + dest.name).use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dest.setReadable(true, false)
            Logger.printInfo { "Extracted bundled font ${dest.name} (${dest.length()} bytes)" }
        }
    }
}
