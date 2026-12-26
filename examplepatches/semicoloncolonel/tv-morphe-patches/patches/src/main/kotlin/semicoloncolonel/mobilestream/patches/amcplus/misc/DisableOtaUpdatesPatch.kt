package semicoloncolonel.mobilestream.patches.amcplus.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.amcplus.shared.Constants
import semicoloncolonel.mobilestream.patches.amcplus.shared.requireNativeLibrariesPatch
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// AMC+ 2.1.0 uses react-native-ota-hot-update: the server can send a new
// JavaScript bundle, which the app saves and loads from
// MainApplication$reactNativeHost$1.getJSBundleFile() on the next start, and
// the module's restart() relaunches the app to apply it. Returning null from
// getJSBundleFile() makes React Native load the bundle shipped in the APK
// (assets/index.android.bundle), and restart() does nothing.
internal object JsBundleFileFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    custom = { method, classDef ->
        method.name == "getJSBundleFile" &&
            classDef.type.startsWith("Lcom/amcplus/amcandroidtv/MainApplication")
    },
)

internal object OtaRestartFingerprint : Fingerprint(
    definingClass = "Lcom/otahotupdate/OtaHotUpdateModule;",
    name = "restart",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val disableOtaUpdatesPatch = bytecodePatch(
    name = "Disable over-the-air updates",
    description = "Keeps the app on the code that shipped in the APK, so the AMC+ server " +
        "cannot replace it with a downloaded update that could undo the other patches.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibrariesPatch)

    execute {
        JsBundleFileFingerprint.method.returnEarly(
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        OtaRestartFingerprint.method.returnEarly("return-void")
    }
}
