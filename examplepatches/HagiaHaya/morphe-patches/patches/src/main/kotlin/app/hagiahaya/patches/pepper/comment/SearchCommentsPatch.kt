package app.hagiahaya.patches.pepper.comment

import app.hagiahaya.patches.pepper.api.pepperApiPatch
import app.hagiahaya.patches.pepper.deal.addDealMenuItem
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/CommentSearchPatch;"

private const val SEARCH_ACTIVITY = "app.hagiahaya.extension.pepper.CommentSearchActivity"

private val searchCommentsResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("activity") {
                setAttribute("android:name", SEARCH_ACTIVITY)
                setAttribute("android:exported", "false")
            }
        }
    }
}

@Suppress("unused")
val searchCommentsPatch = patch(
    name = "Search comments",
    description = "Adds \"Search comments\" to the menu of a deal, which loads all its comments and replies, " +
        "and finds the ones with the words entered.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(pepperApiPatch, searchCommentsResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "addMenuItem", "onMenuItemSelected")

        addDealMenuItem(EXTENSION_CLASS)
    }
}
