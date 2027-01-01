/*
 * Copyright (C) 2025-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-06.
 * Modified by lavin33, 2026-12-04.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.shared.innertube.requests

import app.morphe.extension.shared.requests.Route
import app.morphe.extension.shared.requests.Route.CompiledRoute

object InnerTubeRoutes {

    private const val SAVED_FIELDS = "contents.playlistVideoRenderer(videoId,setVideoId),continuations"
    private const val SAVED_LIST = "playlistVideoListRenderer($SAVED_FIELDS)"

    @JvmField
    val BROWSE_SAVED_IDS = compileRoute(
        endpoint = "browse",
        params = arrayOf(
            "fields=contents.singleColumnBrowseResultsRenderer.tabs.tabRenderer.content.sectionListRenderer" +
                    ".contents($SAVED_LIST,itemSectionRenderer.contents.$SAVED_LIST)" +
                    ",continuationContents.playlistVideoListContinuation($SAVED_FIELDS)"
        ),
    )

    private const val PLAYLIST_VIDEO_FIELDS =
        "contents.playlistVideoRenderer(videoId,title,thumbnail,lengthText,shortBylineText.runs.text,videoInfo)" +
                ",continuations"

    private const val PLAYLIST_VIDEO_LIST_FIELDS = "playlistVideoListRenderer($PLAYLIST_VIDEO_FIELDS)"

    /**
     * The title of a playlist, and its videos with what is shown of them in the playlist.
     * Without the mask, a page of 20 videos is about 2 MB.
     */
    @JvmField
    val BROWSE_PLAYLIST_VIDEOS = compileRoute(
        endpoint = "browse",
        params = arrayOf(
            "fields=header.pageHeaderRenderer.pageTitle" +
                    ",contents.singleColumnBrowseResultsRenderer.tabs.tabRenderer.content.sectionListRenderer" +
                    ".contents($PLAYLIST_VIDEO_LIST_FIELDS" +
                    ",itemSectionRenderer.contents.$PLAYLIST_VIDEO_LIST_FIELDS)" +
                    ",continuationContents.playlistVideoListContinuation($PLAYLIST_VIDEO_FIELDS)"
        ),
    )

    private const val TRANSCRIPT_ITEMS = "playlistVideoRenderer(videoId,title,isPlayable),continuationItemRenderer"
    private const val TRANSCRIPT_PAGE = "contents($TRANSCRIPT_ITEMS),continuations"
    private const val TRANSCRIPT_LIST = "playlistVideoListRenderer($TRANSCRIPT_PAGE)"

    // Preserve inline continuation tokens and both response containers, without widening playlist search.
    @JvmField
    val BROWSE_TRANSCRIPT_PLAYLIST = compileRoute(
        endpoint = "browse",
        params = arrayOf(
            "fields=header.pageHeaderRenderer.pageTitle" +
                    ",contents.singleColumnBrowseResultsRenderer.tabs.tabRenderer.content.sectionListRenderer" +
                    ".contents($TRANSCRIPT_LIST,itemSectionRenderer.contents.$TRANSCRIPT_LIST)" +
                    ",continuationContents.playlistVideoListContinuation($TRANSCRIPT_PAGE)" +
                    ",onResponseReceivedActions,onResponseReceivedEndpoints"
        ),
    )

    @JvmField
    val PLAYLIST_CAPTIONS = compileRoute(
        endpoint = "player",
        params = arrayOf("fields=playabilityStatus.status,captions.playerCaptionsTracklistRenderer"),
    )

    @JvmField
    val CREATE_PLAYLIST = compileRoute(
        endpoint = "playlist/create",
    )

    @JvmField
    val DELETE_PLAYLIST = compileRoute(
        endpoint = "playlist/delete",
    )

    @JvmField
    val EDIT_PLAYLIST = compileRoute(
        endpoint = "browse/edit_playlist",
        params = arrayOf("fields=status," + "playlistEditResults"),
    )

    @JvmField
    val GET_CATEGORY = compileRoute(
        endpoint = "player",
        params = arrayOf("fields=microformat.playerMicroformatRenderer.category"),
    )

    @JvmField
    val GET_PLAYLISTS = compileRoute(
        endpoint = "playlist/get_add_to_playlist",
        params = arrayOf("fields=contents.addToPlaylistRenderer.playlists.playlistAddToOptionRenderer"),
    )

    @JvmField
    val GET_SET_VIDEO_ID = compileRoute(
        endpoint = "next",
        params = arrayOf(
            "fields=contents.singleColumnWatchNextResults." +
                    "playlist.playlist.contents.playlistPanelVideoRenderer." +
                    "playlistSetVideoId"
        ),
    )

    @JvmField
    val GET_PLAYLIST_ENDPOINT = compileRoute(
        endpoint = "next",
        params = arrayOf(
            "fields=contents.singleColumnWatchNextResults." +
                    "playlist.playlist.contents.playlistPanelVideoRenderer." +
                    "navigationEndpoint"
        ),
    )

    @JvmField
    val GET_PLAYLIST_PAGE = compileRoute(
        endpoint = "next",
        params = arrayOf("fields=contents.singleColumnWatchNextResults.playlist.playlist"),
    )

    @JvmField
    val GET_VIDEO_DETAILS = compileRoute(
        endpoint = "player",
        params = arrayOf("fields=videoDetails")
    )

    fun getStreamingDataRoute(
        tParameter: String,
        isInlinePlayback: Boolean = false,
    ): CompiledRoute =
        compileRoute(
            endpoint = "player",
            params = if (isInlinePlayback)
                arrayOf(
                    "fields=playabilityStatus.status,streamingData",
                    "t=$tParameter",
                    "inline=1",
                    "alt=proto"
                )
            else
                arrayOf(
                    "fields=playabilityStatus.status,streamingData",
                    "t=$tParameter",
                    "alt=proto"
                ),
        )

    private fun compileRoute(
        endpoint: String,
        prettier: Boolean = false,
        vararg params: String,
    ): CompiledRoute {
        val sb = StringBuilder(endpoint)
        val fieldParams = params.toMutableList()
        if (!prettier) {
            fieldParams += listOf("prettyPrint=false")
        }
        for (i in fieldParams.indices) {
            val query = if (i == 0) "?" else "&"
            sb.append(query)
            sb.append(fieldParams[i])
        }
        return Route(
            Route.Method.POST,
            sb.toString()
        ).compile()
    }

}
