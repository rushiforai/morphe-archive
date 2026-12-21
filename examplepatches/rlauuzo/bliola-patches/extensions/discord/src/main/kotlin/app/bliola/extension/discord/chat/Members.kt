// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.servers.GuildData
import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.GatewayEvent
import app.reseam.discord.phoenix.gateway.GuildMemberUpdate
import app.reseam.discord.phoenix.gateway.GuildMembersChunk
import app.reseam.discord.phoenix.gateway.PassiveUpdateV2
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.gateway.ReadySupplemental
import app.reseam.discord.phoenix.gateway.VoiceStateUpdate
import app.reseam.discord.phoenix.json.RawObject
import app.reseam.discord.phoenix.ui.Views
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONObject

private const val MAX_MEMBERS = 5000
private const val MAX_MESSAGES = 1000
private const val REFETCH_NS = 30_000_000_000L

// The member list Discord shows beside a chat, which the runtime has no event for.
private val GuildMemberListUpdate = GatewayEvent("GUILD_MEMBER_LIST_UPDATE", ::RawObject)

/** A member's role ids and server nickname. */
internal data class Member(val roles: List<String>, val nick: String?)

/** A user a message mentions. */
internal data class Mention(val id: String, val globalName: String?, val username: String?)

/** The author of a message, null for a bot or webhook, and the users it mentions. */
internal data class MessageUsers(val author: String?, val mentions: List<Mention>)

/**
 * Server members as Discord's gateway sends them, the users of messages, and each server's roles, for the features
 * that mark members by role. Call [follow] when a feature registers its hooks. Reads return null until their data is
 * in, and views are drawn again once it comes or changes.
 */
internal object Members {
    // A session's server roles and when each was last fetched. A new session replaces them, so a fetch the last one
    // started keeps its roles to itself.
    private class Session {
        val roles = ConcurrentHashMap<String, ServerRoles>()
        val fetchedAt = ConcurrentHashMap<String, Long>()
    }

    private val members = Recent<Pair<String, String>, Member>(MAX_MEMBERS)
    private val messages = Recent<String, MessageUsers>(MAX_MESSAGES)
    private val following = AtomicBoolean()

    @Volatile
    private var session = Session()

    /** [server]'s roles and [user]'s membership of it. */
    fun inServer(server: String, user: String): Pair<ServerRoles, Member>? {
        val member = memberOf(server, user) ?: return null
        return rolesOf(server)?.let { it to member }
    }

    fun memberOf(server: String, user: String): Member? = members[server to user]

    fun usersOf(message: String): MessageUsers? = messages[message]

    /**
     * Follows members until Discord restarts. Call it inside a feature's `switch.gated` of a switch that applies
     * after a restart, so Discord's gateway events are parsed for members only in a session such a switch launched on.
     */
    fun follow() {
        if (!following.compareAndSet(false, true)) return
        OpenServer.follow()
        // A throw in a gateway handler would undo the other features' edits of the event, so every field is read as
        // optional.
        Phoenix.ungated {
            Messages.edit { message -> read(message.json) }
            Gateway.on(Ready) { ready ->
                // A new session may be another account's, and the servers' roles may have changed meanwhile.
                members.clear()
                session = Session()
                GuildData.clear()
                mergedMembers(ready.json)
                true
            }
            Gateway.on(ReadySupplemental) { mergedMembers(it.json); true }
            Gateway.on(GuildMembersChunk) { stored(it.json.opt("guild_id"), it.json.optJSONArray("members").objects()); true }
            Gateway.on(PassiveUpdateV2) { stored(it.json.opt("guild_id"), it.json.optJSONArray("updated_members").objects()); true }
            Gateway.on(GuildMemberUpdate) { stored(it.json.opt("guild_id"), listOf(it.json)); true }
            Gateway.on(VoiceStateUpdate) { state ->
                refreshIf(store(state.json.opt("guild_id"), state.json.optJSONObject("member"), state.json.opt("user_id")))
                true
            }
            Gateway.on(GuildMemberListUpdate) { list ->
                val ops = list.json.optJSONArray("ops").objects()
                val items = ops.flatMap { op -> op.optJSONArray("items").objects() + listOfNotNull(op.optJSONObject("item")) }
                stored(list.json.opt("guild_id"), items.mapNotNull { it.optJSONObject("member") })
                true
            }
        }
    }

    // Null until the server's roles are in, which draws the views again. A failed fetch is tried again after a while,
    // not at every draw.
    private fun rolesOf(server: String): ServerRoles? {
        val session = session
        session.roles[server]?.let { return it }
        val now = System.nanoTime()
        var due = false
        session.fetchedAt.compute(server) { _, at -> if (at == null || now - at > REFETCH_NS) now.also { due = true } else at }
        if (due) {
            GuildData.guild(server).thenAccept { guild ->
                session.roles[server] = ServerRoles(guild.json)
                Views.refresh()
            }
        }
        return null
    }

    // A message in a server carries its author's membership and that of each user it mentions, without their users.
    // An edit may carry only what changed, so a message without its author changes nothing.
    private fun read(message: JSONObject) {
        val id = message.opt("id") as? String ?: return
        val user = message.optJSONObject("author") ?: return
        val author = user.opt("id") as? String ?: return
        val person = user.opt("bot") != true && message.opt("webhook_id") !is String
        val mentions = message.optJSONArray("mentions").objects()
        val users = MessageUsers(
            author.takeIf { person },
            mentions.mapNotNull { user ->
                (user.opt("id") as? String)?.let { Mention(it, user.opt("global_name") as? String, user.opt("username") as? String) }
            }
        )
        var awaited = messages.update(id) { users }
        val server = message.opt("guild_id")
        if (person) awaited = store(server, message.optJSONObject("member"), author) || awaited
        mentions.forEach { user -> awaited = store(server, user.optJSONObject("member"), user.opt("id")) || awaited }
        refreshIf(awaited)
    }

    // Ready and its supplement list the servers' members in the order of their servers.
    private fun mergedMembers(ready: JSONObject) {
        val guilds = ready.optJSONArray("guilds") ?: return
        val merged = ready.optJSONArray("merged_members") ?: return
        var awaited = false
        for (index in 0 until minOf(guilds.length(), merged.length())) {
            val server = guilds.optJSONObject(index)?.opt("id")
            merged.optJSONArray(index).objects().forEach { awaited = store(server, it) || awaited }
        }
        refreshIf(awaited)
    }

    private fun stored(server: Any?, list: List<JSONObject>) {
        var awaited = false
        list.forEach { awaited = store(server, it) || awaited }
        refreshIf(awaited)
    }

    /**
     * Keeps [member] of [server], whose user is [user] or the one it names, and tells whether a view waits for it. A
     * member names its user in `user`, or in `user_id` in Ready's merged members. A field the member leaves out keeps
     * its known value.
     */
    private fun store(server: Any?, member: JSONObject?, user: Any? = null): Boolean {
        if (server !is String || member == null) return false
        val id = user as? String ?: member.optJSONObject("user")?.opt("id") as? String ?: member.opt("user_id") as? String ?: return false
        val roles = member.optJSONArray("roles")?.let { array -> (0 until array.length()).mapNotNull { array.opt(it) as? String } }
        return members.update(server to id) { known ->
            Member(roles ?: known?.roles ?: return@update null, if (member.has("nick")) member.opt("nick") as? String else known?.nick)
        }
    }

    private fun refreshIf(awaited: Boolean) {
        if (awaited) Views.refresh()
    }
}

/** A server's owner and roles, read from its guild object, each field optional. */
internal class ServerRoles(guild: JSONObject) {
    private class Role(val color: Int, val position: Int, val permissions: Long)

    val owner = guild.opt("owner_id") as? String
    private val everyone = guild.opt("id") as? String
    private val roles: Map<String, Role> = guild.optJSONArray("roles").objects().mapNotNull { role ->
        val id = role.opt("id") as? String ?: return@mapNotNull null
        // Discord sends permissions as a decimal string, since they outgrow a JSON number.
        val permissions = (role.opt("permissions") as? String)?.toULongOrNull()?.toLong() ?: 0L
        id to Role(role.optInt("color"), role.optInt("position"), permissions)
    }.toMap()

    /** The color of the highest of [member]'s roles that has one, as Discord colors names, or null. */
    fun color(member: List<String>): Int? = member.mapNotNull(roles::get).filter { it.color != 0 }.maxByOrNull { it.position }?.color

    /** What [member]'s roles and the server's @everyone role allow. */
    fun permissions(member: List<String>) =
        BitwisePermissionFlags((member + listOfNotNull(everyone)).mapNotNull(roles::get).fold(0L) { bits, role -> bits or role.permissions })
}
