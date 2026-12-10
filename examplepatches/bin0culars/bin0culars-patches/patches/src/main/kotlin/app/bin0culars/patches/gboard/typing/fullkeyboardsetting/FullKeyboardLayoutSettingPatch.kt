package app.bin0culars.patches.gboard.typing.fullkeyboardsetting

import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

@Suppress("unused")
val fullKeyboardOptionPatch =
    patch(
        name = "Full keyboard option",
        description = "Shows Gboard's own option for a full keyboard with Esc, Tab, Ctrl and arrow keys.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)

        execute {
            var stringsUpdated = 0
            resourceXml("res/values/strings.xml").use { strings ->
                strings.root.children.forEach { element ->
                    if (element.tag == "string" && element.text?.trim() == "enable_pk_simulator=false") {
                        element.text = "enable_pk_simulator=true"
                        stringsUpdated++
                    }
                }
            }

            var xmlUpdated = 0
            listDecodableFiles("res/xml/*.xml").forEach { path ->
                resourceXml(path).use { xml ->
                    val root = xml.root
                    if (root.tag != "PreferenceScreen") return@use

                    val queue = ArrayDeque(listOf(root))
                    while (queue.isNotEmpty()) {
                        val element = queue.removeFirst()
                        queue.addAll(element.children)

                        if (
                            element.tag == "extra" &&
                            element.attribute("android:name") == "hide_if_flag_is_false" &&
                            element.attribute("android:value") == "enable_pk_simulator=false"
                        ) {
                            element.setAttribute("android:value", "enable_pk_simulator=true")
                            xmlUpdated++
                        }
                    }
                }
            }

            if (stringsUpdated == 0 || xmlUpdated == 0) {
                throw PatchException("Full keyboard option not found")
            }
        }
    }
