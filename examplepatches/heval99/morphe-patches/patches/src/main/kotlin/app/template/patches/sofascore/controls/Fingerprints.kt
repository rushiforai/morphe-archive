package app.template.patches.sofascore.controls

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// The Settings screen: SettingsFragment keeps its name (it is a Hilt fragment). Its onViewCreated
// work is R8-renamed (O here): AbstractFragment.onViewCreated calls this abstract (View, Bundle)V
// with the fragment's root view, the inflated fragment_settings layout. It is the only method of
// that shape in the class.
internal object SettingsFragmentViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/settings/SettingsFragment;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

// The main toolbar (#264): MainActivity (a manifest activity, so its name is kept) overrides the
// framework's onCreateOptionsMenu, which inflates the toolbar menu with the profile picture item
// (menu_profile) once via MenuInflater.inflate(int, Menu).
internal object MainActivityOptionsMenuFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/main/MainActivity;",
    name = "onCreateOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/MenuInflater;", name = "inflate", parameters = listOf("I", "Landroid/view/Menu;")),
    ),
)
