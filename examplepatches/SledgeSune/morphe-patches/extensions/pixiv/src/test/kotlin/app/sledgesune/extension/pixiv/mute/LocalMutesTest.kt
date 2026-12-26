// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.mute

import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LocalMutesTest {
    private val saved = mutableMapOf<Long, String>()
    private fun load(account: Long) = MuteStore(account, saved[account]) {
        saved[account] = it
        true
    }
    private fun MuteStore.matchesTag(name: String) = matches(1L, listOf(MuteTag { name }))
    private var current: MuteStore? = load(1)
    private var remote = """{"muted_tags":[{"tag":{"name":"cloud"}}],"muted_users":[],"mute_limit_count":1}"""
    private val requests = mutableListOf<Request>()
    private var offline = false
    private var duringRequest: () -> Unit = {}
    private val client = OkHttpClient.Builder()
        .addInterceptor(MuteInterceptor { current })
        .addInterceptor { chain ->
            requests.add(chain.request())
            duringRequest()
            if (offline) throw IOException("Offline")
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(remote.toResponseBody()).build()
        }.build()

    private fun send(path: String, form: FormBody? = null, host: String = "app-api.pixiv.net"): JSONObject {
        val request = Request.Builder().url("https://$host/v1/mute/$path")
        if (form != null) request.post(form)
        return client.newCall(request.build()).execute().use { JSONObject(it.body!!.string()) }
    }

    private fun edit(field: String, value: String) =
        send("edit", FormBody.Builder().add("$field[]", value).build())

    @Test
    fun twoTagsSurviveRestartAlongsideExistingServerEntry() {
        val tag = "学園アイドルマスター + &"
        edit("add_tags", tag)
        edit("add_tags", "賀陽燐羽")
        edit("add_tags", "賀陽燐羽")
        assertTrue(requests.isEmpty())
        current = load(1)
        assertTrue(current!!.matchesTag(tag))
        assertFalse(current!!.matchesTag("cloud"))
        val list = send("list")
        assertEquals(9999, list.getInt("mute_limit_count"))
        val tags = list.getJSONArray("muted_tags")
        assertEquals(3, tags.length())
        assertEquals(tag, tags.getJSONObject(1).getJSONObject("tag").getString("name"))
        assertFalse(tags.getJSONObject(1).getBoolean("is_premium_slot"))
        edit("delete_tags", tag)
        edit("delete_tags", tag)
        assertEquals(1, requests.size)
        assertFalse(load(1).matchesTag(tag))
        assertTrue(load(1).matchesTag("賀陽燐羽"))
    }

    @Test
    fun matchesAnyExactTagAndDoesNotHideSimilarNames() {
        edit("add_tags", "花")
        val tags = listOf(MuteTag { "春" }, MuteTag { "花" })
        assertTrue(current!!.matches(5, tags))
        assertFalse(current!!.matchesTag("花束"))
        assertFalse(current!!.matches(5, null))
        edit("delete_tags", "花")
        assertFalse(current!!.matches(5, tags))
    }

    @Test
    fun authorsAreScopedToAccountAndDistinctFromNumericTags() {
        current!!.remember(MutedAuthor(12345678901L, "Example", "avatar"))
        edit("add_user_ids", "12345678901")
        edit("add_tags", "12345678901")
        current = load(2)
        assertFalse(current!!.matches(12345678901L, null))
        assertFalse(current!!.matchesTag("12345678901"))
        edit("add_tags", "second")
        current = load(1)
        assertFalse(current!!.matchesTag("second"))
        assertTrue(current!!.matches(12345678901L, null))
        val user = send("list").getJSONArray("muted_users").getJSONObject(0).getJSONObject("user")
        assertEquals("Example", user.getString("name"))
        assertEquals("avatar", user.getJSONObject("profile_image_urls").getString("medium"))
        edit("delete_user_ids", "12345678901")
        assertTrue(load(1).matchesTag("12345678901"))
        assertFalse(load(1).matches(12345678901L, null))
        assertEquals(1, requests.size)
    }

    @Test
    fun remoteRemovalPassesThroughAndMergeKeepsServerMetadata() {
        send("list")
        edit("delete_tags", "cloud")
        assertEquals("delete_tags[]", (requests.last().body as FormBody).name(0))
        edit("add_tags", "duplicate")
        edit("add_user_ids", "25")
        remote = """{"body":{"muted_tags":[{"tag":{"name":"duplicate","translated_name":"translated"}}],
            "muted_users":[{"user":{"id":25,"name":"cloud"}}]}}"""
        val list = send("list").getJSONObject("body")
        assertEquals(1, list.getJSONArray("muted_tags").length())
        assertEquals(1, list.getJSONArray("muted_users").length())
        assertTrue(list.toString().contains("translated"))
        edit("delete_tags", "duplicate")
        assertFalse(load(1).matchesTag("duplicate"))
        assertEquals(4, requests.size)
    }

    @Test
    fun switchingAccountsDiscardsInFlightListAndOldRemoteKeys() {
        send("list")
        duringRequest = { current = load(2) }
        assertThrows(IOException::class.java) { send("list") }
        duringRequest = {}
        edit("delete_tags", "cloud")
        assertEquals(2, requests.size)
        assertTrue(requests.all { it.method == "GET" })
    }

    @Test
    fun failedCloudRemovalKeepsOverlappingLocalMute() {
        edit("add_tags", "cloud")
        send("list")
        offline = true
        assertThrows(IOException::class.java) { edit("delete_tags", "cloud") }
        assertTrue(load(1).matchesTag("cloud"))
    }

    @Test
    fun offlineListAndChangesDoNotRequireAnotherAccount() {
        offline = true
        edit("add_tags", "offline")
        val list = send("list")
        assertEquals(1, list.getJSONArray("muted_tags").length())
        assertTrue(list.has("for_text"))
        edit("delete_tags", "offline")
        assertEquals(0, send("list").getJSONArray("muted_tags").length())
    }

    @Test
    fun unavailableStorageNeverUploadsAnAddition() {
        current = null
        assertThrows(IOException::class.java) { edit("add_tags", "private") }
        current = MuteStore(1, null) { false }
        assertThrows(IOException::class.java) { edit("add_tags", "private") }
        assertFalse(current!!.matchesTag("private"))
        assertTrue(requests.isEmpty())
    }

    @Test
    fun otherEndpointsAndHostsPassThroughAndInstallationIsIdempotent() {
        send("list", host = "example.org")
        send("other")
        assertEquals(2, requests.size)
        val builder = OkHttpClient.Builder()
        LocalMutes.install(builder)
        LocalMutes.install(builder)
        assertEquals(1, builder.interceptors().size)
    }
}
