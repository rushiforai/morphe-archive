package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.walmart.shared.TileSetActionButtonFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// Find item on linked items.
//
// Adapted from R2bEEaton's walmart-morphe, FindItemButtonPatch and
// WalmartFindItemButton (GPL-3.0):
// https://github.com/R2bEEaton/walmart-morphe/blob/25ea2dd/extensions/extension/src/main/java/app/template/extension/extension/WalmartFindItemButton.java
// ListDetailTileView.setActionButton shows Find item only on items that are
// not linked to a product. At each of its returns, the extension shows it on
// linked items too, under the item's action button, and sends FIND_ITEM to the
// tile's own callback when tapped. Changed: the minified ConstraintLayout
// fields are learned from the tile's layout file at run time.
// ─────────────────────────────────────────────────────────────────────────────

// Part of shoppingListToolsPatch: runs only when its "findItem" option is on.
internal val findItemPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(shoppingListToolsPatch, "findItem")) return@execute
        TileSetActionButtonFingerprint.method.insertBeforeEachReturn(
            "invoke-static/range { p0 .. p0 }, $LIST_ROWS->findItem(Landroid/view/View;)V",
        )
    }
}
