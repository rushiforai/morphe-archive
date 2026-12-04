package app.template.patches.fotmob.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// MainActivity is the manifest-declared launcher activity, so R8 keeps its name. The "tab_number"
// extra is read in two places (242 had one (Z)V helper for both; 243 inlined it into onCreate and into
// the onNewIntent helper):
//  - onCreate (framework override): reads it when there is no saved state.
//  - the onNewIntent helper (243: n0): the only instance (Intent)V that names "tab_number" and
//    "matches_time"; it receives the new intent as a parameter before it calls setIntent.
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/fotmob/android/ui/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf(string("tab_number", StringComparisonType.EQUALS)),
)

internal object MainActivityNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/fotmob/android/ui/MainActivity;",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf(
        string("tab_number", StringComparisonType.EQUALS),
        string("matches_time", StringComparisonType.EQUALS),
    ),
)
