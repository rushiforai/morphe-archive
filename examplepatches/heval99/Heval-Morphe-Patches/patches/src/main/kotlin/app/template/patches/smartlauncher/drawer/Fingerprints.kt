package app.template.patches.smartlauncher.drawer

import app.morphe.patcher.Fingerprint

// The classes below are kept by the app (R8 does not rename them): the drawer view, its panel and
// the Hilt-injected view constructor are referenced by the manifest/layout inflation.
internal const val DRAWER_VIEW = "Lginlemon/flower/panels/drawer/view/Drawer;"
internal const val DRAWER_PANEL = "Lginlemon/flower/panels/drawer/DrawerPanel;"

// The old (view-based) drawer menu builder: returns the menu entries as a LinkedList and adds the
// "Hidden apps" row by its action string.
internal object LegacyDrawerMenuFingerprint : Fingerprint(
    returnType = "Ljava/util/LinkedList;",
    parameters = listOf("I", "Z"),
    strings = listOf("ginlemon.flower.action_show_hidden_apps"),
)

// The enum of the Compose drawer menu actions. R8 renamed it, but the constant names are strings
// in its static initializer; the patch reads the two hidden-apps fields from there.
internal object MenuActionEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("AccessHiddenApps", "ExitHiddenApps"),
)

// DrawerPanel's opener for the hidden apps list: asks for the PIN or biometric when one is set
// (it fails with "passwordManager" when the manager is missing), then switches the drawer mode.
internal object HiddenAppsOpenerFingerprint : Fingerprint(
    definingClass = DRAWER_PANEL,
    returnType = "V",
    parameters = listOf(),
    strings = listOf("passwordManager"),
)

// Drawer's view constructor: inflates the layout and stores the title TextView (id/action_title).
internal object DrawerConstructorFingerprint : Fingerprint(
    definingClass = DRAWER_VIEW,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)
