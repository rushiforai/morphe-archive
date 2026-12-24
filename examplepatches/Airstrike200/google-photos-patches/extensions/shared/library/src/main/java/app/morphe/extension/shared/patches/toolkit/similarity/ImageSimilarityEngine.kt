package app.morphe.extension.shared.patches.toolkit.similarity

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem

/**
 * Finds duplicate and near-identical images by difference hash (dHash): a 9×8 grayscale grid gives
 * 64 left-to-right brightness gradients, which survive brightness, contrast and colour edits.
 */
/** An item and the dHash of its thumbnail. */
data class Hashed(val item: MediaItem, val hash: Long)

/** A grouped item and the [Cluster] it belongs to. */
data class Clustered(val item: MediaItem, val cluster: Cluster)

object ImageSimilarityEngine {
    private const val COLUMNS = 9
    private const val ROWS = 8
    private const val HASH_BITS = 64
    private const val RED_WEIGHT = 299
    private const val GREEN_WEIGHT = 587
    private const val BLUE_WEIGHT = 114
    private const val WEIGHT_TOTAL = 1000

    /** The 64-bit dHash of [bitmap], or null when it is missing, recycled or unreadable. */
    @JvmStatic
    fun calculateDifferenceHash(bitmap: Bitmap?): Long? {
        if (bitmap == null || bitmap.isRecycled) {
            return null
        }
        return runCatching { hashOf(grid(bitmap)) }
            .onFailure { Logger.printException({ "calculateDifferenceHash error" }, it) }
            .getOrNull()
    }

    /** 1.0 for identical hashes, 0.0 for opposite ones: `1 - hammingDistance / hashBits`. */
    @JvmStatic
    fun calculateSimilarity(hashA: Long, hashB: Long): Double =
        1.0 - java.lang.Long.bitCount(hashA xor hashB).toDouble() / HASH_BITS

    /**
     * Groups items as Google Photos Toolkit does: each item, in order, joins the earliest group
     * whose first item it is [threshold] alike to, or starts a group. Singletons are left out.
     */
    @JvmStatic
    fun clusterSimilarItems(
        hashed: List<Hashed>,
        threshold: SimilarityThreshold,
    ): List<List<MediaItem>> {
        val groups = mutableListOf<MutableList<Hashed>>()
        hashed.forEach { item ->
            val joined = groups.firstOrNull {
                threshold.admits(calculateSimilarity(item.hash, it.first().hash))
            }
            joined?.add(item) ?: groups.add(mutableListOf(item))
        }
        return groups.filter { it.size > 1 }.map { group -> group.map { it.item } }
    }

    /** Each grouped item's [Cluster]: numbered from 1, the first of each group kept. */
    @JvmStatic
    fun clustersOf(groups: List<List<MediaItem>>): List<Clustered> =
        groups.flatMapIndexed { index, group ->
            group.mapIndexed { rank, item ->
                val role = if (rank == 0) Cluster.Role.KEPT else Cluster.Role.DUPLICATE
                Clustered(item, Cluster(index + 1, role))
            }
        }

    private fun grid(bitmap: Bitmap): IntArray {
        // Hardware bitmaps cannot be read pixel by pixel; scale a software copy instead.
        val software =
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    bitmap.config == Bitmap.Config.HARDWARE
            ) {
                bitmap.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                bitmap
            }
        check(!software.isRecycled) { "bitmap recycled" }
        val scaled = Bitmap.createScaledBitmap(software, COLUMNS, ROWS, true)
        val pixels = IntArray(COLUMNS * ROWS)
        scaled.getPixels(pixels, 0, COLUMNS, 0, 0, COLUMNS, ROWS)
        if (scaled !== software && scaled !== bitmap) {
            scaled.recycle()
        }
        if (software !== bitmap) {
            software.recycle()
        }
        return pixels
    }

    private fun hashOf(pixels: IntArray): Long =
        (0 until ROWS)
            .flatMap { row -> (0 until COLUMNS - 1).map { column -> row * COLUMNS + column } }
            .foldIndexed(0L) { bit, hash, i ->
                if (gray(pixels[i]) < gray(pixels[i + 1])) hash or (1L shl bit) else hash
            }

    private fun gray(pixel: Int): Int =
        (Color.red(pixel) * RED_WEIGHT +
            Color.green(pixel) * GREEN_WEIGHT +
            Color.blue(pixel) * BLUE_WEIGHT) / WEIGHT_TOTAL
}
