package app.morphe.extension.shared.patches.toolkit.dedup

import android.content.Context
import android.util.LruCache
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.ThumbnailLoader
import app.morphe.extension.shared.patches.toolkit.similarity.Hashed
import app.morphe.extension.shared.patches.toolkit.similarity.ImageSimilarityEngine
import app.morphe.extension.shared.patches.toolkit.similarity.SimilarityThreshold
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Result of a similarity scan: matched groups plus exact counts of photos compared. */
internal data class ScanOutcome(
    val groups: List<List<MediaItem>>,
    val compared: Int,
    val totalAvailable: Int,
    val cancelled: Boolean,
)

/**
 * Groups visually similar images: hashes their thumbnails in bounded parallel chunks, caches the
 * compact 64-bit dHashes in memory, and clusters the hashes.
 */
internal object SimilarityScan {
    private const val CHUNK_SIZE = 32
    private const val CHUNK_TIMEOUT_SECONDS = 30L
    private const val MIN_WORKERS = 2
    private const val MAX_WORKERS = 4
    private const val MAX_CACHED_HASHES = 50_000

    // Store only the 64-bit dHash per URL instead of decoded bitmaps so scanning thousands of
    // photos stays within a few megabytes of heap and re-clustering with new settings is instant.
    private val hashes = LruCache<String, Long>(MAX_CACHED_HASHES)

    @JvmStatic fun clearCache() = hashes.evictAll()

    /**
     * Groups alike items among [limit.slice(found)]. Runs in bounded chunks, reporting progress
     * after each chunk and stopping early if [isCancelled] becomes true.
     */
    @JvmStatic
    fun scan(
        context: Context,
        account: AccountInfo,
        found: List<MediaItem>,
        threshold: SimilarityThreshold,
        limit: CompareLimit,
        isCancelled: () -> Boolean = { false },
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): ScanOutcome {
        val candidates = limit.slice(found)
        val total = candidates.size
        onProgress(0, total)
        if (total < 2) {
            return ScanOutcome(emptyList(), total, found.size, cancelled = false)
        }

        val hashed = ArrayList<Hashed>(total)
        val workers = Runtime.getRuntime().availableProcessors().coerceIn(MIN_WORKERS, MAX_WORKERS)
        val pool = Executors.newFixedThreadPool(workers)
        var done = 0
        var cancelled = false
        try {
            for (chunk in candidates.chunked(CHUNK_SIZE)) {
                if (isCancelled()) {
                    cancelled = true
                    break
                }
                val futures =
                    pool.invokeAll(
                        chunk.map { item -> Callable { hash(context, account, item) } },
                        CHUNK_TIMEOUT_SECONDS,
                        TimeUnit.SECONDS,
                    )
                for (future in futures) {
                    runCatching { future.get() }.getOrNull()?.let(hashed::add)
                }
                done += chunk.size
                onProgress(done, total)
            }
        } finally {
            pool.shutdownNow()
        }

        if (cancelled) {
            return ScanOutcome(emptyList(), done, found.size, cancelled = true)
        }
        val groups = ImageSimilarityEngine.clusterSimilarItems(hashed, threshold)
        return ScanOutcome(groups, done, found.size, cancelled = false)
    }

    private fun hash(context: Context, account: AccountInfo, item: MediaItem): Hashed? {
        val url = item.remoteUrl.takeIf { it.isNotEmpty() } ?: return null
        val cached = hashes.get(url)
        if (cached != null) {
            return Hashed(item, cached)
        }
        val bitmap = ThumbnailLoader.fetch(context, url, account) ?: return null
        val dHash =
            try {
                ImageSimilarityEngine.calculateDifferenceHash(bitmap)
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        if (dHash != null) {
            hashes.put(url, dHash)
        }
        return dHash?.let { Hashed(item, it) }
    }
}
