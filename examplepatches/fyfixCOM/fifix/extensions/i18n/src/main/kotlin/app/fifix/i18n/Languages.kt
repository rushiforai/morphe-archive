package app.fifix.i18n

import android.content.Context
import com.facebook.react.bridge.Promise
import java.io.ByteArrayOutputStream
import java.io.InputStream

/**
 * Fifix settings languages. Each one is a JSON file in the patched APK, assets/fifix/i18n/<code>.json,
 * read only when that language is picked (or Discord is set to it), so none of them slows down Discord's start.
 * Reached through FileModule.readAsset's Promise with a private prefix; ordinary readAsset calls fall through.
 * Only Java/Android APIs: the host's Kotlin helpers are obfuscated.
 */
object Languages {
    private const val PREFIX = "fifix-i18n-v1:"
    // One non-language asset on the same bridge: the build identity (assets/fifix/build.json). It is read the same
    // way, is tiny, and cannot collide with a language code because of the leading @.
    private const val BUILD = "@build"
    private const val MAX_BYTES = 1024 * 1024

    /** A language code and nothing else ("ru", "pt-BR"): never a path. */
    private fun validCode(code: String): Boolean {
        if (code.length == 0 || code.length > 10) return false
        var i = 0
        while (i < code.length) {
            val c = code[i].code
            if (!(c >= 97 && c <= 122 || c >= 65 && c <= 90 || c == 45)) return false
            i++
        }
        return true
    }

    @JvmStatic
    fun dispatch(request: String, promise: Promise, context: Context?): Boolean {
        // Like SystemFont: substring and != compile to java.lang.String; startsWith would pull in kotlin.text.
        if (request.length < PREFIX.length || request.substring(0, PREFIX.length) != PREFIX) return false
        val code = request.substring(PREFIX.length)
        val asset = if (code == BUILD) "fifix/build.json" else if (validCode(code)) "fifix/i18n/" + code + ".json" else null
        if (asset == null) { promise.reject("FIFIX_I18N", "Unknown language"); return true }
        if (context == null) { promise.reject("FIFIX_I18N", "Discord's files are unavailable"); return true }
        var input: InputStream? = null
        try {
            input = context.assets.open(asset)
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16384)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                out.write(buffer, 0, read)
                if (out.size() > MAX_BYTES) { promise.reject("FIFIX_I18N", "Language file too big"); return true }
            }
            promise.resolve(out.toString("UTF-8"))
        } catch (error: Throwable) {
            promise.reject("FIFIX_I18N", "Language unavailable")
        } finally {
            try { input?.close() } catch (_: Throwable) { }
        }
        return true
    }
}
