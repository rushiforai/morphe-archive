package app.sledgesune.patches.pixiv.listsort

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.sledgesune.patches.pixiv.shared.installInterceptor
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

private const val EXTENSION = "Lapp/sledgesune/extension/pixiv/listsort"

/**
 * pixiv's API can't sort or search an artist's works or a bookmark list. The extension reads the whole list and
 * answers the app's own request with it rearranged, so nothing obfuscated is touched: only the HTTP client's
 * constructor, and `Pixiv.onCreate` to put a button on those screens.
 */
@Suppress("unused")
val listSortPatch = bytecodePatch(
    name = "Sort and search lists",
    description = "Adds a Sort & search button to profiles, an artist's works and bookmark lists: newest, oldest or " +
        "most bookmarked first, and search by title, tag or artist. Long lists take a moment, because the whole list " +
        "has to be read first. Profiles also show how many public bookmarks someone has.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    extendWith("extensions/pixiv.mpe")

    execute {
        installInterceptor("$EXTENSION/ListSort;")
        mutableClassDefBy("Ljp/pxv/android/Pixiv;").methods.first { it.name == "onCreate" }.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION/ListSortScreens;->watch(Landroid/app/Application;)V",
        )
    }
}
