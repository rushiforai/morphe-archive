package app.hagiahaya.patches.pepper.deal

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.findFreeRegister

/**
 * Adds an item to the menu of the screen of a deal.
 *
 * @param extensionClass Class of the extension with `addMenuItem(Activity, Menu)`,
 * and `onMenuItemSelected(Activity, MenuItem)`, which returns if it handled the item.
 */
internal fun addDealMenuItem(extensionClass: String) {
    DealThreadOnCreateOptionsMenuFingerprint.method.addInstruction(
        0,
        "invoke-static/range { p0 .. p1 }, $extensionClass->addMenuItem(Landroid/app/Activity;Landroid/view/Menu;)V"
    )

    DealThreadOnOptionsItemSelectedFingerprint.method.let {
        val register = it.findFreeRegister(0)
        it.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, $extensionClass->onMenuItemSelected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                move-result v$register
                if-eqz v$register, :not_handled
                return v$register
                :not_handled
                nop
            """
        )
    }
}
