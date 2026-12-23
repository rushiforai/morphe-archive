package io.github.jordanwoodson.patches.shared.settings

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.localCount
import java.net.URLDecoder
import java.util.jar.JarFile

/** Smali descriptor of extensions/shared Settings, which injected code asks whether a switch is on. */
internal const val SETTINGS_CLASS = "Lio/github/jordanwoodson/extension/shared/settings/Settings;"

/** The groups on the settings screen, in screen order. */
internal enum class Section(val title: String) {
    PRIVACY("Privacy"),
    INTERFACE("Interface"),
    PLAYBACK("Playback"),
    CHAT("Chat"),
    PREMIUM("Premium"),
    /** Lurk's own settings: Debug logging, then the screen's tools (export, import, report, reset). */
    ADVANCED("Advanced"),
}

/**
 * An entry on the Lurk settings screen. Its value starts at [default] (from the patch's options) and
 * stays until it's changed on the screen. [parent] is the switch it only matters under; [restart]
 * marks values the app reads once, at startup.
 */
internal sealed class Setting(
    val key: String,
    val title: String,
    val summary: String,
    val section: Section,
    val default: String,
    val parent: String?,
    val restart: Boolean,
)

/**
 * A switch. Injected code reads it with [isEnabled]. [keepWhenPaused] marks a switch that "Pause Lurk" must
 * leave alone: Block update prompts (without it a forced update can lock someone out of the app, and updating
 * removes Lurk), Twitch's Watch without signing in (without it a signed-out Twitch stops at the sign-in
 * screen, so the pause would lock the person out too), Kick's Lurk in account menu and Lurk's own Debug
 * logging, which helps while finding out whether Lurk is the cause of a problem.
 */
internal class SwitchSetting(
    key: String,
    title: String,
    summary: String,
    section: Section,
    default: Boolean = true,
    parent: String? = null,
    restart: Boolean = false,
    val keepWhenPaused: Boolean = false,
) : Setting(key, title, summary, section, default.toString(), parent, restart)

/**
 * One of [choices] (label to value). Injected code reads the value as a number with [intValue]. Choosing the value
 * [fontFile] asks for a font file, which the extension keeps (FontFile).
 */
internal class ChoiceSetting(
    key: String,
    title: String,
    summary: String,
    section: Section,
    default: String,
    val choices: List<Pair<String, String>>,
    restart: Boolean = false,
    parent: String? = null,
    val fontFile: String? = null,
) : Setting(key, title, summary, section, default, parent, restart) {
    init {
        require(choices.any { it.second == default }) { "$key: default $default is not a choice" }
        require(fontFile == null || choices.any { it.second == fontFile }) { "$key: $fontFile is not a choice" }
    }
}

/**
 * Free text, such as a comma-separated list, typed into a dialog. The extension reads it with Settings.getText.
 * [check] names a public static method of the extension, as "package.Class#method", that takes the typed text and
 * returns why it can't be used (in English) or null: the dialog keeps a text it objects to and shows the reason.
 */
internal class TextSetting(
    key: String,
    title: String,
    summary: String,
    section: Section,
    default: String = "",
    parent: String? = null,
    restart: Boolean = false,
    val check: String? = null,
) : Setting(key, title, summary, section, default, parent, restart)

/**
 * Lurk's own switch for extensions/shared Logger.d, which each app's settings patch registers first. Off by
 * default: the lines it turns on can name the channels and videos someone opens.
 */
internal val debugLoggingSetting
    get() = SwitchSetting(
        "debug_logging",
        "Debug logging",
        "Detailed lines in the system log for bug reports (adb logcat -s lurk). They can name the channels " +
            "and videos you open.",
        Section.ADVANCED,
        default = false,
        keepWhenPaused = true,
    )

/**
 * The settings an app's patches register, written into the extension as JSON when the app's settings
 * patch finalizes. Patches add theirs at the end of execute, so a patch that is left out or fails
 * shows nothing.
 */
internal class SettingsScreen(private val app: String) {
    private val settings = mutableListOf<Setting>()

    /** Starts a patching run. Patch objects outlive one run in Morphe Manager. */
    fun clear() = settings.clear()

    /** Registers [added]. A key can be registered once: two patches sharing a key would share one switch. */
    fun add(vararg added: Setting) {
        for (setting in added) {
            require(settings.none { it.key == setting.key }) { "Lurk setting ${setting.key} is registered twice" }
            settings += setting
        }
    }

    /**
     * Every English text the screen shows for the registered settings: their sections, titles, summaries and
     * choice labels. The extension translates them where it shows them ([strings]).
     */
    fun texts(): Set<String> {
        val texts = LinkedHashSet<String>()
        for (setting in settings) {
            texts += setting.section.title
            texts += setting.title
            if (setting.summary.isNotEmpty()) texts += setting.summary
            if (setting is ChoiceSetting) setting.choices.forEach { (label, _) -> texts += label }
        }
        return texts
    }

    /**
     * By section, then title, each setting followed by the settings under it. A setting's parent must be a
     * registered top-level setting in the same section, or the screen couldn't show the setting under it.
     * Under a switch, a setting only applies (and can only be changed) while the switch is on; under a
     * choice it is grouped with it. The texts are English; in another language the extension sorts each
     * section again by the titles it shows.
     */
    fun json(): String {
        for (setting in settings) {
            val parent = setting.parent ?: continue
            val above = settings.singleOrNull { it.key == parent }
            require(above != null && above.parent == null && above.section == setting.section) {
                "Lurk setting ${setting.key}: its parent $parent is not a registered top-level setting in ${setting.section.title}"
            }
        }
        val ordered = settings.filter { it.parent == null }
            .sortedWith(compareBy({ it.section.ordinal }, { it.title }))
            .flatMap { setting -> listOf(setting) + settings.filter { it.parent == setting.key } }
        val entries = ordered.joinToString(",") { setting ->
            val fields = mutableListOf(
                "key" to setting.key.json(),
                "type" to when (setting) {
                    is ChoiceSetting -> "choice"
                    is TextSetting -> "text"
                    is SwitchSetting -> "switch"
                }.json(),
                "title" to setting.title.json(),
                "summary" to setting.summary.json(),
                "section" to setting.section.title.json(),
                "default" to setting.default.json(),
                "parent" to (setting.parent?.json() ?: "null"),
                "restart" to setting.restart.toString(),
            )
            if (setting is SwitchSetting && setting.keepWhenPaused) {
                fields += "keep" to "true"
            }
            if (setting is TextSetting && setting.check != null) {
                fields += "check" to setting.check.json()
            }
            if (setting is ChoiceSetting) {
                fields += "choices" to setting.choices.joinToString(",", "[", "]") { (label, value) ->
                    "[${label.json()},${value.json()}]"
                }
                if (setting.fontFile != null) fields += "font" to setting.fontFile.json()
            }
            fields.joinToString(",", "{", "}") { (name, value) -> "${name.json()}:$value" }
        }
        val notes = releaseNotes(bundledNotes(), app).joinToString(",", "[", "]") { it.json() }
        return "{\"name\":\"Lurk\",\"version\":${bundleVersion().json()},\"app\":${app.json()},\"notes\":$notes,\"settings\":[$entries]}"
    }
}

internal fun String.json() = buildString {
    append('"')
    for (char in this@json) {
        when {
            char == '"' -> append("\\\"")
            char == '\\' -> append("\\\\")
            char < ' ' -> append("\\u%04x".format(char.code))
            else -> append(char)
        }
    }
    append('"')
}

/** This version's section of the changelog, which the build puts in the bundle (patches/build.gradle.kts). */
private fun bundledNotes(): String =
    SettingsScreen::class.java.classLoader.getResourceAsStream("lurk/whats-new.md")?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()

/**
 * The changes in [changelog], a section as release.py writes it, that someone who uses [app] notices: the lines
 * under the app's name and under Shared, as plain text: a dialog would show Markdown's marks as they are.
 */
internal fun releaseNotes(changelog: String, app: String): List<String> {
    var wanted = false
    return changelog.lines().mapNotNull { line ->
        if (line.startsWith("### ")) wanted = line.removePrefix("### ").trim() in setOf(app, "Shared")
        line.takeIf { wanted && it.startsWith("* ") }?.removePrefix("* ")?.replace(COMMIT_LINK, "")
            ?.replace(LINK) { it.groupValues[1] }?.replace("**", "")?.replace("`", "")?.trim()
            ?.replaceFirstChar { it.uppercase() }?.ifEmpty { null }
    }
}

/** ` ([4472170](https://github.com/.../commit/...))` at the end of a changelog line. */
private val COMMIT_LINK = Regex("""\s*\(\[[0-9a-f]{7,}]\([^)]*\)\)""")

/** `[#12](https://github.com/.../issues/12)`, which release.py makes of an issue's number. */
private val LINK = Regex("""\[([^]]*)]\([^)]*\)""")

/** The Version from this bundle's jar manifest, or "" when it can't be read. */
private fun bundleVersion(): String = runCatching {
    val type = SettingsScreen::class.java
    val url = type.classLoader!!.getResource(type.name.replace('.', '/') + ".class")!!.toString()
    if (!url.startsWith("jar:file:")) return ""
    val jar = URLDecoder.decode(url.removePrefix("jar:file:").substringBefore('!'), "UTF-8")
    JarFile(jar).use { it.manifest.mainAttributes.getValue("Version") }
}.getOrNull().orEmpty()

/**
 * Writes what the patches matched for [app] (see [Locators]) to `assets/lurk/locators.json` in the patched
 * APK, then forgets it for the next run. Called from each app's settings patch when it finalizes, after every
 * other patch.
 */
internal fun ResourcePatchContext.writeLocators(app: String) {
    get(LOCATORS_ASSET).apply { parentFile.mkdirs() }.writeText(Locators.json(app))
    Locators.clear()
}

/** Where [writeLocators] puts the matched names; probes open it from the APK's assets. */
internal const val LOCATORS_ASSET = "assets/lurk/locators.json"

/** Smali that leaves in [register] (any v or p register) whether the switch [key] is on. */
internal fun isEnabled(key: String, register: String) = """
    const-string $register, "$key"
    invoke-static/range { $register .. $register }, $SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
    move-result $register
"""

/** Smali that leaves in [register] the value of the choice [key] as a number, 0 if it isn't one. */
internal fun intValue(key: String, register: String) = """
    const-string $register, "$key"
    invoke-static/range { $register .. $register }, $SETTINGS_CLASS->getInt(Ljava/lang/String;)I
    move-result $register
"""

/**
 * Runs [smali] at the start of the method while the switch [key] is on; while it is off the method
 * runs as it was. [smali] can jump to `:lurk_off` to carry on with the original code, and can use
 * the first [locals] local registers (v0 up), which hold nothing yet at that point.
 */
internal fun MutableMethod.addInstructionsIfEnabled(key: String, smali: String, locals: Int = 1) {
    requireLocals(locals)
    addInstructionsWithLabels(
        0,
        isEnabled(key, "v0") + "if-eqz v0, :lurk_off\n" + smali,
        ExternalLabel("lurk_off", getInstruction(0)),
    )
}

/** Fails unless the method has [count] local registers, so v0 up to v(count - 1) can't be a parameter. */
internal fun MutableMethod.requireLocals(count: Int) {
    val locals = localCount()
    if (locals < count) {
        throw PatchException("$definingClass->$name has $locals local registers, the patch needs $count")
    }
}
