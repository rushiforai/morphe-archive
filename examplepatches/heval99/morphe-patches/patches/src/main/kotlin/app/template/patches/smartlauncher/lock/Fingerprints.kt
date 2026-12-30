package app.template.patches.smartlauncher.lock

import app.morphe.patcher.Fingerprint

/** Application.onCreate (kept class, it is in the manifest). */
internal object AppCreateFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/App;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** The app menu's constructor: it hands its view a reference to setPlacement and stores whether editing is unlocked. */
internal object AppMenuFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/view/View;"),
    strings = listOf("setPlacement(Lginlemon/flower/panels/apppopup/AppPopupPlacement;I)V"),
)

/** A row of that menu: `MenuEntry(icon, label, ...)`, both resource ids. */
internal object MenuEntryToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("MenuEntry(icon=", ", label=", ", askConfirmation="),
)

/** The action of a home icon that opens an app (contacts, folders and launcher actions have other classes). */
internal object AppActionToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Activity(intentUri="),
)
