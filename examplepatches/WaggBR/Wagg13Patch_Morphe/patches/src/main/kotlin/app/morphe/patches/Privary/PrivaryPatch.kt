package app.morphe.patches.privary

// Patches PRIVARY Secure Photo Vault 3.3.6 (com.fourchars.privary). NÃO TESTADO em dispositivo.
//
//   1) "Enable Premium"        -> o gate de premium (utils.a.n(Context)Z, lê pref_13) retorna true.
//                                 As telas e os recursos premium abrem sem passar pela compra.
//   2) "Remove ads"            -> o gate mestre de anúncios (p7.a()Z) retorna false.
//                                 AdMob, AppLovin MAX, Unity Ads e Meta deixam de carregar e exibir.
//   3) "Google Drive upload"   -> depende de "MicroG integration" (microGSupportPatch) e de "Enable Premium",
//                                 porque a tela de nuvem também fica atrás do premium.
//
// Regra (mesma do BuzzCastPatch): nunca remover instruções; só inserir retorno antecipado no índice 0.
// Os nomes de classe/método são os do decompile da versão 3.3.6. Se o app atualizar, o patch falha com erro explícito.

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patches.all.microg.microGSupportPatch

private const val PKG = "com.fourchars.privary"
private const val VERSION = "3.3.6 Lancelot"

private val PRIVARY_COMPATIBILITY = Compatibility(
    name = "PRIVARY Secure Photo Vault",
    packageName = PKG,
    apkFileType = ApkFileType.APK,
    targets = listOf(AppTarget(version = VERSION)),
)

// Gate de premium, usado por ~58 pontos do app (telas de compra, recursos bloqueados, nuvem).
private object PrivaryPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/fourchars/privary/utils/a;",
    name = "n",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

// Gate mestre de anúncios: todos os SDKs de anúncio passam por ele antes de carregar ou exibir.
private object PrivaryAdGateFingerprint : Fingerprint(
    definingClass = "Lp7;",
    name = "a",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

@Suppress("unused")
val privaryEnablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks premium features and skips the purchase screen.",
) {
    compatibleWith(PRIVARY_COMPATIBILITY)

    execute {
        PrivaryPremiumFingerprint.method.returnEarly(true)
    }
}

@Suppress("unused")
val privaryRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes all ads from the app.",
) {
    compatibleWith(PRIVARY_COMPATIBILITY)

    execute {
        PrivaryAdGateFingerprint.method.returnEarly(false)
    }
}

@Suppress("unused")
val privaryGoogleDriveUploadPatch = bytecodePatch(
    name = "Google Drive upload",
    description = "Lets you back up photos to Google Drive even on phones without Google's services.",
) {
    compatibleWith(PRIVARY_COMPATIBILITY)

    dependsOn(microGSupportPatch, privaryEnablePremiumPatch)

    execute { }
}
