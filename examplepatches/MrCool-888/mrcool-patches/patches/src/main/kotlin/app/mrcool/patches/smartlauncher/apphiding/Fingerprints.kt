package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.Fingerprint

internal object AppPageQuickSettingsFingerprint : Fingerprint(
    definingClass = "Le29;",
    name = "d",
    parameters = listOf("I", "Z"),
    returnType = "Ljava/util/LinkedList;"
)

internal object ComposePopupFingerprint : Fingerprint(
    definingClass = "Lzl0;",
    name = "m",
    parameters = listOf("Ld29;", "Ls55;", "Llc7;", "Ljava/lang/String;", "Lrc7;", "J", "Lm;", "Lk82;", "I"),
    returnType = "V"
)

internal object ComposeMenuSectionFingerprint : Fingerprint(
    definingClass = "Lx5;",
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
