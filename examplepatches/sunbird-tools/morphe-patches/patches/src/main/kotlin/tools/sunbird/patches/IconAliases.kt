package tools.sunbird.patches

/** Where Discord keeps the drawable alias table the loader reads icon names from. */
const val ICON_ALIASES_PATH = "assets/phoenix_fat_client_aliases.txt"

/** Older Sunbird icon names that Discord's redesigned drawable set dropped, and their fallbacks. */
private val FALLBACKS = listOf(
    "angle_brackets" to "embed",
    "emoji_smiling_face_with_smiling_eyes" to "emoji_slightly_smiling_face",
    "image_file_up" to "file_up",
    "image_spoiler" to "spoiler",
    "panel_closed" to "channel_list",
    "panel_open" to "window_top",
    "paper_lock" to "lock",
    "puzzle_piece_minus" to "circle_minus",
    "puzzle_piece_plus" to "puzzle_piece",
    "puzzle_piece_retry" to "retry",
    "x_small" to "x_small_bold",
)

/**
 * Adds an alias for every dropped icon name that has a present fallback, pointing at the fallback's
 * backing drawable. Android resolves one alias level, so the alias names the drawable directly, not
 * another alias. Returns null when nothing was added.
 */
fun restoreIconAliases(source: String): String? {
    val aliases = source.lineSequence()
        .mapNotNull { line ->
            line.removePrefix("drawable ic_mana_").takeIf { it != line }
                ?.split(' ', limit = 2)
                ?.takeIf { it.size == 2 }
                ?.let { it[0] to it[1] }
        }
        .toMap()

    val additions = FALLBACKS.mapNotNull { (name, fallback) ->
        if (name !in aliases) aliases[fallback]?.let { target -> "drawable ic_mana_$name $target" } else null
    }
    if (additions.isEmpty()) return null

    return source.trimEnd() + "\n" + additions.joinToString("\n")
}
