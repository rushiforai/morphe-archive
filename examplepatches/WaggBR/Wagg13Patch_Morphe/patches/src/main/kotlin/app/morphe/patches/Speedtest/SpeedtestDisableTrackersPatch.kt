package app.morphe.patches.speedtest

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

// Um patch por SDK de propósito: se algo quebrar no aparelho, dá para desmarcar um de cada vez e
// achar o culpado. Todos os alvos são métodos `V` sem retorno, então `return-void` na entrada não
// mexe em registradores. Conferido no smali da 7.1.6: nenhum chamador usa efeito colateral deles.

private fun missing(what: String, names: Set<String>) {
    if (names.isNotEmpty()) {
        throw PatchException("Speedtest: $what não encontrado(s) no manifest (versão diferente da 7.1.6?): $names")
    }
}

// ---- Appvestor -------------------------------------------------------------------------------
// SDK de estatísticas/atribuição com chaves fixas no app. Só era iniciado para "novos usuários
// elegíveis" (flag appvestor_eligible_new_user). Sem initialize() nada é registrado: o resto da
// classe só age se `isInitialized()` for verdadeiro, então fica inerte.
@Suppress("unused")
val speedtestDisableAppvestorPatch = bytecodePatch(
    name = "Speedtest Disable Appvestor",
    description = "Stops the Appvestor stats and attribution SDK from starting.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    dependsOn(
        resourcePatch(description = "Removes the Appvestor content providers from the manifest.") {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    missing(
                        "provider(s) do Appvestor",
                        doc.removeManifestEntries(
                            "provider",
                            setOf(
                                "com.appvestor.android.stats.contentprovider.StatsContentProvider",
                                "com.appvestor.logging.sdk.init.ALogInitProvider",
                            ),
                        ),
                    )
                }
            }
        },
    )

    execute {
        AppvestorInitializeFingerprint.method.addInstructions(0, "return-void")
    }
}

// ---- CellRebel -------------------------------------------------------------------------------
// SDK de medição de rede em segundo plano. `a` e `b` da interface CellRebelManager preparam e
// iniciam o SDK; sem elas CellRebelSDK.init/startMeasuring nunca são chamados. O receiver de estado
// do telefone do próprio SDK também sai do manifest.
@Suppress("unused")
val speedtestDisableCellRebelPatch = bytecodePatch(
    name = "Speedtest Disable CellRebel",
    description = "Stops the CellRebel background network-measurement SDK from starting.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    dependsOn(
        resourcePatch(description = "Removes the CellRebel phone state receiver from the manifest.") {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    missing(
                        "receiver do CellRebel",
                        doc.removeManifestEntries("receiver", setOf("com.cellrebel.sdk.utils.PhoneStateReceiver")),
                    )
                }
            }
        },
    )

    execute {
        CellRebelSetupFingerprint.method.addInstructions(0, "return-void")
        CellRebelStartFingerprint.method.addInstructions(0, "return-void")
    }
}

// ---- comScore --------------------------------------------------------------------------------
// O construtor do wrapper só chama d(), que assina o consentimento e inicia o comScore.
// A biblioteca nativa (libcomScore.so, 1,8 MB) continua no APK, mas nunca é carregada.
@Suppress("unused")
val speedtestDisableComScorePatch = bytecodePatch(
    name = "Speedtest Disable comScore",
    description = "Stops the comScore audience analytics SDK from starting.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    execute {
        ComScoreStartFingerprint.method.addInstructions(0, "return-void")
    }
}

// ---- Firebase Performance e Sessions ---------------------------------------------------------
// O manifest do app já desliga Analytics e Crashlytics, mas não Performance nem Sessions, que
// por padrão ficam ligados. Chaves conferidas nas strings do próprio SDK embarcado.
@Suppress("unused")
val speedtestDisableFirebasePerformancePatch = resourcePatch(
    name = "Speedtest Disable Firebase Performance",
    description = "Turns off Firebase Performance Monitoring and Firebase Sessions data collection.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.setApplicationMetaData("firebase_performance_collection_deactivated", "true")
            doc.setApplicationMetaData("firebase_sessions_enabled", "false")
        }
    }
}
