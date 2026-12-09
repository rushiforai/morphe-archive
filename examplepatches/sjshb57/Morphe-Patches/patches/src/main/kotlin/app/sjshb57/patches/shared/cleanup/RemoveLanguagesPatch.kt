package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private val localePattern = Regex(
    """^values-(?:mcc\d+-)?(?:mnc\d+-)?(b\+[a-z]{2,3}(?:\+[A-Za-z0-9]{2,8})*|[a-z]{2,3}(?:-r[A-Z]{2})?)(?:-|$)"""
)

private val keptLocales = setOf("zh", "zh-rCN", "zh-rTW", "b+zh", "b+zh+CN", "b+zh+TW")

@Suppress("unused")
val removeLanguagesPatch = patch(
    name = "Remove Unused Languages",
    description = "Keeps default resources and Chinese (zh, zh-CN, zh-TW) values, removing other translations.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC, AppCompatibilities.WEIBO_INTL, AppCompatibilities.NEAT_READER)
    category("Cleanup")

    finalize {
        listDecodableFiles("res/values*").forEach { path ->
            val directory = path.substringAfter('/').substringBefore('/')
            val locale = localePattern.find(directory)?.groupValues?.get(1) ?: return@forEach
            // car 是车载界面限定符，不是语言
            if (locale != "car" && locale !in keptLocales) deleteResource(path)
        }
    }
}
