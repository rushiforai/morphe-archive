// patches/src/main/kotlin/app/w3s/patches/w3schools/shared/CssWorkspace.kt
package app.w3s.patches.w3schools.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile
import app.w3s.patches.w3schools.shared.Constants.CHUNKS_PREFIX

internal object CssWorkspace {
    fun readAllCssChunks(): LinkedHashMap<String, String> {
        val cssEntries = listApkEntries(CHUNKS_PREFIX)
            .filter { it.endsWith(".css") }
            .sorted()

        val cssByEntry = LinkedHashMap<String, String>(cssEntries.size)
        for (entry in cssEntries) {
            cssByEntry[entry] = resourceFile(entry).readText()
        }
        return cssByEntry
    }

    fun findPrimaryStylesheetEntry(cssByEntry: Map<String, String>): String =
        cssByEntry.entries.firstOrNull { (_, text) ->
            text.contains(".dark{") && text.contains("--base-background:")
        }?.key ?: throw PatchException(
            "Could not find primary .dark theme stylesheet in $CHUNKS_PREFIX.",
        )

    /**
     * Appends [css] to W3Schools' primary theme stylesheet idempotently (skipped if [marker] is
     * already present). Returns the entry path of the modified stylesheet.
     */
    fun appendToPrimaryStylesheet(marker: String, css: String): String {
        val cssByEntry = readAllCssChunks()
        val primaryEntry = findPrimaryStylesheetEntry(cssByEntry)
        val primaryCss = cssByEntry.getValue(primaryEntry)
        if (!primaryCss.contains(marker)) {
            resourceFile(primaryEntry).writeText(primaryCss + css)
        }
        return primaryEntry
    }
}
