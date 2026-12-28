package app.morphe.patches.payback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// PATCH VISÍVEL: "Mod menu" — 3.0.6 (versionCode 25) apenas.
//
// Funde a extensão (NativeBridge + PaybackModules + controller/Provider do
// overlay) via extendWith e puxa as dependências ocultas: o resource patch que
// empacota as .so + provider + extractNativeLibs e o PairIP.
//
// Também neutraliza o Play Games / acesso online no PaybackActivity:
//   - GMS_startSignIn()V, signIn(Z)V e startSignIn(Z)V viram return-void (não
//     abre login do Play Games nem vincula conta no início do app).
//   - GMS_startSignInInteractive()V chama PaybackOnline.blockOnline() (popup
//     "NAO USE MOD NO ONLINE!") e retorna sem abrir o fluxo online/Play Games.
// ============================================================================
private const val PAYBACK_ACTIVITY = "Lnet/apex_designs/pb3/PaybackActivity;"

private object GmsStartSignInFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "GMS_startSignIn",
    returnType = "V",
    parameters = emptyList(),
)

private object GmsStartSignInInteractiveFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "GMS_startSignInInteractive",
    returnType = "V",
    parameters = emptyList(),
)

private object PrivateSignInFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "signIn",
    returnType = "V",
    parameters = listOf("Z"),
)

private object PrivateStartSignInFingerprint : Fingerprint(
    definingClass = PAYBACK_ACTIVITY,
    name = "startSignIn",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val paybackModMenuPatch = bytecodePatch(
    name = "Mod menu",
    description = "Floating menu that toggles God Mode, unlimited coins/ammo, no ads, noclip and more (native hooks). Also blocks Play Games sign-in and the online mode.",
    default = true,
) {
    compatibleWith(PaybackCompatibility.PAYBACK_3_306)
    dependsOn(paybackModMenuResourcesPatch, paybackModMenuManifestPatch, paybackDisablePairipPatch)
    extendWith("extensions/extension.mpe")
    execute {
        // Prevent Play Games account linking / silent sign-in completely.
        GmsStartSignInFingerprint.method.addInstructions(0, "return-void")
        PrivateSignInFingerprint.method.addInstructions(0, "return-void")
        PrivateStartSignInFingerprint.method.addInstructions(0, "return-void")

        // Online / interactive Play Games entry: block and show our warning popup.
        GmsStartSignInInteractiveFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/morphe/extension/payback/PaybackOnline;->blockOnline()V
                return-void
            """,
        )
    }
}
