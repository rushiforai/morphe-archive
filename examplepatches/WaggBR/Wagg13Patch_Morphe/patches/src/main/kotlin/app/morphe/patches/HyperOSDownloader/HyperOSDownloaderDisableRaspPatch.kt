package app.morphe.patches.hyperosdownloader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.hyperosdownloader.HyperOSDownloaderCompatibility.HYPEROS_DOWNLOADER

// ============================================================================
// Um patch, duas proteções: sem estas duas o app não abre depois de reassinado.
// Fica SEM `name` (dependência interna): some da seleção e é aplicado por todo patch
// visível do app (ver AGENTS.md, "Patch selection").
// ============================================================================
//
// 1) PairIP (verificação de licença da Play Store). O PairIP injeta um
//    LicenseContentProvider cujo onCreate() chama LicenseClient.checkLicense(Context) logo na
//    inicialização. Como o APK foi reassinado, a verificação falha, abre a LicenseActivity e o
//    app se fecha (scheduleAppShutdown/exitApp). Neutralizamos checkLicense e, como rede de
//    segurança, LicenseActivity.exitApp.
//
// 2) freeRASP (Talsec) — a checagem que bloqueia o app como "modificado". Sintoma: o app inicia
//    e, ~2 s depois, cobre a tela com um diálogo Flutter "O aplicativo foi modificado / baixe o
//    aplicativo oficial da Play Store". O SDK reage à mudança de assinatura/instalador reportando
//    appIntegrity/unofficialStore e o Dart mostra o bloqueio.
//    Corrigir no Dart não é viável (AOT em libapp.so) e a assinatura original é impossível de
//    reproduzir. O corte é no único ponto em que o plugin Java chama o SDK:
//      Lyn1.q(...) -> invoke-static Li44;->u(Landroid/content/Context;Lvc3;)V
//    i44.u é o Talsec.start(context, config). Ele vira return-void: o handler do canal
//    "talsec.app/freerasp/methods" continua respondendo sucesso ao Dart, mas nenhuma checagem
//    é iniciada. O único chamador de i44.u na 6.1.0 é esse handler (conferido no smali).
//    Abordagem equivalente à do patch "Disable freeRASP" de xob0t/morphe-patches (GPLv3, via
//    ru-apps-patches).
//
// Nomes obfuscados (Li44;, Lvc3;) valem para a 6.1.0 (versionCode 196); a compatibilidade está
// travada nessa versão. Se a estrutura mudar, o patch falha com mensagem explícita em vez de
// aplicar no lugar errado.
// ============================================================================

private const val LICENSE_CLIENT_CLASS = "Lcom/pairip/licensecheck/LicenseClient;"
private const val LICENSE_ACTIVITY_CLASS = "Lcom/pairip/licensecheck/LicenseActivity;"
private const val CHECK_LICENSE_METHOD = "checkLicense"
private const val EXIT_APP_METHOD = "exitApp"

private const val TALSEC_CLASS = "Li44;"
private const val TALSEC_CONFIG = "Lvc3;"

@Suppress("unused")
val hyperOSDownloaderDisableProtectionPatch = bytecodePatch {
    compatibleWith(HYPEROS_DOWNLOADER)

    execute {
        // --- 1) PairIP ---------------------------------------------------------------
        val licenseClient = mutableClassDefBy(classDefBy(LICENSE_CLIENT_CLASS))
        val checkLicenseMethod = licenseClient.methods.firstOrNull {
            it.name == CHECK_LICENSE_METHOD && it.returnType == "V" && it.parameters.size == 1
        } ?: throw IllegalStateException(
            "Method $CHECK_LICENSE_METHOD(Landroid/content/Context;)V not found in LicenseClient (different app version?)"
        )
        checkLicenseMethod.addInstructions(0, "return-void")

        val licenseActivity = mutableClassDefBy(classDefBy(LICENSE_ACTIVITY_CLASS))
        licenseActivity.methods.firstOrNull {
            it.name == EXIT_APP_METHOD && it.returnType == "V" && it.parameters.isEmpty()
        }?.addInstructions(0, "return-void")

        // --- 2) freeRASP -------------------------------------------------------------
        val talsec = mutableClassDefBy(classDefBy(TALSEC_CLASS))

        val start = talsec.methods.firstOrNull {
            it.name == "u" &&
                it.parameters.map { p -> p.toString() } == listOf("Landroid/content/Context;", TALSEC_CONFIG) &&
                it.returnType == "V"
        } ?: throw PatchException(
            "$TALSEC_CLASS->u(Landroid/content/Context;$TALSEC_CONFIG)V não encontrado. " +
                "A estrutura do freeRASP mudou: revise este patch para a versão alvo."
        )

        start.addInstructions(0, "return-void")
    }
}
