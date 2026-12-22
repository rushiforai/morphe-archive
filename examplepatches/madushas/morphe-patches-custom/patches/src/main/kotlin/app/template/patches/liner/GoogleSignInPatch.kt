package app.template.patches.liner

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.gms.gmsCorePatch

/**
 * Enables native MicroG compatibility for Liner's classic Google Sign-In path.
 * RNGoogleSigninModule.signIn uses GoogleSignInClient.getSignInIntent() (the
 * SignInHubActivity flow MicroG implements natively), so no custom adapter is
 * required — only identity metadata, package visibility and account permissions
 * from the shared GmsCore patch, plus an availability answer that does not depend
 * on real Play Services.
 */
@Suppress("unused")
val linerGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore sign-in compatibility for Liner after re-signing: " +
        "original-certificate metadata, package visibility and account permissions. Liner's " +
        "classic Google Sign-In flow is answered by the installed MicroG accounts. Google and " +
        "Liner server-side account checks still apply.",
    default = true,
) {
    compatibleWith(LINER_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        // playServicesAvailable(Z, Promise): answer true unconditionally — the sign-in
        // itself goes through MicroG's classic SignInHubActivity, and the bundled
        // GoogleApiAvailability check would report SERVICE_INVALID under MicroG
        // (the same bundled-play-services gate MiniMax needed).
        linerPlayServicesAvailable.method.resolvePlayServicesAvailable()
        // GoogleApiAvailability.isGooglePlayServicesAvailable: the client library builds a
        // NO_IMPL placeholder intent (zbm.zbc) whenever this returns non-zero, which
        // SignInHubActivity converts into "A non-recoverable sign in failure" without ever
        // opening an account picker. Returning 0 selects the real sign-in intent, whose
        // package is rewritten to MicroG by the shared GmsCore patch.
        listOf(linerGmsAvailability1, linerGmsAvailability2).forEach { fingerprint ->
            fingerprint.method.apply {
                clearBody()
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
    }
}

/** Resolves the RN Google Sign-In availability promise with Boolean.TRUE (the stock success value). */
internal fun MutableMethod.resolvePlayServicesAvailable() {
    clearBody()
    addInstructions(
        0,
        """
        sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
        return-void
        """.trimIndent(),
    )
}
