package app.morphe.extension.shared.diagnostics

import java.util.regex.Pattern

/** Best-effort removal of credentials and private media links from diagnostic text. */
object DiagnosticRedactor {
    private const val MAX_LENGTH = 32_768

    private val URL = Pattern.compile("""(?i)\b(?:https?|content|file)://[^\s<>"']+""")
    private val EMAIL = Pattern.compile("""[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+""")
    private val HEADER =
        Pattern.compile(
            """(?im)\b(?:authorization|proxy-authorization|cookie|set-cookie)["']?\s*[:=][^\r\n]*"""
        )
    private val BEARER = Pattern.compile("""(?i)\b(?:bearer|basic)\s+[^\s,;"']+""")
    private val TOKEN =
        Pattern.compile(
            """(?i)\b(auth_token|access_token|refresh_token|id_token|api_key|password|rapt|SAPISID|SID|HSID|SSID|bearer)["']?\s*[:=]\s*(?:"[^"\r\n]*"|'[^'\r\n]*'|[^\s,;"'}]+)"""
        )
    private val PATH = Pattern.compile("""(?:/storage/|/sdcard/|/data/|/mnt/)[^\r\n<>"]+""")
    private val JWT = Pattern.compile("""\beyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\b""")
    private val GOOGLE_OAUTH = Pattern.compile("""\bya29\.[A-Za-z0-9_.-]{20,}\b""")

    // The order is part of the behaviour: each rule runs on the previous rules' output.
    private val RULES =
        listOf(
            URL to "[REDACTED_URL]",
            EMAIL to "[REDACTED_EMAIL]",
            HEADER to "[REDACTED_AUTH_HEADER]",
            BEARER to "[REDACTED_CREDENTIAL]",
            TOKEN to "\$1=[REDACTED_TOKEN]",
            PATH to "[REDACTED_PATH]",
            JWT to "[REDACTED_TOKEN]",
            GOOGLE_OAUTH to "[REDACTED_TOKEN]",
        )

    /** Returns [input] with secrets replaced, cut to 32 KiB; null stays null. */
    @JvmStatic
    fun sanitize(input: String?): String? {
        if (input == null) {
            return null
        }
        val result =
            RULES.fold(input) { text, (pattern, replacement) ->
                pattern.matcher(text).replaceAll(replacement)
            }
        return if (result.length > MAX_LENGTH) {
            result.substring(0, MAX_LENGTH) + " [TRUNCATED]"
        } else {
            result
        }
    }
}
