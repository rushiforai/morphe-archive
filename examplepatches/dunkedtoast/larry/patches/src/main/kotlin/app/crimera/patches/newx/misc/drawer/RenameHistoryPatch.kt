package app.crimera.patches.newx.misc.drawer

import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull

private const val TITLE = "Likes and Bookmarks"

/** The drawer row and the title of the screen it opens. */
private val HISTORY_TITLES = listOf("drawer_history_title", "history_title")

/** The name is English, so other languages keep their own translation. */
private val ENGLISH_VALUES = listOf("values", "values-en-rGB")

@Suppress("unused")
val renameHistoryPatch =
    patch(
        name = "NewX: Rename History",
        description = "Calls the History page \"$TITLE\".",
    ) {
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        execute {
            ENGLISH_VALUES.forEach { directory ->
                val strings = resourceXmlOrNull("res/$directory/strings.xml")
                if (strings == null) {
                    if (directory == "values") throw PatchException("NewX has no default strings")
                    return@forEach
                }
                strings.use { xml ->
                    HISTORY_TITLES.forEach { name ->
                        val title = xml.resourceOrNull(name)
                        if (title != null) {
                            title.text = TITLE
                        } else if (directory == "values") {
                            throw PatchException("NewX has no string $name")
                        }
                    }
                }
            }
        }
    }
