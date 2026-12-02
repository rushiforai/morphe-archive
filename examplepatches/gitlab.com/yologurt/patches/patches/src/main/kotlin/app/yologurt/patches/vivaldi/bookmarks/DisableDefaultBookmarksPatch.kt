package app.yologurt.patches.vivaldi.bookmarks

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.patch
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI

/**
 * Vivaldi creates its default bookmarks and Speed Dials from assets/default-bookmarks/<locale>.json,
 * and updates them from the same files when the app updates.
 *
 * Each file is replaced with an empty list. The native reader only accepts an object, so it treats
 * the definition as invalid ("default bookmarks cannot be updated as their definition is not valid")
 * and stops: nothing is created on a new install, and existing bookmarks are not changed or deleted
 * on updates. An empty object would instead be read as "no bookmarks", which could remove them.
 */
@Suppress("unused")
val disableDefaultBookmarksPatch = patch(
    name = "Disable default bookmarks",
    description = "Blocks the bookmark and speed dial spam entries Vivaldi adds on first install. Bookmarks you already have are not changed or deleted on updates.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    execute {
        val files = listDecodableFiles("assets/default-bookmarks/*.json")
        if (files.isEmpty()) throw PatchException("Could not find the default bookmarks")

        files.forEach { path -> resourceFile(path).writeText("[]\n") }
    }
}
