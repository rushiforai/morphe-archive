package app.morphe.patches.google.icons

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.google.common.VersionHookRegistry
import app.morphe.patches.google.common.usesBinaryManifest
import app.morphe.patches.google.common.inputApk
import java.util.zip.ZipFile

private const val ORIGINAL = "original"
private val styles = linkedMapOf(
    "Original" to ORIGINAL,
    "A · Midnight" to "a",
    "B · Electric" to "b",
    "C · Morphe" to "c",
    "E · Mint" to "e",
)

private enum class Icon(val art: String, val resource: String, val entry: String) {
    SEARCH("google", "ic_launcher_google_search", "res/_FY.xml"),
    ASSISTANT("gemini", "assistant_robin_ic_activity", "res/0ya.xml"),
    LAUNCHER("gemini", "ic_bard", "res/tf.xml"),
}

// Keep the existing IDs, manifest references and adaptive masks. Raw mode uses
// precompiled inline drawables so it never needs to rebuild the resource table.
@Suppress("DEPRECATION")
private fun ResourcePatchContext.applyIcon(icon: Icon, style: String?) {
    if (style == null || style == ORIGINAL) return
    require(style in styles.values) { "Unknown icon style $style" }
    val binary = usesBinaryManifest()
    val files = if (binary) listOf(icon.entry) else
        listDecodableFiles("res/mipmap*/${icon.resource}.xml")
    check(files.isNotEmpty()) { "Missing adaptive icon ${icon.resource}" }
    val asset = "extensions/icons/${icon.art}_$style." + if (binary) "bin" else "xml"
    val bytes = checkNotNull(Icon::class.java.getResourceAsStream("/$asset")) {
        "Missing icon asset $asset"
    }.use { it.readBytes() }
    for (path in files) {
        val file = if (binary) get("geminipatch-icon.probe", false).parentFile.resolve(path) else get(path)
        val original = if (binary && !file.isFile) ZipFile(inputApk()).use { zip ->
            val entry = checkNotNull(zip.getEntry(path)) { "Missing $path for ${icon.resource}" }
            zip.getInputStream(entry).use { it.readBytes() }
        } else file.readBytes()
        check("adaptive-icon" in original.toString(Charsets.UTF_8) ||
            (binary && "adaptive-icon" in original.toString(Charsets.UTF_16LE))) {
            "Unexpected drawable at $path for ${icon.resource}"
        }
        file.parentFile.mkdirs()
        file.writeBytes(bytes)
    }
}

val googleIconPatch = rawResourcePatch(
    name = "Google and Gemini icons",
    description = "Choose the Google app icon and the Gemini icon shown in Recents independently.",
    default = true,
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))
    val google = stringOption(
        key = "googleIcon", title = "Google app icon", default = ORIGINAL, values = styles,
        description = "Choose a G design. This does not change launcher visibility.", required = true,
    )
    val assistant = stringOption(
        key = "geminiIcon", title = "Gemini in Recents", default = ORIGINAL, values = styles,
        description = "Choose the same style as the Gemini launcher icon for a matching pair.", required = true,
    )
    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        applyIcon(Icon.SEARCH, google.value)
        applyIcon(Icon.ASSISTANT, assistant.value)
    }
}

val geminiIconPatch = rawResourcePatch(
    name = "Gemini launcher icon",
    description = "Choose the Gemini icon for the home screen and app drawer.",
    default = true,
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.apps.bard"))
    val launcher = stringOption(
        key = "geminiIcon", title = "Gemini app icon", default = ORIGINAL, values = styles,
        description = "For a matching Recents icon, select the same style when patching Google.", required = true,
    )
    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        applyIcon(Icon.LAUNCHER, launcher.value)
    }
}
