package app.fifix.chat

import android.content.Context
import android.view.View
import org.json.JSONObject
import java.io.File

/**
 * Sharp emoji corners (#23) for emojis sent as links ("Send Nitro stickers and emojis as links").
 *
 * Discord draws such a link as an image embed, and its native EmbedView clips every embed to a 16dp rounded outline.
 * [square] runs right after Discord sets that outline, on every bind, and turns the clip off when the embed is an emoji.
 * Discord turns it back on for the next row that reuses the view, so other photos and GIFs keep their rounded corners.
 * Only Java/Android APIs are used here so obfuscated host symbols never leak into extension DEX.
 */
object EmojiCorners {
    private const val EMOJI_URL = "https://cdn.discordapp.com/emojis/"
    // The same picture from Discord's media proxy, which some clients and people send instead.
    private const val EMOJI_PROXY_URL = "https://media.discordapp.net/emojis/"
    private const val PREFS = "fifix-settings.json"
    private const val MAX_PREFS = 4 * 1024 * 1024
    private const val KEY = "sharpEmojiCorners"

    // The settings file is only read again after it changed: this runs on the main thread for every emoji link bound.
    @Volatile private var modified = -1L
    @Volatile private var size = -1L
    @Volatile private var on = false

    @JvmStatic
    fun square(root: View, media: View, url: String?) {
        try {
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "CAST_NEVER_SUCCEEDS")
            val link = url as java.lang.String?
            if (link == null || !link.startsWith(EMOJI_URL) && !link.startsWith(EMOJI_PROXY_URL)) return
            if (!enabled(root.context)) return
            root.clipToOutline = false
            media.clipToOutline = false
        } catch (_: Throwable) {
            // Keep Discord's own rounded corners.
        }
    }

    private fun enabled(context: Context): Boolean {
        val file = File(context.filesDir, PREFS)
        val time = file.lastModified()
        val length = file.length()
        if (time != modified || length != size) {
            on = read(file, length)
            modified = time
            size = length
        }
        return on
    }

    private fun read(file: File, length: Long): Boolean = try {
        if (length <= 0L || length > MAX_PREFS) false
        else {
            val text = String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8)
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "CAST_NEVER_SUCCEEDS")
            val raw = text as java.lang.String
            // Skips parsing the whole file while the option is off.
            raw.indexOf("\"$KEY\":true") >= 0 && JSONObject(text).optBoolean(KEY, false)
        }
    } catch (_: Throwable) { false }
}
