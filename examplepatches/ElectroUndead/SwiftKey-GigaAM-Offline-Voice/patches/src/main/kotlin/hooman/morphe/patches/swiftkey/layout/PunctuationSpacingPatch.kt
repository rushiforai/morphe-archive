package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

private val punctuationSpacingResourcesPatch = resourcePatch(
    description = "Исправляет пробелы вокруг тире (— и –) и дефиса (-) в res/raw/punctuation_default.json.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val file = get("res/raw/punctuation_default.json")
        if (!file.isFile) return@execute
        val fixed = PunctuationSpacingRules.fixJson(file.readText(Charsets.UTF_8))
        file.writeText(fixed, Charsets.UTF_8)
    }
}

@Suppress("unused")
val punctuationSpacingPatch = bytecodePatch(
    name = "Исправление пробелов тире и дефиса",
    description = "Исправляет авторасстановку пробелов в SwiftKey: тире (— и –) окружается пробелами с обеих сторон без двойного пробела, а дефис (-) приклеивается к словам без лишних пробелов (удаляя автопробел после слова).",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(punctuationSpacingResourcesPatch)
    execute {}
}

internal object PunctuationSpacingRules {
    private val HYPHEN_BLOCK_REGEX = Regex(
        """\{\s*"CharRule"\s*:\s*\{\s*"id"\s*:\s*\[\s*"-"\s*\]\s*,\s*"actions"\s*:\s*\[\s*\]\s*,\s*"contextRules"\s*:\s*\[\s*\{\s*"ContextRule"\s*:\s*\{\s*"id"\s*:\s*\[\s*" \$"\s*\]\s*,\s*"actions"\s*:\s*\[\s*"INS_FOCUS"\s*,\s*"INS_LANG_SPECIFIC_SPACE"\s*\]\s*\}\s*\}\s*\]\s*\}\s*\}""",
    )

    private val EMDASH_ONLY_REGEX = Regex(
        """("id"\s*:\s*\[\s*)"—"(?!\s*,\s*"–")""",
    )

    private val SPACING_RULES_ANCHOR = """"spacingRules": ["""

    fun fixJson(raw: String): String {
        var text = raw

        // 1. Stock punctuation_default.json: replace hyphen "-" rule (which inserted a trailing space
        // after " -") with BACKSPACE + INS_FOCUS so hyphens glue to adjacent words ("как-то").
        val hyphenFixed = """{
                    "CharRule": {
                        "id": [
                            "-"
                        ],
                        "actions": [
                            "BACKSPACE",
                            "INS_FOCUS"
                        ]
                    }
                }"""
        text = HYPHEN_BLOCK_REGEX.replace(text, hyphenFixed)

        // 2. Ensure both em dash (—) and en dash (–) are surrounded by spaces (without doubling
        // when a space is already before the cursor).
        if (text.contains(""""—"""")) {
            text = EMDASH_ONLY_REGEX.replace(text, "$1\"—\", \"–\"")
        } else {
            val dashBlock = """                {
                    "CharRule": {
                        "id": [
                            "—",
                            "–"
                        ],
                        "actions": [
                            "INS_PREDICTION",
                            "INS_LANG_SPECIFIC_SPACE",
                            "INS_FOCUS",
                            "INS_LANG_SPECIFIC_SPACE"
                        ],
                        "contextRules": [
                            {
                                "ContextRule": {
                                    "id": [
                                        " $"
                                    ],
                                    "actions": [
                                        "INS_FOCUS",
                                        "INS_LANG_SPECIFIC_SPACE"
                                    ]
                                }
                            }
                        ]
                    }
                },
"""
            val charRulesIdx = text.indexOf(""""charRules": [""")
            if (charRulesIdx >= 0) {
                val insertPos = text.indexOf('[', charRulesIdx) + 1
                text = text.substring(0, insertPos) + "\n" + dashBlock + text.substring(insertPos)
            }
        }

        // 3. Ensure spacingRules also know about em dash and en dash having spaces on both sides.
        val spIdx = text.indexOf(SPACING_RULES_ANCHOR)
        if (spIdx >= 0 && !text.contains(""""term2":"—"""")) {
            val insertPos = spIdx + SPACING_RULES_ANCHOR.length
            val dashSpacing = "\n        {\"term1\":\"\",\"term2\":\"—\",\"space\":\" \"}, {\"term1\":\"—\",\"term2\":\"\",\"space\":\" \"},\n" +
                "        {\"term1\":\"\",\"term2\":\"–\",\"space\":\" \"}, {\"term1\":\"–\",\"term2\":\"\",\"space\":\" \"},"
            text = text.substring(0, insertPos) + dashSpacing + text.substring(insertPos)
        }

        return text
    }
}
