package app.rimixyz.patches.readest

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_READEST
import app.rimixyz.patches.shared.verifyTarget

/**
 * Neutraliza a checagem de licença do PairIP para que o APK re-assinado possa abrir.
 *
 * Fluxo confirmado por descompilação (REA/jadx) e runtime (logcat/Frida) no
 * Readest 0.12.26:
 * - a Application do manifesto (`com.pairip.application.Application`, estende
 *   `android.app.Application`) chama `LicenseClient.checkLicense(Context)` em
 *   `attachBaseContext`, antes de delegar ao super — único ponto de entrada;
 * - em execução, cópia instalada fora da Play falha no check local
 *   ("Local install check failed due to wrong installer"), consulta o serviço
 *   de licenciamento e termina em `LicenseActivity`, que mostra o paywall da
 *   Play e fecha o app (`showPaywallAndCloseApp`/`closeApp`);
 * - não há `libpairipcore.so` nem `VMRunner` no bundle: `LicenseActivity` e
 *   `LicenseClient` são Java comum descompilável, fora de qualquer VM.
 *
 * Uma vez que `checkLicense` retorna sem fazer nada, `LicenseClient` nunca é
 * instanciado (`getInstance` só é alcançado por esse caminho), o trial do
 * PairIP nunca é armado e o paywall nunca é iniciado. Não remove classes,
 * providers, bibliotecas ou a Application wrapper: a estrutura permanece
 * idêntica; apenas a decisão de licença é ignorada. Isso é necessário porque
 * a re-assinatura exigida para sideload muda o certificado e o instalador que
 * a checagem valida. Prova em runtime: com `checkLicense` neutralizado
 * (hook Frida equivalente), o app abre e renderiza a biblioteca normalmente.
 */
@Suppress("unused")
val disablePairIpLicenseCheckInReadestPatch = patch(
    name = "Disable PairIP license check",
    description = "Bypasses the PairIP license check so the patched APK can launch normally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_READEST)

    execute {
        verifyTarget(COMPATIBILITY_READEST)

        PairIpLicenseCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
