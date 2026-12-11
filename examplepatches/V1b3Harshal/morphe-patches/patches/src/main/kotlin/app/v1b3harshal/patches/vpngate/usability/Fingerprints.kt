package app.v1b3harshal.patches.vpngate.usability

import app.morphe.patcher.Fingerprint

/**
 * The anti-robot gate: BaseViewModel.antiRobotCheck.
 *
 * Generates an 8-digit number, shows an "Input secure num" dialog and
 * suspends until the user types it back. Every connect, server reload,
 * history reload, custom-server add and app-filter action goes through
 * it, so the dialog is bypassed here instead of at each call site.
 */
object AntiRobotCheckFingerprint : Fingerprint(
    definingClass = "Lcom/giamping/sevpn/BaseViewModel;",
    name = "antiRobotCheck",
    returnType = "Ljava/lang/Object;",
    // The continuation parameter's obfuscated type differs between builds
    // (Lsv0; in 20262028, Lnw0; in older ones), so it is not pinned here.
    strings = listOf("Input secure num below: <u>"),
)
