package app.rimixyz.patches.cleanx

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_CLEANX
import app.rimixyz.patches.shared.verifyTarget

/**
 * Neutraliza a checagem de licença do PairIP para que o APK re-assinado possa abrir.
 *
 * Fluxo confirmado por descompilação (REA/jadx) no CleanX 1.0.10:
 * - a Application do manifesto (`com.pairip.application.Application`, estende
 *   `com.xstudios.cleanx.CleanX`) chama `LicenseClient.checkLicense(Context)` em
 *   `attachBaseContext`, antes de delegar à Application real — único ponto de entrada;
 *   fora do `classes2.dex` não há outras referências ao PairIP;
 * - o caminho local (`performLocalInstallerCheck`) exige installer
 *   `com.android.vending` (falha para instalação via adb/PM do APK re-assinado) e cai
 *   para o serviço remoto de licenciamento (transact V2); a resposta JWS RS256 é
 *   verificada em `LicenseResponseHelper.validateResponse`;
 * - qualquer falha termina em `handleError`, que — sem check completo/local aprovado —
 *   abre o diálogo de erro (`LicenseActivity` declarada no manifesto).
 *
 * Uma vez que `checkLicense` retorna sem fazer nada, `LicenseClient` nunca é instanciado
 * (`getInstance` só é alcançado por esse caminho), o trial do PairIP nunca é armado e o
 * diálogo de erro nunca é iniciado. Não remove classes, providers, bibliotecas ou a
 * Application wrapper: a estrutura permanece idêntica; apenas a decisão de licença é
 * ignorada. Isso é necessário porque a re-assinatura exigida para sideload muda o
 * certificado e o instalador que a checagem valida.
 *
 * Risco: o veredito em execução não foi medido nesta análise estática. Verificar no
 * aparelho com o conjunto completo (base + arm64 + densidade) já montado e assinado.
 */
@Suppress("unused")
val disablePairIpLicenseCheckInCleanXPatch = patch(
    name = "Disable PairIP license check",
    description = "Neutralizes the PairIP license check so the re-signed APK can start, without removing its components.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLEANX)

    execute {
        verifyTarget(COMPATIBILITY_CLEANX)

        PairIpLicenseCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
