package app.bettercord.i18n

import android.content.Context
import com.facebook.react.bridge.Promise
import java.io.ByteArrayOutputStream
import java.io.InputStream

/**
 * Bettercord settings languages. Each one is a JSON file in the patched APK, assets/bettercord/i18n/<code>.json,
 * read only when that language is picked (or Discord is set to it), so none of them slows down Discord's start.
 * Reached through FileModule.readAsset's Promise with a private prefix; ordinary readAsset calls fall through.
 * Only Java/Android APIs: the host's Kotlin helpers are obfuscated.
 */
object Languages {
    private const val PREFIX = "bettercord-i18n-v1:"
    private const val MAX_BYTES = 1024 * 1024

    /** A language code and nothing else ("ru", "pt-BR", "es-419"): never a path. */
    private fun validCode(code: String): Boolean {
        if (code.length < 2 || code.length > 12) return false
        var i = 0
        var prevDash = true
        while (i < code.length) {
            val c = code[i].code
            val isAlphaNum = (c >= 97 && c <= 122) || (c >= 65 && c <= 90) || (c >= 48 && c <= 57)
            if (c == 45) {
                if (prevDash || i == code.length - 1) return false
                prevDash = true
            } else if (isAlphaNum) {
                prevDash = false
            } else {
                return false
            }
            i++
        }
        return true
    }

    @JvmStatic
    fun dispatch(request: String, promise: Promise, context: Context?): Boolean {
        // Like SystemFont: substring and != compile to java.lang.String; startsWith would pull in kotlin.text.
        if (request.length < PREFIX.length || request.substring(0, PREFIX.length) != PREFIX) return false
        val code = request.substring(PREFIX.length)
        if (!validCode(code)) { promise.reject("BETTERCORD_I18N", "Unknown language"); return true }
        if (context == null) { promise.reject("BETTERCORD_I18N", "Discord's files are unavailable"); return true }
        var input: InputStream? = null
        try {
            input = context.assets.open(java.lang.StringBuilder("bettercord/i18n/").append(code).append(".json").toString())
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16384)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                out.write(buffer, 0, read)
                if (out.size() > MAX_BYTES) { promise.reject("BETTERCORD_I18N", "Language file too big"); return true }
            }
            promise.resolve(out.toString("UTF-8"))
        } catch (error: Throwable) {
            promise.reject("BETTERCORD_I18N", "Language unavailable")
        } finally {
            try { input?.close() } catch (_: Throwable) { }
        }
        return true
    }
}
