// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import org.json.JSONArray
import org.json.JSONObject

/**
 * The latest [max] values by key. Reading a missing key marks it awaited, and [update] tells whether a view waits
 * for the new value: one read the key missing, or may show its old value.
 */
internal class Recent<K : Any, V : Any>(max: Int) {
    // Access order keeps what is on screen, since every draw reads it.
    private val values = latest<K, V>(max)
    private val awaited = latest<K, Unit>(max)

    @Synchronized
    operator fun get(key: K): V? = values[key] ?: null.also { awaited[key] = Unit }

    /** Sets [key] to what [change] makes of its value, or leaves it when that is null. */
    @Synchronized
    fun update(key: K, change: (V?) -> V?): Boolean {
        val old = values[key]
        val new = change(old) ?: return false
        values[key] = new
        return awaited.remove(key) != null || old != null && old != new
    }

    @Synchronized
    fun clear() {
        values.clear()
        awaited.clear()
    }
}

/** A map of the [max] entries read or written last. */
internal fun <K, V> latest(max: Int): MutableMap<K, V> = object : LinkedHashMap<K, V>(16, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>) = size > max
}

internal fun JSONArray?.objects(): List<JSONObject> = this?.let { array -> (0 until array.length()).mapNotNull(array::optJSONObject) }.orEmpty()
