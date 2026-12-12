package app.morphe.patches.cibpay.misc.security

import app.morphe.patcher.Fingerprint

internal object AdbEnabledFingerprint : Fingerprint(
    strings = listOf("development_settings_enabled", "adb_enabled"),
    returnType = "Z",
    parameters = listOf(),
)

internal object GetThemeResIdOnBindFingerprint : Fingerprint(
    name = "onBind",
    definingClass = "Lo/getThemeResId;",
    returnType = "Landroid/os/IBinder;",
    parameters = listOf("Landroid/content/Intent;"),
)

internal object HasPanelItemsOnBindFingerprint : Fingerprint(
    name = "onBind",
    definingClass = "Lo/hasPanelItems;",
    returnType = "Landroid/os/IBinder;",
    parameters = listOf("Landroid/content/Intent;"),
)

internal object SetMenuOnBindFingerprint : Fingerprint(
    name = "onBind",
    definingClass = "Lo/setMenu;",
    returnType = "Landroid/os/IBinder;",
    parameters = listOf("Landroid/content/Intent;"),
)
