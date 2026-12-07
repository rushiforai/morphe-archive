package app.zen.patches

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import java.util.logging.Logger

/** Растровые плотности экрана, dpi. nodpi / anydpi сюда не входят и никогда не удаляются. */
private val DENSITIES = mapOf(
    "ldpi" to 120, "mdpi" to 160, "tvdpi" to 213, "hdpi" to 240,
    "xhdpi" to 320, "xxhdpi" to 480, "xxxhdpi" to 640,
)
private const val KEEP_DENSITY = "xxhdpi"
private val NUMERIC_DPI = Regex("""\d+dpi""")

private fun densityOf(qualifier: String): Int? =
    DENSITIES[qualifier] ?: qualifier.takeIf { NUMERIC_DPI.matches(it) }?.removeSuffix("dpi")?.toIntOrNull()

@Suppress("unused")
val drawableCleanPatch = patch(
    name = "Draeable clean",
    description = "Удаляет дубликаты графики разных плотностей (ldpi…xxxhdpi) в drawable и mipmap, " +
        "оставляя xxhdpi. Если варианта xxhdpi нет — остаётся самый чёткий из имеющихся. " +
        "Векторная графика и ресурсы без плотности не затрагиваются.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        data class Variant(val path: String, val density: Int, val qualifier: String)

        // Группа = тип + все квалификаторы, кроме плотности (night, ldrtl, v4 …) + имя ресурса.
        val groups = HashMap<String, MutableList<Variant>>()
        (listDecodableFiles("res/drawable*") + listDecodableFiles("res/mipmap*")).forEach { path ->
            val parts = path.split('/')
            if (parts.size != 3) return@forEach
            val qualifiers = parts[1].split('-')
            val densityQualifier = qualifiers.drop(1).firstOrNull { densityOf(it) != null } ?: return@forEach
            val key = (qualifiers - densityQualifier).joinToString("-") + "/" + parts[2].substringBefore('.')
            groups.getOrPut(key) { mutableListOf() } += Variant(path, densityOf(densityQualifier)!!, densityQualifier)
        }

        var deleted = 0
        groups.values.filter { it.size > 1 }.forEach { variants ->
            val keep = variants.firstOrNull { it.qualifier == KEEP_DENSITY } ?: variants.maxBy { it.density }
            variants.filter { it !== keep }.forEach {
                deleteResource(it.path)
                deleted++
            }
        }
        Logger.getLogger("ZenDrawableClean").info("Draeable clean: removed $deleted duplicate density files")
    }
}
