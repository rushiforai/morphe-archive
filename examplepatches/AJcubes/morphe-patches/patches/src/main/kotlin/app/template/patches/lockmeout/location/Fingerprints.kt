package app.template.patches.lockmeout.location

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object ChooseLocationsOnCreateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/teqtic/lockmeout/ui/dialogs/ChooseLocationsDialog;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Landroid/app/Dialog;",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("LockMeOut.ChooseLocationsDialog"),
        string("jsonListLocationLists"),
    ),
)
