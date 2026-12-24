package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.walmart.shared.ChecklistViewCreatedFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.TileSetSelectedFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// In-store tools: a strip above the Shop in-store checklist with shopping mode
// switches, a running total, and a Scan a barcode button.
//
// Adapted from Mlkem's Walmart Canada patches, shoppingMode, runningTotal, and
// quickScanner (GPL-3.0):
// https://github.com/Mlkem/Morphe/blob/f12eeb8/patches/src/main/kotlin/app/canada/patches/CanadaPatches.kt
// Changed for Walmart US: the checklist screen is ChecklistFragment, matched by
// name. Its onViewCreated reuses the view's register after the super call, so
// the view is passed to the extension right after that call, as the Canada
// pack does. Rows are updated from ListDetailTileView.setIsItemSelected, which
// sets the row's checkbox. Walmart US already sorts the checklist by aisle, so
// the Canada pack's aisle sorting is not ported.
// ─────────────────────────────────────────────────────────────────────────────

private const val CHECKLIST = "Lsemicoloncolonel/mobilestream/extension/walmart/Checklist;"

@Suppress("unused")
val inStoreToolsPatch: BytecodePatch = bytecodePatch(
    name = "In-store tools",
    description = "Adds tools to the Shop in-store checklist: shopping mode, a running total, and a Scan a barcode button.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val shoppingMode by booleanOption(
        key = "shoppingMode",
        default = true,
        title = "Shopping mode",
        description = "Adds switches to keep the screen on and to hide items you have found, and makes the checkboxes larger. It changes how the list looks, never the list itself.",
    )
    val total by booleanOption(
        key = "total",
        default = true,
        title = "Running total",
        description = "Shows the estimated total before tax, with what is still to find and what you have found. Items without a price are left out.",
    )
    val scan by booleanOption(
        key = "scan",
        default = true,
        title = "Scan a barcode",
        description = "Adds a button that opens Walmart's barcode scanner.",
    )

    execute {
        val calls = buildList {
            if (shoppingMode == true) add("shoppingMode")
            if (total == true) add("total")
            if (scan == true) add("scan")
        }
        if (calls.isEmpty()) return@execute

        ChecklistViewCreatedFingerprint.method.apply {
            val superCall = instructions.indexOfFirst {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_SUPER && ref?.name == "onViewCreated"
            }
            if (superCall < 0) throw PatchException("ChecklistFragment.onViewCreated has no super call")
            addInstructions(
                superCall + 1,
                calls.joinToString("\n") {
                    "invoke-static/range { p1 .. p1 }, $CHECKLIST->$it(Landroid/view/View;)V"
                },
            )
        }

        if (shoppingMode == true) {
            TileSetSelectedFingerprint.method.insertBeforeEachReturn(
                "invoke-static/range { p0 .. p0 }, $CHECKLIST->row(Landroid/view/View;)V",
            )
        }
    }
}
