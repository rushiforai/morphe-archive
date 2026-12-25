package app.morphe.extension.pixiv.mute

import android.content.Context
import android.content.SharedPreferences
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import java.io.IOException

// Pixiv's tag model already has getName(). The patch adds this interface for typed access.
fun interface MuteTag {
    fun getName(): String
}

object LocalMutes {
    private lateinit var prefs: SharedPreferences
    private var account = -1L

    @Volatile
    private var store: MuteStore? = null

    @JvmStatic
    @Synchronized
    fun init(context: Context) {
        prefs = context.getSharedPreferences("pixiv_patched_mutes", Context.MODE_PRIVATE)
        select(account)
    }

    @JvmStatic
    fun restore(id: Long?) = select(id ?: -1L)

    @JvmStatic
    @Synchronized
    fun select(id: Long) {
        if (store?.account == id) return
        account = id
        store = null
        if (id <= 0 || !::prefs.isInitialized) return
        val key = id.toString()
        // Do not overwrite unreadable data or upload an edit when local storage is unavailable.
        store = runCatching {
            MuteStore(id, prefs.getString(key, null)) { prefs.edit().putString(key, it).commit() }
        }.getOrNull()
    }

    @JvmStatic
    fun signOut() = select(-1L)

    @JvmStatic
    fun remember(id: Long, name: String?, avatar: String?) {
        if (id <= 0 || name.isNullOrEmpty()) return
        store?.remember(MutedAuthor(id, name, avatar.orEmpty()))
    }

    // Pixiv's in-memory maps start empty until the first visit to Mute settings.
    @JvmStatic
    fun matches(userId: Long, tags: List<MuteTag>?): Boolean = store?.matches(userId, tags) == true

    @JvmStatic
    fun install(builder: OkHttpClient.Builder) {
        if (builder.interceptors().none { it is MuteInterceptor }) {
            builder.addInterceptor(MuteInterceptor { store })
        }
    }
}

internal class MuteInterceptor(private val active: () -> MuteStore?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != "app-api.pixiv.net") return chain.proceed(request)
        return when (request.url.encodedPath) {
            "/v1/mute/edit" -> {
                val store = active() ?: throw IOException("No local mute account")
                edit(chain, store, request)
            }
            "/v1/mute/list" -> {
                val store = active() ?: return chain.proceed(request)
                val response = try {
                    chain.proceed(request)
                } catch (e: IOException) {
                    if (chain.call().isCanceled() || active() !== store) throw e
                    return success(request, store.merge(JSONObject()).toString())
                }
                if (!response.isSuccessful) return response
                val body = response.body ?: return response
                val type = body.contentType()
                val raw = body.string()
                if (active() !== store) throw IOException("Mute account changed")
                val merged = runCatching { store.merge(JSONObject(raw)).toString() }.getOrDefault(raw)
                response.newBuilder().removeHeader("Content-Length").removeHeader("Content-Encoding")
                    .body(merged.toResponseBody(type)).build()
            }
            else -> chain.proceed(request)
        }
    }

    // The app emits exactly one form field per toggle. Never pass an unrecognised addition
    // through to Pixiv. Only unmuting a pre-existing server entry needs the original endpoint.
    private fun edit(chain: Interceptor.Chain, store: MuteStore, request: Request): Response {
        val form = request.body as? FormBody ?: throw IOException("Expected a mute form")
        if (form.size != 1) throw IOException("Expected one mute change")
        val field = form.name(0)
        val value = form.value(0)
        val add = field.startsWith("add_")
        val key = when (field) {
            "add_tags[]", "delete_tags[]" -> value.takeIf { it.isNotEmpty() } ?: throw IOException("Empty mute tag")
            "add_user_ids[]", "delete_user_ids[]" ->
                value.toLongOrNull()?.takeIf { it > 0 } ?: throw IOException("Invalid mute user")
            else -> throw IOException("Unknown mute field")
        }
        if (active() !== store) throw IOException("Mute account changed")
        if (!add && store.isRemote(key)) {
            val response = chain.proceed(request)
            try {
                if (response.isSuccessful) store.removeRemote(key)
                return response
            } catch (e: IOException) {
                response.close()
                throw e
            }
        }
        store.edit(key, add)
        return success(request, "{}")
    }

    private fun success(request: Request, json: String): Response = Response.Builder()
        .request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
        .header("Content-Type", "application/json").body(json.toResponseBody()).build()
}
