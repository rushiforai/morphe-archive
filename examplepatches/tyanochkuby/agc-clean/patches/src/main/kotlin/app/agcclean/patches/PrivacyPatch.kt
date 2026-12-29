package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val NETWORK = "Lcom/agc/net/NetworkUtil;"

@Suppress("unused")
val privacyPatch = patch(
    name = "No contact with AGC's server",
    description = "AGC sends your device details to its own server at launch, and crash reports. This stops both, and the debug log.",
    default = true,
) {
    compatibleWith(AGC)

    execute {
        method(NETWORK, "active").skip()
        method(NETWORK, "uploadLogs", "Ljava/lang/String;").skip()
        method(NETWORK, "getAds", "Lcom/agc/net/OnNetworkListener;").skip()

        // The log opened a file for every line, also while a photo was being requested.
        method("Lcom/agc/Log;", "log", "Ljava/lang/String;", "Ljava/lang/String;").addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        method("Lcom/agc/LogData\$Device;", "log").skip()
        method("Lcom/agc/LogData\$Format;", "log").skip()
        method("Lcom/agc/LogData\$Lens;", "log", "Ljava/lang/String;", "Landroid/content/SharedPreferences;").skip()
    }
}
