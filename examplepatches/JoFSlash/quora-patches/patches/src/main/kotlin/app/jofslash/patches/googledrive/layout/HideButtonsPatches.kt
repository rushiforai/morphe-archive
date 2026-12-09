package app.jofslash.patches.googledrive.layout

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.jofslash.patches.googledrive.shared.elements
import app.jofslash.patches.googledrive.shared.hideViews
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val hideGetMoreStoragePatch = resourcePatch(
    name = "Hide Get more storage",
    description = "Hides the Get more storage button in the side menu. How much space is used stays.",
    default = true
) {
    category("Layout")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    execute {
        document("res/layout/storage_menu_card.xml").use {
            it.hideViews("buy_storage_text_button", "buy_storage_button")
        }
    }
}

@Suppress("unused")
val hideScanButtonPatch = resourcePatch(
    name = "Hide scan button",
    description = "Hides the camera button above the + button. Scanning stays in the + menu.",
    default = false
) {
    category("Layout")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    execute {
        listOf("layout", "layout-land").forEach { folder ->
            document("res/$folder/navigation_with_scan_fab.xml").use {
                it.hideViews("scanner_fab", "extended_scanner_fab")
            }
        }
    }
}

@Suppress("unused")
val hideTabsPatch = resourcePatch(
    name = "Hide tabs",
    description = "Hides the Home and Starred tabs in the bottom bar. Which tabs are hidden can be changed in the " +
            "patch's options; Files always stays.",
    default = false
) {
    category("Layout")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    val home by booleanOption(key = "home", default = true, title = "Hide Home", required = true)
    val starred by booleanOption(key = "starred", default = true, title = "Hide Starred", required = true)
    val shared by booleanOption(key = "shared", default = false, title = "Hide Shared", required = true)

    execute {
        document("res/menu/menu_navigation.xml").use { document ->
            mapOf("home" to home, "starred" to starred, "shared" to shared).forEach { (tab, hide) ->
                if (hide != true) return@forEach
                val item = document.elements().singleOrNull {
                    it.getAttribute("android:id").endsWith("/menu_navigation_$tab")
                } ?: throw PatchException("Couldn't find the $tab tab")
                item.setAttribute("android:visible", "false")
            }
        }
    }
}
