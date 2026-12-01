package app.mrcool.patches.smartlauncher.apphiding

import app.morphe.patcher.Fingerprint

internal object AppPageQuickSettingsFingerprint : Fingerprint(
    definingClass = "Lku8;",
    name = "d",
    parameters = listOf("I", "Z"),
    returnType = "Ljava/util/LinkedList;"
)

internal object ComposePopupFingerprint : Fingerprint(
    definingClass = "Lww0;",
    name = "o",
    parameters = listOf("Lju8;", "Lny4;", "Lc67;", "Ljava/lang/String;", "Li67;", "J", "Ll;", "La62;", "I"),
    returnType = "V"
)

internal object ComposeMenuSectionFingerprint : Fingerprint(
    definingClass = "Lw5;",
    name = "s",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;"
)

internal object CategoryBarTouchFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/panels/drawer/category/CategoryLayout;",
    name = "onTouchEvent",
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "Z"
)

internal object CategoryHoldFingerprint : Fingerprint(
    definingClass = "Lll1;",
    name = "run",
    parameters = listOf(),
    returnType = "V"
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
