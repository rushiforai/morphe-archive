package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.walmart.shared.TileSetUnitPriceFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// Larger unit prices on list rows.
//
// Adapted from Mlkem's Walmart Canada patches, unitPrices and
// ListEnhancements.unitPrice (GPL-3.0):
// https://github.com/Mlkem/Morphe/blob/f12eeb8/patches/src/main/kotlin/app/canada/patches/CanadaPatches.kt
// ListDetailTileView.setListDetailPerEachPrice sets the unit price text and
// hides the view when it is empty. At each return, the extension makes the
// text larger and bold.
// ─────────────────────────────────────────────────────────────────────────────

// Part of shoppingListToolsPatch: runs only when its "unitPrices" option is on.
internal val unitPricesPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(shoppingListToolsPatch, "unitPrices")) return@execute
        TileSetUnitPriceFingerprint.method.insertBeforeEachReturn(
            "invoke-static/range { p0 .. p0 }, $LIST_ROWS->unitPrice(Landroid/view/View;)V",
        )
    }
}
