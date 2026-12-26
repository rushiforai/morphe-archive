// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.mute

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

internal data class MutedAuthor(val id: Long, val name: String, val avatar: String)

/** One account's local additions. Never persist a copy of the remote list. */
internal class MuteStore(
    val account: Long,
    saved: String?,
    private val save: (String) -> Boolean
) {
    private val candidates = LinkedHashMap<Long, MutedAuthor>()
    private var remoteKeys = mutableSetOf<Any>()

    @Synchronized
    fun remember(author: MutedAuthor) {
        candidates[author.id] = author
        if (candidates.size > 32) candidates.remove(candidates.keys.first())
    }

    @Synchronized
    fun isRemote(key: Any) = key in remoteKeys

    @Synchronized
    fun removeRemote(key: Any) {
        remoteKeys.remove(key)
        // A tag may also have been muted on another device after it was added here.
        edit(key, false)
    }

    private data class Entries(
        val tags: Set<String>,
        val users: Map<Long, MutedAuthor>
    ) {
        fun encode(): String {
            // Keep the on-disk representation small. Pixiv's nested DTOs are only needed on the settings page.
            val authors = JSONArray()
            for (author in users.values) {
                authors.put(JSONObject().put("id", author.id).put("name", author.name).put("avatar", author.avatar))
            }
            return JSONObject().put("tags", JSONArray(tags)).put("users", authors).toString()
        }
    }

    @Volatile
    private var entries = if (saved == null) Entries(emptySet(), emptyMap()) else {
        val data = JSONObject(saved)
        val tags = linkedSetOf<String>()
        val users = linkedMapOf<Long, MutedAuthor>()
        val tagList = data.getJSONArray("tags")
        val userList = data.getJSONArray("users")
        for (i in 0 until tagList.length()) {
            tags.add(tagList.getString(i))
        }
        for (i in 0 until userList.length()) {
            val user = userList.getJSONObject(i)
            val id = user.getLong("id")
            users[id] = MutedAuthor(id, user.getString("name"), user.getString("avatar"))
        }
        Entries(tags, users)
    }

    fun matches(userId: Long, tags: List<MuteTag>?): Boolean {
        val snapshot = entries
        return userId in snapshot.users ||
            (snapshot.tags.isNotEmpty() && tags?.any { it.getName() in snapshot.tags } == true)
    }

    // Each native switch sends one delta. Publish a new snapshot only after the disk write succeeds.
    @Synchronized
    fun edit(key: Any, add: Boolean) {
        val old = entries
        val next = when (key) {
            is String -> old.copy(tags = if (add) old.tags + key else old.tags - key)
            is Long -> old.copy(users = if (add) {
                val user = candidates[key] ?: old.users[key] ?: MutedAuthor(key, "ID $key", "")
                old.users + (key to user)
            } else old.users - key)
            else -> throw IOException("Invalid mute key")
        }
        if (next == old) return
        if (!save(next.encode())) throw IOException("Could not save local mutes")
        entries = next
    }

    /** Preserve server metadata and keep the same tag or author from occupying two rows. */
    @Synchronized
    fun merge(remote: JSONObject): JSONObject {
        val list = remote.optJSONObject("body") ?: remote
        val tags = list.optJSONArray("muted_tags") ?: JSONArray()
        val users = list.optJSONArray("muted_users") ?: JSONArray()
        val known = mutableSetOf<Any>()
        for (i in 0 until tags.length()) {
            tags.optJSONObject(i)?.optJSONObject("tag")?.optString("name")?.let(known::add)
        }
        for (i in 0 until users.length()) {
            users.optJSONObject(i)?.optJSONObject("user")?.optLong("id")?.let(known::add)
        }
        for (name in entries.tags) {
            if (name in known) continue
            tags.put(JSONObject().put("tag", JSONObject().put("name", name)).put("is_premium_slot", false))
        }
        for (author in entries.users.values) {
            if (author.id in known) continue
            val user = JSONObject()
                .put("id", author.id)
                .put("name", author.name)
                .put("account", "")
                .put("profile_image_urls", JSONObject().put("medium", author.avatar))
                .put("restriction_attributes", JSONArray())
            users.put(JSONObject().put("user", user).put("is_premium_slot", false))
        }
        list.put("muted_tags", tags)
        list.put("muted_users", users)
        list.put("mute_limit_count", 9999)
        if (!list.has("for_text")) {
            list.put("for_text", JSONObject()
                .put("mute_limit_count_if_no_premium", 1).put("mute_limit_count_if_premium", 500))
        }
        remoteKeys = known
        return remote
    }
}
