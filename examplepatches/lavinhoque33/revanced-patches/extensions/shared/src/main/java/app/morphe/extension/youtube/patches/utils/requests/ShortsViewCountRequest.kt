/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests

import app.morphe.extension.shared.innertube.client.YouTubeClient
import app.morphe.extension.shared.innertube.requests.InnerTubeRequestBody.createApplicationRequestBody
import app.morphe.extension.shared.innertube.requests.InnerTubeRequestBody.getInnerTubeResponseConnectionFromRoute
import app.morphe.extension.shared.innertube.utils.AuthUtils
import app.morphe.extension.shared.requests.Requester
import app.morphe.extension.shared.requests.Route
import app.morphe.extension.shared.utils.Logger
import app.morphe.extension.shared.utils.Utils
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.util.Locale

/**
 * The view count of a video, for the Shorts player.
 *
 * Two requests can tell it, and the first that answers is used. The Android player request of the app
 * sends the account and the visitor of the app, so it is not asked to sign in. The watch page request of the
 * web client is the second, as the player response of the web client without an account is sometimes
 * answered with a sign in request, which has no video details at all.
 */
object ShortsViewCountRequest {
    /** The video was found and has no view count. */
    const val NOT_AVAILABLE = -1L

    private val PLAYER_ROUTE = Route(
        Route.Method.POST,
        "player?prettyPrint=false&fields=videoDetails.videoId,videoDetails.viewCount"
    ).compile()

    private val WATCH_PAGE_ROUTE = Route(
        Route.Method.POST,
        "next?prettyPrint=false&fields=contents.twoColumnWatchNextResults.results.results.contents" +
                ".videoPrimaryInfoRenderer.viewCount.videoViewCountRenderer.viewCount.simpleText"
    ).compile()

    /** The number of the text of the view count, "1,746 views", which the request asks for in English. */
    private val VIEW_COUNT_TEXT = Regex("""^\s*(\d[\d,.\s\u00a0\u202f]*)""")

    /**
     * Called off the main thread.
     *
     * @return The view count, [NOT_AVAILABLE] if the video was found and has none, or null if the request failed,
     * so that it can be tried again.
     */
    @JvmStatic
    fun fetch(videoId: String): Long? {
        Utils.verifyOffMainThread()

        return fetchFromPlayer(videoId) ?: fetchFromWatchPage(videoId)
    }

    private fun fetchFromPlayer(videoId: String): Long? {
        val clientType = YouTubeClient.ClientType.ANDROID
        val body = createApplicationRequestBody(clientType, videoId)
        val videoDetails = send(body, videoId, "player") {
            getInnerTubeResponseConnectionFromRoute(PLAYER_ROUTE, clientType, AuthUtils.getRequestHeader())
        }?.optJSONObject("videoDetails") ?: return null

        // A response of another video would be a mismatch of the server, which is not a count of this one.
        if (videoDetails.optString("videoId") != videoId) return null

        return videoDetails.optString("viewCount").toLongOrNull()?.takeIf { it >= 0 } ?: NOT_AVAILABLE
    }

    private fun fetchFromWatchPage(videoId: String): Long? {
        val body = ChannelSearchRoutes.createWebVideoBody(videoId, Locale.US)
        val contents = send(body, videoId, "watch page") {
            ChannelSearchRoutes.getConnection(WATCH_PAGE_ROUTE)
        }?.optJSONObject("contents")
            ?.optJSONObject("twoColumnWatchNextResults")
            ?.optJSONObject("results")
            ?.optJSONObject("results")
            ?.optJSONArray("contents")
            ?: return null

        for (index in 0 until contents.length()) {
            val text = contents.optJSONObject(index)
                ?.optJSONObject("videoPrimaryInfoRenderer")
                ?.optJSONObject("viewCount")
                ?.optJSONObject("videoViewCountRenderer")
                ?.optJSONObject("viewCount")
                ?.optString("simpleText")
                ?: continue

            return parseViewCountText(text)
        }
        return null
    }

    /**
     * @return The count of the text, or null if it is not a plain number, such as a shortened one.
     */
    @JvmStatic
    fun parseViewCountText(text: String): Long? {
        val number = VIEW_COUNT_TEXT.find(text)?.groupValues?.get(1) ?: return null

        return number.filter { it.isDigit() }.toLongOrNull()
    }

    private inline fun send(
        body: ByteArray,
        videoId: String,
        name: String,
        open: () -> HttpURLConnection
    ): JSONObject? {
        var connection: HttpURLConnection? = null
        try {
            // A configured transport can fail before it returns a connection to the worker.
            connection = open()
            connection.setFixedLengthStreamingMode(body.size)
            connection.outputStream.use { it.write(body) }

            val responseCode = connection.responseCode
            if (responseCode != Requester.HTTP_STATUS_CODE_SUCCESS) {
                Logger.printDebug { "View count $name request of $videoId failed with code: $responseCode" }
                Requester.parseErrorString(connection)
                return null
            }

            return Requester.parseJSONObject(connection)
        } catch (ex: IOException) {
            Logger.printInfo({ "View count $name request of $videoId failed" }, ex)
        } catch (ex: JSONException) {
            Logger.printInfo({ "Invalid view count $name response for $videoId" }, ex)
        } finally {
            connection?.disconnect()
        }
        return null
    }
}
