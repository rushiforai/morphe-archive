/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.layout

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

/** Replay the reviewed Lovely edits without shipping a patched game or a desktop compiler. */
internal class PokermonPlan(private val assets: File, private val playStore: Boolean) {
    private val sha = MessageDigest.getInstance("SHA-256")

    // Keep this order identical to tools/pokermon/plan.py. Read before editing any mod files.
    private val manifests = ByteArrayOutputStream().apply {
        assets.resolve("Mods").walkTopDown().filter { file ->
            val path = file.relativeTo(assets).invariantSeparatorsPath
            file.isFile && (("/lovely/" in path && path.endsWith(".toml")) ||
                path == "Mods/Steamodded/src/core.lua" || path == "Mods/Steamodded/src/crash_handler.lua")
        }.sortedBy { it.relativeTo(assets).invariantSeparatorsPath }.forEach { file ->
            file.inputStream().use { it.copyTo(this) }
        }
    }.toByteArray()

    fun apply(readGame: (String) -> ByteArray) {
        val plan = if (playStore) "pokermon-play" else "pokermon"
        val resource = javaClass.getResourceAsStream("/balatro/$plan.plan.gz")
            ?: throw PatchException("Missing Pokermon installation plan")
        DataInputStream(GZIPInputStream(resource)).use { input ->
            if (input.readInt() != 0x504b4d31 || !input.matches(manifests)) {
                throw PatchException("Incompatible Lovely manifests")
            }
            val pending = mutableSetOf<String>()
            val written = mutableSetOf<String>()
            while (true) {
                val path = input.readUTF()
                if (path.isEmpty()) break
                val name = path.removePrefix("morphe-poke/")
                val source = when {
                    path.startsWith("Mods/") -> assets.resolve(path).readBytes()
                    path == "main.lua" || name == "engine/load_manager.lua" -> readGame(name)
                    else -> readGame(name).toString(Charsets.UTF_8).replace("\r\n", "\n").toByteArray()
                }
                // A file can have several input variants, e.g. with or without Skip intro.
                val selected = input.matches(source)
                val expected = ByteArray(32).also { input.readFully(it) }
                val result = input.replay(source, selected)
                if (selected) {
                    if (!written.add(path) || !sha.digest(result).contentEquals(expected)) {
                        throw PatchException("Pokermon output verification failed for $path")
                    }
                    val target = assets.resolve(path)
                    target.parentFile.mkdirs()
                    target.writeBytes(result)
                } else {
                    pending += path
                }
            }
            val missing = pending - written
            if (missing.isNotEmpty()) throw PatchException("Unsupported Pokermon input: ${missing.joinToString()}")
        }
    }

    private fun DataInputStream.matches(bytes: ByteArray): Boolean {
        val expected = ByteArray(32).also { readFully(it) }
        return sha.digest(bytes).contentEquals(expected)
    }

    private fun DataInputStream.replay(source: ByteArray, selected: Boolean): ByteArray {
        val result = ByteArrayOutputStream()
        while (true) {
            val length = readInt()
            if (length == 0) return result.toByteArray()
            if (length < 0) {
                val literal = ByteArray(-length)
                readFully(literal)
                if (selected) result.write(literal)
            } else {
                val offset = readInt()
                if (!selected) continue
                if (offset < source.size) result.write(source, offset, length)
                else result.write(manifests, offset - source.size, length)
            }
        }
    }
}
