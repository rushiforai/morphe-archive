// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/shared/CssWorkspace.kt
package me.toidicakhia.patches.w3schools.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import java.util.WeakHashMap
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX

internal object CssWorkspace {
    private val cacheLock = Any()
    private val primaryEntryCache = WeakHashMap<ResourcePatchContext, String>()

    internal const val AKIRA_UI_MARKER = ".akira-sr-only{"
    internal const val AKIRA_UI_CSS =
        ".akira-sr-only{position:absolute;inline-size:1px;block-size:1px;overflow:hidden;clip-path:inset(50%);white-space:nowrap;border:0;margin:-1px;padding:0}" +
            ".akira-target{min-block-size:24px;min-inline-size:24px;display:inline-flex;align-items:center;justify-content:center}" +
            "@media (pointer:coarse){.akira-target{min-block-size:2rem;min-inline-size:2rem}}" +
            ".akira-btn-sm{min-block-size:2.25rem;padding-block:.5rem}" +
            ".akira-btn-md{min-block-size:2.5rem;padding-block:.5rem}" +
            ".akira-btn-lg{min-block-size:2.75rem;padding-block:.625rem}" +
            ".akira-input-min{min-block-size:2.5rem}" +
            ".akira-resize-y{resize:vertical}" +
            ".akira-focus:focus-visible{outline:2px solid var(--base-text-primary,currentColor);outline-offset:2px}" +
            "@media (forced-colors:active){.akira-focus[aria-pressed=\"true\"]{background:Highlight;color:HighlightText;border-color:Highlight;forced-color-adjust:none}.akira-focus:focus-visible{outline:2px solid Highlight}}" +
            ".akira-sublist{margin-inline-start:.25rem;border-inline-start:2px solid var(--profile-settings-option-border);padding-inline-start:.75rem}" +
            ".akira-helper{line-height:1.4;overflow-wrap:anywhere}" +
            ".akira-px-lbl{font-size:0.625rem;line-height:1.2}"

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

    private fun resolvePrimaryStylesheetEntry(context: ResourcePatchContext): Pair<String, String> {
        val cachedEntry = synchronized(cacheLock) { primaryEntryCache[context] }
        if (cachedEntry != null) {
            return cachedEntry to context.get(cachedEntry).readText()
        }
        val cssByEntry = readAllCssChunks(context)
        val primaryEntry = findPrimaryStylesheetEntry(cssByEntry)
        synchronized(cacheLock) {
            primaryEntryCache[context] = primaryEntry
        }
        return primaryEntry to cssByEntry.getValue(primaryEntry)
    }

    /**
     * Appends [css] to W3Schools' primary theme stylesheet idempotently (skipped if [marker] is
     * already present). Returns the entry path of the modified stylesheet.
     */
    fun appendToPrimaryStylesheet(context: ResourcePatchContext, marker: String, css: String): String {
        val (primaryEntry, primaryCss) = resolvePrimaryStylesheetEntry(context)
        if (!primaryCss.contains(marker)) {
            context.get(primaryEntry).writeText(primaryCss + css)
        }
        return primaryEntry
    }

    /**
     * Ensures shared `.akira-*` utility classes exist in W3Schools' primary theme stylesheet so
     * injected JSX components do not depend on Tailwind classes that may have been purged.
     */
    fun ensureAkiraUiStyles(context: ResourcePatchContext): String =
        appendToPrimaryStylesheet(context, AKIRA_UI_MARKER, AKIRA_UI_CSS)
}
