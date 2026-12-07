// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.resources

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import java.util.logging.Logger

/** Плотности, из которых оставляем одну. Порядок — приоритет: сначала xxhdpi. */
private val DENSITY_PRIORITY = listOf("xxhdpi", "xxxhdpi", "xhdpi", "hdpi", "tvdpi", "mdpi", "ldpi")

/**
 * "res/drawable-ldrtl-xxhdpi-v4/a.png" -> ключ ("drawable", "ldrtl-*-v4", "a") и плотность "xxhdpi".
 * Возвращает null для файлов без явной растровой плотности (drawable/, nodpi, anydpi, values ...).
 */
private fun densityKey(path: String): Pair<String, String>? {
    if (!path.startsWith("res/")) return null
    val dir = path.substringAfter("res/").substringBeforeLast('/', "")
    val parts = dir.split('-')
    val type = parts.first()
    if (type != "drawable" && type != "mipmap") return null
    val densityIndex = parts.indexOfFirst { it in DENSITY_PRIORITY }
    if (densityIndex <= 0) return null
    val name = path.substringAfterLast('/').substringBefore('.')
    val qualifiers = parts.toMutableList().apply { set(densityIndex, "*") }.joinToString("-")
    return "$qualifiers/$name" to parts[densityIndex]
}

@Suppress("unused")
val compressGraphicsPatch = patch(
    name = "10 Compress graphics",
    description = "Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi " +
            "и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    // finalize выполняется после всех патчей, поэтому учитывает и файлы из «Replace resources».
    finalize {
        val groups = listDecodableFiles("res/**")
            .mapNotNull { path -> densityKey(path)?.let { (key, density) -> Triple(key, density, path) } }
            .groupBy { it.first }

        var deleted = 0
        groups.values.forEach { variants ->
            if (variants.size < 2) return@forEach
            val keep = DENSITY_PRIORITY.first { density -> variants.any { it.second == density } }
            variants.filter { it.second != keep }.forEach { (_, _, path) ->
                deleteResource(path)
                deleted++
            }
        }
        Logger.getLogger("CompressGraphics").info("Удалено дубликатов графики: $deleted")
    }
}
