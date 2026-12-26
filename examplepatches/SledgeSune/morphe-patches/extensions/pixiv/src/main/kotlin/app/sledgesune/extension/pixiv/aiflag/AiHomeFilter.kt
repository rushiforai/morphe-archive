package app.sledgesune.extension.pixiv.aiflag

import app.sledgesune.extension.pixiv.withBody
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

/**
 * Takes AI works out of the home feed when "hide completely" is on. The feed is drawn with Compose, so there is
 * no thumbnail view to dim or hide; its answer is filtered before the app reads it.
 */
object AiHomeFilter {

    /** Hook: OkHttpClient.<init>(Builder). */
    @JvmStatic
    fun install(builder: OkHttpClient.Builder) {
        try {
            if (builder.interceptors().none { it is HomeInterceptor }) builder.addInterceptor(HomeInterceptor())
        } catch (_: Throwable) {
        }
    }

    private class HomeInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val response = chain.proceed(chain.request())
            if (chain.request().url.encodedPath != "/v1/home/all" || !response.isSuccessful) return response
            val context = AiDetectionHelper.getContext() ?: return response
            if (!AiFilterConfig.getHideCompletely(context)) return response
            val body = response.body ?: return response
            val type = body.contentType()
            val raw = body.string()
            val filtered = try {
                JSONObject(raw).also { drop(it) { work -> AiDetectionHelper.isFlagged(context, work) } }.toString()
            } catch (_: Throwable) {
                raw
            }
            return response.withBody(filtered, type)
        }
    }

    /** Removes flagged works from every section, and a section once that leaves it without works. */
    internal fun drop(home: JSONObject, isAi: (WorkInfo) -> Boolean) {
        val contents = home.optJSONArray("contents") ?: return
        home.put("contents", contents.keep { section ->
            val works = section.optJSONArray("thumbnails") ?: return@keep true
            val kept = works.keep { work -> work.optJSONObject("app_model")?.let { !isAi(infoOf(it)) } ?: true }
            section.put("thumbnails", kept)
            kept.length() > 0 || works.length() == 0
        })
    }

    private fun JSONArray.keep(test: (JSONObject) -> Boolean) = JSONArray().also { kept ->
        for (i in 0 until length()) if (optJSONObject(i)?.let(test) != false) kept.put(get(i))
    }

    /** For a work in the format of pixiv's app API. */
    internal fun infoOf(work: JSONObject): WorkInfo {
        val user = work.optJSONObject("user") ?: JSONObject()
        val tags = work.optJSONArray("tags") ?: JSONArray()
        return WorkInfo(
            work.optInt("illust_ai_type", work.optInt("novel_ai_type")),
            user.optString("id"),
            user.optString("name"),
            (0 until tags.length()).mapNotNull(tags::optJSONObject)
                .flatMap { listOf(it.optString("name"), it.optString("translated_name")) }
                .filter { it.isNotEmpty() && it != "null" }
        )
    }
}
