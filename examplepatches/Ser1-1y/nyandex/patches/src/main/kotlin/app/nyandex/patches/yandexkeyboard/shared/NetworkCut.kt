/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.nyandex.patches.yandexmusic.util.stringValue
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

/**
 * Where cut URLs point: the loopback discard port. Nothing listens there, so connections are refused
 * at once and nothing reaches the network. A plain `127.0.0.1` (port 443/80) is avoided because a
 * local VPN or proxy app may listen there and forward the request.
 */
internal const val DEAD_HOST = "127.0.0.1:9"

/**
 * One server to cut: a host (subdomains included) and an optional path prefix, so a shared host
 * such as `keyboard.yandex.net` can be split between features. A host ending with a dot matches any
 * top-level domain.
 */
internal data class Endpoint(val host: String, val path: String = "") {
    override fun toString() = host + path
}

internal fun endpoints(vararg values: String) = values.map { value ->
    val slash = value.indexOf('/')
    if (slash < 0) Endpoint(value) else Endpoint(value.substring(0, slash), value.substring(slash))
}

private const val HOST_CHARS = """[^/?#\s"'\\<>]"""

/** `scheme://[sub.]host[:port]` followed by the path prefix; group 1 is the scheme. */
private fun Endpoint.urlRegex(): Regex {
    val lookahead = if (path.isEmpty()) """(?=[/?#\s"'\\<>]|$)""" else "(?=${Regex.escape(path)})"
    // A host ending with a dot stands for any top-level domain, e.g. `passport.yandex.%s`.
    val anyTld = if (host.endsWith(".")) "$HOST_CHARS*" else ""
    return Regex(
        """((?:https?|wss?)://)(?:$HOST_CHARS*\.)?${Regex.escape(host)}$anyTld(?::\d+)?$lookahead""",
        RegexOption.IGNORE_CASE,
    )
}

/** Rewrite the host of every URL of [cut] in [text]. A string that is only the host is replaced too. */
internal fun cutUrlsIn(text: String, cut: List<Endpoint>): String {
    var result = text
    cut.forEach { endpoint ->
        result = endpoint.urlRegex().replace(result) { it.groupValues[1] + DEAD_HOST }
        if (endpoint.path.isEmpty() && result.equals(endpoint.host, ignoreCase = true)) result = DEAD_HOST
    }
    return result
}

private fun String.mentionsAny(cut: List<Endpoint>) = cut.any { contains(it.host, ignoreCase = true) }

/**
 * Point every URL of [cut] in the app code (string instructions and static string fields) at
 * [DEAD_HOST], keeping the scheme and path so the URLs stay valid and the HTTP code fails with an
 * ordinary I/O error.
 *
 * @return The number of changed strings.
 */
internal fun cutUrlsInCode(cut: List<Endpoint>): Int {
    val candidates = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.stringsOrEmpty().any { it.mentionsAny(cut) }) candidates += classDef.type
    }

    var changed = 0
    candidates.forEach { type ->
        val mutableClass = mutableClassDefBy(type)
        mutableClass.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().reversed().forEach { (index, instruction) ->
                val value = instruction.stringValue() ?: return@forEach
                val replaced = cutUrlsIn(value, cut)
                if (replaced != value) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-string/jumbo v$register, ${replaced.smaliLiteral()}")
                    changed++
                }
            }
        }
        mutableClass.staticFields.forEach { field ->
            val value = field.initialValue as? MutableStringEncodedValue ?: return@forEach
            val replaced = cutUrlsIn(value.value, cut)
            if (replaced != value.value) {
                value.setValue(replaced)
                changed++
            }
        }
    }
    return changed
}

/** Hosts that never leave the device or are only XML namespaces. */
private val KEPT_HOSTS = setOf(
    "localhost", "127.0.0.1", "schemas.android.com", "www.w3.org", "xml.org", "xmlpull.org", "ns.adobe.com",
)

private val ANY_URL = Regex("""((?:https?|wss?)://)($HOST_CHARS+)""", RegexOption.IGNORE_CASE)

/** A string that is only a host name (lowercase, a known top-level domain or a `%s` placeholder). */
private val BARE_HOST = Regex(
    """^(?:[a-z0-9-]+|%s)(?:\.(?:[a-z0-9-]+|%s))*\.(?:ru|net|com|io|org|by|kz|ua|tr|uz|az|am|ge|%s)(?::\d+)?$""",
)

/**
 * Cut every server address in [text]: each URL host except [KEPT_HOSTS], and the whole string if
 * it is a bare host name. A URL that ends right after its host may get a path appended at run
 * time (`"https://yx" + id + ".oauth.yandex.ru"`), so the old host moves into the path and the
 * result stays a valid URL to [DEAD_HOST].
 */
internal fun cutAllUrlsIn(text: String): String {
    if (BARE_HOST.matches(text)) return DEAD_HOST
    return ANY_URL.replace(text) { match ->
        val host = match.groupValues[2]
        if (host.substringBefore(':').lowercase() in KEPT_HOSTS || host.startsWith(DEAD_HOST)) {
            match.value
        } else if (match.range.last == text.lastIndex) {
            match.groupValues[1] + DEAD_HOST + "/" + host
        } else {
            match.groupValues[1] + DEAD_HOST
        }
    }
}

/**
 * Cut every server address (see [cutAllUrlsIn]) in the classes accepted by [filter]. For code that
 * assembles URLs at run time from parts, where an exact list of endpoints would miss some.
 *
 * @return The number of changed strings.
 */
internal fun cutAllUrlsInClasses(filter: (ClassDef) -> Boolean): Int {
    val candidates = mutableListOf<String>()
    classDefForEach { classDef -> if (filter(classDef)) candidates += classDef.type }

    var changed = 0
    candidates.forEach { type ->
        val mutableClass = mutableClassDefBy(type)
        mutableClass.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().reversed().forEach { (index, instruction) ->
                val value = instruction.stringValue() ?: return@forEach
                val replaced = cutAllUrlsIn(value)
                if (replaced != value) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-string/jumbo v$register, ${replaced.smaliLiteral()}")
                    changed++
                }
            }
        }
        mutableClass.staticFields.forEach { field ->
            val value = field.initialValue as? MutableStringEncodedValue ?: return@forEach
            val replaced = cutAllUrlsIn(value.value)
            if (replaced != value.value) {
                value.setValue(replaced)
                changed++
            }
        }
    }
    return changed
}

internal fun ClassDef.hasString(value: String): Boolean = stringsOrEmpty().any { it == value }

private fun ClassDef.stringsOrEmpty(): Sequence<String> =
    methods.asSequence().flatMap { method ->
        method.implementation?.instructions?.asSequence()?.mapNotNull { it.stringValue() } ?: emptySequence()
    } + staticFields.asSequence().mapNotNull { (it.initialValue as? StringEncodedValue)?.value }

/**
 * Rewrite the URLs of [cut] in the text files of the APK matching [patterns] (assets, raw resources,
 * XML). Binary files are skipped.
 *
 * @return The number of changed files.
 */
internal fun cutUrlsInFiles(cut: List<Endpoint>, vararg patterns: String): Int {
    var changed = 0
    patterns.flatMap { listDecodableFiles(it) }.distinct().forEach { path ->
        if (!path.endsWith(".json") && !path.endsWith(".xml") && !path.endsWith(".js") &&
            !path.endsWith(".html") && !path.endsWith(".txt")
        ) {
            return@forEach
        }
        val file = resourceFile(path)
        val text = file.readText()
        if (!text.mentionsAny(cut)) return@forEach
        val replaced = cutUrlsIn(text, cut)
        if (replaced != text) {
            file.writeText(replaced)
            changed++
        }
    }
    return changed
}

private fun String.smaliLiteral(): String = buildString {
    append('"')
    this@smaliLiteral.forEach { character ->
        when (character) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (character.code < 0x20 || character.code > 0x7e) {
                append("\\u%04x".format(character.code))
            } else {
                append(character)
            }
        }
    }
    append('"')
}
