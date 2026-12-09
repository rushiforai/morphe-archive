package app.sjshb57.patches.weibo.misc

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val renameAppPatch = patch(
    name = "Rename App",
    description = "Replaces Weibo Lite branding in string resources with Weibo.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Misc")

    execute {
        listDecodableFiles("res/values*/strings.xml").forEach { path ->
            resourceXml(path).use { strings ->
                strings.root.children("string").forEach { string ->
                    val original = string.text
                    val renamed = original
                        .replace("微博轻享版", "微博")
                        .replace("微博輕享版", "微博")
                        .replace("WeiboIntl", "Weibo")
                        .replace("Weibo.intl", "Weibo")
                    if (renamed != original) {
                        check(string.children.isEmpty()) { "Unexpected styled string: ${string.attribute("name")}" }
                        string.text = renamed
                    }
                }
            }
        }
    }
}
