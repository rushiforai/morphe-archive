/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// O manifest do Badoo já nasce com Firebase Analytics desligado (collection_enabled=false,
// consentimentos default=false) e Sentry sem auto-init; o código liga tudo depois, por conta
// própria. Aqui ficam só os interruptores que faltam e as permissões de rastreio sem uso:
//  - ID de publicidade e Topics/Attribution API: AD_ID, ACCESS_ADSERVICES_* (Android 13+ passa
//    a devolver o ID zerado sem a permissão);
//  - com.google.android.gms.permission.ACTIVITY_RECOGNITION: nenhuma classe do app usa
//    ActivityRecognition, vem das bibliotecas do Google.
private val badooTelemetryManifestPatch = resourcePatch {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.setMeta("firebase_analytics_collection_deactivated", "true")
            document.setMeta("google_analytics_adid_collection_enabled", "false")
            document.setMeta("google_analytics_ssaid_collection_enabled", "false")
            document.setMeta("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")

            document.removePermissions { name ->
                name.endsWith("permission.AD_ID") ||
                    name.startsWith("android.permission.ACCESS_ADSERVICES_") ||
                    name == "com.google.android.gms.permission.ACTIVITY_RECOGNITION"
            }
        }
    }
}

private const val APPSFLYER_INIT =
    "Lcom/appsflyer/AppsFlyerLib;->init(Ljava/lang/String;" +
        "Lcom/appsflyer/AppsFlyerConversionListener;Landroid/content/Context;)Lcom/appsflyer/AppsFlyerLib;"

// Seis pontos, todos verificados no dex de 5.494.0:
//  1. AppsFlyer  - b.yo1.run() (.registers 6): depois de AppsFlyerLib.init(...) chama
//     stop(true, ctx). stop(true) é persistente: o SDK para de coletar e de enviar, e os
//     logEvent/start posteriores viram no-op. Os registradores vêm da própria chamada init
//     (35c: C=lib, E=listener que fica morto depois do init, F=context).
//  2. Sentry     - b.s5z.a(Context, bc1) (static, .registers 10): return-void antes de
//     SentryAndroid.init. Sem init o Sentry usa hub no-op, então captureException etc. não
//     fazem nada. Isso também mata o Session Replay (gravação de tela) que o init liga.
//  3. Hotpanel   - b.zqj.h(gpj, tn30, Z) (.registers 6) é o funil de todo evento do analytics
//     próprio; return-void descarta o evento antes de enfileirar (fila ilimitada). b.kpj.a()
//     (.registers 9) também sai cedo: sem URL não existe dispatcher e o backlog em disco nunca
//     é reenviado. O payload leva fabricante/modelo/versão do Android, usuário e telas.
//  4. Firebase   - b.vqg.d(Z)V (.registers 10; p1 = v9): força p1 = false. Cai no ramo que
//     desliga a coleta, apaga analyticsId/appInstanceId e NÃO entrega os IDs ao servidor.
//  5. LiveRamp   - b.w2n.a(a) (.registers 8) cria o "envelope" de identidade (e-mail/telefone
//     com hash) usado para segmentação de anúncios. O método já tem o ramo "consent negado"
//     (new f3n -> e500.f); um goto no início leva até ele e quem chama já trata a falha.
@Suppress("unused")
val badooDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Stops analytics/tracking companies (AppsFlyer, Sentry…) from collecting data about you.",
    default = true,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    dependsOn(badooTelemetryManifestPatch)

    execute {
        // 1. AppsFlyer
        AppsFlyerInitFingerprint.method.apply {
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() == APPSFLYER_INIT
            }
            if (index < 0) throw PatchException("AppsFlyerLib.init not found")
            val call = getInstruction<FiveRegisterInstruction>(index)
            val lib = call.registerC
            val flag = call.registerE
            val context = call.registerF
            addInstructions(
                index + 1,
                """
                    const/4 v$flag, 0x1
                    invoke-virtual { v$lib, v$flag, v$context }, Lcom/appsflyer/AppsFlyerLib;->stop(ZLandroid/content/Context;)V
                """,
            )
        }

        // 2. Sentry
        SentryInitFingerprint.method.addInstructions(0, "return-void")

        // 3. Hotpanel
        HotpanelConfigureFingerprint.method.addInstructions(0, "return-void")
        mutableClassDefBy(HotpanelCoreFingerprint.classDef).methods
            .single { it.returnType == "V" && it.parameterTypes.size == 3 && it.parameterTypes[2].toString() == "Z" }
            .addInstructions(0, "return-void")

        // 4. Firebase Analytics
        FirebaseConsentFingerprint.method.addInstructions(0, "const/4 p1, 0x0")

        // 5. LiveRamp
        val deniedType = LiveRampDeniedFingerprint.classDef.type
        var patched = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                // b.c4n.call() (a requisição HTTP em si) também cria f3n, mas para lançá-lo (HTTP 451).
                // O ramo que devolve a falha como e500 é o de w2n.a e não tem nenhum throw.
                if (instructions.any { it.opcode == Opcode.THROW }) return@forEach
                val denyIndex = instructions.indexOfFirst {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as? TypeReference)?.type == deniedType
                }
                if (denyIndex < 0) return@forEach
                mutableClassDefBy(classDef).methods.first {
                    it.name == method.name &&
                        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
                }
                    .apply {
                        addInstructionsWithLabels(
                            0,
                            "goto :denied",
                            ExternalLabel("denied", getInstruction(denyIndex)),
                        )
                    }
                patched++
            }
        }
        if (patched != 1) throw PatchException("LiveRamp consent-denied branch: expected 1 method, found $patched")
    }
}
