package app.sledgesune.extension.pixiv.listsort

import app.sledgesune.extension.pixiv.jsonResponse
import app.sledgesune.extension.pixiv.ui.Strings
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Sorts and searches an artist's works and bookmark lists. pixiv's API can do neither, so when one is asked for, the
 * whole list is read (30 works per request), arranged here, and handed to the app page by page in pixiv's own format:
 * its own screens draw it, and swiping between works follows the same order.
 */
object ListSort {
    enum class Sort { PIXIV, NEWEST, OLDEST, BOOKMARKS }

    data class Options(val sort: Sort = Sort.PIXIV, val query: String = "")

    /** The lists this handles: where the works are in the answer, and which of a screen's lists it is. */
    private val LISTS = mapOf(
        "/v1/user/illusts" to ("illusts" to WORKS),
        "/v1/user/novels" to ("novels" to WORKS),
        "/v1/user/bookmarks/illust" to ("illusts" to BOOKMARKS),
        "/v1/user/bookmarks/novel" to ("novels" to BOOKMARKS),
        // Your own bookmarks page; these name no user.
        "/v1/search/bookmark/illust" to ("illusts" to BOOKMARKS),
        "/v1/search/bookmark/novel" to ("novels" to BOOKMARKS),
    )
    const val WORKS = "works"
    const val BOOKMARKS = "bookmarks"

    private const val LIST = "sledgesune_list"
    private const val FROM = "sledgesune_from"
    private const val PAGE = 30
    // shortcut: longer lists are cut off here, raise it if someone has more (a request per 30 works, all in memory).
    private const val MAX_WORKS = 6000
    private const val KEEP_MS = 10 * 60 * 1000L

    /** [cutShort]: loading failed on the way, so there is more than this. */
    internal class Stored(val envelope: String, val works: List<JSONObject>, val cutShort: Boolean = false) {
        val at = System.currentTimeMillis()
    }

    private fun <V> lastFew(max: Int) = object : LinkedHashMap<String, V>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, V>?) = size > max
    }

    /** Complete lists in pixiv's order by address, so changing the order doesn't read them again. */
    private val complete = lastFew<Stored>(4)
    /** Arranged lists the app is still paging through. */
    private val arranged = lastFew<Stored>(12)

    /** The last list screen was closed. */
    internal fun forget() {
        synchronized(complete) { complete.clear() }
        synchronized(arranged) { arranged.clear() }
    }

    /** Hook: OkHttpClient.<init>(Builder). */
    @JvmStatic
    fun install(builder: OkHttpClient.Builder) {
        try {
            if (builder.interceptors().none { it is ListInterceptor }) builder.addInterceptor(ListInterceptor())
        } catch (_: Throwable) {
        }
    }

    private class ListInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val (itemsKey, kind) = LISTS[request.url.encodedPath] ?: return chain.proceed(request)
            request.url.queryParameter(LIST)?.let { id ->
                val from = request.url.queryParameter(FROM)?.toIntOrNull() ?: 0
                val stored = synchronized(arranged) { arranged[id] } ?: Stored("{}", emptyList())
                return jsonResponse(chain.request(), pageOf(stored.envelope, itemsKey, stored.works, from, request.url))
            }
            // Later pages of a list that was opened unsorted.
            if (request.url.queryParameter("offset") != null || request.url.queryParameter("max_bookmark_id") != null) {
                return chain.proceed(request)
            }
            val options = ListSortScreens.optionsFor(kind, request.url.queryParameter("user_id"))
                ?: return chain.proceed(request)

            val address = request.url.toString()
            val known = synchronized(complete) { complete[address] }
                ?.takeIf { ListSortScreens.justOpened() && System.currentTimeMillis() - it.at < KEEP_MS }
            val stored = known ?: when (val read = readAll(chain, itemsKey)) {
                is Response -> return read
                else -> (read as Stored).also { if (!it.cutShort) synchronized(complete) { complete[address] = it } }
            }
            val works = arrange(stored.works, options)
            val id = synchronized(arranged) { UUID.randomUUID().toString().also { arranged[it] = Stored(stored.envelope, works) } }
            val url = request.url.newBuilder().addQueryParameter(LIST, id).build()
            return jsonResponse(chain.request(), pageOf(stored.envelope, itemsKey, works, 0, url))
        }
    }

    /** The whole list, or pixiv's own answer when it isn't one (signed out, server trouble). */
    internal fun readAll(whole: Interceptor.Chain, itemsKey: String): Any {
        // pixiv ends any request after 60 seconds and has no other limit: give each page its own instead.
        val call = whole.call()
        val chain = if (runCatching { call.javaClass.getMethod("timeoutEarlyExit").invoke(call) }.isFailure) whole
        else whole.withConnectTimeout(20, TimeUnit.SECONDS).withReadTimeout(20, TimeUnit.SECONDS)
        val works = LinkedHashMap<String, JSONObject>()
        var envelope: String? = null
        var request = chain.request()
        var pages = 0
        var cutShort = false
        try {
            while (true) {
                val root = try {
                    val response = proceedPatiently(chain, request)
                    if (!response.isSuccessful) {
                        if (envelope == null) return response
                        response.close()
                        throw IOException("HTTP ${response.code}")
                    }
                    JSONObject(response.body!!.string())
                } catch (e: Exception) {
                    // OkHttp only expects IOExceptions: anything else would close the app.
                    if (envelope == null || call.isCanceled()) throw e as? IOException ?: IOException(e)
                    cutShort = true
                    ListSortScreens.incomplete(works.size)
                    break
                }
                val items = root.optJSONArray(itemsKey) ?: JSONArray()
                for (i in 0 until items.length()) {
                    items.optJSONObject(i)?.let { works.putIfAbsent(it.optString("id"), it) }
                }
                if (envelope == null) envelope = root.apply { remove(itemsKey) }.toString()
                ListSortScreens.progress(works.size)
                // The sign-in goes along, so follow only pixiv's own address.
                val next = root.optString("next_url").toHttpUrlOrNull()
                    ?.takeIf { it.isHttps && it.host == request.url.host } ?: break
                if (works.size >= MAX_WORKS) {
                    ListSortScreens.incomplete(works.size)
                    break
                }
                request = request.newBuilder().url(next).build()
                // Long lists would otherwise run into pixiv's rate limit.
                if (++pages > 10) Thread.sleep(300)
            }
        } finally {
            ListSortScreens.progress(null)
        }
        return Stored(envelope!!, works.values.toList(), cutShort)
    }

    private fun proceedPatiently(chain: Interceptor.Chain, request: okhttp3.Request): Response {
        repeat(4) {
            val response = chain.proceed(request)
            val limited = response.code == 429 ||
                response.code == 403 && response.peekBody(4096).string().contains("rate limit", ignoreCase = true)
            if (!limited) return response
            response.close()
            // Half a minute, but stop as soon as the screen is closed.
            repeat(60) {
                if (chain.call().isCanceled()) throw IOException("Canceled")
                Thread.sleep(500)
            }
        }
        return chain.proceed(request)
    }

    internal fun pageOf(envelope: String, itemsKey: String, works: List<JSONObject>, from: Int, url: HttpUrl): String {
        val end = minOf(works.size, from + PAGE)
        val next = if (end < works.size) url.newBuilder().setQueryParameter(FROM, end.toString()).build().toString()
        else JSONObject.NULL
        return JSONObject(envelope)
            .apply { if (has("total")) put("total", works.size) }
            .put(itemsKey, JSONArray(if (from < end) works.subList(from, end) else emptyList<JSONObject>()))
            .put("next_url", next).toString()
    }

    /** Every word must be somewhere in the title, the tags (or their translations), the artist or the series. */
    internal fun arrange(works: List<JSONObject>, options: Options): List<JSONObject> {
        val words = plain(options.query).split(Regex("\\s+")).filter { it.isNotEmpty() }
        val found = if (words.isEmpty()) works else works.filter { work ->
            val text = textOf(work)
            words.all { it in text }
        }
        return when (options.sort) {
            Sort.PIXIV -> found
            // Always the same time zone, so the text sorts like the date.
            Sort.NEWEST -> found.sortedByDescending { it.optString("create_date") }
            Sort.OLDEST -> found.sortedBy { it.optString("create_date") }
            Sort.BOOKMARKS -> found.sortedByDescending { it.optInt("total_bookmarks") }
        }
    }

    private fun textOf(work: JSONObject): String {
        val tags = work.optJSONArray("tags") ?: JSONArray()
        val parts = mutableListOf(
            work.optString("title"),
            work.optJSONObject("user")?.optString("name"),
            work.optJSONObject("user")?.optString("account"),
            work.optJSONObject("series")?.optString("title"),
        )
        for (i in 0 until tags.length()) {
            val tag = tags.optJSONObject(i) ?: continue
            parts += tag.optString("name")
            if (!tag.isNull("translated_name")) parts += tag.optString("translated_name")
        }
        return plain(parts.filterNotNull().joinToString("\n"))
    }

    /** Full-width letters and capitals count as the plain ones. */
    private fun plain(text: String) = Normalizer.normalize(text, Normalizer.Form.NFKC).lowercase(Locale.ROOT)

    internal fun nameOf(sort: Sort) = when (sort) {
        Sort.PIXIV -> Strings.listSortPixiv
        Sort.NEWEST -> Strings.listSortNewest
        Sort.OLDEST -> Strings.listSortOldest
        Sort.BOOKMARKS -> Strings.listSortBookmarks
    }
}
