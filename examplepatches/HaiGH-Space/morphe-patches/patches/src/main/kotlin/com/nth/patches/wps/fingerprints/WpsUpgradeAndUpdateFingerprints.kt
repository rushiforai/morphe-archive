package com.nth.patches.wps.fingerprints

import app.morphe.patcher.Fingerprint

object WpsEnOldUserUpgradeDialogFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/dialog/ext/dialogs/EnOldUserUpgradeDialog;",
    name = "d",
    returnType = "Z",
    parameters = listOf(
        "Lcn/wps/moffice/main/local/home/dialog/HomeInterface;",
        "I",
        "Landroid/os/Bundle;"
    )
)

object WpsEnPremiumUpgradeDialogFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/dialog/ext/dialogs/EnPremiumUpgradeDialog;",
    name = "d",
    returnType = "Z",
    parameters = listOf(
        "Lcn/wps/moffice/main/local/home/dialog/HomeInterface;",
        "I",
        "Landroid/os/Bundle;"
    )
)

object WpsCheckUpdateUtilFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/plugin/about/util/CheckUpdateUtil;",
    name = "a",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;"
    )
)
