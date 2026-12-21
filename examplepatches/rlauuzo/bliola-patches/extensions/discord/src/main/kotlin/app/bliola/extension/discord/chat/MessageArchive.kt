// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import android.util.Log
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONObject

private const val MAX_MESSAGES = 1000
private const val MAX_EDITS = 3

/**
 * The deleted messages kept and the earlier versions of edited ones, saved in [file]. Reading and writing it happen on
 * a thread of its own, and changes are saved together [saveDelayMs] after the first of them.
 */
internal class MessageArchive(private val file: File, private val saveDelayMs: Long = 2_000) {
    private class Saved(
        val kept: MutableMap<String, JSONObject> = latest(MAX_MESSAGES),
        val edits: MutableMap<String, List<String>> = latest(MAX_MESSAGES)
    )

    private val storage = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "bliola-message-history").apply { isDaemon = true }
    }
    private val loading = storage.submit(Callable(::read))
    private val saved get() = loading.get()
    private var saving = false

    /** Keeps a copy of [message], Discord's JSON of it. */
    @Synchronized
    fun keep(message: JSONObject) {
        saved.kept[message.getString("id")] = JSONObject(message.toString())
        save()
    }

    @Synchronized
    fun isKept(id: String) = saved.kept.containsKey(id)

    /** Copies of the messages kept in [channel], which the caller may change. */
    @Synchronized
    fun kept(channel: String): List<JSONObject> =
        saved.kept.values.filter { it.opt("channel_id") == channel }.map { JSONObject(it.toString()) }

    /** Stops keeping message [id] and returns it, or null when it was not kept. */
    @Synchronized
    fun forget(id: String): JSONObject? = saved.kept.remove(id)?.also { save() }

    /** The latest earlier versions of message [id], oldest first. */
    @Synchronized
    fun edits(id: String): List<String> = saved.edits[id].orEmpty()

    /** Adds [before], what message [id] said until its latest edit. */
    @Synchronized
    fun addEdit(id: String, before: String) {
        saved.edits[id] = (edits(id) + before).takeLast(MAX_EDITS)
        save()
    }

    /** Forgets everything and deletes the file. */
    @Synchronized
    fun clear() {
        saved.kept.clear()
        saved.edits.clear()
        storage.execute { file.delete() }
    }

    private fun save() {
        if (saving) return
        saving = true
        storage.schedule(::write, saveDelayMs, TimeUnit.MILLISECONDS)
    }

    private fun read(): Saved = try {
        Saved().also { saved ->
            if (file.exists()) {
                val json = JSONObject(file.readText())
                val kept = json.getJSONArray("kept")
                (0 until kept.length()).map(kept::getJSONObject).forEach { saved.kept[it.getString("id")] = it }
                val edits = json.getJSONObject("edits")
                edits.keys().forEach { id -> saved.edits[id] = edits.getJSONArray(id).let { all -> (0 until all.length()).map(all::getString) } }
            }
        }
    } catch (_: Exception) {
        // A damaged file starts over empty, and the next change replaces it.
        Saved()
    }

    // A kept message never changes, so a copy of the maps is enough to write without the lock.
    private fun write() {
        val (kept, edits) = synchronized(this) {
            saving = false
            saved.kept.values.toList() to saved.edits.toMap()
        }
        val json = JSONObject().put("kept", JSONArray(kept)).put("edits", JSONObject(edits.mapValues { JSONArray(it.value) }))
        try {
            file.parentFile?.mkdirs()
            // A rename replaces the file at once, so a write cut short leaves the last one whole.
            val next = File("${file.path}.new")
            next.outputStream().use {
                it.write(json.toString().toByteArray())
                it.fd.sync()
            }
            check(next.renameTo(file)) { "cannot replace $file" }
        } catch (e: Exception) {
            Log.w("Bliola", "cannot save the message history", e)
        }
    }
}
