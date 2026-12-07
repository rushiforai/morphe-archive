package io.github.sabopura.violatv.tools

import app.morphe.patcher.patch.bytecodePatch
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.violaTvPatch
import java.io.File

/**
 * Only in gates T2 (gates/targets.py; it never ships): once every patch ran, writes the targets each feature looked for
 * (Ledger.targetsFound) as `{"<feature>":["<target>",…],…}` to the file VIOLATV_TARGETS_OUT names. It changes nothing
 * in the app.
 */
@Suppress("unused")
val targetsRecordPatch = bytecodePatch(name = "ViolaTV gates: write the targets each feature finds", default = false) {
    dependsOn(violaTvPatch)

    finalize {
        val out = System.getenv("VIOLATV_TARGETS_OUT") ?: return@finalize
        File(out).apply { parentFile?.mkdirs() }.writeText(targetsJson(Ledger.targetsFound) + "\n")
    }
}

internal fun targetsJson(found: Map<String, Set<String>>): String =
    found.entries.sortedBy { it.key }.joinToString(",\n", "{\n", "\n}") { (feature, targets) ->
        "  \"$feature\": " + targets.sorted().joinToString(", ", "[", "]") { "\"$it\"" }
    }
