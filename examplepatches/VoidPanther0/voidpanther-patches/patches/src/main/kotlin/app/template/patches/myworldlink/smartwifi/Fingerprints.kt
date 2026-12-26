package app.template.patches.myworldlink.smartwifi

import app.morphe.patcher.Fingerprint

/*
 * Smart WiFi action receiver handles connectivity actions triggered by the app.
 * Name is a stable app-defined Android entry point.
 */
object SmartWifiActionReceiverOnReceiveFingerprint : Fingerprint(
    definingClass = "Lnp/com/worldlink/worldlinkapp/smartwifi/SmartWifiActionReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)
