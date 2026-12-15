package app.template.patches.truecaller.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.template.patches.truecaller.layout.BOTTOM_BAR_VIEW
import com.android.tools.smali.dexlib2.Opcode

private const val TRUECALLER_INIT = "Lcom/truecaller/ui/TruecallerInit;"

// TruecallerInit.onCreate (kept class and method): it inflates the main screen binding, calls
// setContentView(View) with its root, then stores the bottom bar builder (the class of
// BottomBarTabsFingerprint, sr6 in 26.48.7) in the BottomBarView (kept type, R8-named field). The
// setContentView call is matched without its defining class, since R8 may name any superclass in it.
internal object MainScreenBottomBarFingerprint : Fingerprint(
    definingClass = TRUECALLER_INIT,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(name = "setContentView", parameters = listOf("Landroid/view/View;"), returnType = "V"),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = BOTTOM_BAR_VIEW),
    ),
)
