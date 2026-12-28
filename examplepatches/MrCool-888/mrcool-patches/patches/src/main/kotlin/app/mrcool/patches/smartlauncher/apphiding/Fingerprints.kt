package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.Fingerprint

internal object AppPageQuickSettingsFingerprint : Fingerprint(
    definingClass = "Lt59;",
    name = "d",
    parameters = listOf("I", "Z"),
    returnType = "Ljava/util/LinkedList;"
)

internal object ComposePopupFingerprint : Fingerprint(
    definingClass = "Lkn9;",
    name = "j",
    parameters = listOf("Ls59;", "Lu85;", "Lag7;", "Ljava/lang/String;", "Lgg7;", "J", "Lm;", "J", "Lwa2;", "I"),
    returnType = "V"
)

internal object ComposeMenuSectionFingerprint : Fingerprint(
    definingClass = "Lx5;",
    name = "u",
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
