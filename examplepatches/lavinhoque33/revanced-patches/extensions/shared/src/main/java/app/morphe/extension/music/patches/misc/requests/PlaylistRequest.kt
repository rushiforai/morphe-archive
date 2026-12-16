package app.morphe.extension.music.patches.misc.requests

import androidx.annotation.GuardedBy
import app.morphe.extension.music.patches.misc.AutoSongVersionPatch
import app.morphe.extension.shared.utils.Logger
import app.morphe.extension.shared.utils.Utils
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

class PlaylistRequest private constructor(
    private val playlistId: String,
    private val result: CompletableFuture<Song?>,
) {
    /** The uniquely matched album recording, with metadata belonging to that recording. */
    data class Song(
        val videoId: String,
        val title: String,
        val artist: String,
        val durationSeconds: Int,
    )

    private val timeFetched = System.currentTimeMillis()

    fun isExpired(now: Long): Boolean =
        now - timeFetched > CACHE_RETENTION_TIME_MILLISECONDS ||
                (result.isDone && (result.isCompletedExceptionally || result.getNow(null) == null))

    /** Delivers the identity-based result without making the player wait. */
    fun whenResolved(consumer: Consumer<Song?>) {
        result.thenAccept(consumer)
    }

    companion object {
        private const val CACHE_RETENTION_TIME_MILLISECONDS = 60 * 1000L

        @GuardedBy("itself")
        private val cache: MutableMap<String, PlaylistRequest> = HashMap()

        @JvmStatic
        fun fetchRequestIfNeeded(videoId: String, playlistId: String): PlaylistRequest = synchronized(cache) {
            val now = System.currentTimeMillis()
            cache.values.removeIf { request -> request.isExpired(now) }

            cache[videoId]?.takeIf { it.playlistId == playlistId }
                ?: startRequest(videoId, playlistId).also { cache[videoId] = it }
        }

        private fun startRequest(videoId: String, playlistId: String): PlaylistRequest {
            val result = CompletableFuture.supplyAsync({
                try {
                    AutoSongVersionPatch.resolveAlbumSong(videoId, playlistId)?.let { song ->
                        Song(song.videoId(), song.title(), song.artist(), song.durationSeconds())
                    }
                } catch (ex: Exception) {
                    Logger.printException({ "album song lookup failed" }, ex)
                    null
                }
            }, Utils::runOnBackgroundThread)

            return PlaylistRequest(playlistId, result)
        }
    }
}
