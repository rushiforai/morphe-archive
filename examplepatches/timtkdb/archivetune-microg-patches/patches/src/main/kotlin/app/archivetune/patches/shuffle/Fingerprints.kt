package app.archivetune.patches.shuffle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * core's YouTube.playlist(playlistId), which loads a playlist page and builds its PlaylistItem:
 *
 *   if (header == null) throw IllegalStateException("PLAYLIST_PRIVATE")
 *   ...
 *   PlaylistItem(
 *       ...,
 *       shuffleEndpoint = headerMenuItems.firstOrNull()?.menuNavigationItemRenderer?.navigationEndpoint
 *           ?.watchPlaylistEndpoint,
 *       ...
 *   )
 *
 * Only the first menu entry is checked, so playlists whose menu starts with something else (YouTube's Recap
 * playlists, for one) get no shuffle option and the Shuffle button is hidden.
 *
 * Checked against the real 16.1.0 APKs (FOSS, GMS and TV): exactly one method has the "PLAYLIST_PRIVATE" text
 * followed by a PlaylistItem constructor call (YouTube.playlist-gIAlu-s, where it is
 * `invoke-direct/range {v16 .. v30}`). Its Kotlin-mangled name is not matched, as it can change.
 * instructionMatches: 0 = the text, 1 = the constructor call.
 */
internal object PlaylistPageItemFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/innertube/YouTube;",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("PLAYLIST_PRIVATE"),
        methodCall(
            definingClass = "Lmoe/rukamori/archivetune/innertube/models/PlaylistItem;",
            name = "<init>",
        ),
    ),
)
