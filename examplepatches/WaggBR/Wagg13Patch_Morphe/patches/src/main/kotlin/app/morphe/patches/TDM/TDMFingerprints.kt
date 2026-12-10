/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tdm

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Como o app decide "Premium" e "mostrar anúncios" (2.2.4). Tudo passa por dois métodos
// estáticos sem parâmetros da classe Lrf/l; (todas as telas de anúncio, o menu "Premium", o
// SubscriptionActivity e o AdFreeRewardActivity só leem estes dois):
//
//   Lrf/l;->m()Z  "é Premium?"  verdadeiro se o token de entitlement assinado pelo servidor
//                 (Ldd/j;->i, premium_until) ou o cache local (SettingsPref.h2/i2, gravado
//                 pelo Google Play Billing) ainda vale, com 3 dias de tolerância.
//   Lrf/l;->a()Z  "deve mostrar anúncios?"  = !m() && adFreeUntil <= agora (o prazo de
//                 "assistir vídeo e ficar sem anúncio"). Devolve TRUE quando os anúncios
//                 DEVEM aparecer. Chamado antes de cada banner, nativo, interstitial,
//                 app-open e rewarded, e pela Splash para decidir se roda o formulário UMP.
internal object IsPremiumFingerprint : Fingerprint(
    definingClass = "Lrf/l;",
    name = "m",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
)

internal object ShouldShowAdsFingerprint : Fingerprint(
    definingClass = "Lrf/l;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
)

// Tela "TDM Premium" (SubscriptionActivity). L(premium) liga/desliga os cartões de plano e o botão
// "Subscribe now". Quem chama: onResume e ad.i.c (com rf.l.m()), mas também dd.a.run, que roda
// quando a consulta do Google Play Billing termina e passa o resultado do BILLING (false sem
// compra real), ignorando rf.l.m(). Era isso que trazia a tela de compra de volta segundos depois.
internal object SubscriptionScreenStateFingerprint : Fingerprint(
    definingClass = "Lcom/tdm/manager/activity/SubscriptionActivity;",
    name = "L",
    returnType = "V",
    parameters = listOf("Z"),
)

// Telemetria própria (não é Firebase): ce.x.j(App) cria o install_id, abre o banco Room e
// agenda o TelemetryWorker; ce.x.n(evento, json) grava cada evento (app_open, download_failed,
// player_error, file_name/file_path...) e o worker envia em lote para
// https://devmax.app/tdm/dashboard/api/ingest.php com o cabeçalho X-TDM-Install.
internal object TelemetryInitFingerprint : Fingerprint(
    definingClass = "Lce/x;",
    name = "j",
    returnType = "V",
    parameters = listOf("Lcom/tdm/manager/App;"),
)

internal object TelemetryLogFingerprint : Fingerprint(
    definingClass = "Lce/x;",
    name = "n",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
)

// Única porta HTTP do entitlement: POST em https://devmax.app/tdm/dashboard/api/entitlement/
// (nonce + token) com install_id, versão e relógio do aparelho. Devolve null em qualquer falha,
// e o chamador (Ldd/j;->j) já trata null.
internal object EntitlementRequestFingerprint : Fingerprint(
    definingClass = "Ldd/j;",
    name = "g",
    returnType = "Lorg/json/JSONObject;",
    parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
)

// TLS "tolerante a relógio": instala um X509TrustManager próprio que, quando o certificado
// falha só por data, revalida com a hora vinda de HEAD http:// (sem TLS) / NTP.
internal object ClockTolerantTlsInstallFingerprint : Fingerprint(
    definingClass = "Lld/b;",
    name = "e",
    returnType = "V",
    parameters = listOf(),
)
