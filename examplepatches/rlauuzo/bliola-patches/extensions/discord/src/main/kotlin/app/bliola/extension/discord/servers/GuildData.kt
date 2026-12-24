// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.servers

import app.reseam.discord.phoenix.discord.Guild
import app.reseam.discord.phoenix.discord.GuildMember
import app.reseam.discord.phoenix.rest.GetCurrentGuildMember
import app.reseam.discord.phoenix.rest.GetGuild
import app.reseam.discord.phoenix.rest.Rest
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

/**
 * Server data Phoenix keeps only in its own cache, fetched from Discord once a session per server and shared by the
 * server features. Call [clear] when a session starts. Discord's objects may lack any field, so read them through
 * their `json` with `opt`, not their typed getters, which throw.
 */
internal object GuildData {
    private val guilds = PerServer { server -> Rest.get(GetGuild, server, query = mapOf("with_counts" to "true")).thenApply { it.body } }
    private val ownMembers = PerServer { server -> Rest.get(GetCurrentGuildMember, server).thenApply { it.body } }

    /** The server, with its approximate member and online counts. */
    fun guild(server: String): CompletableFuture<Guild> = guilds[server]

    /** Makes the next [guild] of [server] fetch it again, after Discord changed it. */
    fun forgetGuild(server: String) = guilds.forget(server)

    /** The user's own membership of the server, which fails for a server the user only previews. */
    fun ownMember(server: String): CompletableFuture<GuildMember> = ownMembers[server]

    fun clear() {
        guilds.clear()
        ownMembers.clear()
    }
}

/**
 * What [fetch] gives for each server, fetched once. A fetch that fails, also by throwing, gives a failed future and
 * is forgotten, so the next call fetches again.
 */
internal class PerServer<T>(private val fetch: (String) -> CompletableFuture<T>) {
    private val fetched = ConcurrentHashMap<String, CompletableFuture<T>>()

    operator fun get(server: String): CompletableFuture<T> {
        val future = fetched.computeIfAbsent(server) {
            runCatching { fetch(it) }.getOrElse { error -> CompletableFuture<T>().apply { completeExceptionally(error) } }
        }
        future.whenComplete { _, error -> if (error != null) fetched.remove(server, future) }
        return future
    }

    fun forget(server: String) {
        fetched.remove(server)
    }

    fun clear() = fetched.clear()
}
