package app.template.patches.esewa.vpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

/*
 * InternetAccessUtilKt.b(Context) is the single VPN boolean: it asks the
 * active network capabilities whether TRANSPORT_VPN (4) is present. It gates
 * login, MPIN and the blocking VPN dialog.
 */
object VpnDetectionFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/core/utility/InternetAccessUtilKt;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/net/ConnectivityManager;",
            name = "getActiveNetwork",
        ),
        literal(4),
        methodCall(
            definingClass = "Landroid/net/NetworkCapabilities;",
            name = "hasTransport",
            parameters = listOf("I"),
            returnType = "Z",
        ),
    ),
)
