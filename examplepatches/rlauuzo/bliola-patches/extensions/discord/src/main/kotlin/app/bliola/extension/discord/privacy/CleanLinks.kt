// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.privacy

import java.net.URLDecoder

private val SHARE_PARAMETERS: Map<String, Set<String>> = listOf(
    listOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com", "youtu.be") to setOf("si", "feature"),
    listOf("open.spotify.com") to setOf("si"),
    listOf("reddit.com", "www.reddit.com", "old.reddit.com") to setOf("share_id"),
    listOf("instagram.com", "www.instagram.com") to setOf("igsh", "igshid"),
    listOf("twitter.com", "www.twitter.com", "x.com", "www.x.com") to setOf("s", "t"),
).flatMap { (hosts, names) -> hosts.map { it to names } }.toMap()

private val AD_PARAMETERS = setOf("gclid", "fbclid")
private val LINK = Regex("^(https?://)([^/?#]+)([^?#]*)(?:\\?([^#]*))?(#.*)?$", RegexOption.IGNORE_CASE)
private val URL = Regex("https?://[^\\s<>`\"'|\\]]+", RegexOption.IGNORE_CASE)

/** Returns [content] with the share and ad tracking parameters taken out of each link to a known site. */
internal fun cleanLinks(content: String): String = URL.replace(content) { match ->
    val url = withoutTrailing(match.value, before = content.substring(0, match.range.first))
    clean(url) + match.value.substring(url.length)
}

private fun clean(url: String): String {
    val parts = LINK.matchEntire(url) ?: return url
    val (scheme, host, path, query, fragment) = parts.destructured
    val tracked = SHARE_PARAMETERS[host.lowercase()]
    if (tracked == null || query.isEmpty()) return url
    val pairs = query.split('&')
    val names = pairs.map(::parameterName)
    // A signed URL stops working when its query changes.
    if (names.any { it != null && isSigning(it) }) return url
    val kept = pairs.filterIndexed { index, _ ->
        val name = names[index]
        name == null || !(name.startsWith("utm_") || name in AD_PARAMETERS || name in tracked)
    }
    if (kept.size == pairs.size) return url
    return scheme + host + path + (if (kept.isEmpty()) "" else "?" + kept.joinToString("&")) + fragment
}

private fun parameterName(pair: String): String? =
    runCatching { URLDecoder.decode(pair.substringBefore('='), "UTF-8").lowercase() }.getOrNull()

private fun isSigning(name: String) = name == "signature" || name == "sig" || name == "token" || name.startsWith("x-amz-")

// Punctuation, unbalanced closing parentheses and the end of Markdown opened before the link belong to the text around it.
private fun withoutTrailing(token: String, before: String): String {
    var url = token
    while (
        when (val last = url.last()) {
            '.', ',', '!', '?', ';' -> true
            ')' -> url.count { it == ')' } > url.count { it == '(' }
            // A link's own parameter can end in one of these too, such as the underscore of YouTube's si.
            '*', '_', '~' -> isOpen(last, before)
            else -> false
        }
    ) {
        url = url.dropLast(1)
    }
    return url
}

/** Whether [text] opens Markdown with a run of [marker], such as `**`, that it does not close. A run inside a word, as in a username, is text. */
private fun isOpen(marker: Char, text: String) = Regex("\\$marker+").findAll(text).count { run ->
    val (before, after) = text.getOrNull(run.range.first - 1) to text.getOrNull(run.range.last + 1)
    before?.isLetterOrDigit() != true || after?.isLetterOrDigit() != true
} % 2 == 1
