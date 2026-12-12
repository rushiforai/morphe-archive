// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/shared/CssWorkspace.kt
package me.toidicakhia.patches.w3schools.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX

internal object CssWorkspace {
    fun readAllCssChunks(context: ResourcePatchContext): LinkedHashMap<String, String> {
        val cssEntries = context.listApkEntries(CHUNKS_PREFIX)
            .filter { it.endsWith(".css") }
            .sorted()

        val cssByEntry = LinkedHashMap<String, String>(cssEntries.size)
        for (entry in cssEntries) {
            cssByEntry[entry] = context.get(entry).readText()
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
    fun appendToPrimaryStylesheet(context: ResourcePatchContext, marker: String, css: String): String {
        val cssByEntry = readAllCssChunks(context)
        val primaryEntry = findPrimaryStylesheetEntry(cssByEntry)
        val primaryCss = cssByEntry.getValue(primaryEntry)
        if (!primaryCss.contains(marker)) {
            context.get(primaryEntry).writeText(primaryCss + css)
        }
        return primaryEntry
    }
}
