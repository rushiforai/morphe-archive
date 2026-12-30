package app.template.patches.transfermarkt.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.template.patches.transfermarkt.ads.INDEX_HTML
import app.template.patches.transfermarkt.ads.MAIN_BUNDLE_REGEX
import app.template.patches.transfermarkt.ads.WWW_DIR
import java.io.File

// The app is a web app in assets/www (raw resource edits; the resource table is not decoded). index.html
// names main.<hash>.js and runtime.<hash>.js; the runtime maps every lazy chunk's number to its hash.

private val RUNTIME_REGEX = Regex("""src="(runtime\.[0-9a-f]+\.js)"""")
private val CHUNK_REGEX = Regex("""(?<![\w.])(\d+):"([0-9a-f]{16})"""")

/** The chunk that defines the bottom bar and every route behind it. */
internal const val TABS_COMPONENT = """selectors:[["app-tabs"]]"""

private fun ResourcePatchContext.webFile(name: String, patch: String): File = get("$WWW_DIR/$name").also {
    if (!it.exists()) throw PatchException("$patch: $WWW_DIR/$name not found")
}

private fun ResourcePatchContext.index(patch: String): File = get(INDEX_HTML).also {
    if (!it.exists()) throw PatchException("$patch: $INDEX_HTML not found. The web app lives in the base split: patch a merged APK.")
}

private fun ResourcePatchContext.script(regex: Regex, patch: String): File {
    val name = regex.findAll(index(patch).readText()).map { it.groupValues[1] }.toList().singleOrNull()
        ?: throw PatchException("$patch: expected one script matching ${regex.pattern} in $INDEX_HTML")
    return webFile(name, patch)
}

internal fun ResourcePatchContext.mainBundle(patch: String): File = script(MAIN_BUNDLE_REGEX, patch)

/** The one lazy chunk that contains [marker]. */
internal fun ResourcePatchContext.chunkWith(marker: String, patch: String): File =
    CHUNK_REGEX.findAll(script(RUNTIME_REGEX, patch).readText())
        .map { get("$WWW_DIR/${it.groupValues[1]}.${it.groupValues[2]}.js") }
        .filter { it.exists() && marker in it.readText() }.toList().singleOrNull()
        ?: throw PatchException("$patch: expected one script with $marker")

/** Adds [css] at the end of the page's head. */
internal fun ResourcePatchContext.addStyle(css: String, patch: String) {
    val index = index(patch)
    index.writeText(index.readText().replaceExactlyOnce("</head>", "<style>$css</style></head>", patch))
}

internal fun String.replaceExactlyOnce(old: String, new: String, patch: String): String {
    val at = indexOf(old)
    if (at < 0 || indexOf(old, at + 1) >= 0) throw PatchException("$patch: expected exactly one $old")
    return replaceRange(at, at + old.length, new)
}

/** Edits [file]: every pair's text must occur exactly once, checked before the file is written. */
internal fun replaceIn(file: File, patch: String, vararg edits: Pair<String, String>) =
    file.writeText(edits.fold(file.readText()) { text, (old, new) -> text.replaceExactlyOnce(old, new, patch) })
