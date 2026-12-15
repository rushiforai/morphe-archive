package app.template.patches.fotmob.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val MAIN_ACTIVITY = "Lcom/fotmob/android/ui/MainActivity;"
internal const val BOTTOM_NAVIGATION_VIEW = "Lcom/google/android/material/bottomnavigation/BottomNavigationView;"

// MainActivity.onCreate (manifest-named launcher activity, framework override): setContentView(
// activity_main), then findViewById(id/bottomNavigationView), check-cast to Material's
// BottomNavigationView (kept: the layout names it) and store it in a MainActivity field (245: d).
// The setContentView call is matched without its defining class, since R8 may name any superclass
// in it. The patch checks the resource literal in the current code.
internal object MainActivityBottomBarFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(name = "setContentView", parameters = listOf("I"), returnType = "V"),
        checkCast(BOTTOM_NAVIGATION_VIEW),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = MAIN_ACTIVITY,
            type = BOTTOM_NAVIGATION_VIEW,
            location = MatchAfterImmediately(),
        ),
    ),
)
