// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches

import java.io.File
import kotlin.test.Test

/**
 * Writes the built bundle's user-visible facts for `scripts/catalog/parity.py`, which checks them against
 * `catalog/<app>.toml`. Unnamed patches are dependencies users never see, so they are left out.
 */
class CatalogExportTest {
    @Test
    fun `export the bundle's patches for the catalog check`() {
        val patches =
            Bundle.patches.filter { it.name != null }.sortedBy { it.name }.map { patch ->
                mapOf(
                    "name" to patch.name,
                    "description" to patch.description,
                    "default" to patch.default,
                    "compatibility" to
                        patch.compatibility.orEmpty().map { app ->
                            mapOf("package" to app.packageName, "app" to app.name, "versions" to app.targets.map { it.version })
                        },
                    "options" to
                        patch.options.values.map { option ->
                            mapOf(
                                "key" to option.key,
                                "title" to option.title,
                                "description" to option.description,
                                "type" to option.type.toString(),
                                "default" to option.default,
                                "required" to option.required,
                            )
                        },
                )
            }
        File(System.getProperty("catalog.export")).apply { parentFile.mkdirs() }.writeText(json(mapOf("patches" to patches)) + "\n")
    }

    private fun json(value: Any?): String = when (value) {
        null -> "null"
        is Boolean, is Int, is Long -> value.toString()
        is String -> "\"" + value.flatMap { char -> escape(char).toList() }.joinToString("") + "\""
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") { (key, item) -> json(key.toString()) + ":" + json(item) }
        is Iterable<*> -> value.joinToString(",", "[", "]") { json(it) }
        else -> json(value.toString())
    }

    private fun escape(char: Char): String = when (char) {
        '"' -> "\\\""
        '\\' -> "\\\\"
        '\n' -> "\\n"
        '\r' -> "\\r"
        '\t' -> "\\t"
        else -> if (char < ' ') "\\u%04x".format(char.code) else char.toString()
    }
}
