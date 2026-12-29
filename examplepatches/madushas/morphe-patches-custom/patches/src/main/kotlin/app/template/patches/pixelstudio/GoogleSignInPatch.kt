package app.template.patches.pixelstudio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY
import app.template.patches.shared.gms.gmsCorePatch

/**
 * Enables the shared native MicroG account compatibility required by Pixel Studio.
 * Pixel Studio's TikTok account layer checks Google Play services availability with
 * the bundled verifier, which rejects the re-signed MicroG service package and then
 * crashes building a null recovery Intent, so the availability and signature checks
 * are patched to report success.
 */
@Suppress("unused")
val pixelStudioGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore account compatibility, original-certificate metadata, " +
        "package visibility and account permissions for Pixel Studio after re-signing, and " +
        "accepts the installed MicroG services in the bundled Google Play services " +
        "availability/signature checks. The GoogleAuth (AANG) fallback reads MicroG's account " +
        "provider so the re-signed app can see the signed-in account. Google and Pixel Studio " +
        "server-side account, device and feed checks still apply.",
    default = true,
) {
    compatibleWith(PIXEL_STUDIO_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        pixelStudioAvailability.method.returnSuccess()
        pixelStudioSignatureVerifierPackage.method.returnSecond()
        pixelStudioSignatureVerifierUid.method.returnTrue()
        pixelStudioGoogleAuthAccounts.method.routeToPixelStudioGoogleAuth("googleAuthAccounts")
        pixelStudioGoogleAuthCapabilities.method.routeToPixelStudioGoogleAuth("googleAuthCapabilities")
        pixelStudioGoogleAuthAccountRestriction.method.routeToPixelStudioGoogleAuth("googleAuthAccountRestriction")
    }
}

internal val pixelStudioAvailability = Fingerprint(
    definingClass = "Lkbl;",
    name = "l",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

internal val pixelStudioSignatureVerifierPackage = Fingerprint(
    definingClass = "Lkcd;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
)

internal val pixelStudioSignatureVerifierUid = Fingerprint(
    definingClass = "Lkcd;",
    name = "b",
    returnType = "Z",
    parameters = listOf("I"),
)

internal val pixelStudioGoogleAuthAccounts = Fingerprint(
    definingClass = "Ljyh;",
    name = "b",
    returnType = "Lktd;",
    parameters = listOf("Ljxo;"),
)

internal val pixelStudioGoogleAuthCapabilities = Fingerprint(
    definingClass = "Ljyh;",
    name = "d",
    returnType = "Lktd;",
    parameters = listOf("Ljxv;"),
)

internal val pixelStudioGoogleAuthAccountRestriction = Fingerprint(
    definingClass = "Ljyh;",
    name = "a",
    returnType = "Lktd;",
    parameters = listOf("Ljxm;"),
)

/**
 * Replaces a bundled GMS GoogleAuth (AANG) request with the extension's account
 * provider/AccountManager-backed response task. MicroG does not register the AANG service,
 * so the stock request fails with API_DISABLED and Pixel Studio shows its generic "something
 * went wrong" screen; on Android 16 the provider lookup also grants account visibility.
 */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.routeToPixelStudioGoogleAuth(
    hookName: String,
) {
    addInstructions(
        0,
        """
        invoke-static {p0, p1}, Lapp/template/extension/phaseai/pixelstudio/PixelStudioHooks;->$hookName(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v0
        check-cast v0, Lktd;
        return-object v0
        """.trimIndent(),
    )
}

internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.returnTrue() {
    addInstructions(0, "const/4 v0, 0x1\nreturn v0")
}

internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.returnSuccess() {
    addInstructions(0, "const/4 v0, 0x0\nreturn v0")
}

/** Returns the method's second (boolean) parameter, i.e. p1 on a static 2-param method. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.returnSecond() {
    addInstructions(0, "return p1")
}
