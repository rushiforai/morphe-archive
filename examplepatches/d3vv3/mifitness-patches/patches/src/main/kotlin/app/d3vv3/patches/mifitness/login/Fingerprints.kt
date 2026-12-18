/*
 * Based on the "Fix login" patch from ReVanced Patches.
 * https://gitlab.com/ReVanced/revanced-patches
 */

package app.d3vv3.patches.mifitness.login

import app.morphe.patcher.Fingerprint

internal object XiaomiAccountManagerConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/passport/accountmanager/XiaomiAccountManager;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Z"),
)
