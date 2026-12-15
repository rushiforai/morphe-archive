package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.Fingerprint

internal object AppPageQuickSettingsFingerprint : Fingerprint(
    definingClass = "Lx19;",
    name = "d",
    parameters = listOf("I", "Z"),
    returnType = "Ljava/util/LinkedList;"
)

internal object ComposePopupFingerprint : Fingerprint(
    definingClass = "Lpmd;",
    name = "j",
    parameters = listOf("Lw19;", "Lw45;", "Lmc7;", "Ljava/lang/String;", "Lsc7;", "J", "Lm;", "Lv82;", "I"),
    returnType = "V"
)

internal object ComposeMenuSectionFingerprint : Fingerprint(
    definingClass = "La6;",
    name = "t",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;"
)

internal object HiddenAppsActivityFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/preferences/activities/HiddenAppsActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V"
)

internal object DrawerPanelFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/panels/drawer/DrawerPanel;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    returnType = "V"
)

internal object OpenHiddenAppsFingerprint : Fingerprint(
    definingClass = "Lapp/mrcool/extension/smartlauncher/HiddenApps;",
    name = "openDrawer",
    parameters = listOf("Landroid/view/View;"),
    returnType = "V"
)
