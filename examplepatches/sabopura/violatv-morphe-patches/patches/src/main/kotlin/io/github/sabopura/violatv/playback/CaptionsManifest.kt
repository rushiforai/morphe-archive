package io.github.sabopura.violatv.playback

import app.morphe.patcher.patch.resourcePatch
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Registry
import java.io.File
import org.w3c.dom.Element

private const val LOCAL_ASR_SERVICE = "io.github.sabopura.violatv.playback.LocalAsrService"
private const val ASR_LIB_NAME = "libviolatv_asr.so"
private val SUPPORTED_ABIS = listOf("arm64-v8a", "x86_64")

private object CaptionsNativeResources

private fun nativeLibBytes(abi: String): ByteArray =
    CaptionsNativeResources::class.java.getResourceAsStream("jni/$abi/$ASR_LIB_NAME")?.use { it.readBytes() }
        ?: throw IllegalStateException("the patches file lacks jni/$abi/$ASR_LIB_NAME")

private val MORPHE_WORKSPACE_SUBDIRS = setOf("workspace", "apk", "res")

internal fun findUncompressedFilesJson(workspace: File, workingDir: File? = null): File? {
    val parent = workspace.parentFile?.takeIf { workspace.name in MORPHE_WORKSPACE_SUBDIRS }
    return listOfNotNull(
        workingDir?.resolve("uncompressed-files.json"),
        workspace.resolve("uncompressed-files.json"),
        workspace.resolve("apk/uncompressed-files.json"),
        parent?.resolve("uncompressed-files.json"),
        parent?.resolve("apk/uncompressed-files.json"),
    ).firstOrNull { it.isFile }
}

/**
 * Safely updates Morphe's `uncompressed-files.json` using structured JSON parsing/serialization so injected
 * `.so` libraries remain ZIP_STORED and 16 KB page-aligned even when arrays start empty or keys vary.
 */
internal fun updateUncompressedFilesJson(text: String, addedLibs: List<String>): String {
    if (addedLibs.isEmpty()) return text
    val root = JsonCodec.parse(text) ?: return text
    when (root) {
        is JsonNode.Obj -> {
            var touched = false
            val extNode = root.entries["extensions"]
            if (extNode is JsonNode.Arr) {
                ensureJsonStrings(extNode, listOf(".so"))
                touched = true
            }
            val pathsNode = root.entries["paths"]
            if (pathsNode is JsonNode.Arr) {
                ensureJsonStrings(pathsNode, addedLibs)
                touched = true
            }
            if (!touched) {
                root.entries["extensions"] = JsonNode.Arr(mutableListOf(JsonNode.Str(".so")))
                root.entries["paths"] = JsonNode.Arr(addedLibs.mapTo(mutableListOf()) { JsonNode.Str(it) })
            }
            return JsonCodec.stringify(root)
        }
        is JsonNode.Arr -> {
            ensureJsonStrings(root, addedLibs)
            return JsonCodec.stringify(root)
        }
        else -> return text
    }
}

private fun ensureJsonStrings(arr: JsonNode.Arr, values: List<String>) {
    val existing = arr.items.mapNotNull { (it as? JsonNode.Str)?.value }.toMutableSet()
    for (v in values) {
        if (existing.add(v)) {
            arr.items.add(JsonNode.Str(v))
        }
    }
}

private sealed class JsonNode {
    class Obj(val entries: LinkedHashMap<String, JsonNode>) : JsonNode()
    class Arr(val items: MutableList<JsonNode>) : JsonNode()
    class Str(val value: String) : JsonNode()
    class Raw(val token: String) : JsonNode()
}

private object JsonCodec {
    fun parse(src: String): JsonNode? {
        val p = Parser(src)
        return try {
            val node = p.readValue()
            p.skipWs()
            if (p.pos == src.length) node else null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun stringify(node: JsonNode): String = buildString { writeNode(this, node) }

    private fun writeNode(out: StringBuilder, node: JsonNode) {
        when (node) {
            is JsonNode.Obj -> {
                out.append('{')
                var first = true
                for ((k, v) in node.entries) {
                    if (!first) out.append(',')
                    first = false
                    writeEscaped(out, k)
                    out.append(':')
                    writeNode(out, v)
                }
                out.append('}')
            }
            is JsonNode.Arr -> {
                out.append('[')
                for (i in node.items.indices) {
                    if (i > 0) out.append(',')
                    writeNode(out, node.items[i])
                }
                out.append(']')
            }
            is JsonNode.Str -> writeEscaped(out, node.value)
            is JsonNode.Raw -> out.append(node.token)
        }
    }

    private fun writeEscaped(out: StringBuilder, value: String) {
        out.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> if (ch < ' ') {
                    out.append("\\u")
                    val hex = ch.code.toString(16).padStart(4, '0')
                    out.append(hex)
                } else {
                    out.append(ch)
                }
            }
        }
        out.append('"')
    }

    private class Parser(private val s: String) {
        var pos: Int = 0

        fun skipWs() {
            while (pos < s.length && (s[pos] == ' ' || s[pos] == '\t' || s[pos] == '\r' || s[pos] == '\n')) {
                pos++
            }
        }

        fun readValue(): JsonNode {
            skipWs()
            if (pos >= s.length) throw IllegalArgumentException("eof")
            return when (s[pos]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> JsonNode.Str(readString())
                else -> readLiteral()
            }
        }

        private fun readObject(): JsonNode.Obj {
            pos++ // '{'
            val map = LinkedHashMap<String, JsonNode>()
            skipWs()
            if (pos < s.length && s[pos] == '}') {
                pos++
                return JsonNode.Obj(map)
            }
            while (true) {
                skipWs()
                if (pos >= s.length || s[pos] != '"') throw IllegalArgumentException("key")
                val key = readString()
                skipWs()
                if (pos >= s.length || s[pos] != ':') throw IllegalArgumentException("colon")
                pos++
                map[key] = readValue()
                skipWs()
                if (pos >= s.length) throw IllegalArgumentException("obj end")
                when (s[pos]) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return JsonNode.Obj(map)
                    }
                    else -> throw IllegalArgumentException("obj sep")
                }
            }
        }

        private fun readArray(): JsonNode.Arr {
            pos++ // '['
            val list = mutableListOf<JsonNode>()
            skipWs()
            if (pos < s.length && s[pos] == ']') {
                pos++
                return JsonNode.Arr(list)
            }
            while (true) {
                list.add(readValue())
                skipWs()
                if (pos >= s.length) throw IllegalArgumentException("arr end")
                when (s[pos]) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return JsonNode.Arr(list)
                    }
                    else -> throw IllegalArgumentException("arr sep")
                }
            }
        }

        private fun readString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < s.length) {
                val c = s[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    if (pos >= s.length) throw IllegalArgumentException("esc")
                    when (val e = s[pos++]) {
                        '"', '\\', '/' -> sb.append(e)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 > s.length) throw IllegalArgumentException("u")
                            val code = s.substring(pos, pos + 4).toIntOrNull(16)
                                ?: throw IllegalArgumentException("hex")
                            sb.append(code.toChar())
                            pos += 4
                        }
                        else -> throw IllegalArgumentException("bad esc")
                    }
                } else {
                    sb.append(c)
                }
            }
            throw IllegalArgumentException("unclosed str")
        }

        private fun readLiteral(): JsonNode.Raw {
            val start = pos
            while (pos < s.length && s[pos] !in " \t\r\n,}]") pos++
            val tok = s.substring(start, pos)
            if (tok == "true" || tok == "false" || tok == "null" || tok.toDoubleOrNull() != null) {
                return JsonNode.Raw(tok)
            }
            throw IllegalArgumentException("bad literal")
        }
    }
}

/**
 * Bundles the on-device speech recognition native library (transcribe.cpp for Cohere Transcribe 2.0 Nano and
 * Silero VAD v6.2) into each matching ABI directory of the patched APK, and declares the isolated :asr process
 * service in AndroidManifest.xml so native speech inference never risks crashing or bloating Twitch's main process.
 */
internal val captionsManifestPatch = resourcePatch {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        // Open AndroidManifest.xml first so Morphe finishes any lazy ResourceMode.FULL transition
        // (and its initial writeUncompressedFiles() dump) BEFORE we append injected .so entries.
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val service = manifest.createElement("service")
            service.setAttribute("android:name", LOCAL_ASR_SERVICE)
            service.setAttribute("android:exported", "false")
            service.setAttribute("android:process", ":asr")
            application.appendChild(service)
            Ledger.record(Injection(Registry.liveCaptions.id, "Manifest", "+service: $LOCAL_ASR_SERVICE"))
        }
        val entries = listApkEntries("lib")
        val addedLibs = mutableListOf<String>()
        for (abi in SUPPORTED_ABIS) {
            val prefix = "lib/$abi/"
            if (entries.any { it.startsWith(prefix) }) {
                val rel = "$prefix$ASR_LIB_NAME"
                val target = get(rel, copy = false)
                target.parentFile?.mkdirs()
                target.writeBytes(nativeLibBytes(abi))
                addedLibs += rel
                Ledger.record(Injection(Registry.liveCaptions.id, "Resource", rel))
            }
        }
        if (addedLibs.isNotEmpty()) {
            // Keep injected .so files STORED (uncompressed) and 16KB page-aligned alongside Twitch's own .so files.
            val manifestDir = get("AndroidManifest.xml", copy = false).parentFile
            val uf = findUncompressedFilesJson(fileWorkspace, manifestDir)
            if (uf != null) {
                val text = uf.readText()
                val updated = updateUncompressedFilesJson(text, addedLibs)
                if (updated != text) {
                    uf.writeText(updated)
                }
            }
        }
    }
}
