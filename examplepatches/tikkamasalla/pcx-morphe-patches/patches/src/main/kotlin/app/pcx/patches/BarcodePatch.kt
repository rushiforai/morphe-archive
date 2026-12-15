package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

/** layout widget_toolbar_search: the barcode LDImageButton (id @id/barcode, content description and_searchbar_barcode_acc_label) starts GONE. */
private val searchBarcodeLayoutPatch = resourcePatch(description = "Hides the barcode icon in the search toolbar layout.") {
    compatibleWith(COMPATIBILITY_PCX)
    execute {
        var done = 0
        document("res/layout/widget_toolbar_search.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val e = nodes.item(i) as Element
                if (e.getAttribute("android:id") == "@id/barcode") {
                    e.setAttribute("android:visibility", "gone")
                    done++
                }
            }
        }
        if (done != 1) throw PatchException("expected one @id/barcode in widget_toolbar_search.xml, found $done")
    }
}

@Suppress("unused")
val removeBarcodeFromSearchPatch = bytecodePatch(
    name = "Remove barcode scanning from search",
    description = "Removes the barcode icon in the search bar and the \"Scan Product Barcode\" row under the empty search field.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(searchBarcodeLayoutPatch)

    execute {
        // 1. The toolbar's text-change observer flips the barcode button between VISIBLE (empty field) and GONE:
        //    pin the visibility argument of that setVisibility(int) call to GONE (8).
        val vis = SearchBarcodeVisibilityFingerprint.method
        val visIdx = SearchBarcodeVisibility.find(vis) ?: throw PatchException("barcode setVisibility not found")
        val visCall = vis.instructionList()[visIdx] as FiveRegisterInstruction
        vis.addInstructionsAtLabel(visIdx, "const/16 v${visCall.registerD}, 0x8")

        // 2. The empty-search screen registers its rows with LazyListScope.item { ... }; the first one is the
        //    "Scan Product Barcode" row (search_autocomplete_scan_prompt). Drop the item() call so no empty item or spacing remains.
        // 3. The RESULTS bar draws its own barcode icon in a Compose lambda (rapid.view.b case 18). Make that lambda take
        //    its "skip" branch (the normal composer.skipToGroupEnd path) by forcing the shouldExecute check to false.
        val icon = ResultsBarBarcodeIconFingerprint.method
        val iconIns = icon.instructionList()
        val lit = iconIns.indexOfFirst { (it as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.narrowLiteral == 0x7f1403b5 }
        val branch = (lit downTo 1).firstOrNull { iconIns[it].opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ && iconIns[it - 1].opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT }
            ?: throw PatchException("results-bar icon: shouldExecute branch not found")
        val reg = (iconIns[branch] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        icon.addInstructionsAtLabel(branch, "const/4 v$reg, 0x0")

        // 3b. ...and the IconButton around that icon stays clickable (tap area still opened the camera permission prompt): drop the call.
        val button = ResultsBarBarcodeButtonFingerprint.method
        val buttonIdx = ResultsBarBarcodeButton.find(button) ?: throw PatchException("results-bar barcode IconButton call not found")
        button.replaceInstruction(buttonIdx, "nop")

        val list = SearchScanRowItemFingerprint.method
        val itemIdx = SearchScanRow.find(list) ?: throw PatchException("scan row item() call not found")
        list.replaceInstruction(itemIdx, "nop")
    }
}
