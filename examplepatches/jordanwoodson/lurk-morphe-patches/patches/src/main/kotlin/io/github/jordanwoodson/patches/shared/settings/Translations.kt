package io.github.jordanwoodson.patches.shared.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext

/**
 * The languages Lurk's own texts are translated into, by language tag. Chinese goes by script: `zh-Hans` is
 * Simplified, which the extension doesn't show to an app in Traditional. Each has a file in the patches'
 * resources, `lurk/strings/<tag>.json`:
 *
 * ```
 * {"language": "Español",
 *  "screen":   {"Save": "Guardar", ...},
 *  "settings": {"Disable analytics": "Desactivar análisis", ...}}
 * ```
 *
 * Both lists are keyed by the English text, so no patch changes how it declares a setting and a text
 * without a translation shows in English. `screen` is what the extension shows itself (every literal it
 * passes to Strings.t, Strings.format or Strings.later); `settings` is the titles, summaries, sections and
 * choice labels the patches register, of all three apps. `language` is the language's own name, for the
 * Language choice. tests/shared/test_strings.py checks the files against the code and the registries, and
 * its `--update` adds what is missing and drops what nothing uses.
 */
internal val LANGUAGES = listOf("es", "fr", "zh-Hans")

/** The Language choice's value that follows the app's language (extensions/shared Strings.SYSTEM). */
private const val FOLLOW_APP = "system"

/** One language's file: its own [name], and English text to translated text for [screen] and [settings]. */
internal class Translation(
    val tag: String,
    val name: String,
    val screen: Map<String, String>,
    val settings: Map<String, String>,
)

/** Every language's file, read once per patching process. */
internal val translations: List<Translation> by lazy { LANGUAGES.map(::readTranslation) }

private fun readTranslation(tag: String): Translation {
    val path = "lurk/strings/$tag.json"
    val text = object {}.javaClass.classLoader.getResourceAsStream(path)?.use { it.readBytes().toString(Charsets.UTF_8) }
        ?: throw PatchException("Lurk: the bundle has no $path")
    val root = try {
        JsonReader(text).document()
    } catch (e: IllegalArgumentException) {
        throw PatchException("Lurk: $path can't be read: ${e.message}")
    }
    fun texts(name: String): Map<String, String> {
        val group = root[name] as? Map<*, *> ?: throw PatchException("Lurk: $path has no \"$name\" list")
        return group.entries.associate { (english, translated) ->
            english as String to (translated as? String ?: throw PatchException("Lurk: $path: $english isn't a text"))
        }
    }
    val name = root["language"] as? String ?: throw PatchException("Lurk: $path doesn't name its language")
    return Translation(tag, name, texts("screen"), texts("settings"))
}

/**
 * Lurk's own Language choice, which each app's settings patch registers next to Debug logging. It starts at
 * following the app; a language named here is used whatever the app shows. Applies at once: the extension
 * reads it for every text it shows (Strings).
 */
internal val languageSetting
    get() = ChoiceSetting(
        "language",
        "Language",
        "The language of Lurk's settings and messages. System default uses the app's language, or English " +
            "when Lurk isn't translated into it.",
        Section.ADVANCED,
        default = FOLLOW_APP,
        // A language is listed under its own name, so someone who can't read the current one still finds it.
        choices = listOf("System default" to FOLLOW_APP, "English" to "en") + translations.map { it.name to it.tag },
    )

/**
 * What [translation] has for this app, as the JSON object the extension reads from
 * `assets/lurk/strings-<tag>.json`: everything the extension shows itself, and of the settings' texts only
 * those of the settings registered in this run, so an app doesn't carry the other apps' texts.
 */
internal fun SettingsScreen.strings(translation: Translation): String {
    val texts = LinkedHashMap<String, String>()
    for ((english, translated) in translation.screen) if (translated.isNotEmpty()) texts[english] = translated
    for (english in texts()) {
        val translated = translation.settings[english] ?: continue
        if (translated.isNotEmpty()) texts[english] = translated
    }
    return texts.entries.joinToString(",", "{", "}") { (english, translated) -> "${english.json()}:${translated.json()}" }
}

/**
 * Writes each language's texts for [screen]'s app to `assets/lurk/strings-<tag>.json` in the patched APK.
 * Called from the app's settings patch when it finalizes, after every patch has registered its settings.
 */
internal fun ResourcePatchContext.writeStrings(screen: SettingsScreen) {
    for (translation in translations) {
        get(stringsAsset(translation.tag)).apply { parentFile.mkdirs() }.writeText(screen.strings(translation))
    }
}

/** Where [writeStrings] puts a language's texts; the extension's Strings opens it from the APK's assets. */
internal fun stringsAsset(tag: String) = "assets/lurk/strings-$tag.json"

/**
 * Reads a translation file: JSON objects and strings, which is all such a file has. The patches run on
 * Android (Manager) and on the JVM (Desktop), which share no JSON library.
 */
private class JsonReader(private val text: String) {
    private var at = 0

    fun document(): Map<String, Any> {
        val root = obj()
        blank()
        require(at == text.length) { "text after the end at $at" }
        return root
    }

    private fun blank() {
        while (at < text.length && text[at].isWhitespace()) at++
    }

    private fun take(expected: Char) {
        blank()
        require(at < text.length && text[at] == expected) { "expected '$expected' at $at" }
        at++
    }

    private fun value(): Any {
        blank()
        require(at < text.length) { "unexpected end" }
        return when (text[at]) {
            '{' -> obj()
            '"' -> string()
            else -> throw IllegalArgumentException("only objects and strings are read, found '${text[at]}' at $at")
        }
    }

    private fun obj(): Map<String, Any> {
        take('{')
        val members = LinkedHashMap<String, Any>()
        blank()
        if (at < text.length && text[at] == '}') {
            at++
            return members
        }
        while (true) {
            blank()
            val name = string()
            take(':')
            require(members.put(name, value()) == null) { "\"$name\" is there twice" }
            blank()
            require(at < text.length) { "unexpected end" }
            if (text[at] == '}') {
                at++
                return members
            }
            take(',')
        }
    }

    private fun string(): String {
        take('"')
        val out = StringBuilder()
        while (true) {
            require(at < text.length) { "unterminated string" }
            val char = text[at++]
            when {
                char == '"' -> return out.toString()
                char == '\\' -> {
                    require(at < text.length) { "unterminated string" }
                    when (val escaped = text[at++]) {
                        '"', '\\', '/' -> out.append(escaped)
                        'n' -> out.append('\n')
                        't' -> out.append('\t')
                        'r' -> out.append('\r')
                        'b' -> out.append('\b')
                        'f' -> out.append('\u000c')
                        'u' -> {
                            require(at + 4 <= text.length) { "short \\u escape at $at" }
                            out.append(text.substring(at, at + 4).toInt(16).toChar())
                            at += 4
                        }
                        else -> throw IllegalArgumentException("unknown escape \\$escaped at $at")
                    }
                }
                char < ' ' -> throw IllegalArgumentException("control character in a string at $at")
                else -> out.append(char)
            }
        }
    }
}
