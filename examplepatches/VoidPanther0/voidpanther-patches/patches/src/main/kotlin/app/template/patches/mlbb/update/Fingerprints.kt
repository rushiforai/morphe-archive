package app.template.patches.mlbb.update

import app.morphe.patcher.Fingerprint

/*
 * In-app update entry points in the game's Unity plugin. Both are public and
 * not obfuscated, so the defining class, name and signature pin them.
 */
object InAppUpdateCheckFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/InAppUpdateManager;",
    name = "CheckAppUpdateInfo",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

object InAppUpdateIsAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/InAppUpdateManager;",
    name = "IsAvailable",
    returnType = "Z",
    parameters = emptyList(),
)
