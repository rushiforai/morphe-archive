// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.resources

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

/** Файлы из Resources.zip лежат в patches/src/main/resources/plus-resources. */
private const val RESOURCES_ROOT = "plus-resources"

/** "res/drawable-xxhdpi/icon.png" -> ("drawable", "xxhdpi", "icon") */
private data class ResPath(val type: String, val qualifiers: String, val name: String)

private fun parseResPath(path: String): ResPath? {
    if (!path.startsWith("res/")) return null
    val dir = path.substringAfter("res/").substringBeforeLast('/', "")
    if (dir.isEmpty()) return null
    val type = dir.substringBefore('-')
    val qualifiers = if (dir.contains('-')) dir.substringAfter('-') else ""
    val name = path.substringAfterLast('/').substringBefore('.')
    return ResPath(type, qualifiers, name)
}

@Suppress("unused")
val replaceResourcesPatch = patch(
    name = "10 Replace resources",
    description = "Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, " +
            "colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        val classLoader = object {}.javaClass.classLoader
        fun open(path: String) = classLoader.getResourceAsStream("$RESOURCES_ROOT/$path")
            ?: throw PatchException("В патче нет ресурса $path")

        val files = open("files.txt").bufferedReader().readLines().map(String::trim).filter(String::isNotEmpty)
        val supplied = files.toSet()

        // Ресурсы, которые заменяем: (тип, имя).
        val replaced = files.mapNotNull(::parseResPath)
            .filter { it.type == "drawable" || it.type == "mipmap" }
            .map { it.type to it.name }
            .toSet()

        // Удаляем остальные варианты этих ресурсов, которых нет в Resources.zip.
        // Иначе, например, зелёные icon_background_sa.png в mdpi/hdpi/xhdpi/xxxhdpi
        // перекрывают голубой фон из архива (в архиве есть только xxhdpi и XML).
        // Адаптивные иконки mipmap-anydpi-v26 оставляем: они ссылаются на заменённые
        // фон и передний план.
        listDecodableFiles("res/**").forEach { path ->
            if (path in supplied) return@forEach
            val res = parseResPath(path) ?: return@forEach
            if ((res.type to res.name) !in replaced) return@forEach
            if (res.type == "mipmap" && res.qualifiers.contains("anydpi")) return@forEach
            deleteResource(path)
        }

        files.forEach { path ->
            val target = resourceFile(path, copy = false)
            target.parentFile?.mkdirs()
            open(path).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}
