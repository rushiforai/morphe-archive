/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gpsspeedometer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// Sem a coleta, as permissões de telefone e contas ficam sem uso e saem do manifesto.
private val gpsSpeedometerPrivacyManifestPatch = resourcePatch {
    compatibleWith(GPS_SPEEDOMETER_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val unused = setOf(
                "android.permission.READ_PHONE_STATE",
                "android.permission.GET_ACCOUNTS",
            )
            val permissions = document.getElementsByTagName("uses-permission")
            (0 until permissions.length)
                .map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in unused }
                .forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// Na primeira abertura o app lê operadora, país, modelo e e-mails das contas do aparelho e envia
// tudo por HTTP puro ao servidor do desenvolvedor (SaveRecords). No Android novo as permissões
// de telefone/contas nunca são pedidas ao usuário e o HTTP puro é bloqueado por padrão, então
// a coleta também não funcionaria direito; cortar o envio é o resultado mais seguro.
@Suppress("unused")
val gpsSpeedometerPrivacyPatch = bytecodePatch(
    name = "Stop sending phone data",
    description = "Stops the app from reading your accounts and phone details and sending them to its developer.",
    default = true,
) {
    compatibleWith(GPS_SPEEDOMETER_COMPATIBILITY)

    dependsOn(gpsSpeedometerPrivacyManifestPatch)

    execute {
        // Retorno antecipado mantém o bytecode válido (não apaga o corpo dos métodos).
        SaveRecordsGetUserDataFingerprint.method.addInstructions(0, "return-void")
        // v0 é livre (.locals 2). Retornar null é o mesmo resultado de uma falha de rede.
        SaveRecordsSendDataFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
