package app.bin0culars.patches.gboard.typing.swipedownhide

import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

@Suppress("unused")
val swipeDownToHidePatch =
    patch(
        name = "Swipe down on space to hide",
        description = "Swipe down on the space bar to hide the keyboard.",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)

        execute {
            var added = 0

            listDecodableFiles("res/xml/*.xml").forEach { path ->
                resourceXml(path).use { xml ->
                    val root = xml.root
                    if (root.tag != "framework") return@use

                    val queue = ArrayDeque(listOf(root))
                    while (queue.isNotEmpty()) {
                        val element = queue.removeFirst()
                        val children = element.children
                        queue.addAll(children)

                        val hasSpacePress = children.any {
                            it.tag == "action" &&
                                it.attribute("keycode") == "SPACE" &&
                                it.attribute("data") == " " &&
                                it.attribute("type") == "PRESS"
                        }
                        val needsSlide = hasSpacePress && children.none {
                            it.tag == "action" && it.attribute("type") == "SLIDE_DOWN"
                        }
                        if (needsSlide) {
                            element.appendChild("action") {
                                setAttribute("keycode", "HIDE_KEYBOARD")
                                setAttribute("type", "SLIDE_DOWN")
                            }
                            added++
                        }
                    }
                }
            }

            if (added == 0) {
                throw PatchException("Space bar keys not found")
            }
        }
    }
