package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private const val APPEND_ADD_TO_FOLDER_SIG =
    "Lapp/morphe/extension/lawnchair/AddToFolderHelper;->maybeAppendShortcut(Landroid/app/Activity;Lcom/android/launcher3/model/data/ItemInfo;Landroid/view/View;Ljava/util/List;)Ljava/util/List;"

/**
 * Adds an "Add to folder" shortcut when long-pressing an app in Lawnchair 16's app drawer.
 * Tapping it opens a multi-select dialog of existing drawer folders (pre-checking folders
 * that already contain the app) with a "New folder" button to create one inline.
 */
@Suppress("unused")
val lawnchairAddAppToDrawerFolderPatch = patch(
    name = "Add app drawer apps to folder",
    description = "Adds an 'Add to folder' option when long-pressing an app in the Lawnchair 16 app drawer, with multi-select folder management and inline 'New folder' creation.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    extendWith("extensions/lawnchair.mpe")

    execute {
        ensureLawnchairRoomBridge()
        hookPopupShowForIconShortcut(APPEND_ADD_TO_FOLDER_SIG)
    }
}
