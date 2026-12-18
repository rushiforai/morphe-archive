/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gpsspeedometer

import app.morphe.patcher.Fingerprint

// O app não é ofuscado: as classes com.wissemspeed.* mantêm o nome original.

// Aqui o app liga o GPS (LocationManager.requestLocationUpdates) logo no início.
object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/wissemspeed/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// Lê telefone/operadora e e-mails das contas Google do aparelho.
object SaveRecordsGetUserDataFingerprint : Fingerprint(
    definingClass = "Lcom/wissemspeed/SaveRecords;",
    name = "getUserData",
    returnType = "V",
    parameters = listOf(),
)

// Envia os dados lidos acima, por HTTP puro, para o servidor do desenvolvedor.
object SaveRecordsSendDataFingerprint : Fingerprint(
    definingClass = "Lcom/wissemspeed/SaveRecords;",
    name = "sendDataToDB",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(),
)
