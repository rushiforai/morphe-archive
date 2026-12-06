package app.rimixyz.patches.recoverdeletedmessages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_RECOVER_DELETED_MESSAGES
import app.rimixyz.patches.shared.verifyTarget

/**
 * Neutraliza a checagem de licença do PairIP para que o APK re-assinado possa abrir.
 *
 * O manifesto declara `com.pairip.application.Application`, cujo `attachBaseContext` chama
 * `LicenseClient.checkLicense(Context)` antes de delegar à Application real do app. Nesta build
 * não há VMRunner, StartupLauncher nem SignatureCheck do PairIP — só a camada de licença
 * (a Application wrapper só chama `checkLicense`, e `libpairipcore.so` não está no bundle).
 * Uma vez que `checkLicense` retorna sem fazer nada, `LicenseActivity` (declarada no manifesto
 * apenas para o caminho de falha) nunca é iniciada.
 *
 * Não remove classes, providers, bibliotecas ou a Application wrapper: a estrutura da aplicação
 * permanece idêntica; apenas a decisão de licença é ignorada. Isso é necessário porque a
 * re-assinatura exigida para sideload troca o certificado que a checagem validaria.
 *
 * Risco: a inicialização deve ser verificada no T1 em aparelho real com o conjunto completo
 * (base + arm64 + densidade + idioma) já montado e assinado.
 */
@Suppress("unused")
val disablePairIpLicenseCheckInRecoverDeletedMessagesPatch = patch(
    name = "Disable PairIP license check",
    description = "Neutralizes the PairIP license check so the re-signed APK can start, without removing its components.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECOVER_DELETED_MESSAGES)

    execute {
        verifyTarget(COMPATIBILITY_RECOVER_DELETED_MESSAGES)

        PairIpLicenseCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
