package app.polishapps.patches.lidl.deposits

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.shared.Constants.COMPATIBILITY_LIDL_PLUS
import app.polishapps.patches.shared.replaceBody


/**
 * The deposits button is gated by `moduleConfig_Deposits` from Firebase Remote Config. Re-signed builds
 * can fail to load Remote Config even with a spoofed certificate (for example when Firebase Installations
 * cannot obtain an auth token), so the button falls back to `https://lidlplus.com/home`. Force the gate on
 * to keep the deposits screen reachable without depending on Remote Config.
 */
@Suppress("unused")
val enableDepositsPatch = bytecodePatch(
    name = "Enable deposits screen",
    description = "Forces the deposits feature flag on, so the \"My deposits\" button opens the bottle " +
        "deposit screen even when Firebase Remote Config is unavailable in a re-signed build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LIDL_PLUS)

    execute {
        // Patch the shared deposits gate. Every navigation path for deposit activities calls qtc.a();
        // forcing it on makes the account entry point bypass Remote Config failures and opens the activity.
        val gate = singleMethod("deposits remote config gate") { classDef, method ->
            classDef.type == "Lqtc;" &&
                method.name == "a" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "Z"
        }
        gate.replaceBody(
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
