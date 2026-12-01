/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.windy.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile

/** One replacement in the JS bundle: the only match of [pattern] becomes [replacement] of that match. */
internal class JsPatch(val label: String, pattern: String, val replacement: (MatchResult) -> String) {
    val regex = Regex(pattern)
}

/**
 * Applies [patches] to the JS bundle, assets/public/v/<version>/mobile.js. The minifier renames every identifier in
 * each release, so each pattern matches the strings and the syntax around them, and must match exactly once.
 */
internal fun patchBundle(patches: List<JsPatch>) {
    // The directory name is versioned and changes each release, so never hardcode it.
    val bundleFile = resourceFile("assets/public/v")
        .listFiles()
        .orEmpty()
        .asSequence()
        .filter { it.isDirectory }
        .map { it.resolve("mobile.js") }
        .firstOrNull { it.exists() }
        ?: throw PatchException(
            "Windy: mobile.js not found under assets/public/v/<version>/mobile.js. " +
                "The versioned directory structure may have changed.",
        )

    var bundle = bundleFile.readText()
    for (patch in patches) {
        val match = patch.regex.findAll(bundle).singleOrNull() ?: throw PatchException(
            "Windy: '${patch.label}' does not match exactly once in ${bundleFile.name}. " +
                "The JS bundle may have changed, update the pattern.",
        )
        bundle = bundle.replaceRange(match.range, patch.replacement(match))
    }
    bundleFile.writeText(bundle)
}
