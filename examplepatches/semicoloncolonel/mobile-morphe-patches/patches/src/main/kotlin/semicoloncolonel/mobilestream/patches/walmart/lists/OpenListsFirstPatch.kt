package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.walmart.shared.MyItemsViewCreatedFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// Open Lists first.
//
// Adapted from R2bEEaton's walmart-morphe, DefaultListsTabPatch (GPL-3.0):
// https://github.com/R2bEEaton/walmart-morphe/blob/25ea2dd/patches/src/main/kotlin/app/template/patches/walmart/DefaultListsTabPatch.kt
// and Mlkem's Walmart Canada patches, CanadaHooks.selectLists (GPL-3.0):
// https://github.com/Mlkem/Morphe/blob/f12eeb8/extensions/canada/src/main/java/app/canada/walmart/CanadaHooks.java
// At the end of MyItemsFragment.onViewCreated, the extension selects the Lists
// tab once the tabs exist, and only while the Reorder page is still showing.
// ─────────────────────────────────────────────────────────────────────────────

// Part of shoppingListToolsPatch: runs only when its "listsFirst" option is on.
internal val openListsFirstPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(shoppingListToolsPatch, "listsFirst")) return@execute
        MyItemsViewCreatedFingerprint.method.insertBeforeEachReturn(
            "invoke-static/range { p1 .. p1 }, $LIST_ROWS->selectListsTab(Landroid/view/View;)V",
        )
    }
}
