package app.template.patches.organicmaps

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val APP_NAMESPACE = "http://schemas.android.com/apk/res-auto"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * Removes Help and packs Search, Bookmarks, and Menu into a centered group.
 *
 * The three remaining buttons form a packed horizontal ConstraintLayout chain,
 * constrained to both sides of the parent. End margins on Search and Bookmarks
 * add consistent gaps while the packed chain keeps the group centered.
 */
val organicMapsHideHelpButtonPatch = resourcePatch(
    name = "Hide Organic Maps help button",
    description = "Hides Help and centers Search, Bookmarks, and Menu with even spacing. Back up Organic Maps data before patching or reinstalling.",
) {
    compatibleWith(organicMapsCompatibility)

    execute {
        val layouts = listDecodableFiles("res/layout*/map_buttons_bottom.xml")
        check(layouts.isNotEmpty()) {
            "Could not find an Organic Maps bottom toolbar layout."
        }

        var patchedLayouts = 0

        layouts.forEach { path ->
            document(path).use { layout ->
                val includes = layout.getElementsByTagName("include")
                val elements = (0 until includes.length)
                    .mapNotNull { includes.item(it) as? Element }

                val help = elements.firstOrNull {
                    it.getAttribute("layout") == "@layout/map_buttons_help"
                } ?: return@use

                val search = elements.firstOrNull {
                    it.getAttribute("layout") == "@layout/map_buttons_search_square"
                }
                val bookmarks = elements.firstOrNull {
                    it.getAttribute("layout") == "@layout/map_buttons_bookmarks_square"
                }
                val menu = elements.firstOrNull {
                    it.getAttribute("layout") == "@layout/map_buttons_menu"
                }

                check(search != null && bookmarks != null && menu != null) {
                    "Found the Help button in $path, but the Search/Bookmarks/Menu chain is incomplete."
                }

                help.parentNode.removeChild(help)

                search.setAttributeNS(
                    APP_NAMESPACE,
                    "app:layout_constraintStart_toStartOf",
                    "parent",
                )
                search.removeAttributeNS(
                    APP_NAMESPACE,
                    "layout_constraintStart_toEndOf",
                )
                search.setAttributeNS(
                    APP_NAMESPACE,
                    "app:layout_constraintHorizontal_chainStyle",
                    "packed",
                )

                menu.setAttributeNS(
                    APP_NAMESPACE,
                    "app:layout_constraintStart_toEndOf",
                    "@+id/btn_bookmarks",
                )

                listOf(search, bookmarks).forEach { button ->
                    button.setAttributeNS(
                        ANDROID_NAMESPACE,
                        "android:layout_marginEnd",
                        "8dp",
                    )
                }

                patchedLayouts++
            }
        }

        check(patchedLayouts > 0) {
            "Could not find an Organic Maps Help button and complete toolbar chain in any bottom toolbar layout."
        }
    }
}
