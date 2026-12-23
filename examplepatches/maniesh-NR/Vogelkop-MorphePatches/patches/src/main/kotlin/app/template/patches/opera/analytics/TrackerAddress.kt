package app.template.patches.opera.analytics

// Match a complete endpoint or a bare host. Preserve cookie scopes, URL
// parameters, path literals, markup, unrelated domains and invalid inputs.
private val address = Regex(
    """(?i)^((?:https?:)?//)?([a-z0-9-]+(?:\.[a-z0-9-]+)+)\.?((?::[0-9]+)?(?:[/?#].*)?)$"""
)

internal fun rewriteTrackerAddress(value: String, endpoint: String): String {
    if (endpoint == "osp.opera.software" && value == ".osp.opera.software/v1/binary")
        return ".measurement.invalid/v1/binary"
    val parsed = address.matchEntire(value) ?: return value
    val (scheme, host, rest) = parsed.destructured
    val domain = host.lowercase()
    val matches = when (endpoint) {
        "tiktokpangle" -> listOf("tiktokpangle.us", "tiktokpangle-b.us", "tiktokpangle-cdn-us.com")
        "pglstatp" -> listOf("pglstatp.com", "i18n-pglstatp.com")
        else -> listOf(endpoint)
    }.any { domain == it || domain.endsWith(".$it") }
    return if (matches) scheme + "measurement.invalid" + rest else value
}
