@file:JvmName("ResponseBody")

package app.morphe.extension.docubay.morphe.okhttp3

import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.Reader
import java.io.StringReader

@Suppress("unused")
fun charStream(self: ResponseBody): Reader {
    var text = self.charStream().readText()
    runCatching {
        val json = JSONObject(text)

        val url = json.getJSONObject("url")
        val videoUrl = url.remove("video_url")
        val videoURL = JSONObject().put("video_url", videoUrl)
        val allVideoUrls = JSONArray().put(videoURL)
        url.put("all_video_urls", allVideoUrls)

        text = json.toString()
    }
    return StringReader(text)
}
