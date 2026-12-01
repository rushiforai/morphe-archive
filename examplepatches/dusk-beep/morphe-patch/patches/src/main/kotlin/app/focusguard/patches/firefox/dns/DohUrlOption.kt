package app.focusguard.patches.firefox.dns

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.stringOption

private const val MAX_DOH_URL_LENGTH = 512

/**
 * Characters that must never appear in a DoH URL, either because they are not valid in a URL
 * or because they would break out of the smali string literal the URL is embedded in.
 */
private val FORBIDDEN_URL_CHARACTERS = "\"\\{}#".toSet()

/**
 * Returns why [url] is not a usable DNS-over-HTTPS resolver URL, or null if it is valid.
 *
 * The URL is embedded into smali `const-string` instructions, so everything that could break
 * the smali syntax (quotes, backslashes, non-printable characters) is rejected here in addition
 * to the usual URL requirements.
 */
internal fun dohUrlValidationError(url: String?): String? {
    if (url == null) return "no URL was set"

    val trimmed = url.trim()

    if (trimmed.isEmpty()) return "the URL is empty"

    if (trimmed.length > MAX_DOH_URL_LENGTH) {
        return "the URL is longer than $MAX_DOH_URL_LENGTH characters"
    }

    trimmed.firstOrNull { it.code !in 0x21..0x7e || it in FORBIDDEN_URL_CHARACTERS }?.let {
        return "the URL contains a character that is not allowed: '$it'"
    }

    val uri =
        runCatching { java.net.URI(trimmed) }.getOrNull()
            ?: return "the URL is not a valid URI"

    if (!uri.isAbsolute) return "the URL has no scheme"

    if (!uri.scheme.equals("https", ignoreCase = true)) return "the URL must use the https scheme"

    if (uri.host.isNullOrEmpty()) return "the URL has no host"

    if (uri.rawUserInfo != null) return "the URL must not contain user credentials"

    if (uri.rawFragment != null) return "the URL must not contain a fragment"

    return null
}

/** The validated `customDohUrl` option value of the DNS filter patch. */
internal class DohUrlOption(private val option: Option<String>) {
    /** The trimmed URL. Fails the patch when the value is missing or invalid. */
    val url: String
        get() {
            val rawValue =
                try {
                    option.value
                } catch (exception: OptionException) {
                    throw PatchException(
                        "The DNS filter patch requires a custom DNS-over-HTTPS resolver URL. " +
                            "Set the 'customDohUrl' option to a URL such as " +
                            "https://dns.nextdns.io/your-id",
                        exception,
                    )
                }

            val value = rawValue?.trim()

            return dohUrlValidationError(value)?.let { error ->
                throw PatchException(
                    "The custom DNS-over-HTTPS resolver URL is invalid: $error. " +
                        "Set the 'customDohUrl' option to a URL such as https://dns.nextdns.io/your-id"
                )
            } ?: value!!
        }
}

/** Registers the required `customDohUrl` option on the DNS filter patch. */
internal fun PatchBuilder<*>.dohUrlOption() =
    DohUrlOption(
        option =
            stringOption(
                key = "customDohUrl",
                default = null,
                title = "Custom DNS-over-HTTPS resolver",
                description =
                    "Required HTTPS DNS resolver URL, e.g. https://dns.nextdns.io/your-id",
                required = true,
            ) {
                dohUrlValidationError(it?.trim()) == null
            },
    )
