package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.walmart.shared.ListRowBindFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// Stock status and Sale end dates on list rows.
//
// Adapted from Mlkem's Walmart Canada patches, CanadaHooks.stock and
// ChecklistTools.bindExpiry (GPL-3.0):
// https://github.com/Mlkem/Morphe/tree/f12eeb8/extensions/canada/src/main/java/app/canada/walmart
// At each return of the list row binder, the extension adds the item's
// availability status under its name and makes the sale end message larger.
// Both read only what Walmart already sent for the row.
// ─────────────────────────────────────────────────────────────────────────────

// Part of shoppingListToolsPatch: runs only when its "stock" or "saleEnds" option is on.
internal val listRowDetailsPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val stock = isOptionOn(shoppingListToolsPatch, "stock")
        val saleEnds = isOptionOn(shoppingListToolsPatch, "saleEnds")
        if (!stock && !saleEnds) return@execute
        val calls = buildList {
            if (stock) add("invoke-static/range { p0 .. p1 }, $LIST_ROWS->stock(Ljava/lang/Object;Ljava/lang/Object;)V")
            if (saleEnds) add("invoke-static/range { p0 .. p0 }, $LIST_ROWS->saleEnds(Ljava/lang/Object;)V")
        }
        ListRowBindFingerprint.method.insertBeforeEachReturn(calls.joinToString("\n"))
    }
}
