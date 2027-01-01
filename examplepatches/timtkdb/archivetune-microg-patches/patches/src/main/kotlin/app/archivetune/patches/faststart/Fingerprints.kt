package app.archivetune.patches.faststart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

/**
 * The constructor of core's innertube/pages/PlaylistPage(playlist, songs, songsContinuation, continuation).
 * YouTube.playlist() builds one from a playlist's first page, and completePlaylistPage() builds one from all pages.
 *
 * Checked against the real 16.1.0 APKs (FOSS, GMS and TV): one constructor, built in exactly those two places.
 */
internal object PlaylistPageConstructorFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/innertube/pages/PlaylistPage;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lmoe/rukamori/archivetune/innertube/models/PlaylistItem;",
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

/**
 * playback/queues/YouTubePlaylistShuffleQueue.preloadItem, declared as `override val preloadItem = null`.
 *
 * In 16.1.0 (FOSS, GMS and TV) R8 kept both the field and the getter, which is just
 * `iget-object v0, p0, preloadItem; return-object v0`. MusicService.playQueue calls it through the Queue interface.
 */
internal object ShuffleQueuePreloadItemFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/playback/queues/YouTubePlaylistShuffleQueue;",
    name = "getPreloadItem",
    returnType = "Lmoe/rukamori/archivetune/models/MediaMetadata;",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            name = "preloadItem",
            type = "Lmoe/rukamori/archivetune/models/MediaMetadata;",
        ),
    ),
)
