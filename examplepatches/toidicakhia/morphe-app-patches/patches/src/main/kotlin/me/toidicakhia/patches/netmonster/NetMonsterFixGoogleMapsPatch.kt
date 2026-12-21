package me.toidicakhia.patches.netmonster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY

private const val HELPER = "Lme/toidicakhia/extension/netmonster/NetMonsterHelper;"

@Suppress("unused")
val netMonsterFixGoogleMapsPatch = bytecodePatch(
    name = "Fix Google Maps",
    description = "Restores Google Maps after repackaging by spoofing the signing certificate seen by the Maps SDK, with an optional custom Maps API key.",
    default = true,
) {
    compatibleWith(NETMONSTER_COMPATIBILITY)
    dependsOn(netMonsterBypassPairIpPatch)

    extendWith("extensions/extension.mpe")

    val mapsApiKey by stringOption(
        key = "mapsApiKey",
        default = "",
        title = "Google Maps API key",
        description = "Optional. Google Maps API key; leave empty to keep the app's own key.",
        validator = { it == null || it.none { ch -> ch == '\n' || ch == '\r' || ch.code < 0x20 } },
    )

    execute {
        // After patching, the APK cert changes → Google Maps SDK cert mismatch.
        // NetMonsterHelper.init() installs a PackageManager proxy that
        // spoofs the signing certificate and, when one was supplied, the
        // Google Maps API key (com.google.android.geo.API_KEY) for this package.
        val method = NetMonsterAppOnCreateFingerprint.match().method
        val implementation = method.implementation
            ?: throw PatchException("App.onCreate()V has no implementation.")
        val parameterRegisterCount =
            (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
                method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        val localRegisterCount = implementation.registerCount - parameterRegisterCount
        if (localRegisterCount < 1) {
            throw PatchException(
                "App.onCreate()V needs >= 1 local register for Google Maps patch (found $localRegisterCount).",
            )
        }
        val apiKey = mapsApiKey.orEmpty()
            .trim()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        method.addInstructions(
            0,
            """
            const-string v0, "$apiKey"
            invoke-static {v0}, $HELPER->init(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
