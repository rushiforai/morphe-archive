package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringsOption
import app.sjshb57.patches.shared.compat.AppCompatibilities

private val localePattern = Regex(
    """^values-(?:mcc\d+-)?(?:mnc\d+-)?(b\+[a-z]{2,3}(?:\+[A-Za-z0-9]{2,8})*|[a-z]{2,3}(?:-r[A-Z]{2})?)(?:-|$)"""
)

@Suppress("unused")
val removeLanguagesPatch = patch(
    name = "Remove Unused Languages",
    description = "Removes translations except the selected languages, keeping default resources.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC, AppCompatibilities.WEIBO_INTL, AppCompatibilities.NEAT_READER, AppCompatibilities.BATTERY_GURU, AppCompatibilities.VOMIC, AppCompatibilities.PIXEL_STUDIO, AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Cleanup")

    val keptLocales = stringsOption(
        key = "keptLocales",
        default = listOf(
            "zh", "zh-rCN", "zh-rTW",
            "b+zh", "b+zh+CN", "b+zh+TW",
            "b+zh+Hans", "b+zh+Hans+CN", "b+zh+Hans+TW",
            "b+zh+Hant", "b+zh+Hant+CN", "b+zh+Hant+TW",
        ),
        title = "Languages to keep",
        description = "Android language qualifiers to keep, e.g. zh-rCN, en-rUS, ja or b+zh+Hans. Default resources are always kept.",
        required = true,
        validator = { locales ->
            locales != null && locales.all { locale ->
                locale != "car" && localePattern.find("values-$locale")?.groupValues?.get(1) == locale
            }
        },
    )

    finalize {
        val locales = keptLocales.value!!.toSet()
        listDecodableFiles("res/values*").forEach { path ->
            val directory = path.substringAfter('/').substringBefore('/')
            val locale = localePattern.find(directory)?.groupValues?.get(1) ?: return@forEach
            // car 是车载界面限定符，不是语言
            if (locale != "car" && locale !in locales) deleteResource(path)
        }
    }
}
