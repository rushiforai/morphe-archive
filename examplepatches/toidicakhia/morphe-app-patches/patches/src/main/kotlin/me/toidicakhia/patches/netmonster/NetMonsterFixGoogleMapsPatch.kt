package me.toidicakhia.patches.netmonster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY

private const val HELPER = "Lme/toidicakhia/extension/netmonster/NetMonsterHelper;"

@Suppress("unused")
val netMonsterFixGoogleMapsPatch = bytecodePatch(
    name = "Fix Google Maps",
    description = "Restores Google Maps after repackaging by spoofing the signing certificate seen by the Maps SDK, with an optional custom Maps API key.",
    default = true
) {
    compatibleWith(NETMONSTER_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val mapsApiKey by stringOption(
        key = "mapsApiKey",
        default = "",
        title = "Google Maps API key",
        description = "Optional. Google Maps API key; leave empty to keep the app's own key."
    )

    execute {
        // After patching, the APK cert changes → Google Maps SDK cert mismatch.
        // NetMonsterHelper.init() installs a PackageManager proxy that
        // spoofs the signing certificate and, when one was supplied, the
        // Google Maps API key (com.google.android.geo.API_KEY) for this package.
        val apiKey = mapsApiKey.orEmpty()
            .trim()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        NetMonsterAppOnCreateFingerprint.match().method.addInstructions(
            0,
            """
            const-string v0, "$apiKey"
            invoke-static {v0}, $HELPER->init(Ljava/lang/String;)V
            """.trimIndent()
        )
    }
}
